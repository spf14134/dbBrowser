import { Form, Input, Select, InputNumber, Button, Space, Divider, Typography, Upload, message } from 'antd';
import { InboxOutlined } from '@ant-design/icons';
import { DB_TYPES } from '../../utils/constants';
import { buildJdbcUrl } from '../../utils/helpers';
import { driverApi } from '../../api/driver';
import { useState, useEffect } from 'react';

const { Title, Text } = Typography;
const { Dragger } = Upload;

function ConnectionForm({ form, editingId, onSubmit, onCancel }) {
  const [drivers, setDrivers] = useState([]);
  const [uploading, setUploading] = useState(false);
  const dbType = Form.useWatch('dbType', form);

  useEffect(() => { loadDrivers(); }, []);

  const loadDrivers = async () => {
    try {
      const res = await driverApi.list();
      setDrivers(res.data.data || []);
    } catch (e) {
      console.error('Failed to load drivers:', e);
    }
  };

  const handleDbTypeChange = (value) => {
    const config = DB_TYPES[value];
    form.setFieldsValue({
      port: config.port,
      driverClass: config.driverClass,
      jdbcUrlPrefix: config.urlPrefix,
    });
  };

  const customUpload = async ({ file, onSuccess, onError }) => {
    setUploading(true);
    try {
      const res = await driverApi.upload(file, {
        driverClass: form.getFieldValue('driverClass'),
        displayName: DB_TYPES[dbType]?.label || dbType,
        defaultPort: form.getFieldValue('port')?.toString() || '3306',
        jdbcUrlPrefix: form.getFieldValue('jdbcUrlPrefix'),
      });
      // Auto-populate driver class from detected result
      const drivers = res.data?.data || [];
      if (drivers.length > 0) {
        const last = drivers[drivers.length - 1];
        if (last.driverClass) {
          form.setFieldsValue({ driverClass: last.driverClass });
        }
      }
      message.success('驱动上传成功');
      onSuccess();
      setDrivers(drivers);
    } catch (e) {
      console.error('Upload error full object:', e);
      console.error('response:', e?.response);
      const serverMsg = e?.response?.data?.error || e?.response?.data?.message;
      message.error(serverMsg || e?.message || '驱动上传失败');
      onError(e);
    } finally {
      setUploading(false);
    }
  };

  return (
    <div>
      <Title level={5}>基本信息</Title>
      <Form form={form} layout="vertical" onFinish={onSubmit}>
        <Form.Item name="name" label="连接名称" rules={[{ required: true, message: '请输入连接名称' }]}>
          <Input placeholder="例如: 生产库MySQL" />
        </Form.Item>
        <Form.Item name="dbType" label="数据库类型" rules={[{ required: true }]}>
          <Select options={Object.entries(DB_TYPES).map(([k, v]) => ({ value: k, label: v.label }))} onChange={handleDbTypeChange} />
        </Form.Item>
        <Space style={{ width: '100%' }} size="small">
          <Form.Item name="host" label="主机" rules={[{ required: true }]} style={{ flex: 2 }}>
            <Input placeholder="localhost" />
          </Form.Item>
          <Form.Item name="port" label="端口" rules={[{ required: true }]} style={{ flex: 1 }}>
            <InputNumber style={{ width: '100%' }} placeholder="3306" />
          </Form.Item>
        </Space>
        <Form.Item name="database" label="数据库名" rules={[{ required: true }]}>
          <Input placeholder="my_database" />
        </Form.Item>
        <Space style={{ width: '100%' }} size="small">
          <Form.Item name="username" label="用户名" rules={[{ required: true }]} style={{ flex: 1 }}>
            <Input placeholder="root" />
          </Form.Item>
          <Form.Item name="password" label="密码" style={{ flex: 1 }}>
            <Input.Password placeholder="密码" />
          </Form.Item>
        </Space>

        <Divider />
        <Title level={5}>JDBC 驱动配置</Title>

        <Form.Item name="driverClass" label="驱动类名">
          <Select
            options={[
              { value: DB_TYPES.MYSQL.driverClass, label: DB_TYPES.MYSQL.driverClass },
              { value: DB_TYPES.POSTGRESQL.driverClass, label: DB_TYPES.POSTGRESQL.driverClass },
              { value: DB_TYPES.ORACLE.driverClass, label: DB_TYPES.ORACLE.driverClass },
              { value: DB_TYPES.SQLSERVER.driverClass, label: DB_TYPES.SQLSERVER.driverClass },
              { value: DB_TYPES.DAMENG.driverClass, label: DB_TYPES.DAMENG.driverClass },
              ...drivers.map(d => ({ value: d.driverClass, label: `${d.displayName} (${d.driverClass})` })),
            ]}
          />
        </Form.Item>

        <Form.Item name="jdbcUrlPrefix" label="JDBC URL 前缀">
          <Input placeholder="jdbc:mysql://" />
        </Form.Item>

        <Form.Item label="上传 JAR 驱动">
          {editingId && form.getFieldValue('driverFileName') ? (
            <div style={{ marginBottom: 8, padding: '4px 11px', border: '1px solid #d9d9d9', borderRadius: 6, background: '#fafafa' }}>
              <Text type="secondary">当前驱动文件: </Text>
              <Text code>{form.getFieldValue('driverFileName')}</Text>
            </div>
          ) : null}
          <Form.Item name="driverFileName" noStyle>
            <input type="hidden" />
          </Form.Item>
          <Dragger accept=".jar" showUploadList={false} customRequest={customUpload}>
            <p><InboxOutlined style={{ fontSize: 32, color: '#1890ff' }} /></p>
            <Text>点击或拖拽 JAR 文件到此处上传</Text>
          </Dragger>
          {uploading && <Text type="secondary" style={{ marginLeft: 8 }}>上传中...</Text>}
        </Form.Item>

        <Form.Item>
          <Space>
            <Button type="primary" htmlType="submit" block>保存</Button>
            <Button onClick={onCancel} block>取消</Button>
          </Space>
        </Form.Item>
      </Form>
    </div>
  );
}

export default ConnectionForm;
