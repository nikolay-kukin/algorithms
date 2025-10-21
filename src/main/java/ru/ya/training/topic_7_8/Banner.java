package ru.ya.training.topic_7_8;

/*
* I. Транспарант
* */

import java.util.*;
import java.io.*;

public class Banner {
    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        String[] first = br.readLine().split(" ");
        int n = Integer.parseInt(first[0]);
        long d = Long.parseLong(first[1]);

        long[][] points = new long[n][2];
        Set<String> pointSet = new HashSet<>();
        for (int i = 0; i < n; i++) {
            String[] parts = br.readLine().split(" ");
            long x = Long.parseLong(parts[0]);
            long y = Long.parseLong(parts[1]);
            points[i][0] = x;
            points[i][1] = y;
            pointSet.add(x + "," + y);
        }

        List<long[]> deltas = new ArrayList<>();
        // Генерация всех (dx, dy) с целыми координатами: dx^2 + dy^2 = d
        for (long dx = 0; dx * dx <= d; dx++) {
            long dy2 = d - dx*dx;
            long dy = (long)Math.sqrt(dy2);
            if (dy*dy == dy2) {
                // Берём только dx>0 или dx=0 и dy>0, чтобы учесть каждую пару один раз
                if (dx > 0) {
                    deltas.add(new long[]{dx, dy});
                    if (dy != 0) deltas.add(new long[]{dx, -dy});
                } else if (dx == 0 && dy > 0) {
                    deltas.add(new long[]{dx, dy});
                }
            }
        }

        long count = 0;
        for (long[] p : points) {
            for (long[] delta : deltas) {
                long nx = p[0] + delta[0];
                long ny = p[1] + delta[1];
                if (pointSet.contains(nx + "," + ny)) count++;
            }
        }

        System.out.println(count);
    }
}

