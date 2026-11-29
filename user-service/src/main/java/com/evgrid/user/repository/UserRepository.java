package com.evgrid.user.repository;

import com.evgrid.user.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<UserEntity, String> {
    Optional<UserEntity> findByRfidCardNumber(String rfidCardNumber);
    Optional<UserEntity> findByEmail(String email);
}
