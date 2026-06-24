package com.dbbrowser.controller;



import com.dbbrowser.dto.request.ConnectionRequest;
import com.dbbrowser.dto.response.ApiResponse;
import com.dbbrowser.dto.response.ConnectionResponse;
import com.dbbrowser.entity.ConnectionConfig;
import com.dbbrowser.exception.DatabaseException;
import com.dbbrowser.service.DataSourceManager;
import com.dbbrowser.service.JdbcDriverService;
import javax.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/connections")
public class ConnectionController {

    private final JdbcDriverService driverService;
    private final DataSourceManager dataSourceManager;

    public ConnectionController(JdbcDriverService driverService, DataSourceManager dataSourceManager) {
        this.driverService = driverService;
        this.dataSourceManager = dataSourceManager;
    }

    @GetMapping
    public ApiResponse<List<ConnectionResponse>> getAll() {
        List<ConnectionResponse> list = driverService.getAllConnections()
                .stream().map(this::toResponse).collect(Collectors.toList());
        return ApiResponse.success(list);
    }

    @PostMapping
    public ApiResponse<ConnectionResponse> create(@Valid @RequestBody ConnectionRequest request) {
        ConnectionConfig config = new ConnectionConfig();
        config.setName(request.getName());
        config.setDbType(request.getDbType());
        config.setHost(request.getHost());
        config.setPort(request.getPort());
        config.setDatabase(request.getDatabase());
        config.setUsername(request.getUsername());
        config.setPassword(request.getPassword());
        config.setDriverClass(request.getDriverClass());
        config.setJdbcUrl(request.getJdbcUrl());
        config.setDriverFileName(request.getDriverFileName());
        config.setExtraParams(request.getExtraParams());

        ConnectionConfig saved = driverService.saveConnection(config);
        dataSourceManager.registerConfig(saved.getName(), saved);
        return ApiResponse.success("Connection created", toResponse(saved));
    }

    @PutMapping("/{id}")
    public ApiResponse<ConnectionResponse> update(@PathVariable Long id,
                                                  @Valid @RequestBody ConnectionRequest request) {
        ConnectionConfig config = driverService.getConnectionConfig(request.getName());
        if (config == null) {
            throw new DatabaseException("Connection not found");
        }
        config.setDbType(request.getDbType());
        config.setHost(request.getHost());
        config.setPort(request.getPort());
        config.setDatabase(request.getDatabase());
        config.setUsername(request.getUsername());
        config.setPassword(request.getPassword());
        config.setDriverClass(request.getDriverClass());
        config.setJdbcUrl(request.getJdbcUrl());
        config.setDriverFileName(request.getDriverFileName());
        config.setExtraParams(request.getExtraParams());

        ConnectionConfig saved = driverService.saveConnection(config);
        dataSourceManager.registerConfig(saved.getName(), saved);
        return ApiResponse.success("Connection updated", toResponse(saved));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        ConnectionConfig config = driverService.getConnectionConfigById(id);
        if (config != null) {
            dataSourceManager.closeConnection(config.getName());
        }
        driverService.deleteConnection(id);
        return ApiResponse.success("Connection deleted", null);
    }

    @PostMapping("/test")
    public ApiResponse<String> testConnection(@RequestBody ConnectionRequest request) {
        if (request.getName() == null || request.getName().isEmpty()) {
            return ApiResponse.error(400, "Connection name is required");
        }
        ConnectionConfig config = driverService.getConnectionConfig(request.getName());
        if (config == null) {
            return ApiResponse.error(400, "Connection not found");
        }
        dataSourceManager.registerConfig(config.getName(), config);
        // Register custom JDBC driver if configured (uploaded JAR)
        String driverFileName = config.getDriverFileName();
        if (driverFileName == null || driverFileName.isEmpty()) {
            String driverClass = config.getDriverClass();
            if (driverClass != null && !driverClass.isEmpty()) {
                driverFileName = driverService.getDriverFileNameByClass(driverClass);
                System.err.println("[Test] Lookup driver by class: " + driverClass + " → " + driverFileName);
            }
        }
        if (driverFileName != null && !driverFileName.isEmpty()) {
            try {
                config.setDriverFileName(driverFileName);
                System.err.println("[Test] Registering driver: file=" + driverFileName + " class=" + config.getDriverClass());
                dataSourceManager.registerDriver(config.getName(), config);
            } catch (Exception e) {
                System.err.println("[Test] Driver registration error: " + e.getClass().getName() + ": " + e.getMessage());
                e.printStackTrace();
                throw new com.dbbrowser.exception.DatabaseException(
                        "Driver registration failed: " + e.getClass().getSimpleName() + " - " + (e.getMessage() != null ? e.getMessage() : "Unknown error"));
            }
        }
        dataSourceManager.testConnection(config.getName());
        return ApiResponse.success("Connection successful", "SUCCESS");
    }

    @PostMapping("/{id}/register-driver")
    public ApiResponse<String> registerDriver(@PathVariable Long id) {
        ConnectionConfig config = driverService.getConnectionConfigById(id);
        if (config == null) {
            return ApiResponse.error(400, "Connection not found");
        }
        try {
            dataSourceManager.registerConfig(config.getName(), config);
            dataSourceManager.registerDriver(config.getName(), config);
            return ApiResponse.success("Driver registered successfully");
        } catch (Exception e) {
            return ApiResponse.error(400, "Driver registration failed: " + e.getMessage());
        }
    }

    private ConnectionResponse toResponse(ConnectionConfig config) {
        return new ConnectionResponse(
                config.getId(), config.getName(), config.getDbType(),
                config.getHost(), config.getPort(), config.getDatabase(),
                config.getUsername(), config.getJdbcUrl(),
                config.getDriverClass(), config.getDriverFileName()
        );
    }
}
