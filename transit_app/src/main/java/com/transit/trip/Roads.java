package com.transit.trip;

import com.transit.graph.ShortestPath;
import com.transit.graph.ShortestPath.Step;
import com.transit.model.CityMap;

import java.util.ArrayList;
import java.util.List;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Collections;
import java.util.Deque;

/**
 * Rouler sur le réseau routier (les Uber). Chaque tronçon coûte une minute simulée.
 */
public final class Roads {

    private Roads() {
    }

    // FAIT Q14 (★★★) : trouver la route par un parcours en largeur (BFS) au lieu de Dijkstra — voir docs/QUESTIONS.md
    /** @return les nœuds de {@code from} à {@code to}, les deux inclus (le réseau est connexe) */

    public static List<Integer> bfsRoute(CityMap map, int from, int to) {
        if (from == to) {
            return List.of(from);
        }

        int nbNodes = map.nodeCount();
        int[] parent = new int[nbNodes];
        Arrays.fill(parent, -1);

        final int START_MARKER = -2;
        parent[from] = START_MARKER;

        Deque<Integer> queue = new ArrayDeque<>();
        queue.addLast(from);

        boolean found = false;
        while (!queue.isEmpty() && !found) {
            int current = queue.removeFirst();
            for (int next : map.neighbors(current)) {
                if (parent[next] == -1) {
                    parent[next] = current;
                    if (next == to) {
                        found = true;
                        break;
                    }
                    queue.addLast(next);
                }
            }
        }

        List<Integer> route = new ArrayList<>();
        if (!found) {
            return route;
        }

        for (int node = to; node != START_MARKER; node = parent[node]) {
            route.add(node);
        }
        Collections.reverse(route);
        return route;
    }

    public static List<Integer> fastestRoute(CityMap map, int from, int to) {
        return bfsRoute(map, from, to);
    }

    private static List<Step<Integer>> steps(CityMap map, int node) {
        List<Step<Integer>> steps = new ArrayList<>();
        for (int next : map.neighbors(node)) {
            steps.add(new Step<>(next, 1));
        }
        return steps;
    }
}
