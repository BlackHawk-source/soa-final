package com.evgrid.user.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "users")
public class UserEntity {
    @Id
    private String userId;

    private String username;
    private String email;

    @Column(unique = true)
    private String rfidCardNumber;

    private double walletBalance;
    private String membershipTier; // STANDARD, GOLD, VIP
    private Instant createdAt;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<VehicleEntity> vehicles = new ArrayList<>();

    public UserEntity() {
        this.createdAt = Instant.now();
        this.membershipTier = "STANDARD";
    }

    public UserEntity(String userId, String username, String email, String rfidCardNumber,
                      double walletBalance, String membershipTier) {
        this.userId = userId;
        this.username = username;
        this.email = email;
        this.rfidCardNumber = rfidCardNumber;
        this.walletBalance = walletBalance;
        this.membershipTier = membershipTier != null ? membershipTier : "STANDARD";
        this.createdAt = Instant.now();
    }

    public void addVehicle(VehicleEntity vehicle) {
        vehicles.add(vehicle);
        vehicle.setUser(this);
    }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getRfidCardNumber() { return rfidCardNumber; }
    public void setRfidCardNumber(String rfidCardNumber) { this.rfidCardNumber = rfidCardNumber; }

    public double getWalletBalance() { return walletBalance; }
    public void setWalletBalance(double walletBalance) { this.walletBalance = walletBalance; }

    public String getMembershipTier() { return membershipTier; }
    public void setMembershipTier(String membershipTier) { this.membershipTier = membershipTier; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public List<VehicleEntity> getVehicles() { return vehicles; }
    public void setVehicles(List<VehicleEntity> vehicles) { this.vehicles = vehicles; }
}
