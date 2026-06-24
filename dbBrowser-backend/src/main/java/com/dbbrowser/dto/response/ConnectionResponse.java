package com.dbbrowser.dto.response;

public class ConnectionResponse {
    private Long id;
    private String name;
    private String dbType;
    private String host;
    private Integer port;
    private String database;
    private String username;
    private String jdbcUrl;
    private String driverClass;
    private String driverFileName;

    public ConnectionResponse() {}
    public ConnectionResponse(Long id, String name, String dbType, String host, Integer port,
                              String database, String username, String jdbcUrl,
                              String driverClass, String driverFileName) {
        this.id = id; this.name = name; this.dbType = dbType; this.host = host; this.port = port;
        this.database = database; this.username = username; this.jdbcUrl = jdbcUrl;
        this.driverClass = driverClass; this.driverFileName = driverFileName;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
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
    public String getJdbcUrl() { return jdbcUrl; }
    public void setJdbcUrl(String jdbcUrl) { this.jdbcUrl = jdbcUrl; }
    public String getDriverClass() { return driverClass; }
    public void setDriverClass(String driverClass) { this.driverClass = driverClass; }
    public String getDriverFileName() { return driverFileName; }
    public void setDriverFileName(String driverFileName) { this.driverFileName = driverFileName; }
}
