package com.dbbrowser.service;



import com.dbbrowser.dto.response.QueryResultResponse;
import com.dbbrowser.entity.QueryHistory;
import com.dbbrowser.exception.DatabaseException;
import com.dbbrowser.exception.QueryExecutionException;
import com.dbbrowser.repository.QueryHistoryRepository;
import org.springframework.stereotype.Service;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class QueryService {

    private final DataSourceManager dataSourceManager;
    private final QueryHistoryRepository queryHistoryRepository;

    public QueryService(DataSourceManager dataSourceManager,
                        QueryHistoryRepository queryHistoryRepository) {
        this.dataSourceManager = dataSourceManager;
        this.queryHistoryRepository = queryHistoryRepository;
    }

    public QueryResultResponse executeQuery(String connectionName, String sql) {
        long start = System.currentTimeMillis();

        try (Connection conn = dataSourceManager.getConnection(connectionName);
             Statement stmt = conn.createStatement(
                     ResultSet.TYPE_FORWARD_ONLY,
                     ResultSet.CONCUR_READ_ONLY)) {

            boolean hasResultSet = stmt.execute(sql);
            List<String> columns = new ArrayList<>();
            List<Map<String, Object>> rows = new ArrayList<>();

            if (hasResultSet) {
                try (ResultSet rs = stmt.getResultSet()) {
                    ResultSetMetaData meta = rs.getMetaData();
                    int colCount = meta.getColumnCount();
                    for (int i = 1; i <= colCount; i++) {
                        columns.add(meta.getColumnLabel(i));
                    }
                    while (rs.next()) {
                        Map<String, Object> row = new LinkedHashMap<>();
                        for (int i = 1; i <= colCount; i++) {
                            row.put(meta.getColumnLabel(i), rs.getObject(i));
                        }
                        rows.add(row);
                    }
                }
            }

            long elapsed = System.currentTimeMillis() - start;

            saveHistory(connectionName, sql, null, rows.size(), LocalDateTime.now());

            return new QueryResultResponse(columns, rows, rows.size(), elapsed);

        } catch (SQLException e) {
            saveHistory(connectionName, sql, e.getMessage(), 0, LocalDateTime.now());
            throw new QueryExecutionException("Query execution failed: " + e.getMessage(), e);
        }
    }

    public int executeUpdate(String connectionName, String sql) {
        try (Connection conn = dataSourceManager.getConnection(connectionName);
             Statement stmt = conn.createStatement()) {
            int affected = stmt.executeUpdate(sql);
            saveHistory(connectionName, sql, null, affected, LocalDateTime.now());
            return affected;
        } catch (SQLException e) {
            saveHistory(connectionName, sql, e.getMessage(), 0, LocalDateTime.now());
            throw new QueryExecutionException("Update failed: " + e.getMessage(), e);
        }
    }

    public QueryResultResponse executePreparedQuery(String connectionName, String sql, List<Object> params) {
        long start = System.currentTimeMillis();

        try (Connection conn = dataSourceManager.getConnection(connectionName);
             PreparedStatement pstmt = conn.prepareStatement(sql,
                     ResultSet.TYPE_FORWARD_ONLY, ResultSet.CONCUR_READ_ONLY)) {

            setParameters(pstmt, params);

            boolean hasResultSet = pstmt.execute();
            List<String> columns = new ArrayList<>();
            List<Map<String, Object>> rows = new ArrayList<>();

            if (hasResultSet) {
                try (ResultSet rs = pstmt.getResultSet()) {
                    ResultSetMetaData meta = rs.getMetaData();
                    int colCount = meta.getColumnCount();
                    for (int i = 1; i <= colCount; i++) {
                        columns.add(meta.getColumnLabel(i));
                    }
                    while (rs.next()) {
                        Map<String, Object> row = new LinkedHashMap<>();
                        for (int i = 1; i <= colCount; i++) {
                            row.put(meta.getColumnLabel(i), rs.getObject(i));
                        }
                        rows.add(row);
                    }
                }
            }

            long elapsed = System.currentTimeMillis() - start;
            saveHistory(connectionName, sql, null, rows.size(), LocalDateTime.now());
            return new QueryResultResponse(columns, rows, rows.size(), elapsed);

        } catch (SQLException e) {
            saveHistory(connectionName, sql, e.getMessage(), 0, LocalDateTime.now());
            throw new QueryExecutionException("Query failed: " + e.getMessage(), e);
        }
    }

    private void setParameters(PreparedStatement pstmt, List<Object> params) throws SQLException {
        for (int i = 0; i < params.size(); i++) {
            Object param = params.get(i);
            if (param == null) {
                pstmt.setNull(i + 1, Types.VARCHAR);
            } else {
                pstmt.setObject(i + 1, param);
            }
        }
    }

    private void saveHistory(String connectionName, String sql, String error, int rowCount, LocalDateTime time) {
        QueryHistory history = new QueryHistory();
        history.setConnectionName(connectionName);
        history.setSql(sql);
        history.setErrorMessage(error);
        history.setRowCount(rowCount);
        history.setExecutedAt(time);
        queryHistoryRepository.save(history);
    }

    public List<QueryHistory> getHistory(String connectionName) {
        return queryHistoryRepository.findTop50ByConnectionNameOrderByExecutedAtDesc(connectionName);
    }
}
