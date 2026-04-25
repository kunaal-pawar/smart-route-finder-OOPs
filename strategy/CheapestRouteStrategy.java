package strategy;

import model.Route;
import java.util.List;

/**
 * Strategy to select the route with minimum total cost.
 */
public class CheapestRouteStrategy implements RouteSelectionStrategy {
    @Override
    public Route selectBestRoute(List<Route> routes) {
        if (routes == null || routes.isEmpty()) return null;
        Route best = routes.get(0);
        for (Route r : routes) {
            if (r.getTotalCost() < best.getTotalCost()) {
                best = r;
            }
        }
        return best;
    }

    @Override
    public String getName() {
        return "Cheapest";
    }
}

