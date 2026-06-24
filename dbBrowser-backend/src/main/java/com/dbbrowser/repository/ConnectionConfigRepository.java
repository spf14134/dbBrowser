package com.dbbrowser.repository;



import com.dbbrowser.entity.ConnectionConfig;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ConnectionConfigRepository extends JpaRepository<ConnectionConfig, Long> {
    Optional<ConnectionConfig> findByName(String name);
    boolean existsByName(String name);
}
