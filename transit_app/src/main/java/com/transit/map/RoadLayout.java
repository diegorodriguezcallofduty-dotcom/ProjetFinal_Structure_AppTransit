package com.transit.map;

import com.transit.model.Edge;
import com.transit.settings.Settings;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.Random;

/**
 * Les intersections et les routes qui les relient, avant le découpage en tronçons.
 *
 * @param intersections positions des intersections ; l'indice d'une intersection est son identifiant
 * @param roads         routes non orientées entre indices d'intersections
 */
record RoadLayout(List<Point> intersections, List<Edge> roads) {

    /** Aucune intersection plus près que ça du bord de la carte. */
    static final double MARGIN = 150;
    /** Points tirés au hasard par l'échantillonneur ; assez pour remplir même la ville la plus dense permise. */
    static final int SAMPLING_ATTEMPTS = 30_000;
    /**
     * Décalage maximal d'une intersection du damier, en part de l'intervalle, sur chaque axe.
     * Bien plus petit que 0,5 : deux voisines restent à au moins 0,7 intervalle l'une de l'autre,
     * donc deux routes ne se croisent jamais.
     */
    static final double GRID_JITTER_SHARE = 0.15;
    /** Part des routes du damier qu'on essaie de retirer (seulement si la ville reste d'un seul morceau). */
    static final double GRID_REMOVAL_SHARE = 0.1;

    record Point(double x, double y) {
        double distanceTo(Point o) {
            return Math.hypot(x - o.x, y - o.y);
        }
    }

    // FAIT Q15 (★★★) : second mode de génération : une ville en damier (tableau 2D) — voir docs/QUESTIONS.md
    /** Choisit la disposition des routes d'après {@code city.roadLayout()}. */
    static RoadLayout generate(Settings.City city, Random rng) {
        return switch (city.roadLayout()) {
            case ORGANIQUE -> organic(city, rng);
            case DAMIER -> grid(city, rng);
        };
    }

    /** Intersections au hasard (échantillonnage de Poisson), reliées par le graphe de Gabriel. */
    private static RoadLayout organic(Settings.City city, Random rng) {
        List<Point> intersections = sampleIntersections(city, rng);
        return new RoadLayout(intersections, gabrielGraph(intersections));
    }

    /**
     * Ville en damier : les intersections sont sur une grille de colonnes × rangées, à intervalles
     * réguliers ({@code city.intersectionSpacing()}), dans la zone utile de la carte. Chacune est décalée
     * de quelques pixels au hasard, puis reliée à sa voisine de droite et à sa voisine du dessous.
     *
     * <p>L'indice d'une intersection est {@code rangée * colonnes + colonne}.
     */
    static RoadLayout grid(Settings.City city, Random rng) {
        double spacing = city.intersectionSpacing();
        int columns = (int) ((city.width() - 2 * MARGIN) / spacing) + 1;
        int rows = (int) ((city.height() - 2 * MARGIN) / spacing) + 1;

        int[][] index = new int[rows][columns];   // (rangée, colonne) -> indice de l'intersection
        List<Point> intersections = new ArrayList<>();
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < columns; c++) {
                double x = MARGIN + c * spacing + jitter(rng, spacing);
                double y = MARGIN + r * spacing + jitter(rng, spacing);
                index[r][c] = intersections.size();
                intersections.add(new Point(
                        clamp(x, MARGIN, city.width() - MARGIN),
                        clamp(y, MARGIN, city.height() - MARGIN)));
            }
        }

        List<Edge> roads = new ArrayList<>();
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < columns; c++) {
                if (c + 1 < columns) {
                    roads.add(new Edge(index[r][c], index[r][c + 1]));   // voisine de droite
                }
                if (r + 1 < rows) {
                    roads.add(new Edge(index[r][c], index[r + 1][c]));   // voisine du dessous
                }
            }
        }
        removeSomeRoads(roads, intersections.size(), rng);
        return new RoadLayout(intersections, roads);
    }

    private static double jitter(Random rng, double spacing) {
        return (rng.nextDouble() * 2 - 1) * spacing * GRID_JITTER_SHARE;
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    /** Retire quelques routes au hasard, mais jamais une route dont le retrait couperait la ville en deux. */
    private static void removeSomeRoads(List<Edge> roads, int nodeCount, Random rng) {
        List<Edge> candidates = new ArrayList<>(roads);
        Collections.shuffle(candidates, rng);
        int toRemove = (int) (roads.size() * GRID_REMOVAL_SHARE);
        for (Edge candidate : candidates) {
            if (toRemove == 0) {
                break;
            }
            roads.remove(candidate);
            if (isConnected(roads, nodeCount)) {
                toRemove--;
            } else {
                roads.add(candidate);   // cette route était nécessaire : on la remet
            }
        }
    }

    /** Parcours en largeur depuis l'intersection 0 : toutes les intersections sont-elles atteintes ? */
    private static boolean isConnected(List<Edge> roads, int nodeCount) {
        if (nodeCount == 0) {
            return true;
        }
        List<List<Integer>> neighbors = new ArrayList<>();
        for (int i = 0; i < nodeCount; i++) {
            neighbors.add(new ArrayList<>());
        }
        for (Edge e : roads) {
            neighbors.get(e.a()).add(e.b());
            neighbors.get(e.b()).add(e.a());
        }
        boolean[] seen = new boolean[nodeCount];
        Deque<Integer> queue = new ArrayDeque<>();
        queue.add(0);
        seen[0] = true;
        int reached = 1;
        while (!queue.isEmpty()) {
            for (int next : neighbors.get(queue.poll())) {
                if (!seen[next]) {
                    seen[next] = true;
                    reached++;
                    queue.add(next);
                }
            }
        }
        return reached == nodeCount;
    }

    /**
     * Échantillonnage de Poisson par « lancer de fléchettes » : on garde un point au hasard seulement s'il est loin de tous les autres.
     */
    static List<Point> sampleIntersections(Settings.City city, Random rng) {
        List<Point> points = new ArrayList<>();
        double minX = MARGIN, maxX = city.width() - MARGIN;
        double minY = MARGIN, maxY = city.height() - MARGIN;
        for (int attempt = 0; attempt < SAMPLING_ATTEMPTS; attempt++) {
            Point candidate = new Point(minX + rng.nextDouble() * (maxX - minX), minY + rng.nextDouble() * (maxY - minY));
            if (points.stream().allMatch(p -> p.distanceTo(candidate) >= city.intersectionSpacing())) {
                points.add(candidate);
            }
        }
        return points;
    }

    /**
     * La route (i, j) existe si et seulement si aucun autre point n'est dans le cercle de diamètre [i, j].
     * Le résultat est planaire et contient l'arbre couvrant minimal, donc il est connexe.
     */
    static List<Edge> gabrielGraph(List<Point> points) {
        List<Edge> roads = new ArrayList<>();
        for (int i = 0; i < points.size(); i++) {
            for (int j = i + 1; j < points.size(); j++) {
                if (circleIsEmpty(points, i, j)) {
                    roads.add(new Edge(i, j));
                }
            }
        }
        return roads;
    }

    /** Test de Gabriel : aucun autre point dans le cercle de diamètre [i, j]. */
    private static boolean circleIsEmpty(List<Point> points, int i, int j) {
        Point p = points.get(i), q = points.get(j);
        Point center = new Point((p.x() + q.x()) / 2, (p.y() + q.y()) / 2);
        double radius = p.distanceTo(q) / 2;
        for (int k = 0; k < points.size(); k++) {
            if (k != i && k != j && points.get(k).distanceTo(center) < radius) {
                return false;
            }
        }
        return true;
    }
}
