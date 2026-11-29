package com.evgrid.grid.repository;

import com.evgrid.grid.entity.GridZoneEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface GridZoneRepository extends JpaRepository<GridZoneEntity, String> {
}
