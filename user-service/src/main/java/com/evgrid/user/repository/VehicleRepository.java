package com.evgrid.user.repository;

import com.evgrid.user.entity.VehicleEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VehicleRepository extends JpaRepository<VehicleEntity, String> {
    List<VehicleEntity> findByUser_UserId(String userId);
}
