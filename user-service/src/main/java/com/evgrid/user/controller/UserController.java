package com.evgrid.user.controller;

import com.evgrid.common.dto.ApiResponse;
import com.evgrid.common.dto.UserDto;
import com.evgrid.common.dto.VehicleDto;
import com.evgrid.user.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<UserDto>>> getAllUsers() {
        return ResponseEntity.ok(ApiResponse.ok(userService.getAllUsers()));
    }

    @GetMapping("/{userId}")
    public ResponseEntity<ApiResponse<UserDto>> getUserById(@PathVariable("userId") String userId) {
        return userService.getUserById(userId)
                .map(dto -> ResponseEntity.ok(ApiResponse.ok(dto)))
                .orElse(ResponseEntity.status(404).body(ApiResponse.error("User not found: " + userId)));
    }

    @GetMapping("/rfid/{rfid}")
    public ResponseEntity<ApiResponse<UserDto>> getUserByRfid(@PathVariable("rfid") String rfid) {
        return userService.getUserByRfid(rfid)
                .map(dto -> ResponseEntity.ok(ApiResponse.ok(dto)))
                .orElse(ResponseEntity.status(404).body(ApiResponse.error("RFID tag not recognized: " + rfid)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<UserDto>> registerUser(@RequestBody UserDto dto) {
        UserDto created = userService.registerUser(dto);
        return ResponseEntity.ok(ApiResponse.ok("User registered", created));
    }

    @PostMapping("/{userId}/wallet/topup")
    public ResponseEntity<ApiResponse<Boolean>> topUpWallet(
            @PathVariable("userId") String userId,
            @RequestBody Map<String, Object> payload) {
        double amount = Double.parseDouble(payload.get("amount").toString());
        boolean success = userService.topUpWallet(userId, amount);
        if (success) {
            return ResponseEntity.ok(ApiResponse.ok("Wallet topped up", true));
        }
        return ResponseEntity.status(404).body(ApiResponse.error("User not found: " + userId));
    }

    @PostMapping("/{userId}/vehicles")
    public ResponseEntity<ApiResponse<VehicleDto>> addVehicle(
            @PathVariable("userId") String userId,
            @RequestBody VehicleDto vehicleDto) {
        return userService.addVehicle(userId, vehicleDto)
                .map(dto -> ResponseEntity.ok(ApiResponse.ok("Vehicle registered", dto)))
                .orElse(ResponseEntity.status(404).body(ApiResponse.error("User not found: " + userId)));
    }
}
