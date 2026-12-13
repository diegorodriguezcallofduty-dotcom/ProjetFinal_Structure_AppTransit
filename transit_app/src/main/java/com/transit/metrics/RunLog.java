package com.transit.metrics;

import com.transit.engine.Snapshot;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;

/**
 * Enregistre un résumé d'une séance de simulation dans la table run_stats de transit.db.
 * Utilisée seulement sur un clic de l'utilisateur, jamais dans la boucle de simulation.
 */
public final class RunLog {

    private static final String CREATE_TABLE = """
            CREATE TABLE IF NOT EXISTS run_stats (
                id                INTEGER PRIMARY KEY AUTOINCREMENT,
                saved_at          TEXT    NOT NULL,
                seed              INTEGER NOT NULL,
                simulated_minutes INTEGER NOT NULL,
                delivered         INTEGER NOT NULL,
                average_wait      REAL    NOT NULL,
                revenue_cents     INTEGER NOT NULL
            )""";

    private static final String INSERT = """
            INSERT INTO run_stats
                (saved_at, seed, simulated_minutes, delivered, average_wait, revenue_cents)
            VALUES (?, ?, ?, ?, ?, ?)""";

    private RunLog() { }

    /** Enregistre un résumé de la séance dans la table run_stats (créée au besoin). */
    public static void save(Path dbFile, long seed, Snapshot snapshot) {
        Snapshot.Stats stats = snapshot.stats();
        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:" + dbFile)) {
            try (Statement st = conn.createStatement()) {
                st.execute(CREATE_TABLE);
            }
            try (PreparedStatement ps = conn.prepareStatement(INSERT)) {
                ps.setString(1, LocalDateTime.now().toString());
                ps.setLong(2, seed);
                ps.setLong(3, snapshot.simulatedMinutes());
                ps.setLong(4, stats.delivered());
                ps.setDouble(5, stats.averageWaitMinutes());
                ps.setLong(6, stats.busRevenueCents() + stats.uberRevenueCents());
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Échec de l'enregistrement de la séance", e);
        }
    }
}
