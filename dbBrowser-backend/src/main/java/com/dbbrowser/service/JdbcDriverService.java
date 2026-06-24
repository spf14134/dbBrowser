package com.dbbrowser.service;



import com.dbbrowser.entity.ConnectionConfig;
import com.dbbrowser.exception.DatabaseException;
import com.dbbrowser.exception.DriverLoadException;
import com.dbbrowser.repository.ConnectionConfigRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.InputStream;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

@Service
public class JdbcDriverService {

    private final ConnectionConfigRepository connectionConfigRepository;

    @Value("${app.driver-dir}")
    private String driverDirPath;

    private final List<LoadedDriverInfo> loadedDrivers = new ArrayList<>();

    public JdbcDriverService(ConnectionConfigRepository connectionConfigRepository) {
        this.connectionConfigRepository = connectionConfigRepository;
    }

    public ConnectionConfig getConnectionConfig(String name) {
        return connectionConfigRepository.findByName(name).orElse(null);
    }

    public ConnectionConfig getConnectionConfigById(Long id) {
        return connectionConfigRepository.findById(id).orElse(null);
    }

    public ConnectionConfig saveConnection(ConnectionConfig config) {
        // Auto-link driver file if driverFileName not set but driverClass matches a loaded driver
        if (config.getDriverFileName() == null || config.getDriverFileName().isEmpty()) {
            for (LoadedDriverInfo info : loadedDrivers) {
                if (info.getDriverClass().equals(config.getDriverClass())) {
                    config.setDriverFileName(info.getFileName());
                    break;
                }
            }
        }
        return connectionConfigRepository.save(config);
    }

    public List<ConnectionConfig> getAllConnections() {
        return connectionConfigRepository.findAll();
    }

    public void deleteConnection(Long id) {
        ConnectionConfig config = connectionConfigRepository.findById(id).orElse(null);
        if (config != null) {
            connectionConfigRepository.deleteById(id);
        }
    }

    public void uploadDriverJar(MultipartFile file, String driverClassName,
                                String displayName, String defaultPort, String jdbcUrlPrefix) throws Exception {
        if (file.isEmpty()) {
            throw new DriverLoadException("Driver file is empty");
        }

        File driverDir = new File(driverDirPath);
        if (!driverDir.exists()) driverDir.mkdirs();

        String fileName = file.getOriginalFilename();
        Path filePath = Paths.get(driverDir.getAbsolutePath(), fileName);
        file.transferTo(filePath);

        // Auto-detect JDBC driver classes from the JAR
        List<String> detectedClasses = scanJarForJdbcDrivers(filePath.toFile());
        String detectedClass = detectedClasses.isEmpty() ? null : detectedClasses.get(0);

        // Use detected class if user didn't provide one
        if (driverClassName == null || driverClassName.isEmpty()
                || "undefined".equals(driverClassName) || "null".equals(driverClassName)) {
            driverClassName = detectedClass;
        }

        System.err.println("[Upload] JAR=" + fileName + " userProvidedClass=" + driverClassName
                + " detected=" + detectedClasses + " effective=" + driverClassName);

        LoadedDriverInfo info = new LoadedDriverInfo(
                displayName, driverClassName, defaultPort, jdbcUrlPrefix, fileName
        );
        loadedDrivers.add(info);
    }

    private List<String> scanJarForJdbcDrivers(File jarFile) {
        List<String> drivers = new ArrayList<>();
        // Priority 1: Service loader mechanism (META-INF/services/java.sql.Driver)
        try (JarFile jar = new JarFile(jarFile)) {
            JarEntry serviceEntry = jar.getJarEntry("META-INF/services/java.sql.Driver");
            if (serviceEntry != null) {
                try (InputStream is = jar.getInputStream(serviceEntry)) {
                    java.util.Scanner scanner = new java.util.Scanner(is, "UTF-8");
                    while (scanner.hasNextLine()) {
                        String line = scanner.nextLine().trim();
                        if (!line.isEmpty() && !line.startsWith("#")) {
                            drivers.add(line);
                        }
                    }
                    scanner.close();
                }
                if (!drivers.isEmpty()) return drivers;
            }

            // Priority 2: Scan all .class files that might implement Driver
            Enumeration<JarEntry> entries = jar.entries();
            while (entries.hasMoreElements()) {
                JarEntry entry = entries.nextElement();
                String name = entry.getName();
                if (name.endsWith(".class") && !name.contains("$")) {
                    String className = name.substring(0, name.length() - 6).replace('/', '.');
                    try {
                        Class<?> clazz = Class.forName(className, false,
                                new DynamicJdbcClassLoader(new java.net.URL[]{jarFile.toURI().toURL()},
                                        getClass().getClassLoader()));
                        if (java.sql.Driver.class.isAssignableFrom(clazz) && !clazz.isInterface()) {
                            drivers.add(className);
                        }
                    } catch (Exception | NoClassDefFoundError ignored) {
                        // Skip classes that can't be loaded
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("[Upload] Error scanning JAR: " + e.getMessage());
        }
        return drivers;
    }

    public String getDriverFileNameByClass(String driverClass) {
        for (LoadedDriverInfo info : loadedDrivers) {
            if (info.getDriverClass().equals(driverClass)) {
                return info.getFileName();
            }
        }
        return null;
    }

    public List<LoadedDriverInfo> getLoadedDrivers() {
        return new ArrayList<>(loadedDrivers);
    }

    public static class LoadedDriverInfo {
        private String displayName;
        private String driverClass;
        private String defaultPort;
        private String jdbcUrlPrefix;
        private String fileName;

        public LoadedDriverInfo(String displayName, String driverClass, String defaultPort, String jdbcUrlPrefix, String fileName) {
            this.displayName = displayName;
            this.driverClass = driverClass;
            this.defaultPort = defaultPort;
            this.jdbcUrlPrefix = jdbcUrlPrefix;
            this.fileName = fileName;
        }

        public String getDisplayName() { return displayName; }
        public String getDriverClass() { return driverClass; }
        public String getDefaultPort() { return defaultPort; }
        public String getJdbcUrlPrefix() { return jdbcUrlPrefix; }
        public String getFileName() { return fileName; }
    }
}
