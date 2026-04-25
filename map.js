/**
 * SMART ROUTE FINDER - MAP HANDLING
 * Uses Leaflet.js and OpenStreetMap (free, no API keys required)
 */

let map = null;
let routeLayer = null;
let sourceMarker = null;
let destMarker = null;

function initializeMap() {
    if (map) return;
    map = L.map('map').setView([20.5937, 78.9629], 4);
    // Use CartoDB Positron for a clean light theme
    L.tileLayer('https://{s}.basemaps.cartocdn.com/light_all/{z}/{x}/{y}{r}.png', {
        attribution: '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors &copy; <a href="https://carto.com/attributions">CARTO</a>',
        subdomains: 'abcd',
        maxZoom: 20
    }).addTo(map);
    routeLayer = L.layerGroup().addTo(map);
}

function clearMap() {
    if (routeLayer) routeLayer.clearLayers();
    if (sourceMarker) { map.removeLayer(sourceMarker); sourceMarker = null; }
    if (destMarker) { map.removeLayer(destMarker); destMarker = null; }
}

function addMarker(lat, lng, label, color = 'blue') {
    const colors = ['red', 'green', 'blue'];
    const colorName = colors.includes(color) ? color : 'blue';
    const icon = L.icon({
        iconUrl: `https://raw.githubusercontent.com/pointhi/leaflet-color-markers/master/img/marker-${colorName}.png`,
        shadowUrl: 'https://cdnjs.cloudflare.com/ajax/libs/leaflet/0.7.7/images/marker-shadow.png',
        iconSize: [25, 41],
        iconAnchor: [12, 41],
        popupAnchor: [1, -34],
        shadowSize: [41, 41]
    });
    const marker = L.marker([lat, lng], { icon }).addTo(map);
    marker.bindPopup(label);
    return marker;
}

function drawRoute(waypoints, color = '#3388ff', style = 'solid') {
    if (!map || waypoints.length < 2) return;
    const lineOptions = {
        color: color === '#3388ff' ? '#2563eb' : color, // Use a more modern vibrant blue
        weight: 5, // Thicker lines for better visibility
        opacity: 0.7,
        dashArray: style === 'dashed' ? '5, 5' : null
    };
    const polyline = L.polyline(waypoints, lineOptions).addTo(routeLayer);
    return polyline;
}

async function geocodeLocation(locationName) {
    try {
        const response = await fetch(`https://nominatim.openstreetmap.org/search?q=${encodeURIComponent(locationName)}&format=json&limit=1`, {
            headers: { 'Accept-Language': 'en', 'User-Agent': 'SmartRouteFinder/1.0' }
        });
        if (!response.ok) throw new Error('Geocoding service unavailable');
        const data = await response.json();
        if (data.length === 0) throw new Error('Location not found');
        const result = data[0];
        return {
            latitude: parseFloat(result.lat),
            longitude: parseFloat(result.lon),
            name: result.display_name
        };
    } catch (error) {
        console.error('Geocoding error:', error);
        throw error;
    }
}

async function getRoute(sourceLat, sourceLng, destLat, destLng) {
    try {
        const url = `https://router.project-osrm.org/route/v1/driving/${sourceLng},${sourceLat};${destLng},${destLat}?overview=full&geometries=geojson&alternatives=true`;
        const response = await fetch(url);
        const data = await response.json();
        if (data.code !== 'Ok') throw new Error('Could not find route');
        
        const routes = data.routes.map((route, index) => {
            const distance = (route.distance / 1000).toFixed(2);
            const duration = (route.duration / 60).toFixed(0);
            const coordinates = route.geometry.coordinates.map(coord => [coord[1], coord[0]]);
            let name = route.legs && route.legs[0] && route.legs[0].summary ? route.legs[0].summary : `Alternative Route ${index + 1}`;
            if (name.trim() === '') name = `Alternative Route ${index + 1}`;
            return { distance: parseFloat(distance), duration: parseFloat(duration), coordinates, name };
        });
        return routes;
    } catch (error) {
        console.error('Route error:', error);
        throw error;
    }
}

function fitMapBounds() {
    if (!map) return;
    const markers = [];
    if (sourceMarker) markers.push(sourceMarker);
    if (destMarker) markers.push(destMarker);
    if (markers.length > 0) {
        const group = new L.featureGroup(markers);
        map.fitBounds(group.getBounds().pad(0.1), { padding: [50, 50] });
    }
}

async function updateMapWithLocations(sourceName, destName) {
    try {
        showLoading(true);
        clearMap();
        const sourceData = await geocodeLocation(sourceName);
        const destData = await geocodeLocation(destName);
        sourceMarker = addMarker(sourceData.latitude, sourceData.longitude, '📍 Source', 'green');
        destMarker = addMarker(destData.latitude, destData.longitude, '📍 Destination', 'red');
        fitMapBounds();
        showLoading(false);
        return {
            source: { ...sourceData, lat: sourceData.latitude, lng: sourceData.longitude },
            dest: { ...destData, lat: destData.latitude, lng: destData.longitude }
        };
    } catch (error) {
        showLoading(false);
        throw error;
    }
}

function showLoading(show) {
    const spinner = document.getElementById('loadingSpinner');
    if (spinner) {
        spinner.classList.toggle('loading-hidden', !show);
        if (show) {
            spinner.style.display = 'flex';
            spinner.style.flexDirection = 'column';
            spinner.style.alignItems = 'center';
            spinner.innerHTML = '<div class="spinner"></div><p style="font-weight: 500; margin-top: 10px; color: var(--primary-color);">Optimizing your journey...</p>';
        } else {
            spinner.style.display = 'none';
        }
    }
}

function highlightRouteVariation(coordinates) {
    if (routeLayer) routeLayer.clearLayers();
    // Draw the actual selected alternative route
    const polyline = drawRoute(coordinates, '#2563eb', 'solid');
    if (polyline) {
        polyline.setStyle({ weight: 6, opacity: 0.9 });
        map.fitBounds(polyline.getBounds(), { padding: [50, 50], animate: true });
    }
}
