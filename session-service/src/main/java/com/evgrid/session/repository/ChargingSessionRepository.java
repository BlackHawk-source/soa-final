package com.evgrid.session.repository;

import com.evgrid.common.model.enums.SessionStatus;
import com.evgrid.session.entity.ChargingSessionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChargingSessionRepository extends JpaRepository<ChargingSessionEntity, String> {
    List<ChargingSessionEntity> findByStatus(SessionStatus status);
    List<ChargingSessionEntity> findByStatusIn(List<SessionStatus> statuses);
    List<ChargingSessionEntity> findByGridZoneIdAndStatusIn(String gridZoneId, List<SessionStatus> statuses);
    List<ChargingSessionEntity> findByUserId(String userId);
}
