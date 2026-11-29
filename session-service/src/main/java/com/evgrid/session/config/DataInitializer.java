package com.evgrid.session.config;

import com.evgrid.common.model.enums.ChargingPriority;
import com.evgrid.common.model.enums.SessionStatus;
import com.evgrid.session.entity.ChargingSessionEntity;
import com.evgrid.session.repository.ChargingSessionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final ChargingSessionRepository sessionRepository;

    public DataInitializer(ChargingSessionRepository sessionRepository) {
        this.sessionRepository = sessionRepository;
    }

    @Override
    public void run(String... args) {
        if (sessionRepository.count() > 0) return;

        log.info("Initializing active charging sessions...");

        // Session 1: Tesla Model Y in Downtown (Zone North 01)
        ChargingSessionEntity sess1 = new ChargingSessionEntity(
                "SESS-DEMO-01",
                "USER-ALICE",
                "VEH-TESLA-01",
                "STATION-DT-101",
                "CONN-DT-101-1",
                "ZONE-NORTH-01",
                28.0,
                80.0,
                75.0,
                ChargingPriority.NORMAL
        );
        sess1.setStatus(SessionStatus.CHARGING);
        sess1.setAllocatedPowerKw(150.0);
        sess1.setEnergyDeliveredKwh(14.2);
        sess1.setCurrentTariffPerKwh(0.28);
        sess1.setTotalCost(3.98);
        sessionRepository.save(sess1);

        // Session 2: Hyundai Ioniq 5 (800V Architecture) in Downtown
        ChargingSessionEntity sess2 = new ChargingSessionEntity(
                "SESS-DEMO-02",
                "USER-BOB",
                "VEH-IONIQ-02",
                "STATION-DT-101",
                "CONN-DT-101-2",
                "ZONE-NORTH-01",
                18.0,
                90.0,
                77.4,
                ChargingPriority.HIGH
        );
        sess2.setStatus(SessionStatus.CHARGING);
        sess2.setAllocatedPowerKw(180.0);
        sess2.setEnergyDeliveredKwh(22.5);
        sess2.setCurrentTariffPerKwh(0.28);
        sess2.setTotalCost(6.30);
        sessionRepository.save(sess2);

        // Session 3: Ford Mustang Mach-E in Silicon Tech Park (Zone South 02)
        ChargingSessionEntity sess3 = new ChargingSessionEntity(
                "SESS-DEMO-03",
                "USER-CAROL",
                "VEH-MACHE-03",
                "STATION-TP-201",
                "CONN-TP-201-1",
                "ZONE-SOUTH-02",
                45.0,
                85.0,
                91.0,
                ChargingPriority.NORMAL
        );
        sess3.setStatus(SessionStatus.CHARGING);
        sess3.setAllocatedPowerKw(120.0);
        sess3.setEnergyDeliveredKwh(31.0);
        sess3.setCurrentTariffPerKwh(0.18);
        sess3.setTotalCost(5.58);
        sessionRepository.save(sess3);

        log.info("Initialized 3 active EV charging sessions across grid zones!");
    }
}
