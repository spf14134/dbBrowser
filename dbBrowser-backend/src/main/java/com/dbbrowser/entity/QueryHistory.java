package com.dbbrowser.entity;



import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "query_history")

public class QueryHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 500)
    private String sql;

    @Column(nullable = false, length = 100)
    private String connectionName;

    @Column(length = 1000)
    private String errorMessage;

    @Column(nullable = false)
    private Integer rowCount;

    @Column(nullable = false)
    private LocalDateTime executedAt;

    @PrePersist
    protected void onCreate() {
        executedAt = LocalDateTime.now();
    }

    public QueryHistory() {}
    public QueryHistory(Long id, String sql, String connectionName, String errorMessage,
                        Integer rowCount, LocalDateTime executedAt) {
        this.id = id; this.sql = sql; this.connectionName = connectionName;
        this.errorMessage = errorMessage; this.rowCount = rowCount; this.executedAt = executedAt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getSql() { return sql; }
    public void setSql(String sql) { this.sql = sql; }
    public String getConnectionName() { return connectionName; }
    public void setConnectionName(String connectionName) { this.connectionName = connectionName; }
    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
    public Integer getRowCount() { return rowCount; }
    public void setRowCount(Integer rowCount) { this.rowCount = rowCount; }
    public LocalDateTime getExecutedAt() { return executedAt; }
    public void setExecutedAt(LocalDateTime executedAt) { this.executedAt = executedAt; }
}
