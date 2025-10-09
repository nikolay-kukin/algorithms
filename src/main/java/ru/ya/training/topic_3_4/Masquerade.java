package ru.ya.training.topic_3_4;

import java.util.*;

public class Masquerade {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int N = sc.nextInt(); // N - количество магазинов
        int L = sc.nextInt(); // L - сколько нужно ткани

        int[] P = new int[N]; // P - цена за метр, если купили меньше R метров 
        int[] R = new int[N]; // Q - цена за метр, если купили R метров или больше (скидка)
        int[] Q = new int[N]; // R - порог скидки
        int[] F = new int[N]; // F - максимум ткани, который можно купить

        for (int i = 0; i < N; i++) {
            P[i] = sc.nextInt();
            R[i] = sc.nextInt();
            Q[i] = sc.nextInt();
            F[i] = sc.nextInt();
        }

        int totalFabric = Arrays.stream(F).sum(); // Суммарное кол-во ткани в магазинах

        // Проверим, хватает ли ткани вообще
        if (totalFabric < L) {
            System.out.println(-1);
            return;
        }

        int MAX = totalFabric; // Максимально возможное количество ткани

        // dp[k] = минимальная стоимость, чтобы купить ровно k метров ткани
        int INF = 1_000_000_000; // большое число — обозначает "недостижимо"
        int[] dp = new int[MAX + 1];
        Arrays.fill(dp, INF);
        dp[0] = 0; // 0 метров ткани можно купить за 0 бурлей

        // from[i][k] — сколько ткани куплено в i-м магазине, чтобы получить dp[k]
        int[][] from = new int[N + 1][MAX + 1];
        for (int[] row : from) Arrays.fill(row, -1);

        // Перебираем магазины по одному
        for (int i = 0; i < N; i++) {
            int[] next = new int[MAX + 1];
            Arrays.fill(next, INF);

            // k — сколько ткани уже куплено до этого магазина
            for (int k = 0; k <= MAX; k++) {
                if (dp[k] == INF) continue; // если это состояние недостижимо, пропускаем

                // x — сколько ткани покупаем в текущем магазине i
                for (int x = 0; x <= F[i]; x++) {
                    // Стоимость покупки x метров в магазине i:
                    // если купили меньше R[i], то цена обычная (P[i])
                    // если купили R[i] или больше — действует скидка (Q[i])
                    int cost = (x < R[i] ? x * P[i] : x * Q[i]);

                    int nk = k + x; // новое количество ткани после покупки
                    if (nk > MAX) nk = MAX; // не выходим за предел

                    // Если нашли более дешевый вариант достичь nk метров
                    if (dp[k] + cost < next[nk]) {
                        next[nk] = dp[k] + cost;
                        from[i + 1][nk] = x; // запоминаем, сколько купили в этом магазине
                    }
                }
            }
            dp = next; // переходим к следующему магазину
        }

        // Находим минимальную стоимость среди всех вариантов, где ткани >= L
        int bestK = -1, bestCost = INF;
        for (int k = L; k <= MAX; k++) {
            if (dp[k] < bestCost) {
                bestCost = dp[k];
                bestK = k;
            }
        }

        // Если не нашли достижимое состояние — значит невозможно
        if (bestCost == INF) {
            System.out.println(-1);
            return;
        }

        // Выводим минимальную стоимость
        System.out.println(bestCost);

        // Восстанавливаем, сколько куплено в каждом магазине
        int[] buy = new int[N];
        int remaining = bestK; // начинаем с конечного состояния

        // Идём от последнего магазина к первому
        for (int i = N; i >= 1; i--) {
            int x = from[i][remaining]; // сколько купили в магазине i-1
            buy[i - 1] = (x == -1 ? 0 : x); // если ничего не записано, значит 0
            remaining -= buy[i - 1];
            if (remaining < 0) remaining = 0; // защита от выхода за границы
        }

        // Выводим, сколько ткани куплено в каждом магазине
        for (int i = 0; i < N; i++) {
            System.out.print(buy[i] + " ");
        }

        System.out.println();
    }
}