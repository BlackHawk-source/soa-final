# ⚡ Distributed EV Charging Station & Grid Load Balancing Platform

An enterprise-grade, event-driven distributed microservices platform built with **Spring Boot 3 / Spring Framework 6 (Java 21/25)** designed to coordinate high-power Electric Vehicle Supply Equipment (EVSE) charging networks with regional electrical power distribution grids.

---

## 📋 Table of Contents
- [Executive Overview](#-executive-overview)
- [Architecture & System Design](#-architecture--system-design)
- [Microservices Suite](#-microservices-suite)
- [Dynamic Load Management (DLM) Algorithm](#-dynamic-load-management-dlm-algorithm)
- [Interactive Operations Dashboard](#-interactive-operations-dashboard)
- [REST API Reference](#-rest-api-reference)
- [Running the Platform](#-running-the-platform)
  - [Prerequisites](#prerequisites)
  - [Option A: Automated PowerShell Launch](#option-a-automated-powershell-launch)
  - [Option B: Running Services Individually](#option-b-running-services-individually)
  - [Option C: Docker Compose](#option-c-docker-compose)
- [End-to-End Automated Testing](#-end-to-end-automated-testing)

---

## 🌍 Executive Overview

As millions of electric vehicles transition onto municipal roads, uncoordinated charging at high-power DC fast chargers (150kW - 350kW) creates severe localized electrical spikes that exceed substation transformer limits, degrade feeder line health, and cause rolling blackouts.

This platform bridges the gap between **EV charging infrastructure (EVSE)** and the **electrical distribution grid (DSO)** through real-time telemetry, automated transformer headroom monitoring, dynamic electricity pricing, and an autonomous **Dynamic Load Management (DLM)** engine that calculates optimal power setpoints to protect grid infrastructure while fulfilling driver departure deadlines.

---

## 🏛️ Architecture & System Design

```
                     +---------------------------------------+
                     |         Web Operations Dashboard       |
                     |         (Port 8085 / HTML5 + JS)      |
                     +-------------------+-------------------+
                                         |
                                         v
                     +---------------------------------------+
                     |              API Gateway              |
                     |         (Port 8080 / Reverse Proxy)   |
                     +---+---------------+---------------+---+
                         |               |               |
         +---------------+               |               +---------------+
         |                               |                               |
         v                               v                               v
+-----------------+             +-----------------+             +-----------------+
| station-service |             |  grid-service   |             | session-service |
|   (Port 8081)   |<----------->|   (Port 8082)   |<----------->|   (Port 8083)   |
|  EVSE / OCPP    |   Setpoints |  DLM Optimizer  |  Allocation | Billing & Meters|
+-----------------+             +-----------------+             +-----------------+
         ^                                                               ^
         |                                                               |
         +-------------------------------+-------------------------------+
                                         |
                                         v
                                +-----------------+
                                |  user-service   |
                                |   (Port 8084)   |
                                | Drivers & Fleet |
                                +-----------------+
```

### Architecture Highlights
- **Distributed Microservices**: Each microservice maintains its own dedicated persistence layer (H2 in-memory/file per service), business logic, and REST APIs.
- **Unified Gateway**: Single ingress point on port 8080 with centralized CORS handling, routing, and health aggregation.
- **OCPP-Ready Abstraction**: Connectors and chargers simulate OCPP 1.6J/2.0.1 smart charging profiles (`SetChargingProfile`, `MeterValues`, `TransactionEvent`).
- **Telemetry Loop**: Real-time meter readings (instantaneous active power kW, 3-phase line voltage, current A, and SOC %) are streamed into session analytics.

---

## 📦 Microservices Suite

| Service | Port | Description |
| :--- | :---: | :--- |
| **`api-gateway`** | `8080` | Central entry point, reverse proxy routing, CORS filter, and health checks |
| **`station-service`** | `8081` | Manages charging hubs, EVSE stations, multi-connector ports (CCS2, NACS, CHAdeMO, Type 2), and OCPP setpoints |
| **`grid-service`** | `8082` | **The Brain**: Substation transformer monitoring, municipal base load tracking, solar injection, dynamic tariffs, and DLM optimization engine |
| **`session-service`** | `8083` | Charging session lifecycle, meter telemetry ingestion, live SOC progression ticker, and dynamic billing calculation |
| **`user-service`** | `8084` | Driver accounts, RFID authentication, digital wallet balance, and EV vehicle profiles |
| **`simulation-dashboard`** | `8085` | High-fidelity interactive web dashboard for real-time monitoring and stress-testing |
| **`ev-common`** | — | Shared DTOs, data contracts, enums, and standardized response wrappers |

---

## 🧠 Dynamic Load Management (DLM) Algorithm

The DLM engine in `grid-service` continuously evaluates feeder capacity limits for each regional grid zone:

$$\text{Available EV Headroom} = \left(\text{TransformerCapacity} \times \text{SafetyMargin}\right) + \text{SolarGeneration} - \text{MunicipalBaseLoad}$$

### Balancing Strategies:
1. **`DYNAMIC_PROPORTIONAL` (Default)**:
   - Evaluates a composite urgency score for each vehicle:
     $$W_i = \text{PriorityWeight}_i \times \text{SocUrgencyFactor}_i$$
   - Priority multipliers: `NORMAL` (1.0x), `HIGH` (1.5x), `VIP` (2.0x), `EMERGENCY` (3.0x).
   - SOC Urgency curve:
     - $\text{SOC} < 30\%$: factor = 1.4 (depleted battery gets priority)
     - $30\% \le \text{SOC} < 65\%$: factor = 1.1
     - $65\% \le \text{SOC} < 85\%$: factor = 0.8
     - $\text{SOC} \ge 85\%$: factor = 0.5 (tapers off as Li-ion saturation slows down)
   - Guarantees each connected vehicle a baseline safety current (7.4 kW for DC / 3.7 kW for AC) to prevent vehicle sleep disconnects, then distributes surplus headroom according to normalized $W_i$.
2. **`SOC_PRIORITY`**: Direct prioritization of vehicles with the lowest remaining battery charge.
3. **`EQUAL_SHARE`**: Equal division of available feeder headroom across all active connectors.

---

## 🖥️ Interactive Operations Dashboard

Access the real-time operations console at **`http://localhost:8085`**:

1. **Substation Telemetry Gauges**: Real-time load indicators for `ZONE-NORTH-01` (Downtown), `ZONE-SOUTH-02` (Silicon Microgrid), and `ZONE-EAST-03` (Highway Corridor).
2. **Dynamic Tariff Ticker**: Live time-of-use pricing updates based on grid congestion.
3. **Active EV Charging Fleet**: Real-time table displaying live SOC %, power setpoints, energy delivered (kWh), and cost accrual.
4. **DLM Stress-Test Lab**:
   - Use the sliders to simulate a municipal power surge (e.g. air conditioning spike) or cloud cover reducing solar output.
   - Watch the DLM engine automatically throttle station connectors in real time to prevent transformer burnout!
5. **Interactive Plug-in Wizard**: Choose a driver, vehicle model (Tesla Model Y, Hyundai Ioniq 5, Ford Mach-E, Porsche Taycan), starting SOC %, and priority tier to start a live session.

---

## 📡 REST API Reference

### API Gateway (`http://localhost:8080/api`)

#### Gateway Status
- `GET /gateway/health` - Aggregate health check of all microservices

#### Grid Service (`/api/grid/**`)
- `GET /grid/zones` - List all grid zones, transformer limits, base load, and solar output
- `GET /grid/zones/{zoneId}` - Get detailed telemetry for a specific zone
- `POST /grid/balance/{zoneId}?strategy=DYNAMIC_PROPORTIONAL` - Execute DLM balancing algorithm
- `POST /grid/zones/{zoneId}/simulate-demand` - Inject custom municipal base load or solar generation

#### Station Service (`/api/stations/**`)
- `GET /stations` - List all charging stations and connectors (filter by `gridZoneId` or `status`)
- `GET /stations/{stationId}` - Get station details and connector states
- `POST /stations` - Register a new charging station
- `PUT /stations/{stationId}/heartbeat` - Station keepalive heartbeat
- `POST /stations/connectors/{connectorId}/allocate-limit` - Actuate power limit on connector

#### Session Service (`/api/sessions/**`)
- `POST /sessions/start` - Plug in EV and initiate transaction
- `POST /sessions/{sessionId}/stop` - Unplug EV, finalize bill, and release grid capacity
- `GET /sessions/active` - Retrieve all vehicles currently drawing power
- `GET /sessions/{sessionId}` - Get detailed session statistics and meter readings
- `GET /sessions/user/{userId}` - Driver charging history

#### User Service (`/api/users/**`)
- `GET /users` - List registered drivers and vehicle profiles
- `GET /users/{userId}` - Get user details, RFID cards, and wallet balance
- `POST /users` - Register a new EV driver
- `POST /users/{userId}/wallet/topup` - Add funds to driver wallet
- `POST /users/{userId}/vehicles` - Register a new vehicle to driver

---

## 🚀 Running the Platform

### Prerequisites
- **JDK 21 or 25**
- **Apache Maven 3.8+** (pre-packaged in `tools/apache-maven-3.9.6`)

### Option A: Automated PowerShell Launch (Recommended on Windows)
Run the automated startup script:
```powershell
.\start-all.ps1
```
This launches all 6 microservices in the background, logs their output to `logs/`, and prints access URLs.

To stop all services cleanly:
```powershell
.\stop-all.ps1
```

### Option B: Running Services Individually
Each microservice is a standalone Spring Boot application that can be launched directly:

```powershell
# In terminal 1 (Station Service)
cd station-service
java -jar target/station-service-1.0.0-SNAPSHOT.jar

# In terminal 2 (Grid Service)
cd grid-service
java -jar target/grid-service-1.0.0-SNAPSHOT.jar

# In terminal 3 (Session Service)
cd session-service
java -jar target/session-service-1.0.0-SNAPSHOT.jar

# In terminal 4 (User Service)
cd user-service
java -jar target/user-service-1.0.0-SNAPSHOT.jar

# In terminal 5 (API Gateway)
cd api-gateway
java -jar target/api-gateway-1.0.0-SNAPSHOT.jar

# In terminal 6 (Simulation Dashboard)
cd simulation-dashboard
java -jar target/simulation-dashboard-1.0.0-SNAPSHOT.jar
```

### Option C: Docker Compose
```bash
docker-compose up --build
```

---

## 🧪 End-to-End Automated Testing

A complete automated test suite is provided in `test-platform.ps1`:
```powershell
.\test-platform.ps1
```
The test suite verifies:
1. API Gateway routing & microservice health
2. Substation feeder capacity tracking
3. Station connector states & OCPP actuation
4. Driver authentication and fleet management
5. Session start transaction lifecycle
6. DLM multi-priority power curtailment under simulated grid overload
7. Session completion, connector release, and final billing invoice
