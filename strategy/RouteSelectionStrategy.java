package strategy;

import model.Route;
import java.util.List;

/**
 * Strategy Interface defining the contract for selecting the best route.
 * Demonstrates POLYMORPHISM through Interface-based design.
 */
public interface RouteSelectionStrategy {
    Route selectBestRoute(List<Route> routes);
    String getName();
}

