package com.dbbrowser.service;



import com.dbbrowser.dto.response.ColumnMetaResponse;
import com.dbbrowser.dto.response.SchemaMetaResponse;
import com.dbbrowser.dto.response.TableMetaResponse;
import com.dbbrowser.exception.DatabaseException;
import org.springframework.stereotype.Service;

import java.sql.*;
import java.util.*;

@Service
public class MetadataService {

    private final DataSourceManager dataSourceManager;

    public MetadataService(DataSourceManager dataSourceManager) {
        this.dataSourceManager = dataSourceManager;
    }

    public SchemaMetaResponse getSchema(String connectionName) {
        try (Connection conn = dataSourceManager.getConnection(connectionName)) {
            DatabaseMetaData meta = conn.getMetaData();

            List<String> tables = new ArrayList<>();
            List<String> views = new ArrayList<>();

            try (ResultSet rs = meta.getTables(null, null, "%",
                    new String[]{"TABLE", "VIEW", "MATERIALIZED VIEW"})) {
                while (rs.next()) {
                    String type = rs.getString("TABLE_TYPE");
                    String name = rs.getString("TABLE_NAME");
                    if ("TABLE".equals(type)) {
                        tables.add(name);
                    } else {
                        views.add(name);
                    }
                }
            }

            return new SchemaMetaResponse(
                    conn.getCatalog(), conn.getSchema(), tables, views
            );
        } catch (Exception e) {
            throw new DatabaseException("Failed to get schema: " + e.getMessage(), e);
        }
    }

    public TableMetaResponse getTableMeta(String connectionName, String tableName) {
        try (Connection conn = dataSourceManager.getConnection(connectionName)) {
            DatabaseMetaData meta = conn.getMetaData();
            String schema = conn.getSchema();

            List<ColumnMetaResponse> columns = new ArrayList<>();
            try (ResultSet rs = meta.getColumns(null, schema, tableName, "%")) {
                while (rs.next()) {
                    columns.add(new ColumnMetaResponse(
                            rs.getString("COLUMN_NAME"),
                            rs.getString("DATA_TYPE"),
                            rs.getString("TYPE_NAME"),
                            rs.getInt("COLUMN_SIZE"),
                            rs.getInt("DECIMAL_DIGITS"),
                            rs.getString("IS_NULLABLE"),
                            rs.getString("IS_AUTOINCREMENT"),
                            rs.getString("COLUMN_DEF"),
                            rs.getString("COLUMN_DEF"),
                            rs.getInt("ORDINAL_POSITION")
                    ));
                }
            }

            List<String> primaryKeys = new ArrayList<>();
            try (ResultSet rs = meta.getPrimaryKeys(null, schema, tableName)) {
                while (rs.next()) {
                    primaryKeys.add(rs.getString("COLUMN_NAME"));
                }
            }

            List<String> foreignKeys = new ArrayList<>();
            try (ResultSet rs = meta.getImportedKeys(null, schema, tableName)) {
                while (rs.next()) {
                    foreignKeys.add(rs.getString("FKCOLUMN_NAME") + " -> " +
                            rs.getString("PKTABLE_NAME") + "." + rs.getString("PKCOLUMN_NAME"));
                }
            }

            Long rowCount = getRowCount(conn, tableName);

            return new TableMetaResponse(tableName, "TABLE", null, columns, primaryKeys, foreignKeys, rowCount);
        } catch (Exception e) {
            throw new DatabaseException("Failed to get table metadata: " + e.getMessage(), e);
        }
    }

    private Long getRowCount(Connection conn, String tableName) {
        String sql = "SELECT COUNT(*) FROM " + tableName;
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getLong(1);
        } catch (Exception e) {
            return -1L;
        }
        return -1L;
    }

    public List<String> getCatalogs(String connectionName) {
        try (Connection conn = dataSourceManager.getConnection(connectionName)) {
            DatabaseMetaData meta = conn.getMetaData();
            List<String> catalogs = new ArrayList<>();
            try (ResultSet rs = meta.getCatalogs()) {
                while (rs.next()) catalogs.add(rs.getString(1));
            }
            return catalogs;
        } catch (Exception e) {
            throw new DatabaseException("Failed to get catalogs: " + e.getMessage(), e);
        }
    }

    public List<String> getSchemas(String connectionName) {
        try (Connection conn = dataSourceManager.getConnection(connectionName)) {
            DatabaseMetaData meta = conn.getMetaData();
            List<String> schemas = new ArrayList<>();
            try (ResultSet rs = meta.getSchemas()) {
                while (rs.next()) schemas.add(rs.getString(1));
            }
            return schemas;
        } catch (Exception e) {
            throw new DatabaseException("Failed to get schemas: " + e.getMessage(), e);
        }
    }
}
