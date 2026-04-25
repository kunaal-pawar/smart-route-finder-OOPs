/**
 * SMART ROUTE FINDER - OOP CLASSES
 * Updated with custom fuel types and mileage
 */

class Vehicle {
    constructor(vehicleType, fuelType = null, customMileage = null) {
        this.vehicleType = vehicleType;
        this.speed = this.getSpeed();
        this.fuelType = fuelType || this.getFuelType();
        this.mileage = customMileage || this.getMileage();
        this.fuelPrice = this.getFuelPrice();
        this.maxRange = this.vehicleType === 'ev' ? 350 : Infinity; // EV range limit in km
    }

    getSpeed() {
        const speeds = {car: 60, bike: 50, truck: 40};
        return speeds[this.vehicleType] || 60;
    }

    getFuelType() {
        const fuelTypes = {car: "Petrol", bike: "Petrol", truck: "Diesel", ev: "Electric"};
        return fuelTypes[this.vehicleType] || "Petrol";
    }

    getMileage() {
        const mileages = {car: 12, bike: 50, truck: 8, ev: 6}; // 6 km per kWh
        return mileages[this.vehicleType] || 12;
    }

    getFuelPrice() {
        // Updated Indian fuel prices (April 2026)
        const prices = {
            petrol: 105,    // ₹105 per liter
            diesel: 95,     // ₹95 per liter
            cng: 85,        // ₹85 per kg
            electric: 9     // ₹9 per kWh
        };
        return prices[this.fuelType.toLowerCase()] || 105;
    }

    canTravel(roadType) {
        if (this.vehicleType === "truck" && roadType === "narrow") {
            return false;
        }
        return true;
    }

    getTrafficFactor() {
        const factors = {car: 1.0, bike: 0.7, truck: 1.3};
        return factors[this.vehicleType] || 1.0;
    }
}

class Car extends Vehicle {
    constructor(fuelType = null, customMileage = null) {
        super("car", fuelType, customMileage);
    }
}

class Bike extends Vehicle {
    constructor(fuelType = null, customMileage = null) {
        super("bike", fuelType, customMileage);
    }
}

class Truck extends Vehicle {
    constructor(fuelType = null, customMileage = null) {
        super("truck", fuelType, customMileage);
    }
}

class ElectricVehicle extends Vehicle {
    constructor(customMileage = null) {
        super("ev", "Electric", customMileage);
    }
}

class Route {
    constructor(distance, duration, name, coordinates) {
        this.distance = distance;
        this.duration = duration;
        this.routeName = name;
        this.coordinates = coordinates;
        this.routeType = "Route"; // Will be updated dynamically (e.g. "Shortest")
        
        // Traffic level will be simulated based on duration vs distance ratio, since OSRM doesn't give live traffic.
        // If duration (mins) > distance (km), traffic is higher.
        this.trafficLevel = Math.min(Math.max((this.duration / this.distance) * 0.1, 0.05), 0.5);
        
        this.cost = 0;
        this.fuelCost = 0;
        this.totalCost = 0;
    }

    getAdjustedTime() {
        const trafficMultiplier = 1 + (this.trafficLevel * 2);
        return this.duration * trafficMultiplier;
    }

    getAdjustedTimeFormatted() {
        const adjustedMinutes = this.getAdjustedTime();
        const hours = Math.floor(adjustedMinutes / 60);
        const minutes = Math.round(adjustedMinutes % 60);
        
        if (hours === 0) {
            return `${minutes} min`;
        } else if (minutes === 0) {
            return `${hours} hr`;
        } else {
            return `${hours} hr ${minutes} min`;
        }
    }

    getTimeFormatted() {
        const hours = Math.floor(this.duration / 60);
        const minutes = Math.round(this.duration % 60);
        
        if (hours === 0) {
            return `${minutes} min`;
        } else if (minutes === 0) {
            return `${hours} hr`;
        } else {
            return `${hours} hr ${minutes} min`;
        }
    }

    calculateCost() {
        const baseCost = this.distance * 5;
        const trafficCost = this.distance * this.trafficLevel * 10;
        this.cost = baseCost + trafficCost;
        return this.cost;
    }

    calculateTotalCost(fuelCost = 0) {
        this.fuelCost = fuelCost;
        this.totalCost = this.calculateCost() + fuelCost;
        return this.totalCost;
    }

    isWithinRange(maxRange) {
        return this.distance <= maxRange;
    }

    getSummary() {
        return {
            type: this.routeType,
            name: this.routeName,
            distance: this.distance.toFixed(2),
            time: this.getTimeFormatted(),
            adjustedTime: this.getAdjustedTimeFormatted(),
            trafficLevel: (this.trafficLevel * 100).toFixed(0) + "%",
            cost: this.cost.toFixed(2),
            fuelCost: this.fuelCost.toFixed(2),
            totalCost: this.totalCost.toFixed(2)
        };
    }
}

class FuelCalculator {
    #mileage;
    #fuelPrice;
    #fuelType;

    constructor(mileage, fuelPrice, fuelType = "Petrol") {
        this.#mileage = mileage;
        this.#fuelPrice = fuelPrice;
        this.#fuelType = fuelType;
    }

    calculateFuelNeeded(distance) {
        if (this.#mileage <= 0) {
            throw new Error("Invalid mileage value");
        }
        return distance / this.#mileage;
    }

    calculateFuelCost(distance) {
        const fuelNeeded = this.calculateFuelNeeded(distance);
        return fuelNeeded * this.#fuelPrice;
    }

    getDetails(distance) {
        const fuelNeeded = this.calculateFuelNeeded(distance);
        const fuelCost = this.calculateFuelCost(distance);
        const isEV = this.#fuelType.toLowerCase() === "electric" || this.#fuelType.toLowerCase() === "ev" || this.#fuelType.toLowerCase() === "battery";
        const unit = isEV ? "kWh" : (this.#fuelType.toLowerCase() === "cng" ? "kg" : "L");
        
        const rangeWarning = isEV && distance > 350 ? "⚠️ Range Warning: Distance exceeds battery capacity (350km). Plan for a charging stop." : "";

        return {
            fuelType: this.#fuelType,
            mileage: this.#mileage.toFixed(2) + " km/" + unit,
            fuelPrice: isEV ? "₹" + this.#fuelPrice.toFixed(2) + "/kWh" : "₹" + this.#fuelPrice.toFixed(2) + "/" + unit,
            fuelNeeded: fuelNeeded.toFixed(2) + " " + unit,
            fuelCost: "₹" + fuelCost.toFixed(2),
            warning: rangeWarning
        };
    }

    get fuelType() { return this.#fuelType; }
    get mileage() { return this.#mileage; }
    get price() { return this.#fuelPrice; }
}

class RouteStrategy {
    selectBestRoute(routes) {
        throw new Error("selectBestRoute must be implemented");
    }

    getName() {
        throw new Error("getName must be implemented");
    }
}

class ShortestRoute extends RouteStrategy {
    selectBestRoute(routes) {
        if (routes.length === 0) return null;
        return routes.reduce((min, route) => route.distance < min.distance ? route : min);
    }
    getName() { return "Shortest"; }
}

class FastestRoute extends RouteStrategy {
    selectBestRoute(routes) {
        if (routes.length === 0) return null;
        return routes.reduce((min, route) => route.getAdjustedTime() < min.getAdjustedTime() ? route : min);
    }
    getName() { return "Fastest"; }
}

class FuelEfficientRoute extends RouteStrategy {
    selectBestRoute(routes) {
        if (routes.length === 0) return null;
        return routes.reduce((min, route) => route.fuelCost < min.fuelCost ? route : min);
    }
    getName() { return "Fuel Efficient"; }
}

class CheapestRoute extends RouteStrategy {
    selectBestRoute(routes) {
        if (routes.length === 0) return null;
        return routes.reduce((min, route) => route.totalCost < min.totalCost ? route : min);
    }
    getName() { return "Cheapest"; }
}

class RouteManager {
    constructor() {
        this.routes = [];
        this.selectedStrategy = new CheapestRoute();
    }

    addRoute(route) {
        this.routes.push(route);
    }

    setStrategy(strategy) {
        this.selectedStrategy = strategy;
    }

    getBestRoute() {
        return this.selectedStrategy.selectBestRoute(this.routes);
    }

    getAllRoutes() {
        return this.routes;
    }

    clearRoutes() {
        this.routes = [];
    }

    getSortedRoutes(sortBy = "distance") {
        const sorted = [...this.routes];
        if (sortBy === "distance") {
            sorted.sort((a, b) => a.distance - b.distance);
        } else if (sortBy === "time") {
            sorted.sort((a, b) => a.getAdjustedTime() - b.getAdjustedTime());
        } else if (sortBy === "cost") {
            sorted.sort((a, b) => a.totalCost - b.totalCost);
        }
        return sorted;
    }
}
