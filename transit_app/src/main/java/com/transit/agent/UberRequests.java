package com.transit.agent;

import com.transit.settings.Settings;
import com.transit.trip.UberRide;

import java.util.*;

/**
 * Les clients qui attendent un Uber pendant ce tick et que personne n'a encore réservés.
 *
 * <p>Reconstruit par le thread du moteur avant la phase parallèle des Uber, puis seulement lu. Plusieurs
 * Uber peuvent voir le même client : {@link Customer#tryClaim()} décide qui l'obtient.
 */
public final class UberRequests {

    private List<Customer> open = List.of();
    private final Settings.UberDispatch dispatch;
    private Deque<Customer> deque = new ArrayDeque<>();

    public UberRequests(){
        this(Settings.UberDispatch.NEAREST);
    }

    public UberRequests(Settings.UberDispatch dispatch){
        this.dispatch = dispatch;
    }


    // TODO Q6 (★★) : stratégie « premier arrivé, premier servi » avec une file (ArrayDeque) — voir docs/QUESTIONS.md
    public void refresh(List<Customer> customers) {
        List<Customer> requests = new ArrayList<>();
        for (Customer c : customers) {
            if (c.state() == Customer.State.WAITING && c.currentRide() instanceof UberRide) {
                requests.add(c);
            }
        }
        open = requests;

        List<Customer> sorted = new ArrayList<>(requests);
        sorted.sort(Comparator.comparingLong(Customer::waitingSince));
        Deque<Customer> fifo = new ArrayDeque<>(sorted.size());
        for (Customer c : sorted){
            fifo.addLast(c);
        }
        deque = fifo;
    }

    public List<Customer> open() {
        return open;
    }

    public Deque<Customer> deque(){
        return deque;
    }

    public Settings.UberDispatch dispatch(){
        return dispatch;
    }





}
