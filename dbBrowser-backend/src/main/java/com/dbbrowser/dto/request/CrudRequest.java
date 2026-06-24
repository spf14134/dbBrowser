package com.dbbrowser.dto.request;



import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;


public class CrudRequest {
    @NotBlank
    private String connectionName;

    @NotBlank
    private String tableName;

    @NotBlank
    @Size(max = 50000)
    private String sql;

    public String getConnectionName() { return connectionName; }
    public void setConnectionName(String connectionName) { this.connectionName = connectionName; }
    public String getTableName() { return tableName; }
    public void setTableName(String tableName) { this.tableName = tableName; }
    public String getSql() { return sql; }
    public void setSql(String sql) { this.sql = sql; }
}
