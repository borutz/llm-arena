package com.llmarena.repository;

import com.llmarena.entity.Alliance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface AllianceRepository extends JpaRepository<Alliance, UUID> {
    List<Alliance> findByStatus(Alliance.AllianceStatus status);
    List<Alliance> findByCreatedById(UUID userId);
}
