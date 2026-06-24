package com.dbbrowser.entity;

import javax.persistence.*;

@Entity
@Table(name = "connection_configs")
public class ConnectionConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 50)
    private String dbType;

    @Column(length = 500)
    private String host;

    @Column(length = 10)
    private Integer port;

    @Column(length = 100)
    private String database;

    @Column(length = 100)
    private String username;

    @Column(length = 200)
    private String password;

    @Column(length = 500)
    private String driverClass;

    @Column(length = 500)
    private String jdbcUrl;

    @Column(length = 100)
    private String driverFileName;

    @Column(length = 500)
    private String extraParams;

    public ConnectionConfig() {}
    public ConnectionConfig(Long id, String name, String dbType, String host, Integer port,
                            String database, String username, String password, String driverClass,
                            String jdbcUrl, String driverFileName, String extraParams) {
        this.id = id; this.name = name; this.dbType = dbType; this.host = host;
        this.port = port; this.database = database; this.username = username;
        this.password = password; this.driverClass = driverClass; this.jdbcUrl = jdbcUrl;
        this.driverFileName = driverFileName; this.extraParams = extraParams;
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
