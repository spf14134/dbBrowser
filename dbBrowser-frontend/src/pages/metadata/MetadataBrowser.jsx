import { useEffect, useState, useCallback } from 'react';
import { Card, Select, Tree, Table, Tag, Descriptions, Typography, Space, Drawer, Spin, Empty, Statistic, Row, Col, message } from 'antd';
import { DatabaseOutlined, TableOutlined, EyeOutlined, KeyOutlined } from '@ant-design/icons';
import { connectionApi } from '../../api/connection';
import { metadataApi } from '../../api/metadata';

const { Title, Text } = Typography;

function MetadataBrowser() {
  const [connections, setConnections] = useState([]);
  const [selectedConnection, setSelectedConnection] = useState(null);
  const [schema, setSchema] = useState(null);
  const [tablesMeta, setTablesMeta] = useState({});
  const [selectedTable, setSelectedTable] = useState(null);
  const [tableDetail, setTableDetail] = useState(null);
  const [loading, setLoading] = useState(false);

  useEffect(() => { loadConnections(); }, []);

  useEffect(() => {
    if (selectedConnection) {
      loadSchema();
      setTablesMeta({});
      setSelectedTable(null);
      setTableDetail(null);
    }
  }, [selectedConnection]);

  const loadConnections = async () => {
    try {
      const res = await connectionApi.getAll();
      setConnections(res.data.data || []);
    } catch (e) { /* silent */ }
  };

  const loadSchema = async () => {
    if (!selectedConnection) return;
    setLoading(true);
    try {
      const res = await metadataApi.getSchema(selectedConnection);
      setSchema(res.data.data);
    } catch (e) {
      message.error('加载 schema 失败');
    } finally {
      setLoading(false);
    }
  };

  const loadTableMeta = useCallback(async (tableName) => {
    if (!selectedConnection) return;
    setLoading(true);
    try {
      const res = await metadataApi.getTable(selectedConnection, tableName);
      setTablesMeta(prev => ({ ...prev, [tableName]: res.data.data }));
    } catch (e) {
      message.error('加载表结构失败');
    } finally {
      setLoading(false);
    }
  }, [selectedConnection]);

  const handleTableSelect = (tableName) => {
    setSelectedTable(tableName);
    if (!tablesMeta[tableName]) {
      loadTableMeta(tableName);
    } else {
      setTableDetail(tablesMeta[tableName]);
    }
  };

  const treeData = [
    {
      title: '表 (Tables)',
      key: 'tables',
      icon: <DatabaseOutlined />,
      children: (schema?.tables || []).map(t => ({
        title: t, key: `t_${t}`, icon: <TableOutlined />,
        isLeaf: true,
      })),
    },
    {
      title: '视图 (Views)',
      key: 'views',
      icon: <DatabaseOutlined />,
      children: (schema?.views || []).map(v => ({
        title: v, key: `v_${v}`, icon: <EyeOutlined />,
        isLeaf: true,
      })),
    },
  ];

  const columnColumns = [
    { title: '列名', dataIndex: 'columnName', key: 'columnName', render: (t) => <Text code>{t}</Text> },
    { title: '类型', dataIndex: 'typeName', key: 'typeName' },
    { title: '大小', dataIndex: 'columnSize', key: 'columnSize' },
    { title: '可空', dataIndex: 'isNullable', key: 'isNullable', render: (v) => v === 'YES' ? <Tag color="green">YES</Tag> : <Tag color="red">NO</Tag> },
    { title: '自增', dataIndex: 'isAutoIncrement', key: 'isAutoIncrement', render: (v) => v === 'YES' ? <Tag color="blue">YES</Tag> : '-' },
    { title: '默认值', dataIndex: 'defaultValue', key: 'defaultValue', ellipsis: true },
    { title: '位置', dataIndex: 'ordinalPosition', key: 'ordinalPosition' },
  ];

  const meta = tablesMeta[selectedTable];

  return (
    <div>
      <Title level={3}>对象浏览</Title>
      <Card style={{ marginBottom: 16 }}>
        <Select
          placeholder="选择数据库连接"
          style={{ width: 350 }}
          value={selectedConnection}
          onChange={setSelectedConnection}
          options={connections.map(c => ({ value: c.name, label: `${c.name} (${c.dbType})` }))}
          showSearch
          optionFilterProp="label"
        />
      </Card>

      {selectedConnection && (
        <Spin spinning={loading}>
          <Row gutter={16}>
            <Col span={6}>
              <Card size="small" style={{ marginBottom: 16 }}>
                <Statistic title="表数量" value={schema?.tables?.length || 0} prefix={<TableOutlined />} />
              </Card>
              <Card size="small">
                <Statistic title="视图数量" value={schema?.views?.length || 0} prefix={<EyeOutlined />} />
              </Card>
            </Col>
            <Col span={6}>
              <Card title="数据库对象" style={{ height: '100%' }}>
                <Tree
                  showIcon
                  defaultExpandAll
                  treeData={treeData}
                  onSelect={(_, { node }) => {
                    if (node.isLeaf) handleTableSelect(node.title);
                  }}
                  selectedKeys={selectedTable ? [selectedTable] : []}
                />
              </Card>
            </Col>
            <Col span={12}>
              {meta ? (
                <Card title={`${selectedTable} 结构`}>
                  <Descriptions size="small" column={2} bordered style={{ marginBottom: 16 }}>
                    <Descriptions.Item label="表名">{meta.tableName}</Descriptions.Item>
                    <Descriptions.Item label="类型">{meta.tableType}</Descriptions.Item>
                    <Descriptions.Item label="主键">{meta.primaryKeys?.join(', ') || '-'}</Descriptions.Item>
                    <Descriptions.Item label="行数">{meta.rowCount >= 0 ? meta.rowCount : '未知'}</Descriptions.Item>
                  </Descriptions>
                  {meta.foreignKeys?.length > 0 && (
                    <Card size="small" title="外键" style={{ marginBottom: 16 }}>
                      {meta.foreignKeys.map((fk, i) => <Tag key={i} color="orange">{fk}</Tag>)}
                    </Card>
                  )}
                  <Title level={5}>列信息</Title>
                  <Table
                    columns={columnColumns}
                    dataSource={meta.columns?.map((c, i) => ({ ...c, key: i })) || []}
                    size="small"
                    pagination={false}
                    scroll={{ y: 400 }}
                  />
                </Card>
              ) : (
                <Card>
                  <Empty description="请选择左侧的表或视图查看详情" />
                </Card>
              )}
            </Col>
          </Row>
        </Spin>
      )}
    </div>
  );
}

export default MetadataBrowser;
