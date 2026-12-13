package com.transit.agent;

import com.transit.metrics.Metrics;
import com.transit.trip.BusRide;
import com.transit.trip.Fares;
import org.junit.jupiter.api.Test;

import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

public class AgentTest {


    BusStops busStops = new BusStops();
    Metrics metrics = new Metrics();
    Fares fares = new Fares(350, 300, 60);

    @Test
    void client_ResteWaitingSiAucunBusArrive_isWaiting(){

        Customer busCustomer = new Customer(1, List.of(new BusRide(5,0,3)),100,busStops, metrics,fares);

        assertEquals(Customer.State.WAITING, busCustomer.state());

    }

    @Test
    void client_isWaitng_isNotInTransit(){

        Customer busCustomer = new Customer(1, List.of(new BusRide(5,0,3)),100,busStops, metrics,fares);

        assertNotEquals(Customer.State.IN_TRANSIT, busCustomer.state());

    }


}
