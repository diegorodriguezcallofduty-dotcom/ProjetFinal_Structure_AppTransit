package com.transit.map;

import com.transit.model.CityMap;
import com.transit.settings.Settings;
import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RoadLayoutGridTest {

    private static final Settings.City GRID = new Settings.City(
            2274, 1516, 150, 7, Settings.RoadLayoutMode.DAMIER);

    @Test
    void gridPlacesIntersectionsOnColumnsTimesRowsInsideTheMargins() {
        RoadLayout layout = RoadLayout.grid(GRID, new Random(1));

        assertEquals(14 * 9, layout.intersections().size());   // (2274 - 300) / 150 = 13 -> 14 colonnes ; 9 rangées
        for (RoadLayout.Point p : layout.intersections()) {
            assertTrue(p.x() >= RoadLayout.MARGIN && p.x() <= GRID.width() - RoadLayout.MARGIN, "x hors marge : " + p);
            assertTrue(p.y() >= RoadLayout.MARGIN && p.y() <= GRID.height() - RoadLayout.MARGIN, "y hors marge : " + p);
        }
        assertTrue(layout.roads().size() <= 9 * 13 + 14 * 8, "plus de routes que la grille complète");
    }

    @Test
    void gridCityStaysInOnePieceAndHasBusLines() {
        CityMap map = MapGenerator.generate(GRID, 42);

        boolean[] seen = new boolean[map.nodeCount()];
        Deque<Integer> queue = new ArrayDeque<>();
        queue.add(0);
        seen[0] = true;
        int reached = 1;
        while (!queue.isEmpty()) {
            for (int next : map.neighbors(queue.poll())) {
                if (!seen[next]) {
                    seen[next] = true;
                    reached++;
                    queue.add(next);
                }
            }
        }
        assertEquals(map.nodeCount(), reached);
        assertTrue(map.busLines().size() > 0, "aucune ligne de bus sur le damier");
    }

    @Test
    void sameSeedGivesTheSameGrid() {
        assertEquals(RoadLayout.grid(GRID, new Random(7)), RoadLayout.grid(GRID, new Random(7)));
    }
}
