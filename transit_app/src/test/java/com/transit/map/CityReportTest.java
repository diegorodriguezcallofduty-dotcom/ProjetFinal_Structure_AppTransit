package com.transit.map;

import com.transit.model.BusLine;
import com.transit.model.CityMap;
import com.transit.model.TestMaps;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CityReportTest {

    private static void saveMap(Path db, CityMap map) throws Exception {
        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:" + db)) {
            MapStore.save(conn, map, "test");
        }
    }

    @Test
    void crossLinesHaveThreeAndFourStops(@TempDir Path dir) throws Exception {
        Path db = dir.resolve("transit.db");
        saveMap(db, TestMaps.cross());

        Map<Integer, Integer> stops = new HashMap<>();
        CityReport.stopsPerLine(db).forEach(l -> stops.put(l.line(), l.stops()));

        assertEquals(Map.of(5, 3, 7, 4), stops);   // le point de route 1 n'est pas un arrêt
        assertEquals(7, CityReport.stopsPerLine(db).getFirst().line());   // trié : la plus fournie d'abord
    }

    @Test
    void longestLineBreaksTiesByLineNumber(@TempDir Path dir) throws Exception {
        Path db = dir.resolve("transit.db");
        saveMap(db, TestMaps.cross());   // les deux lignes ont 4 nœuds

        assertEquals(new CityReport.LineLength(5, 4), CityReport.longestLine(db).orElseThrow());
    }

    @Test
    void sqlStopCountsMatchTheJavaCountOnTheDefaultCity(@TempDir Path dir) throws Exception {
        Path db = dir.resolve("transit.db");
        CityMap map = TestMaps.defaultCity();
        saveMap(db, map);

        List<CityReport.LineStops> fromSql = CityReport.stopsPerLine(db);

        assertEquals(map.busLines().size(), fromSql.size());
        for (CityReport.LineStops row : fromSql) {
            BusLine line = map.busLines().stream()
                    .filter(l -> l.number() == row.line()).findFirst().orElseThrow();
            assertEquals(line.nodeIds().stream().filter(map::isStop).count(), row.stops());
        }
    }
}
