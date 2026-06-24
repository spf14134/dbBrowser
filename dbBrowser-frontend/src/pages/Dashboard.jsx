import { useEffect, useState } from 'react';
import { Row, Col, Card, Statistic, Typography, Table, Tag } from 'antd';
import { DatabaseOutlined, TableOutlined, CodeOutlined, CheckCircleOutlined } from '@ant-design/icons';
import { connectionApi } from '../api/connection';
import dayjs from 'dayjs';

const { Title } = Typography;

function Dashboard() {
  const [connections, setConnections] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    loadConnections();
  }, []);

  const loadConnections = async () => {
    try {
      const res = await connectionApi.getAll();
      setConnections(res.data.data || []);
    } catch (e) {
      console.error('Failed to load connections:', e);
    } finally {
      setLoading(false);
    }
  };

  const dbTypeColor = {
    MYSQL: 'blue',
    POSTGRESQL: 'green',
    ORACLE: 'red',
    SQLSERVER: 'orange',
    DAMENG: 'purple',
  };

  const columns = [
    { title: '连接名称', dataIndex: 'name', key: 'name' },
    { title: '数据库类型', dataIndex: 'dbType', key: 'dbType', render: (t) => <Tag color={dbTypeColor[t] || 'default'}>{t}</Tag> },
    { title: '主机', dataIndex: 'host', key: 'host' },
    { title: '端口', dataIndex: 'port', key: 'port' },
    { title: '数据库', dataIndex: 'database', key: 'database' },
  ];

  return (
    <div>
      <Title level={3}>仪表盘</Title>
      <Row gutter={16} style={{ marginBottom: 24 }}>
        <Col span={6}>
          <Card>
            <Statistic title="数据库连接" value={connections.length} prefix={<DatabaseOutlined />} />
          </Card>
        </Col>
        <Col span={6}>
          <Card>
            <Statistic title="MySQL" value={connections.filter(c => c.dbType === 'MYSQL').length} />
          </Card>
        </Col>
        <Col span={6}>
          <Card>
            <Statistic title="PostgreSQL" value={connections.filter(c => c.dbType === 'POSTGRESQL').length} />
          </Card>
        </Col>
        <Col span={6}>
          <Card>
            <Statistic title="其他" value={connections.filter(c => !['MYSQL', 'POSTGRESQL'].includes(c.dbType)).length} />
          </Card>
        </Col>
      </Row>
      <Card title="已保存连接" loading={loading}>
        <Table
          dataSource={connections}
          columns={columns}
          rowKey="id"
          pagination={{ pageSize: 10 }}
          size="small"
        />
      </Card>
    </div>
  );
}

export default Dashboard;
