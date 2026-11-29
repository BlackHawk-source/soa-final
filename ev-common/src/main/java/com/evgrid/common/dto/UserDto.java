package com.evgrid.common.dto;

import java.util.ArrayList;
import java.util.List;

public class UserDto {
    private String userId;
    private String username;
    private String email;
    private String rfidCardNumber;
    private double walletBalance;
    private String membershipTier; // STANDARD, GOLD, VIP
    private List<VehicleDto> vehicles = new ArrayList<>();

    public UserDto() {}

    public UserDto(String userId, String username, String email, String rfidCardNumber,
                   double walletBalance, String membershipTier, List<VehicleDto> vehicles) {
        this.userId = userId;
        this.username = username;
        this.email = email;
        this.rfidCardNumber = rfidCardNumber;
        this.walletBalance = walletBalance;
        this.membershipTier = membershipTier;
        this.vehicles = vehicles != null ? vehicles : new ArrayList<>();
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

    public List<VehicleDto> getVehicles() { return vehicles; }
    public void setVehicles(List<VehicleDto> vehicles) { this.vehicles = vehicles; }
}
