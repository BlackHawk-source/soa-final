package com.evgrid.user.service;

import com.evgrid.common.dto.UserDto;
import com.evgrid.common.dto.VehicleDto;
import com.evgrid.user.entity.UserEntity;
import com.evgrid.user.entity.VehicleEntity;
import com.evgrid.user.repository.UserRepository;
import com.evgrid.user.repository.VehicleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class UserService {
    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    private final UserRepository userRepository;
    private final VehicleRepository vehicleRepository;

    public UserService(UserRepository userRepository, VehicleRepository vehicleRepository) {
        this.userRepository = userRepository;
        this.vehicleRepository = vehicleRepository;
    }

    public List<UserDto> getAllUsers() {
        return userRepository.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }

    public Optional<UserDto> getUserById(String userId) {
        return userRepository.findById(userId).map(this::toDto);
    }

    public Optional<UserDto> getUserByRfid(String rfid) {
        return userRepository.findByRfidCardNumber(rfid).map(this::toDto);
    }

    @Transactional
    public UserDto registerUser(UserDto dto) {
        UserEntity entity = new UserEntity(
                dto.getUserId(),
                dto.getUsername(),
                dto.getEmail(),
                dto.getRfidCardNumber(),
                dto.getWalletBalance() > 0 ? dto.getWalletBalance() : 100.0,
                dto.getMembershipTier()
        );

        if (dto.getVehicles() != null) {
            for (VehicleDto vDto : dto.getVehicles()) {
                VehicleEntity vEntity = new VehicleEntity(
                        vDto.getVehicleId(),
                        vDto.getMake(),
                        vDto.getModel(),
                        vDto.getLicensePlate(),
                        vDto.getBatteryCapacityKwh(),
                        vDto.getMaxAcChargingRateKw(),
                        vDto.getMaxDcChargingRateKw(),
                        vDto.getPreferredConnector(),
                        vDto.isV2gEnabled()
                );
                entity.addVehicle(vEntity);
            }
        }

        UserEntity saved = userRepository.save(entity);
        log.info("Registered user: {} ({}) with {} vehicles", saved.getUserId(), saved.getUsername(), saved.getVehicles().size());
        return toDto(saved);
    }

    @Transactional
    public boolean topUpWallet(String userId, double amount) {
        Optional<UserEntity> opt = userRepository.findById(userId);
        if (opt.isPresent()) {
            UserEntity user = opt.get();
            user.setWalletBalance(user.getWalletBalance() + amount);
            userRepository.save(user);
            log.info("Wallet top-up for {}: +${}, new balance: ${}", userId, amount, user.getWalletBalance());
            return true;
        }
        return false;
    }

    @Transactional
    public Optional<VehicleDto> addVehicle(String userId, VehicleDto vDto) {
        Optional<UserEntity> opt = userRepository.findById(userId);
        if (opt.isEmpty()) return Optional.empty();

        UserEntity user = opt.get();
        VehicleEntity vEntity = new VehicleEntity(
                vDto.getVehicleId(),
                vDto.getMake(),
                vDto.getModel(),
                vDto.getLicensePlate(),
                vDto.getBatteryCapacityKwh(),
                vDto.getMaxAcChargingRateKw(),
                vDto.getMaxDcChargingRateKw(),
                vDto.getPreferredConnector(),
                vDto.isV2gEnabled()
        );
        user.addVehicle(vEntity);
        userRepository.save(user);
        return Optional.of(toVehicleDto(vEntity));
    }

    public UserDto toDto(UserEntity u) {
        List<VehicleDto> vList = u.getVehicles().stream().map(this::toVehicleDto).collect(Collectors.toList());
        return new UserDto(
                u.getUserId(),
                u.getUsername(),
                u.getEmail(),
                u.getRfidCardNumber(),
                u.getWalletBalance(),
                u.getMembershipTier(),
                vList
        );
    }

    public VehicleDto toVehicleDto(VehicleEntity v) {
        return new VehicleDto(
                v.getVehicleId(),
                v.getUser() != null ? v.getUser().getUserId() : null,
                v.getMake(),
                v.getModel(),
                v.getLicensePlate(),
                v.getBatteryCapacityKwh(),
                v.getMaxAcChargingRateKw(),
                v.getMaxDcChargingRateKw(),
                v.getPreferredConnector(),
                v.isV2gEnabled()
        );
    }
}
