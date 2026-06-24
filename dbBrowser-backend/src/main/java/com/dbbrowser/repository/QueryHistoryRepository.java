package com.dbbrowser.repository;



import com.dbbrowser.entity.QueryHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface QueryHistoryRepository extends JpaRepository<QueryHistory, Long> {
    List<QueryHistory> findTop50ByConnectionNameOrderByExecutedAtDesc(String connectionName);
    List<QueryHistory> findAllByOrderByExecutedAtDesc(Pageable pageable);
}
