/**
 * SMART ROUTE FINDER - MULTI-PAGE APPLICATION LOGIC
 */

let currentVehicle = null;
let routeManager = null;
let sourceLocation = null;
let destLocation = null;
let fuelCalculator = null;
let currentQueryParams = null;

document.addEventListener('DOMContentLoaded', initializeApp);

function initializeApp() {
    console.log('Smart Route Finder initialized');
    
    const path = window.location.pathname.toLowerCase();
    
    if (path.includes('results.html')) {
        initResultsPage();
    } else if (path.includes('history.html')) {
        initHistoryPage();
    } else {
        // index.html / home page
        initHomePage();
    }
}

function initHomePage() {
    // Search form is handled directly in index.html inline script to redirect
    // but we could also clear any temporary storage here if needed
}

async function initResultsPage() {
    // Initialize map
    initializeMap();
    routeManager = new RouteManager();
    
    // Parse URL params
    const params = new URLSearchParams(window.location.search);
    currentQueryParams = params;
    
    const source = params.get('source');
    const destination = params.get('destination');
    const vehicleType = params.get('vehicleType') || 'car';
    const fuelType = params.get('fuelType') || 'Petrol';
    const customMileage = params.get('customMileage') ? parseFloat(params.get('customMileage')) : null;
    const enableFuel = params.get('enableFuel') === 'on';

    if (!source || !destination) {
        alert("Missing route parameters! Redirecting to search.");
        window.location.href = 'index.html';
        return;
    }

    // Set UI displays
    document.getElementById('resSource').textContent = source;
    document.getElementById('resDest').textContent = destination;

    // Set Vehicle Object
    switch(vehicleType) {
        case 'car': currentVehicle = new Car(fuelType, customMileage); break;
        case 'bike': currentVehicle = new Bike(fuelType, customMileage); break;
        case 'truck': currentVehicle = new Truck(fuelType, customMileage); break;
        default: currentVehicle = new Car(fuelType, customMileage);
    }

    if (enableFuel) {
        fuelCalculator = new FuelCalculator(currentVehicle.mileage, currentVehicle.fuelPrice, currentVehicle.fuelType);
    }

    // Event listeners
    document.getElementById('saveRouteBtn')?.addEventListener('click', saveCurrentRoute);

    // Fetch and display routes
    await findRoutes(source, destination, enableFuel);
}

function initHistoryPage() {
    document.getElementById('clearSavedBtn')?.addEventListener('click', clearAllSavedRoutes);
    displaySavedRoutes();
}

async function findRoutes(source, destination, enableFuel) {
    try {
        showLoading(true);
        
        // Get location coordinates
        const locations = await updateMapWithLocations(source, destination);
        sourceLocation = locations.source;
        destLocation = locations.dest;
        
        // Get routes from API
        const routesData = await getRoute(
            sourceLocation.lat, sourceLocation.lng,
            destLocation.lat, destLocation.lng
        );
        
        // Draw main (best) route on map initially
        drawRoute(routesData[0].coordinates, '#2563eb', 'solid');
        window.currentBaseCoordinates = routesData[0].coordinates;
        
        routeManager.clearRoutes();
        generateRoutes(routesData, enableFuel);
        displayResults(enableFuel);
        
        showLoading(false);
    } catch (error) {
        showLoading(false);
        alert('Error: ' + error.message);
        console.error('Route finding error:', error);
    }
}

function generateRoutes(apiRoutes, enableFuel) {
    const routes = apiRoutes.map(data => new Route(data.distance, data.duration, data.name, data.coordinates));
    
    // Calculate costs first
    if (enableFuel && fuelCalculator) {
        routes.forEach(route => {
            const fuelCost = fuelCalculator.calculateFuelCost(route.distance);
            route.calculateTotalCost(fuelCost);
        });
    } else {
        routes.forEach(route => route.calculateTotalCost(0));
    }
    
    // Classify routes (Shortest, Fastest, Fuel Efficient)
    if (routes.length > 0) {
        let shortest = routes[0];
        let fastest = routes[0];
        let cheapest = routes[0];
        
        routes.forEach(route => {
            if (route.distance < shortest.distance) shortest = route;
            if (route.getAdjustedTime() < fastest.getAdjustedTime()) fastest = route;
            if (route.totalCost < cheapest.totalCost) cheapest = route;
        });
        
        routes.forEach(route => {
            let tags = [];
            if (route === shortest) tags.push("Shortest");
            if (route === fastest) tags.push("Fastest");
            if (route === cheapest) tags.push("Most Efficient");
            
            if (tags.length > 0) {
                route.routeType = tags.join(" & ");
            } else {
                route.routeType = "Alternative Route";
            }
        });
    }

    routes.forEach(route => routeManager.addRoute(route));
}

function displayResults(enableFuel) {
    const routesList = document.getElementById('routesList');
    const fuelPanel = document.getElementById('fuelPanel');
    const bestRoute = routeManager.getBestRoute();
    
    routesList.innerHTML = '';
    const sortedRoutes = routeManager.getSortedRoutes('cost');
    
    sortedRoutes.forEach((route, index) => {
        const isBest = route === bestRoute;
        const card = document.createElement('div');
        card.className = `route-card ${isBest ? 'best' : ''}`;
        
        card.innerHTML = `
            <div class="route-header">
                <div style="display: flex; flex-direction: column;">
                    <span class="route-type">${route.routeType} ${isBest ? '✨ (Best)' : ''}</span>
                    <span style="font-size: 0.85rem; color: var(--text-muted); font-weight: 500;">🛣️ ${route.routeName}</span>
                </div>
                <strong style="color: var(--primary-color)">₹${route.totalCost.toFixed(2)}</strong>
            </div>
            <div class="route-stats">
                <span>📏 ${route.distance.toFixed(2)} km</span>
                <span>⏱️ ${route.getTimeFormatted()}</span>
                <span>⛽ ₹${route.fuelCost.toFixed(2)}</span>
                <span>🚦 ${(route.trafficLevel * 100).toFixed(0)}% Traffic</span>
            </div>
        `;
        
        card.addEventListener('click', () => {
            document.querySelectorAll('.route-card').forEach(c => c.style.borderColor = 'var(--border-color)');
            card.style.borderColor = 'var(--primary-color)';
            // Now passing the real coordinates instead of just an index!
            highlightRouteVariation(route.coordinates);
        });
        
        routesList.appendChild(card);
    });
    
    if (enableFuel && fuelCalculator) {
        const fuelDetails = fuelCalculator.getDetails(bestRoute.distance);
        document.getElementById('fuelTypeDisplay').textContent = `${currentVehicle.vehicleType} (${fuelDetails.fuelType})`;
        document.getElementById('fuelMileage').textContent = fuelDetails.mileage;
        document.getElementById('fuelNeeded').textContent = fuelDetails.fuelNeeded;
        document.getElementById('totalFuelCost').textContent = fuelDetails.fuelCost;
        fuelPanel.classList.remove('hidden');
    } else {
        fuelPanel.classList.add('hidden');
    }
}

function saveCurrentRoute() {
    const bestRoute = routeManager.getBestRoute();
    if (!bestRoute) {
        alert('No route to save!');
        return;
    }

    const savedRoutes = JSON.parse(localStorage.getItem('smart_routes') || '[]');
    const sourceVal = currentQueryParams.get('source');
    const destVal = currentQueryParams.get('destination');

    const routeToSave = {
        id: Date.now(),
        source: sourceVal,
        destination: destVal,
        vehicle: currentVehicle.vehicleType,
        mileage: currentVehicle.mileage,
        fuelType: currentVehicle.fuelType,
        summary: bestRoute.getSummary(),
        timestamp: new Date().toLocaleString()
    };

    savedRoutes.push(routeToSave);
    localStorage.setItem('smart_routes', JSON.stringify(savedRoutes));
    
    alert('Best route saved successfully!');
}

function displaySavedRoutes() {
    const listContainer = document.getElementById('savedRoutesList');
    const savedRoutes = JSON.parse(localStorage.getItem('smart_routes') || '[]');
    
    if (savedRoutes.length === 0) {
        listContainer.innerHTML = '<div class="card" style="text-align: center; color: var(--text-muted);">No saved routes found. Try finding and saving a route first!</div>';
        return;
    }
    
    listContainer.innerHTML = savedRoutes.map(route => `
        <div class="saved-route-item">
            <div class="saved-route-info">
                <h3>${route.source} ➔ ${route.destination}</h3>
                <p>🚗 ${route.vehicle} (${route.fuelType}) • ${route.mileage} km/u</p>
                <p style="margin-top: 8px; font-weight: 500; color: var(--secondary-color);">
                    Cost: ₹${route.summary.totalCost} | Dist: ${route.summary.distance} km | Time: ${route.summary.time}
                </p>
                <p style="font-size: 0.8rem; margin-top: 4px;">📅 ${route.timestamp}</p>
            </div>
            <div class="saved-route-actions">
                <a href="results.html?source=${encodeURIComponent(route.source)}&destination=${encodeURIComponent(route.destination)}&vehicleType=${encodeURIComponent(route.vehicle)}&fuelType=${encodeURIComponent(route.fuelType)}&customMileage=${route.mileage}&enableFuel=on" class="btn btn-primary" style="padding: 0.5rem 1rem;">View</a>
                <button onclick="deleteRoute(${route.id})" class="btn btn-danger" style="padding: 0.5rem 1rem;">Remove</button>
            </div>
        </div>
    `).reverse().join('');
}

window.deleteRoute = function(id) {
    let savedRoutes = JSON.parse(localStorage.getItem('smart_routes') || '[]');
    savedRoutes = savedRoutes.filter(r => r.id !== id);
    localStorage.setItem('smart_routes', JSON.stringify(savedRoutes));
    displaySavedRoutes();
};

function clearAllSavedRoutes() {
    if (confirm('Are you sure you want to delete all saved routes?')) {
        localStorage.removeItem('smart_routes');
        displaySavedRoutes();
    }
}
