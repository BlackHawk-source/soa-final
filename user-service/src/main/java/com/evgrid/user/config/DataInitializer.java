package com.evgrid.user.config;

import com.evgrid.common.model.enums.ConnectorType;
import com.evgrid.user.entity.UserEntity;
import com.evgrid.user.entity.VehicleEntity;
import com.evgrid.user.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;

    public DataInitializer(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) return;

        log.info("Initializing EV Driver accounts and Vehicle Fleet Profiles...");

        // Driver 1: Alice - Tesla Model Y & Model 3
        UserEntity u1 = new UserEntity("USER-ALICE", "Alice Chen", "alice@example.com", "RFID-TAG-1001", 145.50, "GOLD");
        u1.addVehicle(new VehicleEntity("VEH-TESLA-01", "Tesla", "Model Y Long Range", "CA-7XYZ12", 75.0, 11.0, 250.0, ConnectorType.NACS_TESLA, true));
        u1.addVehicle(new VehicleEntity("VEH-TESLA-02", "Tesla", "Model 3 Performance", "CA-9ABC88", 82.0, 11.0, 250.0, ConnectorType.NACS_TESLA, false));
        userRepository.save(u1);

        // Driver 2: Bob - Hyundai Ioniq 5 (800V Ultra-Fast Architecture)
        UserEntity u2 = new UserEntity("USER-BOB", "Bob Martinez", "bob@example.com", "RFID-TAG-1002", 90.00, "STANDARD");
        u2.addVehicle(new VehicleEntity("VEH-IONIQ-02", "Hyundai", "Ioniq 5 AWD", "CA-5HYU77", 77.4, 11.0, 350.0, ConnectorType.CCS2, true));
        userRepository.save(u2);

        // Driver 3: Carol - Ford Mustang Mach-E
        UserEntity u3 = new UserEntity("USER-CAROL", "Carol Davis", "carol@example.com", "RFID-TAG-1003", 220.00, "VIP");
        u3.addVehicle(new VehicleEntity("VEH-MACHE-03", "Ford", "Mustang Mach-E ER", "CA-4FOR33", 91.0, 11.0, 150.0, ConnectorType.CCS1, false));
        userRepository.save(u3);

        // Driver 4: David - Porsche Taycan Turbo S (High performance V2G bidirectional)
        UserEntity u4 = new UserEntity("USER-DAVID", "Dr. David Kim", "david@example.com", "RFID-TAG-1004", 500.00, "VIP");
        u4.addVehicle(new VehicleEntity("VEH-PORSCHE-04", "Porsche", "Taycan Turbo S", "CA-1POR99", 93.4, 22.0, 270.0, ConnectorType.CCS2, true));
        userRepository.save(u4);

        log.info("Initialized 4 EV Driver Accounts and 5 Vehicles successfully!");
    }
}
