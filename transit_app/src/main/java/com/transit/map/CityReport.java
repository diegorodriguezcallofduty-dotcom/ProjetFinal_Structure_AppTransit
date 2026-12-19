package com.transit.map;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Statistiques des lignes de bus, calculées en SQL sur transit.db.
 * Utilisée une seule fois, au démarrage, après {@link MapStore#loadOrGenerate}.
 */
public final class CityReport {

    /** Nombre d'arrêts (nœuds de type INTERSECTION) de chaque ligne, de la plus fournie à la moins fournie. */
    private static final String STOPS_PER_LINE = """
            SELECT bln.line, COUNT(*) AS stops
            FROM bus_line_nodes bln JOIN nodes n ON n.id = bln.node
            WHERE n.type = 'INTERSECTION'
            GROUP BY bln.line
            ORDER BY stops DESC, bln.line ASC""";

    /** La ligne qui traverse le plus de nœuds (le plus petit numéro en cas d'égalité). */
    private static final String LONGEST_LINE = """
            SELECT line, COUNT(*) AS nodes
            FROM bus_line_nodes
            GROUP BY line
            ORDER BY nodes DESC, line ASC
            LIMIT 1""";

    /** Une ligne de bus et son nombre d'arrêts. */
    public record LineStops(int line, int stops) {
    }

    /** Une ligne de bus et sa longueur en nombre de nœuds. */
    public record LineLength(int line, int nodes) {
    }

    private CityReport() {
    }

    /** @return le nombre d'arrêts de chaque ligne, déjà trié par la requête SQL */
    public static List<LineStops> stopsPerLine(Path dbFile) {
        List<LineStops> result = new ArrayList<>();
        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:" + dbFile);
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(STOPS_PER_LINE)) {
            while (rs.next()) {
                result.add(new LineStops(rs.getInt("line"), rs.getInt("stops")));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Cannot read line statistics from " + dbFile, e);
        }
        return result;
    }

    /** @return la ligne la plus longue, ou vide s'il n'y a aucune ligne */
    public static Optional<LineLength> longestLine(Path dbFile) {
        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:" + dbFile);
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(LONGEST_LINE)) {
            return rs.next()
                    ? Optional.of(new LineLength(rs.getInt("line"), rs.getInt("nodes")))
                    : Optional.empty();
        } catch (SQLException e) {
            throw new IllegalStateException("Cannot read line statistics from " + dbFile, e);
        }
    }
}
