package com.transit.trip;

import com.transit.model.CityMap;

import java.util.*;

public record ServiceArea(int center, int minutes, Set<Integer> intersections) {


    private static final int UNREACHED = -1;
    public static final int DEFAULT_MINUTES = 10;


    public static int[] distancesFrom(CityMap map, int start){
        int[] distance = new int[map.nodeCount()];
        Arrays.fill(distance, UNREACHED);

        Deque<Integer> deque = new ArrayDeque<>();

        distance[start] = 0;
        deque.addLast(start);

        while(!deque.isEmpty()){
            int node = deque.pollFirst();
            for(int next : map.neighbors(node)) {
                if(distance[next] == UNREACHED) {
                    distance[next] = distance[node] + 1;
                    deque.addLast(next);
                }
            }
        }

        return distance;
    }

    private static int busiestStop(CityMap map){
        int best = -1;
        for(int id : map.intersectionIds()) {
            if(map.isStop(id) && (best == -1 || map.linesAt(id).size() > map.linesAt(best).size())) {
            best = id;
            }

        }
        return best;
    }


    public static ServiceArea around(CityMap map, int minutes) {
        int center = busiestStop(map);
        int[] distances = distancesFrom(map, center);
        Set<Integer> reached = new TreeSet<>();
        for (int id : map.intersectionIds()) {
            if (distances[id] != UNREACHED && distances[id] <= minutes) {
                reached.add(id);
            }
        }
        return new ServiceArea(center, minutes, Set.copyOf(reached));
    }

}
