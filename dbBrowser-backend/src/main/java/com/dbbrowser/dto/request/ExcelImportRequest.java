package com.dbbrowser.dto.request;




import java.util.List;
import java.util.Map;


public class ExcelImportRequest {
    private String connectionName;
    private String tableName;
    private Map<Integer, String> columnMapping;
    private List<Map<String, Object>> rows;
    private boolean createIfNotExists;

    public String getConnectionName() { return connectionName; }
    public void setConnectionName(String connectionName) { this.connectionName = connectionName; }
    public String getTableName() { return tableName; }
    public void setTableName(String tableName) { this.tableName = tableName; }
    public Map<Integer, String> getColumnMapping() { return columnMapping; }
    public void setColumnMapping(Map<Integer, String> columnMapping) { this.columnMapping = columnMapping; }
    public List<Map<String, Object>> getRows() { return rows; }
    public void setRows(List<Map<String, Object>> rows) { this.rows = rows; }
    public boolean isCreateIfNotExists() { return createIfNotExists; }
    public void setCreateIfNotExists(boolean createIfNotExists) { this.createIfNotExists = createIfNotExists; }
}
