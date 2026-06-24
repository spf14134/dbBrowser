package com.dbbrowser.dto.request;



import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;


public class ConnectionRequest {
    @NotBlank(message = "Connection name is required")
    @Size(max = 100)
    private String name;

    @NotBlank(message = "Database type is required")
    @Size(max = 50)
    private String dbType;

    private String host;
    private Integer port;
    private String database;
    private String username;
    private String password;
    private String driverClass;
    private String jdbcUrl;
    private String driverFileName;
    private String extraParams;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDbType() { return dbType; }
    public void setDbType(String dbType) { this.dbType = dbType; }
    public String getHost() { return host; }
    public void setHost(String host) { this.host = host; }
    public Integer getPort() { return port; }
    public void setPort(Integer port) { this.port = port; }
    public String getDatabase() { return database; }
    public void setDatabase(String database) { this.database = database; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getDriverClass() { return driverClass; }
    public void setDriverClass(String driverClass) { this.driverClass = driverClass; }
    public String getJdbcUrl() { return jdbcUrl; }
    public void setJdbcUrl(String jdbcUrl) { this.jdbcUrl = jdbcUrl; }
    public String getDriverFileName() { return driverFileName; }
    public void setDriverFileName(String driverFileName) { this.driverFileName = driverFileName; }
    public String getExtraParams() { return extraParams; }
    public void setExtraParams(String extraParams) { this.extraParams = extraParams; }
}
