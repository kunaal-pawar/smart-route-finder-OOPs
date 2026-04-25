# Smart Route Finder 🚗

A complete web application that finds the best route between two locations considering distance, time, traffic, vehicle type, and fuel costs.

## Quick Start

1. Open **index.html** in any web browser
2. Enter source and destination locations (anywhere in the world)
3. Select vehicle type (Car, Bike, or Truck)
4. Toggle fuel cost calculation (optional)
5. Click **Find Routes**
6. Review results on the interactive map and data tables

**No setup required!** Just open the file - no server, npm, or API keys needed.

## Core Features

### Multiple Route Strategies
- **Shortest Route**: Minimum distance
- **Fastest Route**: Minimum adjusted time (with traffic)
- **Fuel Efficient Route**: Minimum fuel cost

### Vehicle Types with Different Characteristics
- **Car**: 60 km/h, 12 km/L, ₹100/L Petrol
- **Bike**: 50 km/h, 50 km/L, ₹100/L Petrol  
- **Truck**: 40 km/h, 8 km/L, ₹85/L Diesel

### Cost Calculations
- Route cost: ₹5 per km + traffic surcharge
- Fuel cost based on distance and vehicle mileage
- Total cost displayed for all routes

### Interactive Map
- Visualize routes on OpenStreetMap
- Geocoding with Nominatim API
- Routing with OSRM API
- Marker icons for source and destination

### Responsive Design
- Works on desktop, tablet, and mobile
- Beautiful gradient UI
- Loading animations
- Error handling

## Object-Oriented Architecture

### Classes Implemented

**Vehicle (Base Class)**
- Subclasses: Car, Bike, Truck
- Methods: getSpeed(), getFuelType(), getMileage(), getFuelPrice(), canTravel()

**Route Class**
- Calculates distance, time, traffic impact
- Methods: getAdjustedTime(), calculateCost(), calculateTotalCost()

**FuelCalculator Class**
- Private fields: #mileage, #fuelPrice, #fuelType
- Methods: calculateFuelNeeded(), calculateFuelCost(), getDetails()

**Strategy Pattern**
- Abstract RouteStrategy class
- Implementations: ShortestRoute, FastestRoute, FuelEfficientRoute, CheapestRoute

**RouteManager Class**
- Manages multiple routes
- Implements strategy pattern
- Provides sorting and filtering

## File Structure

- **index.html** - HTML structure with all UI elements
- **style.css** - Responsive styling with modern design
- **classes.js** - OOP implementation (all classes)
- **map.js** - Map integration (Leaflet, geocoding, routing)
- **script.js** - Main application logic and event handling

## Technologies Used

- **Frontend**: HTML5, CSS3, Vanilla JavaScript (ES6+)
- **Map Library**: Leaflet.js
- **APIs**: 
  - OpenStreetMap (tiles)
  - Nominatim (geocoding)
  - OSRM (routing)

All APIs are free and require no authentication!

## How It Works

1. User enters source and destination locations
2. Nominatim API converts location names to coordinates
3. OSRM API calculates actual route with distance and duration
4. App generates 3 route variations with different strategies
5. Calculates fuel costs based on vehicle type and distance
6. Displays results sorted by best total cost

## Browser Support

- Chrome/Edge: ✅ Full support
- Firefox: ✅ Full support
- Safari: ✅ Full support
- IE11: ❌ Not supported

## Key Features Implemented

✅ Multi-vehicle support (Car, Bike, Truck)
✅ Multiple routing strategies
✅ Real route data from APIs
✅ Fuel cost calculation
✅ Traffic simulation
✅ Interactive map visualization
✅ Responsive UI design
✅ Input validation and error handling
✅ OOP with design patterns
✅ No dependencies or setup required

---

**Smart Route Finder** - Find your best route instantly!
