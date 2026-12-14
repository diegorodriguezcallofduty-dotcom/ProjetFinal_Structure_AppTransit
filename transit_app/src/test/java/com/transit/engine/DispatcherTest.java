package com.transit.engine;

import com.transit.agent.BusStops;
import com.transit.agent.Customer;
import com.transit.agent.Uber;
import com.transit.agent.UberRequests;
import com.transit.metrics.Metrics;
import com.transit.model.CityMap;
import com.transit.model.Edge;
import com.transit.model.Node;
import com.transit.settings.Settings;
import com.transit.trip.Fares;
import com.transit.trip.UberRide;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DispatcherTest {


    @Test
    void greedyGlobalPairingBeatsIndividualNearestChoice() {
        List<Node> nodes = List.of(
            new Node(0, 0, 0, Node.Type.INTERSECTION),
            new Node(1, 12, 0, Node.Type.INTERSECTION),
            new Node(2, 22, 0, Node.Type.INTERSECTION),
            new Node(3, 25, 0, Node.Type.INTERSECTION)
        );
        List<Edge> edges = List.of(
            new Edge(0, 1),
            new Edge(1, 2),
            new Edge(2, 3)
        );
        CityMap map = new CityMap(100, 100, nodes, edges, List.of());

        Settings settings = Settings.defaults();
        BusStops stops = new BusStops();
        Metrics metrics = new Metrics();
        Fares fares = Fares.of(settings.fares());
        UberRequests requests = new UberRequests(settings.fleet().uberDispatch());

        Customer customer1 = new Customer(1, List.of(new UberRide(0, 1)), 0L, stops, metrics, fares);
        Customer customer2 = new Customer(2, List.of(new UberRide(2, 3)), 0L, stops, metrics, fares);

        Uber uber1 = new Uber("Uber-1", map, 1, new Random(1), requests);
        Uber uber2 = new Uber("Uber-2", map, 3, new Random(2), requests);

        double individualTotal = nodes.get(1).distanceTo(nodes.get(2)) + nodes.get(3).distanceTo(nodes.get(0));

        Dispatcher dispatcher = new Dispatcher(map);
        dispatcher.dispatch(List.of(uber1, uber2), List.of(customer1, customer2));

        assertFalse(uber1.isFree());
        assertFalse(uber2.isFree());
        assertEquals(Customer.State.ASSIGNED, customer1.state());
        assertEquals(Customer.State.ASSIGNED, customer2.state());

        int pickupNodeUber1 = -1;
        int pickupNodeUber2 = -1;
        for (long tick = 1; tick <= 200 && (pickupNodeUber1 == -1 || pickupNodeUber2 == -1); tick++) {
            uber1.update(tick);
            uber2.update(tick);

            if (pickupNodeUber1 == -1 && customer1.state() == Customer.State.IN_TRANSIT) {
                pickupNodeUber1 = uber1.currentNode();
            }

            if (pickupNodeUber2 == -1 && customer2.state() == Customer.State.IN_TRANSIT) {
                pickupNodeUber2 = uber2.currentNode();
            }
        }

        assertEquals(0, pickupNodeUber1, "Uber 1 doit prendre Client 1");
        assertEquals(2, pickupNodeUber2, "Uber 2 doit prendre Client 2");

        double greedyTotal = nodes.get(1).distanceTo(nodes.get(0)) + nodes.get(3).distanceTo(nodes.get(2));
        assertEquals(35.0, individualTotal, 1e-6);
        assertEquals(15.0, greedyTotal, 1e-6);
        assertTrue(greedyTotal < individualTotal);
    }
}