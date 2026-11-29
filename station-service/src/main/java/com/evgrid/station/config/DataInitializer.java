package com.evgrid.station.config;

import com.evgrid.common.model.enums.ConnectorType;
import com.evgrid.common.model.enums.StationStatus;
import com.evgrid.station.entity.ChargingHubEntity;
import com.evgrid.station.entity.ConnectorEntity;
import com.evgrid.station.entity.StationEntity;
import com.evgrid.station.repository.ChargingHubRepository;
import com.evgrid.station.repository.StationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final ChargingHubRepository hubRepository;
    private final StationRepository stationRepository;

    public DataInitializer(ChargingHubRepository hubRepository, StationRepository stationRepository) {
        this.hubRepository = hubRepository;
        this.stationRepository = stationRepository;
    }

    @Override
    public void run(String... args) {
        if (hubRepository.count() > 0) return;

        log.info("Seeding initial EV charging hubs and multi-connector stations...");

        // Hub 1: Downtown Metro Hub (Zone: ZONE-NORTH-01)
        ChargingHubEntity hub1 = new ChargingHubEntity("HUB-DOWNTOWN-01", "Downtown Clean Energy Hub", "100 Grand Avenue, Financial District", "ZONE-NORTH-01", 1200.0);
        hubRepository.save(hub1);

        // Station 1: Ultra-Fast DC 350kW (Dual CCS2)
        StationEntity s1 = new StationEntity("STATION-DT-101", "HyperCharge 350-A", hub1.getHubId(), hub1.getGridZoneId(), 350.0, 0.0, StationStatus.AVAILABLE, 37.7749, -122.4194, "OCPP-2.0.1");
        s1.addConnector(new ConnectorEntity("CONN-DT-101-1", 1, ConnectorType.CCS2, 350.0, StationStatus.AVAILABLE));
        s1.addConnector(new ConnectorEntity("CONN-DT-101-2", 2, ConnectorType.CCS2, 350.0, StationStatus.AVAILABLE));
        stationRepository.save(s1);

        // Station 2: Dual NACS Tesla / CCS1 Fast Charger
        StationEntity s2 = new StationEntity("STATION-DT-102", "FastFlex 250-B", hub1.getHubId(), hub1.getGridZoneId(), 250.0, 0.0, StationStatus.AVAILABLE, 37.7752, -122.4190, "OCPP-2.0.1");
        s2.addConnector(new ConnectorEntity("CONN-DT-102-1", 1, ConnectorType.NACS_TESLA, 250.0, StationStatus.AVAILABLE));
        s2.addConnector(new ConnectorEntity("CONN-DT-102-2", 2, ConnectorType.CCS1, 150.0, StationStatus.AVAILABLE));
        stationRepository.save(s2);

        // Station 3: AC Commercial Fleet Destination (4 x Type 2 22kW)
        StationEntity s3 = new StationEntity("STATION-DT-103", "MetroFleet AC-01", hub1.getHubId(), hub1.getGridZoneId(), 88.0, 0.0, StationStatus.AVAILABLE, 37.7755, -122.4185, "OCPP-1.6J");
        s3.addConnector(new ConnectorEntity("CONN-DT-103-1", 1, ConnectorType.TYPE_2, 22.0, StationStatus.AVAILABLE));
        s3.addConnector(new ConnectorEntity("CONN-DT-103-2", 2, ConnectorType.TYPE_2, 22.0, StationStatus.AVAILABLE));
        s3.addConnector(new ConnectorEntity("CONN-DT-103-3", 3, ConnectorType.TYPE_2, 22.0, StationStatus.AVAILABLE));
        s3.addConnector(new ConnectorEntity("CONN-DT-103-4", 4, ConnectorType.TYPE_2, 22.0, StationStatus.AVAILABLE));
        stationRepository.save(s3);

        // Hub 2: Tech Park Solar Super-Hub (Zone: ZONE-SOUTH-02)
        ChargingHubEntity hub2 = new ChargingHubEntity("HUB-TECHPARK-02", "Silicon Solar EV Charging Center", "500 Innovation Way", "ZONE-SOUTH-02", 1500.0);
        hubRepository.save(hub2);

        StationEntity s4 = new StationEntity("STATION-TP-201", "SolarSuper DC-01", hub2.getHubId(), hub2.getGridZoneId(), 300.0, 0.0, StationStatus.AVAILABLE, 37.4038, -121.9772, "OCPP-2.0.1");
        s4.addConnector(new ConnectorEntity("CONN-TP-201-1", 1, ConnectorType.CCS2, 300.0, StationStatus.AVAILABLE));
        s4.addConnector(new ConnectorEntity("CONN-TP-201-2", 2, ConnectorType.CHADEMO, 62.5, StationStatus.AVAILABLE));
        stationRepository.save(s4);

        StationEntity s5 = new StationEntity("STATION-TP-202", "SolarSuper DC-02", hub2.getHubId(), hub2.getGridZoneId(), 250.0, 0.0, StationStatus.AVAILABLE, 37.4042, -121.9768, "OCPP-2.0.1");
        s5.addConnector(new ConnectorEntity("CONN-TP-202-1", 1, ConnectorType.NACS_TESLA, 250.0, StationStatus.AVAILABLE));
        s5.addConnector(new ConnectorEntity("CONN-TP-202-2", 2, ConnectorType.NACS_TESLA, 250.0, StationStatus.AVAILABLE));
        stationRepository.save(s5);

        log.info("Initialized 2 Charging Hubs and 5 Stations with 12 Connectors successfully!");
    }
}
