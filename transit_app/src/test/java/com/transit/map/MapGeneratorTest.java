package com.transit.map;

import com.transit.settings.Settings;
import com.transit.model.BusLine;
import com.transit.model.CityMap;
import com.transit.model.Edge;
import com.transit.model.Node;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.IntFunction;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Chaque test est joué pour les deux dispositions de routes : organique et damier. */
class MapGeneratorTest {

    private static final Settings.City DEFAULT_CITY = Settings.defaults().city();
    private static final long SEED = Settings.defaults().seed();

    private static Settings.City city(Settings.RoadLayoutMode mode) {
        return new Settings.City(DEFAULT_CITY.width(), DEFAULT_CITY.height(),
                DEFAULT_CITY.intersectionSpacing(), DEFAULT_CITY.busLines(), mode);
    }

    private static CityMap generate(Settings.RoadLayoutMode mode) {
        return MapGenerator.generate(city(mode), SEED);
    }

    @Test
    void sameSeedGivesSameCity() {
        for (Settings.RoadLayoutMode mode : Settings.RoadLayoutMode.values()) {
            CityMap map = generate(mode);
            CityMap again = generate(mode);
            assertEquals(map.nodes(), again.nodes(), mode.name());
            assertEquals(map.edges(), again.edges(), mode.name());
            assertEquals(map.busLines(), again.busLines(), mode.name());
        }
    }

    @Test
    void nodesStayInsideTheMap() {
        for (Settings.RoadLayoutMode mode : Settings.RoadLayoutMode.values()) {
            CityMap map = generate(mode);
            for (Node n : map.nodes()) {
                assertTrue(n.x() >= 0 && n.x() <= map.width() && n.y() >= 0 && n.y() <= map.height(),
                        mode + " : " + n);
            }
        }
    }

    @Test
    void intersectionsRespectMinimumSpacing() {
        for (Settings.RoadLayoutMode mode : Settings.RoadLayoutMode.values()) {
            CityMap map = generate(mode);
            // Le damier décale chaque intersection d'au plus GRID_JITTER_SHARE de l'intervalle, sur chaque axe.
            double minimum = mode == Settings.RoadLayoutMode.DAMIER
                    ? DEFAULT_CITY.intersectionSpacing() * (1 - 2 * RoadLayout.GRID_JITTER_SHARE) - 1e-9
                    : DEFAULT_CITY.intersectionSpacing();
            List<Integer> ids = map.intersectionIds();
            for (int i = 0; i < ids.size(); i++) {
                for (int j = i + 1; j < ids.size(); j++) {
                    assertTrue(map.node(ids.get(i)).distanceTo(map.node(ids.get(j))) >= minimum, mode.name());
                }
            }
        }
    }

    @Test
    void graphIsConnected() {
        for (Settings.RoadLayoutMode mode : Settings.RoadLayoutMode.values()) {
            CityMap map = generate(mode);
            assertEquals(map.nodeCount(), reachableFrom(0, id -> map.neighbors(id)).size(), mode.name());
        }
    }

    @Test
    void roadsNeverCrossOutsideIntersections() {
        for (Settings.RoadLayoutMode mode : Settings.RoadLayoutMode.values()) {
            CityMap map = generate(mode);
            List<Edge> edges = map.edges();
            for (int i = 0; i < edges.size(); i++) {
                for (int j = i + 1; j < edges.size(); j++) {
                    Edge e = edges.get(i), f = edges.get(j);
                    boolean shareNode = e.a() == f.a() || e.a() == f.b() || e.b() == f.a() || e.b() == f.b();
                    if (!shareNode) {
                        assertFalse(properlyIntersect(map, e, f), mode + " : " + e + " crosses " + f);
                    }
                }
            }
        }
    }

    @Test
    void segmentsHaveRoughlyUniformLength() {
        for (Settings.RoadLayoutMode mode : Settings.RoadLayoutMode.values()) {
            CityMap map = generate(mode);
            for (Edge e : map.edges()) {
                double length = map.node(e.a()).distanceTo(map.node(e.b()));
                assertTrue(length <= MapGenerator.SEGMENT_LENGTH * 1.5, mode + " : " + e + " is " + length + " px long");
            }
        }
    }

    @Test
    void busLinesAreLongAndStartAndEndAtIntersections() {
        for (Settings.RoadLayoutMode mode : Settings.RoadLayoutMode.values()) {
            CityMap map = generate(mode);
            if (mode == Settings.RoadLayoutMode.ORGANIQUE) {
                assertEquals(DEFAULT_CITY.busLines(), map.busLines().size());
            } else {   // le générateur peut placer moins de lignes que demandé
                assertTrue(map.busLines().size() >= 1 && map.busLines().size() <= DEFAULT_CITY.busLines(),
                        mode + " : " + map.busLines().size() + " lignes");
            }
            for (BusLine line : map.busLines()) {
                Node first = map.node(line.nodeIds().getFirst());
                Node last = map.node(line.nodeIds().getLast());
                assertEquals(Node.Type.INTERSECTION, first.type(), mode.name());
                assertEquals(Node.Type.INTERSECTION, last.type(), mode.name());
                assertTrue(first.distanceTo(last)
                        >= BusLinePlanner.MIN_SPAN_OF_DIAGONAL * Math.hypot(map.width(), map.height()), mode.name());
            }
        }
    }

    @Test
    void everyLineIsReachableThroughTransfers() {
        for (Settings.RoadLayoutMode mode : Settings.RoadLayoutMode.values()) {
            CityMap map = generate(mode);
            Map<Integer, Set<Integer>> transfers = new HashMap<>();
            for (BusLine line : map.busLines()) {
                transfers.put(line.number(), new HashSet<>());
            }
            for (int id : map.intersectionIds()) {
                for (int a : map.linesAt(id)) {
                    transfers.get(a).addAll(map.linesAt(id));
                }
            }
            int firstLine = map.busLines().getFirst().number();
            Set<Integer> reachable = reachableFrom(firstLine,
                    line -> transfers.get(line).stream().mapToInt(Integer::intValue).toArray());
            assertEquals(transfers.keySet(), reachable, mode.name());
        }
    }

    // ------------------------------------------------------------------ outils

    private static Set<Integer> reachableFrom(int start, IntFunction<int[]> next) {
        Set<Integer> seen = new HashSet<>(List.of(start));
        Deque<Integer> todo = new ArrayDeque<>(List.of(start));
        while (!todo.isEmpty()) {
            for (int n : next.apply(todo.poll())) {
                if (seen.add(n)) {
                    todo.add(n);
                }
            }
        }
        return seen;
    }

    private static boolean properlyIntersect(CityMap map, Edge e, Edge f) {
        Node p1 = map.node(e.a()), p2 = map.node(e.b()), q1 = map.node(f.a()), q2 = map.node(f.b());
        double d1 = cross(q1, q2, p1), d2 = cross(q1, q2, p2), d3 = cross(p1, p2, q1), d4 = cross(p1, p2, q2);
        return d1 * d2 < 0 && d3 * d4 < 0;
    }

    private static double cross(Node o, Node a, Node b) {
        return (a.x() - o.x()) * (b.y() - o.y()) - (a.y() - o.y()) * (b.x() - o.x());
    }
}
