package com.evgrid.station.repository;

import com.evgrid.common.model.enums.StationStatus;
import com.evgrid.station.entity.StationEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface StationRepository extends JpaRepository<StationEntity, String> {
    List<StationEntity> findByGridZoneId(String gridZoneId);
    List<StationEntity> findByStatus(StationStatus status);
    List<StationEntity> findByHubId(String hubId);

    @Query("SELECT COALESCE(SUM(s.currentActivePowerKw), 0.0) FROM StationEntity s WHERE s.gridZoneId = :gridZoneId")
    Double calculateTotalActivePowerByZone(@Param("gridZoneId") String gridZoneId);
}
