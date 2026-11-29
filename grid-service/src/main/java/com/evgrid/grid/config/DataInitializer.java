package com.evgrid.grid.config;

import com.evgrid.grid.entity.GridZoneEntity;
import com.evgrid.grid.repository.GridZoneRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final GridZoneRepository zoneRepository;

    public DataInitializer(GridZoneRepository zoneRepository) {
        this.zoneRepository = zoneRepository;
    }

    @Override
    public void run(String... args) {
        if (zoneRepository.count() > 0) return;

        log.info("Initializing Electrical Power Grid Zones and Feeder Substations...");

        // Zone 1: Downtown Metro Substation 115kV/12kV
        // Transformer capacity: 1200 kW, Base load: 850 kW, Solar: 50 kW, Base Tariff: $0.28/kWh
        GridZoneEntity zone1 = new GridZoneEntity(
                "ZONE-NORTH-01",
                "Downtown Metro Substation Feeder 12A",
                1200.0,
                850.0,
                50.0,
                0.28
        );
        zoneRepository.save(zone1);

        // Zone 2: Silicon Tech Park Renewable Microgrid
        // Transformer capacity: 1500 kW, Base load: 600 kW, High Solar: 450 kW, Base Tariff: $0.18/kWh
        GridZoneEntity zone2 = new GridZoneEntity(
                "ZONE-SOUTH-02",
                "Silicon Microgrid & Solar Substation 22B",
                1500.0,
                600.0,
                450.0,
                0.18
        );
        zoneRepository.save(zone2);

        // Zone 3: East Suburban Highway Corridor
        // Transformer capacity: 800 kW, Base load: 350 kW, Solar: 120 kW, Base Tariff: $0.22/kWh
        GridZoneEntity zone3 = new GridZoneEntity(
                "ZONE-EAST-03",
                "Highway Interchange Feeder 05C",
                800.0,
                350.0,
                120.0,
                0.22
        );
        zoneRepository.save(zone3);

        log.info("Initialized 3 Regional Grid Zones successfully!");
    }
}
