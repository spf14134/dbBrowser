package com.dbbrowser.controller;



import com.dbbrowser.dto.request.DriverUploadRequest;
import com.dbbrowser.dto.response.DriverInfoResponse;
import com.dbbrowser.exception.DriverLoadException;
import com.dbbrowser.service.JdbcDriverService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/drivers")
public class JdbcDriverController {

    private final JdbcDriverService driverService;

    public JdbcDriverController(JdbcDriverService driverService) {
        this.driverService = driverService;
    }

    @PostMapping("/upload")
    public Object uploadDriver(@RequestParam("file") MultipartFile file,
                               DriverUploadRequest request) {
        try {
            System.err.println("[Upload] fileName=" + file.getOriginalFilename() + " size=" + file.getSize() + " driver=" + request.getDriverClassName());
            driverService.uploadDriverJar(file, request.getDriverClassName(),
                    request.getDisplayName(), request.getDefaultPort(), request.getJdbcUrlPrefix());
            // Return the updated driver list so frontend gets auto-detected class
            List<DriverInfoResponse> drivers = driverService.getLoadedDrivers()
                    .stream().map(d -> new DriverInfoResponse(
                            d.getDriverClass(), d.getDisplayName(), d.getDefaultPort(),
                            d.getJdbcUrlPrefix(), true
                    )).collect(Collectors.toList());
            return new com.dbbrowser.dto.response.ApiResponse<>(200, "Driver uploaded", drivers);
        } catch (Exception e) {
            System.err.println("[Upload] ERROR: " + e.getClass().getName() + ": " + e.getMessage());
            e.printStackTrace();
            throw new DriverLoadException("Failed to upload driver: " + e.getMessage(), e);
        }
    }

    @GetMapping("/list")
    public Object listDrivers() {
        List<DriverInfoResponse> drivers = driverService.getLoadedDrivers()
                .stream().map(d -> new DriverInfoResponse(
                        d.getDriverClass(), d.getDisplayName(), d.getDefaultPort(),
                        d.getJdbcUrlPrefix(), true
                )).collect(Collectors.toList());

        return new com.dbbrowser.dto.response.ApiResponse<>(200, "success", drivers);
    }
}
