package com.transit.engine;

import com.transit.agent.Customer;
import com.transit.agent.Uber;
import com.transit.model.CityMap;
import com.transit.model.Node;
import com.transit.trip.UberRide;

import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Set;

public final class Dispatcher {
    
    private static final int K_NEAREST = 10;

    private record Pairing(Uber uber, Customer customer, double distance) {}

    private final CityMap map;

    public Dispatcher(CityMap map) {
        this.map = map;
    }

    public void dispatch(List<Uber> ubers, List<Customer> customers) {
        List<Customer> waitingCustomers = customers.stream()
        .filter(customer -> customer.state() == Customer.State.WAITING && customer.currentRide() instanceof UberRide)
        .toList();

        if (waitingCustomers.isEmpty()) {
            return;
        }

        PriorityQueue<Pairing> queue = new PriorityQueue<>(Comparator.comparingDouble(Pairing::distance));

        for (Uber uber : ubers) {
            if (!uber.isFree()) {
                continue;
            }
            Node uberNode = map.node(uber.targetNode());
            waitingCustomers.stream()
                .map(customer -> new Pairing(uber, customer, uberNode.distanceTo(map.node(customer.currentRide().from()))))
                .sorted(Comparator.comparingDouble(Pairing::distance))
                .limit(K_NEAREST)
                .forEach(queue::offer);
        }

        Set<Uber> assignedUbers = new HashSet<>();
        Set<Customer> assignedCustomers = new HashSet<>();

        while (!queue.isEmpty()) {
            Pairing pairing = queue.poll();
            if (assignedUbers.contains(pairing.uber()) || assignedCustomers.contains(pairing.customer())) {
                continue;
            }
            if (pairing.customer().tryClaim()) {
                assignedUbers.add(pairing.uber());
                assignedCustomers.add(pairing.customer());
                pairing.uber().assign(pairing.customer());
            }
        }
    }

}