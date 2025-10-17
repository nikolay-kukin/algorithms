package ru.ya.training.topic_5_6;

/*
* C. Рекламное объявление
* */

import java.util.Locale;
import java.util.Scanner;

public class TheAdvertisement {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int N = sc.nextInt();
        long W = sc.nextLong();
        long H = sc.nextLong();

        long[] a = new long[N], b = new long[N];
        long minA = Long.MAX_VALUE, minB = Long.MAX_VALUE;

        for (int i = 0; i < N; i++) {
            a[i] = sc.nextLong();
            b[i] = sc.nextLong();
            if (a[i] < minA) {
                minA = a[i];
            }
            if (b[i] < minB) {
                minB = b[i];
            }
        }

        // Верхняя граница k: чтобы хотя бы одно самое узкое и низкое слово могло поместиться
        double hi = Math.min((double) W / minA, (double) H / minB);
        double lo = 0.0;

        for (int iter = 0; iter < 100; iter++) {
            double mid = (lo + hi) / 2.0;
            if (feasible(mid, N, W, H, a, b)) {
                lo = mid;
            } else {
                hi = mid;
            }
        }

        System.out.printf(Locale.US, "%.12f%n", lo);
    }

    // Проверка: можно ли разместить при масштабе k
    static boolean feasible(double k, int N, long W, long H, long[] a, long[] b) {
        if (k <= 0) return true;
        double capacity = (double) W / k; // максимальная суммарная a(i) в строке
        double sumBlines = 0.0;

        int i = 0;
        while (i < N) {
            long curB = b[i];
            double curWidth = 0.0;
            // Обрабатываем подряд идущие слова с этой же высотой curB
            while (i < N && b[i] == curB) {
                double ai = (double) a[i];
                if (ai > capacity + 1e-15) {
                    return false; // хотя бы одно слово не помещается по ширине при данном k
                }
                if (curWidth + ai <= capacity + 1e-15) {
                    curWidth += ai;
                } else {
                    // закрываем текущую строку и начинаем новую (эта новая строка уже содержит a[i])
                    sumBlines += curB;
                    curWidth = ai;
                }
                i++;
            }
            if (curWidth > 0) {
                sumBlines += curB;
            }
        }

        // Общая высота = k * sumBlines
        double totalHeight = k * sumBlines;
        return totalHeight <= (double) H + 1e-12;
    }
}
