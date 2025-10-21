package ru.ya.training.topic_7_8;

/*
* J. Автоспорт
* */

import java.util.*;
import java.io.*;

public class Motorsport {
    static class Model {
        int index;
        double x, y;
        double vx, vy;
        boolean alive = true;
        double finishTime;

        Model(int index, int x, int y, int vx, int vy) {
            this.index = index;
            this.x = x;
            this.y = y;
            this.vx = vx;
            this.vy = vy;
        }

        void computeFinish(double L) {
            if (vx <= 0) finishTime = Double.POSITIVE_INFINITY;
            else finishTime = (L - x) / vx;
        }

        boolean hitsWall(double W) {
            if (vy == 0) return false;
            double t0 = -y / vy;
            double tW = (W - y) / vy;
            return (t0 > 0 && t0 <= finishTime) || (tW > 0 && tW <= finishTime);
        }
    }

    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        String[] first = br.readLine().split(" ");
        int N = Integer.parseInt(first[0]);
        int L = Integer.parseInt(first[1]);
        int W = Integer.parseInt(first[2]);

        Model[] models = new Model[N];
        for (int i = 0; i < N; i++) {
            String[] parts = br.readLine().split(" ");
            int x = Integer.parseInt(parts[0]);
            int y = Integer.parseInt(parts[1]);
            int vx = Integer.parseInt(parts[2]);
            int vy = Integer.parseInt(parts[3]);
            models[i] = new Model(i + 1, x, y, vx, vy);
            models[i].computeFinish(L);
            if (models[i].hitsWall(W)) models[i].alive = false;
        }

        // Проверяем столкновения
        for (int i = 0; i < N; i++) {
            if (!models[i].alive) continue;
            for (int j = i + 1; j < N; j++) {
                if (!models[j].alive) continue;
                double dvx = models[i].vx - models[j].vx;
                double dvy = models[i].vy - models[j].vy;
                double dx = models[j].x - models[i].x;
                double dy = models[j].y - models[i].y;

                if (dvx == 0 && dvy == 0) continue; // параллельное движение
                double t;
                if (dvx != 0 && dvy != 0) {
                    double tx = dx / dvx;
                    double ty = dy / dvy;
                    if (Math.abs(tx - ty) > 1e-8) continue;
                    t = tx;
                } else if (dvx != 0) {
                    t = dx / dvx;
                    if (Math.abs(dy) > 1e-8) continue;
                } else {
                    t = dy / dvy;
                    if (Math.abs(dx) > 1e-8) continue;
                }
                if (t > 0 && t <= Math.min(models[i].finishTime, models[j].finishTime)) {
                    models[i].alive = false;
                    models[j].alive = false;
                }
            }
        }

        // Собираем победителей
        double minTime = Double.POSITIVE_INFINITY;
        for (Model m : models) {
            if (m.alive) minTime = Math.min(minTime, m.finishTime);
        }

        List<Integer> winners = new ArrayList<>();
        for (Model m : models) {
            if (m.alive && Math.abs(m.finishTime - minTime) < 1e-8) winners.add(m.index);
        }

        System.out.println(winners.size());
        for (int w : winners) System.out.print(w + " ");
    }
}
