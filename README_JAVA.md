# Smart Route Finder - Java Backend

A robust, modular Java backend that replicates the JavaScript logic while demonstrating advanced Object-Oriented Programming (OOP) concepts.

---

## OOP Concepts Demonstrated

### 1. Encapsulation
- **Location**: `model/` package
- All entity classes (`Vehicle`, `Route`, `Location`, `FuelDetails`, `RouteSummary`) use **private fields** with **public getters/setters**.
- Internal state is protected from direct external modification.

### 2. Inheritance
- **Location**: `model/Vehicle.java` (abstract) → `model/Car.java`, `model/Bike.java`, `model/Truck.java`, `model/ElectricVehicle.java`
- `Vehicle` is an abstract base class. All vehicle types extend it and override abstract methods like `resolveSpeed()`, `canTravel()`, etc.

### 3. Polymorphism
- **Location**: `strategy/` package
- `RouteSelectionStrategy` is an **interface**. Multiple strategies (`ShortestRouteStrategy`, `FastestRouteStrategy`, `FuelEfficientRouteStrategy`, `CheapestRouteStrategy`) implement it.
- `RouteManager` holds a `RouteSelectionStrategy` reference and calls `selectBestRoute()` polymorphically at runtime.

### 4. Abstraction
- **Location**: `service/` package
- `FuelCalculator`, `GeocodingService`, and `RoutingService` are **interfaces** that hide implementation details.
- Concrete implementations (`FuelCalculatorImpl`, `NominatimGeocodingService`, `OsrmRoutingService`) provide the actual logic.

---

## Project Structure

```
model/
  Vehicle.java          (Abstract base class)
  Car.java              (Extends Vehicle)
  Bike.java             (Extends Vehicle)
  Truck.java            (Extends Vehicle)
  ElectricVehicle.java  (Extends Vehicle)
  Location.java         (Encapsulated POJO)
  Route.java            (Encapsulated POJO with cost logic)
  FuelDetails.java      (Encapsulated POJO)
  RouteSummary.java     (Immutable summary object)

strategy/
  RouteSelectionStrategy.java      (Interface)
  ShortestRouteStrategy.java       (Implements interface)
  FastestRouteStrategy.java        (Implements interface)
  FuelEfficientRouteStrategy.java  (Implements interface)
  CheapestRouteStrategy.java       (Implements interface)

service/
  FuelCalculator.java              (Interface)
  FuelCalculatorImpl.java          (Concrete implementation)
  GeocodingService.java            (Interface)
  NominatimGeocodingService.java   (Nominatim API)
  RoutingService.java              (Interface)
  OsrmRoutingService.java          (OSRM API)
  RouteManager.java                (Manages routes & strategy)
  VehicleFactory.java              (Factory pattern)

controller/
  SmartRouteFinder.java            (CLI Main Entry Point)

api/
  RouteFinderApplication.java      (Spring Boot App)
  RouteController.java             (REST API Controller)

exception/
  RouteFinderException.java        (Custom exception)
```

---

## How to Run

### Option 1: CLI Application (Terminal)

```bash
cd /Users/thekunalpawar/Downloads/opps

# Compile (already compiled, but if you make changes)
find . -name "*.java" ! -path "./api/*" -print | xargs javac -cp json.jar -d .

# Run
java -cp .:json.jar controller.SmartRouteFinder
```

**Example Input:**
```
Source: Pune
Destination: Mumbai
Vehicle: car
Fuel Type: (press Enter for default)
Custom Mileage: (press Enter for default)
Enable fuel calculation: yes
```

### Option 2: Frontend (Browser)

The original HTML/JS frontend is still available. Open directly in your browser:

```bash
open /Users/thekunalpawar/Downloads/opps/index.html
```

> Note: The frontend uses JavaScript APIs directly (Nominatim + OSRM). The Java backend is a separate implementation of the same logic.

### Option 3: Spring Boot REST API (Advanced)

To connect the Java backend to a frontend via REST API:

1. Add Spring Boot dependencies (`spring-boot-starter-web`)
2. Run the application:
```bash
mvn spring-boot:run
```
3. The API will be available at `http://localhost:8080`

**Example API Call:**
```bash
curl -X POST http://localhost:8080/api/routes/find \
  -H "Content-Type: application/json" \
  -d '{
    "source": "Pune",
    "destination": "Mumbai",
    "vehicleType": "car",
    "fuelType": "Petrol",
    "enableFuel": true,
    "strategy": "cheapest"
  }'
```

**Frontend Integration:**
- Update your JavaScript frontend to call `http://localhost:8080/api/routes/find` instead of calling APIs directly.
- Use `fetch()` or `axios` to send the JSON payload and render the response.

---

## Key Features Mirrored from JavaScript

| Feature | JavaScript | Java |
|---------|-----------|------|
| Vehicle Types | `class Car extends Vehicle` | `class Car extends Vehicle` |
| Fuel Calculation | `FuelCalculator` with private fields | `FuelCalculatorImpl` implementing interface |
| Route Strategies | `RouteStrategy` abstract class | `RouteSelectionStrategy` interface |
| Real Routing | OSRM API via `fetch()` | OSRM API via `HttpClient` |
| Geocoding | Nominatim API via `fetch()` | Nominatim API via `HttpClient` |
| Cost Logic | `calculateCost()`, `calculateTotalCost()` | Identical logic in `Route.java` |
| Traffic Simulation | `duration/distance * 0.1` | Identical formula in `Route.java` |

---

## Dependencies

- `org.json` (JSON parsing for API responses)
  - Downloaded automatically as `json.jar` in project root.
- Java 11+ (for `HttpClient`)

---

## Grade-Worthy OOP Highlights

1. **Strict Class Hierarchy**: `Vehicle` is abstract with protected abstract methods. Subclasses (`Car`, `Bike`, `Truck`, `ElectricVehicle`) must implement them.
2. **Interface-Based Design**: `RouteSelectionStrategy` allows swapping algorithms at runtime without changing `RouteManager`.
3. **Factory Pattern**: `VehicleFactory.createVehicle()` centralizes object creation.
4. **Service Abstraction**: `GeocodingService` and `RoutingService` interfaces mean you can swap Nominatim/OSRM for Google Maps APIs later without touching the controller.
5. **Immutable Summary**: `RouteSummary` uses `final` fields — data cannot be accidentally mutated after creation.
6. **Custom Exception**: `RouteFinderException` provides domain-specific error handling.

---

**Smart Route Finder - Java Backend** — Built for university-level OOP mastery!

