package ru.ya.training.topic_7_8;

/*
* G. Планирование сериала
* */

import java.util.*;
import java.io.*;

public class SeriesPlanning {
    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));

        int n = Integer.parseInt(br.readLine());
        int[] s = new int[n];
        long[] a = new long[n];

        String[] sStr = br.readLine().split(" ");
        String[] aStr = br.readLine().split(" ");

        for (int i = 0; i < n; i++) {
            s[i] = Integer.parseInt(sStr[i]);
            a[i] = Long.parseLong(aStr[i]);
        }

        // Создаем список пар (s[i], a[i])
        int[][] sa = new int[n][2];
        for (int i = 0; i < n; i++) {
            sa[i][0] = s[i];
            sa[i][1] = i; // индекс, для хранения веса отдельно
        }

        // Сортируем по s[i]
        Arrays.sort(sa, Comparator.comparingInt(x -> x[0]));

        // Создаем отсортированные массивы sSorted и aSorted
        int[] sSorted = new int[n];
        long[] aSorted = new long[n];
        for (int i = 0; i < n; i++) {
            sSorted[i] = sa[i][0];
            aSorted[i] = a[sa[i][1]];
        }

        // Вычисляем суммарный вес
        long totalWeight = 0;
        for (long w : aSorted) totalWeight += w;

        // Ищем взвешенную медиану
        long cumWeight = 0;
        int e = sSorted[0];
        for (int i = 0; i < n; i++) {
            cumWeight += aSorted[i];
            if (cumWeight * 2 >= totalWeight) {
                e = sSorted[i];
                break;
            }
        }

        // Вычисляем итоговую доплату
        long cost = 0;
        for (int i = 0; i < n; i++) {
            cost += Math.abs(e - s[i]) * a[i];
        }

        System.out.println(e + " " + cost);
    }
}
