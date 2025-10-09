package ru.ya.training.topic_3_4;

import java.util.*;

public class ChainInTable {
    static int n, m;
    static int[][] a;  // матрица чисел
    static int[][] dp; // dp[i][j] — длина наибольшей цепочки, начинающейся в клетке (i, j)

    // Возможные направления движения (по сторонам клетки)
    static final int[][] DIRS = {
            {-1, 0}, // вверх
            {1, 0},  // вниз
            {0, -1}, // влево
            {0, 1}   // вправо
    };

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        n = sc.nextInt();
        m = sc.nextInt();

        a = new int[n][m];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < m; j++) {
                a[i][j] = sc.nextInt();
            }
        }

        dp = new int[n][m]; // Инициализируем массив dp
        for (int i = 0; i < n; i++) {
            Arrays.fill(dp[i], 1); // минимальная длина цепочки = 1 (сама клетка)
        }

        // Определяем максимальное значение в таблице
        int maxVal = 0;
        for (int[] row : a) {
            for (int val : row) {
                maxVal = Math.max(maxVal, val);
            }
        }

        // Создаем "корзины" для каждой возможной величины
        // buckets[val] хранит список всех клеток с числом = val
        List<int[]>[] buckets = new ArrayList[maxVal + 2]; // +2 чтобы не выйти за пределы при val+1
        for (int i = 0; i < buckets.length; i++) {
            buckets[i] = new ArrayList<>();
        }

        // Распределяем клетки по их значениям
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < m; j++) {
                buckets[a[i][j]].add(new int[]{i, j});
            }
        }

        int maxChain = 1; // результат — максимальная длина цепочки

        // Идем по значениям по возрастанию
        for (int val = 1; val <= maxVal; val++) {
            for (int[] cell : buckets[val]) {
                int x = cell[0];
                int y = cell[1];

                // Проверяем соседей клетки
                for (int[] d : DIRS) {
                    int nx = x + d[0];
                    int ny = y + d[1];

                    // Пропускаем клетки за границами таблицы
                    if (nx < 0 || ny < 0 || nx >= n || ny >= m) {
                        continue;
                    }

                    // Если соседняя клетка имеет число на 1 больше — можем продолжить цепочку
                    if (a[nx][ny] == val + 1) {
                        dp[nx][ny] = Math.max(dp[nx][ny], dp[x][y] + 1); // Обновляем dp для соседа
                        maxChain = Math.max(maxChain, dp[nx][ny]); // Обновляем глобальный максимум
                    }
                }
            }
        }

        System.out.println(maxChain);
    }
}