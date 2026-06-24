package com.dbbrowser.dto.response;




import java.util.List;



public class TableMetaResponse {
    private String tableName;
    private String tableType;
    private String remarks;
    private List<ColumnMetaResponse> columns;
    private List<String> primaryKeys;
    private List<String> foreignKeys;
    private Long rowCount;

    public TableMetaResponse() {}
    public TableMetaResponse(String tableName, String tableType, String remarks,
                             List<ColumnMetaResponse> columns, List<String> primaryKeys,
                             List<String> foreignKeys, Long rowCount) {
        this.tableName = tableName; this.tableType = tableType; this.remarks = remarks;
        this.columns = columns; this.primaryKeys = primaryKeys;
        this.foreignKeys = foreignKeys; this.rowCount = rowCount;
    }

    public String getTableName() { return tableName; }
    public void setTableName(String tableName) { this.tableName = tableName; }
    public String getTableType() { return tableType; }
    public void setTableType(String tableType) { this.tableType = tableType; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
    public List<ColumnMetaResponse> getColumns() { return columns; }
    public void setColumns(List<ColumnMetaResponse> columns) { this.columns = columns; }
    public List<String> getPrimaryKeys() { return primaryKeys; }
    public void setPrimaryKeys(List<String> primaryKeys) { this.primaryKeys = primaryKeys; }
    public List<String> getForeignKeys() { return foreignKeys; }
    public void setForeignKeys(List<String> foreignKeys) { this.foreignKeys = foreignKeys; }
    public Long getRowCount() { return rowCount; }
    public void setRowCount(Long rowCount) { this.rowCount = rowCount; }
}
