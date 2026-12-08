package com.transit.agent;

import com.transit.metrics.Metrics;
import com.transit.model.CityMap;
import com.transit.model.TestMaps;
import com.transit.settings.Settings;
import com.transit.trip.Fares;
import com.transit.trip.UberRide;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;

class UberRequestsTest {

    private static final Fares FARES = new Fares(350, 300, 60);

    private final CityMap map = TestMaps.street();
    private final BusStops stops = new BusStops();
    private final Metrics metrics = new Metrics();

    private Customer customer(int id, int from, int to, long waitingSince) {
        return new Customer(id, List.of(new UberRide(from, to)), waitingSince, stops, metrics, FARES);
    }

    @Test
    void fifoDequeue_IsOrderedByWaitingSince_FollowsFIFO() {
        Customer c1 = customer(1, 0, 3, 10);
        Customer c2 = customer(2, 0, 3, 20);
        Customer c3 = customer(3, 0, 3, 30);

        UberRequests requests = new UberRequests(Settings.UberDispatch.FIFO);
        requests.refresh(List.of(c3, c1, c2)); // désordre volontaire

        assertEquals(List.of(1, 2, 3), requests.deque().stream().map(Customer::id).toList());
    }

    @Test
    void fifoUber_TakesTheOldestEvenIfAnotherIsCloser_OldInUberNewWaiting() {
        Customer oldFar = customer(1, 0, 3, 10);   // attend depuis longtemps, loin de l'Uber (nœud 3)
        Customer newNear = customer(2, 3, 0, 20);  // plus récent, à côté de l'Uber

        UberRequests requests = new UberRequests(Settings.UberDispatch.FIFO);
        requests.refresh(List.of(newNear, oldFar));
        Uber uber = new Uber("U", map, 3, new Random(1), requests);
        uber.update(1);

        assertEquals(Customer.State.ASSIGNED, oldFar.state());
        assertEquals(Customer.State.WAITING, newNear.state());
    }

    @Test
    void nearestUber_TakesTheClosestEvenIfAnotherIsOlder_OldWaitingNewInUber() {
        Customer oldFar = customer(1, 0, 3, 10);   // le plus ancien, à 120 px de l'Uber
        Customer newNear = customer(2, 2, 0, 20);  // plus récent, à 40 px de l'Uber (nœud 3)

        UberRequests requests = new UberRequests(Settings.UberDispatch.NEAREST);
        requests.refresh(List.of(oldFar, newNear));
        Uber uber = new Uber("U", map, 3, new Random(1), requests);
        uber.update(1);

        assertEquals(Customer.State.ASSIGNED, newNear.state());
        assertEquals(Customer.State.WAITING, oldFar.state());
    }
}