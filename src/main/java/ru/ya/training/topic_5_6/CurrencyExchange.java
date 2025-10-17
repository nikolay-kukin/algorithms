package ru.ya.training.topic_5_6;

/*
* D. Обмен валюты
* */

import java.util.Arrays;
import java.util.Scanner;

public class CurrencyExchange {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt();
        long p = sc.nextLong();

        long[] c = new long[n];
        for (int i = 0; i < n; i++) c[i] = sc.nextLong();

        // сохраним оригинальные индексы
        long[][] arr = new long[n][2];
        for (int i = 0; i < n; i++) {
            arr[i][0] = c[i];
            arr[i][1] = i + 1;
        }

        Arrays.sort(arr, (x, y) -> Long.compare(x[0], y[0]));

        int bestI = 1, bestJ = 2;
        double bestDiff = Double.MAX_VALUE;

        int i = 0;
        for (int j = 0; j < n; j++) {
            // Двигаем i, чтобы c[i]/c[j] <= p
            while (i < n && arr[i][0] < arr[j][0] * p) i++;

            // Проверяем текущий i и предыдущий
            for (int k = i - 1; k <= i; k++) {
                if (k >= 0 && k < n && k != j) {
                    double ratio = (double) arr[k][0] / arr[j][0];
                    double diff = Math.abs(ratio - p);
                    if (diff < bestDiff) {
                        bestDiff = diff;
                        bestI = (int) arr[k][1];
                        bestJ = (int) arr[j][1];
                    }
                }
            }
        }

        System.out.println(bestI + " " + bestJ);
    }
}
