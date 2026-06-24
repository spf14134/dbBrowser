package com.dbbrowser.service;



import com.dbbrowser.entity.ConnectionConfig;
import com.dbbrowser.exception.DatabaseException;
import com.dbbrowser.exception.DriverLoadException;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.io.File;
import java.net.URL;
import java.sql.Connection;
import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class DataSourceManager {

    private final Map<String, ConnectionConfig> connectionConfigs = new ConcurrentHashMap<>();
    private final Map<String, DataSource> dataSources = new ConcurrentHashMap<>();
    private final Map<String, DynamicJdbcClassLoader> classLoaders = new ConcurrentHashMap<>();

    public void registerConfig(String connectionName, ConnectionConfig config) {
        connectionConfigs.put(connectionName, config);
    }

    public void unregisterConfig(String connectionName) {
        connectionConfigs.remove(connectionName);
    }

    public Connection getConnection(String connectionName) throws SQLException {
        ConnectionConfig config = connectionConfigs.get(connectionName);
        if (config == null) {
            throw new DatabaseException("Connection not registered: " + connectionName);
        }
        return DriverManager.getConnection(config.getJdbcUrl(), config.getUsername(), config.getPassword());
    }

    public boolean testConnection(String connectionName) {
        try (Connection conn = getConnection(connectionName)) {
            return conn.isValid(5);
        } catch (Exception e) {
            throw new DatabaseException("Connection test failed: " + e.getMessage(), e);
        }
    }

    public void registerDriver(String connectionName, ConnectionConfig config) throws Exception {
        File driverDir = new File(System.getProperty("user.dir"), "drivers");
        if (!driverDir.exists()) driverDir.mkdirs();

        String driverFileName = config.getDriverFileName();
        if (driverFileName == null || driverFileName.isEmpty()) {
            throw new DriverLoadException("No driver file configured for: " + connectionName);
        }

        File driverFile = new File(driverDir, driverFileName);
        if (!driverFile.exists()) {
            throw new DriverLoadException("Driver file not found: " + driverFile.getAbsolutePath());
        }

        URL[] urls = { driverFile.toURI().toURL() };
        DynamicJdbcClassLoader classLoader = new DynamicJdbcClassLoader(urls,
                this.getClass().getClassLoader());
        classLoaders.put(connectionName, classLoader);

        Class<?> driverClass = Class.forName(config.getDriverClass(), true, classLoader);
        Driver driver = (Driver) driverClass.getDeclaredConstructor().newInstance();
        DriverManager.registerDriver(new DriverShim(driver));
    }

    public void closeConnection(String connectionName) {
        dataSources.remove(connectionName);
        classLoaders.remove(connectionName);
        connectionConfigs.remove(connectionName);
    }
}
