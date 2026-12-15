package com.transit.trip;

import com.transit.model.TestMaps;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ServiceAreaTest {

    @Test
    void distancesOnTheStreetMap() {
        int[] d = ServiceArea.distancesFrom(TestMaps.street(), 0);

        assertEquals(0, d[0]);
        assertEquals(1, d[1]);
        assertEquals(2, d[2]);
        assertEquals(3, d[3]);
        assertEquals(3, d[4]);
    }

    @Test
    void zeroMinutesKeepsOnlyTheStartingStop() {
        ServiceArea area = ServiceArea.around(TestMaps.street(), 0);

        assertEquals(1, area.intersections().size());
    }

}