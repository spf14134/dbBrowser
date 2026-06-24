package com.dbbrowser.dto.request;





public class DriverUploadRequest {
    private String driverClassName;
    private String displayName;
    private String defaultPort;
    private String jdbcUrlPrefix;

    public String getDriverClassName() { return driverClassName; }
    public void setDriverClassName(String driverClassName) { this.driverClassName = driverClassName; }
    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }
    public String getDefaultPort() { return defaultPort; }
    public void setDefaultPort(String defaultPort) { this.defaultPort = defaultPort; }
    public String getJdbcUrlPrefix() { return jdbcUrlPrefix; }
    public void setJdbcUrlPrefix(String jdbcUrlPrefix) { this.jdbcUrlPrefix = jdbcUrlPrefix; }
}
