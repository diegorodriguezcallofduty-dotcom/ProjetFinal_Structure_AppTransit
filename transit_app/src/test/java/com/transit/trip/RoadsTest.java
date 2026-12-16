package com.transit.trip;

import com.transit.graph.ShortestPath;
import com.transit.graph.ShortestPath.Step;
import com.transit.model.CityMap;
import com.transit.model.TestMaps;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RoadsTest {

    private static List<Step<Integer>> steps(CityMap map, int node) {
        List<Step<Integer>> neighborSteps = new ArrayList<>();
        for (int nextNode : map.neighbors(node)) {
            neighborSteps.add(new Step<>(nextNode, 1.0));
        }
        return neighborSteps;
    }

    private static List<Integer> dijkstraReferenceRoute(CityMap map, int fromNode, int toNode) {
        return ShortestPath.find(
            List.of(fromNode),
            currentNode -> currentNode == toNode,
            currentNode -> steps(map, currentNode)
        ).map(ShortestPath.Path::nodes).orElse(List.of());
    }

    @Test
    void streetRouteFromFourToZeroMatchesExpectedPath() {
        CityMap streetMap = TestMaps.street();

        List<Integer> actualRoute = Roads.bfsRoute(streetMap, 4, 0);

        assertEquals(List.of(4,2,1,0), actualRoute);
    }

    @Test
    void bfsRouteMatchessDijkstraLengthOnHundredRandomDefaultCityTrips() {
        CityMap defaultMap = TestMaps.defaultCity();
        int nodeCount = defaultMap.nodeCount();
        Random random = new Random (42L);

        for (int tripIndex = 0; tripIndex < 100; tripIndex++) {
            int fromNode = random.nextInt(nodeCount);
            int toNode = random.nextInt(nodeCount);

            List<Integer> bfsPath = Roads.bfsRoute(defaultMap, fromNode, toNode);
            List<Integer> dijkstraPath = dijkstraReferenceRoute(defaultMap, fromNode, toNode);

            assertTrue(!bfsPath.isEmpty(), "Le chemin BFS ne doit pas être vide pour un graph connecter");
            assertEquals(
                dijkstraPath.size(),
                bfsPath.size(),
                "Mismatch pour le trip" + fromNode + " -> " + toNode
            );
        }
    }
}