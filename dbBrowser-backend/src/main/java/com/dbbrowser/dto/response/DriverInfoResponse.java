package com.dbbrowser.dto.response;




import java.util.List;



public class DriverInfoResponse {
    private String driverClass;
    private String displayName;
    private String defaultPort;
    private String jdbcUrlPrefix;
    private Boolean loaded;

    public DriverInfoResponse() {}
    public DriverInfoResponse(String driverClass, String displayName, String defaultPort,
                              String jdbcUrlPrefix, Boolean loaded) {
        this.driverClass = driverClass; this.displayName = displayName; this.defaultPort = defaultPort;
        this.jdbcUrlPrefix = jdbcUrlPrefix; this.loaded = loaded;
    }

    public String getDriverClass() { return driverClass; }
    public void setDriverClass(String driverClass) { this.driverClass = driverClass; }
    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }
    public String getDefaultPort() { return defaultPort; }
    public void setDefaultPort(String defaultPort) { this.defaultPort = defaultPort; }
    public String getJdbcUrlPrefix() { return jdbcUrlPrefix; }
    public void setJdbcUrlPrefix(String jdbcUrlPrefix) { this.jdbcUrlPrefix = jdbcUrlPrefix; }
    public Boolean getLoaded() { return loaded; }
    public void setLoaded(Boolean loaded) { this.loaded = loaded; }
}
