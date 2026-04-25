package service;

import model.Route;
import strategy.RouteSelectionStrategy;
import strategy.CheapestRouteStrategy;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Manages a collection of routes and applies a selection strategy.
 * Demonstrates ENCAPSULATION and use of POLYMORPHIC strategies.
 */
public class RouteManager {
    private List<Route> routes;
    private RouteSelectionStrategy selectedStrategy;

    public RouteManager() {
        this.routes = new ArrayList<>();
        this.selectedStrategy = new CheapestRouteStrategy();
    }

    public void addRoute(Route route) {
        routes.add(route);
    }

    public void setStrategy(RouteSelectionStrategy strategy) {
        this.selectedStrategy = strategy;
    }

    public Route getBestRoute() {
        return selectedStrategy.selectBestRoute(routes);
    }

    public List<Route> getAllRoutes() {
        return new ArrayList<>(routes);
    }

    public void clearRoutes() {
        routes.clear();
    }

    public List<Route> getSortedRoutes(String sortBy) {
        List<Route> sorted = new ArrayList<>(routes);
        switch (sortBy.toLowerCase()) {
            case "distance":
                sorted.sort(Comparator.comparingDouble(Route::getDistance));
                break;
            case "time":
                sorted.sort(Comparator.comparingDouble(Route::getAdjustedTime));
                break;
            case "cost":
                sorted.sort(Comparator.comparingDouble(Route::getTotalCost));
                break;
            default:
                sorted.sort(Comparator.comparingDouble(Route::getDistance));
        }
        return sorted;
    }

    public RouteSelectionStrategy getSelectedStrategy() {
        return selectedStrategy;
    }
}

