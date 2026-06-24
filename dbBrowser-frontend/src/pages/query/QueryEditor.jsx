import { useEffect, useState, useCallback } from 'react';
import { Card, Select, Button, Table, Space, Typography, message, Tabs, Input, Tag, Drawer, Form } from 'antd';
import { PlayCircleOutlined, ExportOutlined, HistoryOutlined, ClearOutlined } from '@ant-design/icons';
import { connectionApi } from '../../api/connection';
import { queryApi } from '../../api/query';
import { metadataApi } from '../../api/metadata';
import { excelApi } from '../../api/excel';
import dayjs from 'dayjs';

const { TextArea } = Input;
const { Title, Text } = Typography;

function QueryEditor() {
  const [connections, setConnections] = useState([]);
  const [selectedConnection, setSelectedConnection] = useState(null);
  const [sql, setSql] = useState('SELECT * FROM ');
  const [result, setResult] = useState(null);
  const [loading, setLoading] = useState(false);
  const [history, setHistory] = useState([]);
  const [historyDrawer, setHistoryDrawer] = useState(false);
  const [tables, setTables] = useState([]);
  const [selectedTable, setSelectedTable] = useState(null);

  useEffect(() => { loadConnections(); }, []);

  useEffect(() => {
    if (selectedConnection) {
      loadSchema();
    }
  }, [selectedConnection]);

  const loadConnections = async () => {
    try {
      const res = await connectionApi.getAll();
      setConnections(res.data.data || []);
    } catch (e) {
      message.error('加载连接失败');
    }
  };

  const loadSchema = async () => {
    try {
      const res = await metadataApi.getSchema(selectedConnection);
      setTables([...(res.data.data?.tables || []), ...(res.data.data?.views || [])].map(t => ({ name: t, type: 'table' })));
    } catch (e) {
      console.error('Failed to load schema:', e);
    }
  };

  const executeQuery = async () => {
    if (!selectedConnection || !sql.trim()) {
      message.warning('请选择连接并输入SQL');
      return;
    }
    setLoading(true);
    try {
      const res = await queryApi.execute({ connectionName: selectedConnection, sql: sql.trim() });
      setResult(res.data.data);
      loadHistory();
    } catch (e) {
      setResult(null);
    } finally {
      setLoading(false);
    }
  };

  const loadHistory = async () => {
    try {
      const res = await queryApi.getHistory(selectedConnection);
      setHistory(res.data.data || []);
    } catch (e) { /* silent */ }
  };

  const exportExcel = async () => {
    if (!selectedConnection || !sql.trim()) {
      message.warning('请先执行查询');
      return;
    }
    try {
      const res = await excelApi.export(selectedConnection, sql.trim());
      const url = window.URL.createObjectURL(new Blob([res.data]));
      const link = document.createElement('a');
      link.href = url;
      link.download = `query_result_${dayjs().format('YYYYMMDD_HHmmss')}.xlsx`;
      link.click();
      window.URL.revokeObjectURL(url);
      message.success('导出成功');
    } catch (e) {
      message.error('导出失败');
    }
  };

  const tableClick = (tableName) => {
    setSql(`SELECT * FROM ${tableName} LIMIT 100`);
    setSelectedTable(tableName);
  };

  const tableColumns = result?.columns?.map((col, idx) => ({
    title: <Text code style={{ fontSize: 12 }}>{col}</Text>,
    dataIndex: col,
    key: col,
    ellipsis: true,
    width: 150,
    render: (val) => {
      if (val === null || val === undefined) return <Tag color="default">NULL</Tag>;
      if (val instanceof Date) return val.toISOString();
      const str = String(val);
      return str.length > 100 ? str.substring(0, 100) + '...' : str;
    },
  })) || [];

  return (
    <div>
      <Title level={3}>SQL 查询</Title>
      <Card style={{ marginBottom: 16 }}>
        <Space.Compact style={{ width: '100%', marginBottom: 12 }}>
          <Select
            placeholder="选择数据库连接"
            style={{ width: 250 }}
            value={selectedConnection}
            onChange={setSelectedConnection}
            options={connections.map(c => ({ value: c.name, label: `${c.name} (${c.dbType})` }))}
            showSearch
            optionFilterProp="label"
          />
          <Button type="primary" icon={<PlayCircleOutlined />} onClick={executeQuery} loading={loading}>
            执行
          </Button>
          <Button icon={<ExportOutlined />} onClick={exportExcel}>导出 Excel</Button>
          <Button icon={<HistoryOutlined />} onClick={() => setHistoryDrawer(true)}>历史</Button>
          <Button icon={<ClearOutlined />} onClick={() => { setSql(''); setResult(null); }}>清空</Button>
        </Space.Compact>

        <Tabs
          type="card"
          size="small"
          activeKey={selectedTable || 'query'}
          onChange={(key) => setSelectedTable(key)}
          items={[
            ...tables.map(t => ({ key: t.name, label: t.name, closable: false })),
            { key: 'query', label: 'SQL 编辑器', closable: false },
          ]}
          tabBarExtraContent={
            <Select
              placeholder="快速插入表名"
              style={{ width: 200 }}
              showSearch
              optionFilterProp="label"
              onChange={(val) => { setSql(`SELECT * FROM ${val} LIMIT 100`); setSelectedTable(val); }}
              options={tables.map(t => ({ value: t.name, label: t.name }))}
            />
          }
        />
        <TextArea
          value={sql}
          onChange={(e) => setSql(e.target.value)}
          placeholder="输入 SQL 查询语句..."
          autoSize={{ minRows: 6, maxRows: 20 }}
          style={{ fontFamily: 'monospace', fontSize: 14 }}
        />
      </Card>

      <Card title={result ? `查询结果 (${result.rowCount} 行, ${result.executionTimeMs}ms)` : '查询结果'} loading={loading}>
        {result && result.rows.length > 0 ? (
          <Table
            dataSource={result.rows.map((row, i) => ({ ...row, _key: i }))}
            columns={tableColumns}
            scroll={{ x: 'max-content', y: 500 }}
            size="small"
            pagination={{ pageSize: 50, showSizeChanger: true, showTotal: (t) => `共 ${t} 条` }}
          />
        ) : result && result.rows.length === 0 ? (
          <Text type="secondary">查询结果为空</Text>
        ) : (
          <Text type="secondary">请选择连接并执行 SQL 查询</Text>
        )}
      </Card>

      <Drawer title="查询历史" placement="right" width={500} open={historyDrawer} onClose={() => setHistoryDrawer(false)}>
        {history.map((h) => (
          <Card key={h.id} size="small" style={{ marginBottom: 8 }}>
            <div style={{ marginBottom: 4 }}>
              <Text code style={{ fontSize: 12 }}>{h.sql}</Text>
            </div>
            <div style={{ display: 'flex', justifyContent: 'space-between', color: '#999', fontSize: 12 }}>
              <span>{dayjs(h.executedAt).format('HH:mm:ss')}</span>
              <span>{h.rowCount} rows</span>
              {h.errorMessage && <Tag color="red">Error</Tag>}
            </div>
          </Card>
        ))}
      </Drawer>
    </div>
  );
}

export default QueryEditor;
