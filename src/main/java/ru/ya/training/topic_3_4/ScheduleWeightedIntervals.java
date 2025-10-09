package ru.ya.training.topic_3_4;

import java.util.*;

public class ScheduleWeightedIntervals {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int N = sc.nextInt(); // количество интервалов

        double[] start = new double[N];  // Начало интервала N
        double[] end = new double[N];    // Конец интервала N
        double[] weight = new double[N]; // Вес интервала N

        for (int i = 0; i < N; i++) {
            start[i] = sc.nextDouble();
            end[i] = sc.nextDouble();
            weight[i] = sc.nextDouble();
        }

        Integer[] idx = new Integer[N]; // Массив индексов для сортировки интервалов по правому концу
        for (int i = 0; i < N; i++) {
            idx[i] = i;
        }

        // Сортируем интервалы по правому концу
        // comparingDouble возвращает компаратор, который сортирует индексы по значениям end[i]
        Arrays.sort(idx, Comparator.comparingDouble(i -> end[i]));

        // dp[k] — максимальный вес для первых k+1 интервалов в отсортированном порядке
        double[] dp = new double[N];
        double maxTotal = 0; // глобальный максимум

        // Проходим по всем интервалам в порядке возрастания конца
        for (int k = 0; k < N; k++) {
            int i = idx[k]; // текущий интервал
            double includeWeight = weight[i]; // Начинаем с включения веса текущего интервала

            // Находим последний совместимый интервал, который не пересекается с текущим
            int j = binarySearchLastCompatible(idx, end, start[i], k);

            if (j != -1) {
                includeWeight += dp[j]; // Если нашли совместимый интервал, добавляем его dp
            }

            // dp[k] — максимум между включением текущего интервала и dp предыдущего интервала
            dp[k] = Math.max(includeWeight, k > 0 ? dp[k - 1] : 0);

            maxTotal = Math.max(maxTotal, dp[k]); // Обновляем глобальный максимум
        }

        System.out.printf("%.10f\n", maxTotal); // Выводим результат с высокой точностью
    }

    /*
     * Функция бинарного поиска последнего совместимого интервала
     * в отсортированном по правому концу массиве idx[0..upTo-1]
     * Возвращает индекс последнего интервала j, у которого end[j] <= start_i
     */
    static int binarySearchLastCompatible(Integer[] idx, double[] end, double start_i, int upTo) {
        int l = 0;
        int r = upTo - 1;
        int ans = -1; // если нет совместимого интервала, вернем -1

        while (l <= r) {
            int mid = (l + r) / 2;
            if (end[idx[mid]] <= start_i) {
                ans = mid;   // нашли кандидат
                l = mid + 1; // ищем, есть ли еще более правый совместимый интервал
            } else {
                r = mid - 1;
            }
        }

        return ans;
    }
}
