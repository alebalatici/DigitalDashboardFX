# DigitalDashboardFX
## Geospatial Route Simulation & Telemetry System

A modern, modular **JavaFX Desktop Application** designed to simulate optimal travel routes between real-world cities based on vehicle telemetry, dynamic speed factors, refueling/charging stops, and simulated traffic conditions.

## 🛠 Tech Stack & Architecture
* **Language**: Java 17
* **GUI Framework**: JavaFX (CSS Styling)
* **Build Tool**: Apache Maven
* **Testing**: JUnit 5
* **Data Storage**: JSON File-based Repositories (Jackson)

## 📍Key Features
### Advanced **Dijkstra** Pathfinding & Constraints
* Custom Dijkstra Algorithm (Dijkstra.java): Calculates optimal routes across a dynamic graph of Cities, Hotels, Restaurants, and Gas Stations.
* Telemetry & Fuel Constraints: Automatically evaluates fuel/charging thresholds, so the vehicle refuels at compatible Gas Stations/Charging Hubs when the level is at most 30%.
* Rest & Hotel Rules: Takes driver rest periods into account: a short rest at Restaurants or Gas Stations and a long one at Hotels, based on the daily driving limit.
* Dynamic Graph Connectivity (POI Connectivity Range): Allows users to dynamically adjust the graph distance threshold (maxConnectDistanceKm) to resolve unreachable nodes or isolated graph regions.

### Real-Time Terminal & Simulation Engine
* UI Updates: The log messages and the route drawing are scheduled via Platform.runLater. The route calculation itself runs on the JavaFX thread, so the UI can pause briefly for long routes.
* Interactive Terminal System (TerminalLogService): Custom-styled VBox/ScrollPane featuring real-time event logs (Route Summary, Reached Locations, Arrival Times) in a neon-cyberpunk visual theme.
* Sequential Animation Manager (RouteAnimationManager): Visualizes vehicle movement across map coordinates (PathTransition), automatically displaying POI pins and labels, with start / pause / restart controls.
* Live Telemetry (TelemetryPanel): Shows the speed, the RPM (kW for electric vehicles) and the fuel / charge level during the simulation.
* "Try Again" Recovery: When no route is found, the connectivity range can be increased and the route recalculated.

## Getting Started
### Prerequisites
* Java Development Kit (JDK) 17 or higher
* Apache Maven 3.6+
* JavaFX SDK (modules `javafx.controls` and `javafx.media`), configured in the IDE

## Building and Running
1. Clone the repository:
```
git clone https://github.com/alebalatici/DigitalDashboardFX.git
cd DigitalDashboardFX
```
2. Open the project in the IDE and add the JavaFX SDK to it as a library.
3. Run the main class `org.example.App`, with the project's root folder as the working directory (the data is read from the relative path `data/`).

> **Note:** `mvn clean install` and `mvn javafx:run` don't work yet, because `pom.xml` declares neither the JavaFX dependencies nor the `javafx-maven-plugin`.

> *Assumption (not verifiable from the code):* the run configuration needs VM options such as `--module-path <javafx-sdk>/lib --add-modules javafx.controls,javafx.media`.

## Application Flow
1. **Welcome** -> **Dashboard**: a random vehicle from `data/vehicles.json` becomes the active one.
2. **Navigation**: choose the origin, the destination, the start date and the start time (`HH:mm`), then **SEARCH ROUTES** opens the simulation. A city has to match a suggestion (`City, Country`).
3. **Simulation**: computes the route, then animates it with start / pause / restart, system logs, speed, RPM (kW for electric vehicles) and fuel level. The graph connectivity range (default: 200 km) can be changed here.
4. **Settings**: change the active vehicle, its capacity, current fuel, consumption, battery health and mileage.
5. **Map**: displays the cities, gas stations, hotels and restaurants.

## Routing Rules
* The route is computed with a Dijkstra variant that keeps several states for each location (cost, fuel, hours driven), so a longer way through a gas station is found when the direct one is not possible. A location is visited at most once in a route.
* Two locations are connected if the distance between them is within the connectivity range. Cities are entered and left through virtual boundary points (at most 10 km from the city).
* Refueling / charging happens at a gas station when the level is at most 30%. Electric vehicles need a station with a charger.
* A rest is taken at a restaurant or gas station after about 3 hours of driving, and a hotel stop after about 11.5 hours.
* A vehicle without `baseConsumption` in the JSON file uses an estimate for 100 km: 18 kWh (electric), 6 L (diesel), 7 L (gasoline).

## Known Limitations
* Distances are straight lines (Haversine), not real roads, so there is no route over the sea if the points are farther apart than the connectivity range.
* Traffic and speed are random values generated when the graph is built. There is no live traffic source.
* Changes made in Settings are kept only while the application is running, they are not written in `data/vehicles.json`.
* Battery health and mileage are only displayed, they don't influence the consumption.
* The routing criterion, the speed preference, the speed limit and the temperature limit exist in the code but have no controls in the interface. The default criterion is the minimum distance.

### -------- work in progress -----------------------------------------------------------
## Project Structure
```
.
├── data/                       # JSON Runtime Files
├── src/
│   ├── main/
│   │   ├── java/org/example/
│   │   │   ├── algorithms/     # Dijkstra, JourneyState, PathResult
│   │   │   ├── calculations/   # Graph, Edge, Physics and Services
│   │   │   ├── core/           # Domain Entities and Validators
│   │   │   ├── gui/            # Components and Views - JavaFX
│   │   │   │   ├── components/ # Settings & Simulation View Components
│   │   │   │   ├── utils/      # GUI Utils
│   │   │   │   └── views/      # Primary Views
│   │   │   ├── repo/           # Repositories (In-Memory / File Storage)
│   │   │   ├── session/        # Saves all the parameters for the current session
│   │   │   └── utils/          # General Classes for files and string conversion management
│   │   │
│   │   └── resources/          # Static Resources
│   │       ├── animations/     # Media Files (GIF / MP4)
│   │       ├── complex_data/   # Test data (large dataset)
│   │       ├── default_data/   # Test data (small dataset)
│   │       ├── map/            # SVG and PNG map components
│   │       └── style/          # CSS files for the application's theme
│   │
│   └── test/java/org/example/  # Unit tests
└── pom.xml
```
## Domain Model & Class Hierarchy
```mermaid
classDiagram
    class EngineType {
        <<enumeration>>
        ICE_GASOLINE
        ICE_DIESEL
        ELECTRIC
    }

    class Vehicle {
        -int id
        -String brand
        -String model
        -int releaseYear
        -int totalKilometres
        -EngineType engineType
        -double fuelCapacity
        -double currentFuel
        -double baseConsumption
        -double currentSpeed
        -double currentRpm
        -double engineTemperature
        -double batteryHealth
    }

    Vehicle --> EngineType

    class PointOfInterest {
        <<abstract>>
        -String name
        -String country
        -double x
        -double y
    }

    class City {
        -double weekdayCongestionFactor
        -double weekendCongestionFactor
    }

    class RestStation {
        <<abstract>>
        -int averageStopDuration
    }

    class GasStation {
        -boolean hasElectricCharger
        -double chargingPowerKw
    }

    class Hotel {
        -int stars
    }

    class Restaurant {
        -String cuisineType
        -double rating
    }

    class VirtualPoint {
        <<runtime>>
    }

    PointOfInterest <|-- City
    PointOfInterest <|-- VirtualPoint
    PointOfInterest <|-- RestStation
    RestStation <|-- GasStation
    RestStation <|-- Hotel
    RestStation <|-- Restaurant
```
<img width="1918" height="974" alt="Screenshot (23)" src="https://github.com/user-attachments/assets/abba0b53-e8ca-4c53-b56c-378f8ebb0f81" />

<img width="1272" height="842" alt="Screenshot (24)" src="https://github.com/user-attachments/assets/582c38fa-41bd-410e-8cb5-cd564e2f5915" />

<img width="1261" height="837" alt="Screenshot (26)" src="https://github.com/user-attachments/assets/90649a4f-95bb-47cb-9a9b-daedd4ecdd1d" />

<img width="1273" height="838" alt="Screenshot (29)" src="https://github.com/user-attachments/assets/c8a39a90-07a1-414c-b605-501462708a52" />

<img width="1258" height="891" alt="Screenshot (27)" src="https://github.com/user-attachments/assets/f2ea9c21-8925-4904-bbf4-84173c0b8362" />

<img width="1270" height="846" alt="image" src="https://github.com/user-attachments/assets/07db33fc-326f-4239-b0e2-fcbf44ce172d" />

<img width="1272" height="841" alt="image" src="https://github.com/user-attachments/assets/246d24e1-3458-429f-943f-83d273577682" />

