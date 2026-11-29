package com.evgrid.station.repository;

import com.evgrid.station.entity.ChargingHubEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ChargingHubRepository extends JpaRepository<ChargingHubEntity, String> {
    List<ChargingHubEntity> findByGridZoneId(String gridZoneId);
}
