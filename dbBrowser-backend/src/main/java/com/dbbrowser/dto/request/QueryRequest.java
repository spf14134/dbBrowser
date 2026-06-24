package com.dbbrowser.dto.request;



import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;


public class QueryRequest {
    @NotBlank(message = "SQL is required")
    @Size(max = 50000)
    private String sql;

    @NotBlank(message = "Connection name is required")
    private String connectionName;

    public String getSql() { return sql; }
    public void setSql(String sql) { this.sql = sql; }
    public String getConnectionName() { return connectionName; }
    public void setConnectionName(String connectionName) { this.connectionName = connectionName; }
}
