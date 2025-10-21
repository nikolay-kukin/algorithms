package ru.ya.training.topic_7_8;

/*
 * А. Рейсы между офисами
 * */

import java.io.*;
import java.util.*;

public class FlightsBetweenOffices {

    static class Event implements Comparable<Event> {
        int time;
        int office;
        boolean isArrival;

        Event(int time, int office, boolean isArrival) {
            this.time = time;
            this.office = office;
            this.isArrival = isArrival;
        }

        @Override
        public int compareTo(Event o) {
            if (this.time != o.time) {
                return Integer.compare(this.time, o.time);
            }
            if (this.isArrival != o.isArrival) {
                return this.isArrival ? -1 : 1;
            }
            return Integer.compare(this.office, o.office);
        }
    }

    static int parseTime(String s) {
        String[] p = s.split(":");
        int hh = Integer.parseInt(p[0]);
        int mm = Integer.parseInt(p[1]);
        return hh * 60 + mm;
    }

    public static void main(String[] args) throws Exception {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        String line;

        line = br.readLine();
        while (line != null && line.trim().isEmpty()) {
            line = br.readLine();
        }
        if (line == null) {
            return;
        }
        int N = Integer.parseInt(line.trim());

        List<Event> events = new ArrayList<>((N + 1) * 2);

        for (int i = 0; i < N; ) {
            line = br.readLine();
            if (line == null) break;
            line = line.trim();
            if (line.isEmpty()) continue;
            String[] parts = line.split("-");
            int dep = parseTime(parts[0]);
            int arr = parseTime(parts[1]);
            events.add(new Event(dep, 0, false));
            events.add(new Event(arr, 1, true));
            i++;
        }

        line = br.readLine();
        while (line != null && line.trim().isEmpty()) {
            line = br.readLine();
        }
        if (line == null) {
            line = "0";
        }
        int M = Integer.parseInt(line.trim());

        for (int i = 0; i < M; ) {
            line = br.readLine();
            if (line == null) break;
            line = line.trim();
            if (line.isEmpty()) continue;
            String[] parts = line.split("-");
            int dep = parseTime(parts[0]);
            int arr = parseTime(parts[1]);
            events.add(new Event(dep, 1, false));
            events.add(new Event(arr, 0, true));
            i++;
        }

        Collections.sort(events);

        int[] available = new int[2];
        int totalBuses = 0;

        for (Event e : events) {
            if (e.isArrival) {
                available[e.office]++;
            } else {
                if (available[e.office] > 0) {
                    available[e.office]--;
                } else {
                    totalBuses++;
                }
            }
        }

        System.out.println(totalBuses);
    }
}

