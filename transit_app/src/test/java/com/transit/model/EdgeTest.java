package com.transit.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EdgeTest {

    @Test
    void anEdgeIsNormalizedSoThatTheSmallerNodeComesFirst() {
        Edge edge = new Edge(5, 2);
        assertEquals(2, edge.a());
        assertEquals(5, edge.b());
        assertEquals(new Edge(2, 5), edge);   // même route quel que soit l'ordre
    }

    @Test
    void anEdgeFromANodeToItselfIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> new Edge(3, 3));
    }
}
