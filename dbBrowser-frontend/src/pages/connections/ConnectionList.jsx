import { useEffect, useState } from 'react';
import { Table, Button, Space, Tag, Popconfirm, Modal, Form, Input, Select, InputNumber, message, Card, Typography } from 'antd';
import { PlusOutlined, EditOutlined, DeleteOutlined, CheckCircleOutlined } from '@ant-design/icons';
import { connectionApi } from '../../api/connection';
import ConnectionForm from './ConnectionForm';
import { DB_TYPES } from '../../utils/constants';
import { buildJdbcUrl } from '../../utils/helpers';

const { Title } = Typography;

function ConnectionList() {
  const [connections, setConnections] = useState([]);
  const [loading, setLoading] = useState(false);
  const [modalVisible, setModalVisible] = useState(false);
  const [editingId, setEditingId] = useState(null);
  const [form] = Form.useForm();
  const [testingId, setTestingId] = useState(null);

  useEffect(() => { loadConnections(); }, []);

  const loadConnections = async () => {
    setLoading(true);
    try {
      const res = await connectionApi.getAll();
      setConnections(res.data.data || []);
    } catch (e) {
      message.error('加载连接失败');
    } finally {
      setLoading(false);
    }
  };

  const handleAdd = () => {
    setEditingId(null);
    form.resetFields();
    form.setFieldsValue({ dbType: 'MYSQL', port: 3306 });
    setModalVisible(true);
  };

  const handleEdit = (record) => {
    setEditingId(record.id);
    form.setFieldsValue(record);
    setModalVisible(true);
  };

  const handleDelete = async (id) => {
    try {
      await connectionApi.delete(id);
      message.success('删除成功');
      loadConnections();
    } catch (e) {
      message.error('删除失败');
    }
  };

  const handleTest = async (record) => {
    setTestingId(record.id);
    try {
      await connectionApi.test({ name: record.name });
      message.success('连接成功');
    } catch (e) {
      message.error('连接失败: ' + (e.response?.data?.error || e.message));
    } finally {
      setTestingId(null);
    }
  };

  const handleSubmit = async (values) => {
    try {
      values.jdbcUrl = buildJdbcUrl(values.dbType, values.host, values.port, values.database);
      if (editingId) {
        await connectionApi.update(editingId, values);
        message.success('更新成功');
      } else {
        await connectionApi.create(values);
        message.success('创建成功');
      }
      setModalVisible(false);
      loadConnections();
    } catch (e) {
      message.error('保存失败: ' + (e.response?.data?.error || e.message));
    }
  };

  const dbTypeColor = { MYSQL: 'blue', POSTGRESQL: 'green', ORACLE: 'red', SQLSERVER: 'orange', DAMENG: 'purple' };

  const columns = [
    { title: '连接名称', dataIndex: 'name', key: 'name' },
    { title: '类型', dataIndex: 'dbType', key: 'dbType', render: (t) => <Tag color={dbTypeColor[t] || 'default'}>{t}</Tag> },
    { title: '主机', dataIndex: 'host', key: 'host' },
    { title: '端口', dataIndex: 'port', key: 'port' },
    { title: '数据库', dataIndex: 'database', key: 'database' },
    { title: '用户名', dataIndex: 'username', key: 'username' },
    {
      title: '操作', key: 'actions', width: 200,
      render: (_, record) => (
        <Space>
          <Button size="small" icon={<CheckCircleOutlined />} loading={testingId === record.id} onClick={() => handleTest(record)}>
            测试
          </Button>
          <Button size="small" icon={<EditOutlined />} onClick={() => handleEdit(record)}>
            编辑
          </Button>
          <Popconfirm title="确定删除此连接?" onConfirm={() => handleDelete(record.id)}>
            <Button size="small" danger icon={<DeleteOutlined />}>删除</Button>
          </Popconfirm>
        </Space>
      ),
    },
  ];

  return (
    <div>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 16 }}>
        <Title level={3} style={{ margin: 0 }}>连接管理</Title>
        <Button type="primary" icon={<PlusOutlined />} onClick={handleAdd}>新建连接</Button>
      </div>
      <Card>
        <Table dataSource={connections} columns={columns} rowKey="id" loading={loading} pagination={{ pageSize: 10 }} size="small" />
      </Card>
      <Modal
        title={editingId ? '编辑连接' : '新建连接'}
        open={modalVisible}
        onCancel={() => setModalVisible(false)}
        footer={null}
        width={600}
      >
        <ConnectionForm form={form} editingId={editingId} onSubmit={handleSubmit} onCancel={() => setModalVisible(false)} />
      </Modal>
    </div>
  );
}

export default ConnectionList;
