package com.evgrid.station.repository;

import com.evgrid.common.model.enums.StationStatus;
import com.evgrid.station.entity.ConnectorEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ConnectorRepository extends JpaRepository<ConnectorEntity, String> {
    List<ConnectorEntity> findByStatus(StationStatus status);
    Optional<ConnectorEntity> findByCurrentSessionId(String sessionId);
}
