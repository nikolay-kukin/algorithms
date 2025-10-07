package ru.ya.training.topic_1_2;

import java.util.*;

public class FiveInRow {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt();
        int m = sc.nextInt();
        sc.nextLine();

        char[][] board = new char[n][m];
        for (int i = 0; i < n; i++) {
            board[i] = sc.nextLine().trim().toCharArray();
        }

        int[][] dirs = {
                {0, 1},   // вправо →
                {1, 0},   // вниз ↓
                {1, 1},   // диагональ ↘
                {1, -1}   // диагональ ↙
        };

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < m; j++) {
                char c = board[i][j];
                if (c == '.' ) continue;

                for (int[] d : dirs) {
                    int dx = d[0], dy = d[1];
                    int count = 1;

                    // Проверяем 4 следующие клетки
                    for (int k = 1; k < 5; k++) {
                        int x = i + dx * k;
                        int y = j + dy * k;

                        if (x < 0 || x >= n || y < 0 || y >= m) break;
                        if (board[x][y] != c) break;
                        count++;
                    }

                    if (count >= 5) {
                        System.out.println("Yes");
                        return;
                    }
                }
            }
        }

        System.out.println("No");
    }
}

// =================================================================
// альтернативная версия тоже O(mn) но сложнее и хуже воспринимается
// =================================================================
//public class FiveInRowOptimized {
//    public static void main(String[] args) {
//        Scanner sc = new Scanner(System.in);
//        int n = sc.nextInt();
//        int m = sc.nextInt();
//        sc.nextLine();
//
//        char[][] a = new char[n][m];
//        for (int i = 0; i < n; i++) {
//            a[i] = sc.nextLine().trim().toCharArray();
//        }
//
//        // ---- Проверка строк ----
//        for (int i = 0; i < n; i++) {
//            int cnt = 1;
//            for (int j = 1; j < m; j++) {
//                if (a[i][j] != '.' && a[i][j] == a[i][j - 1]) cnt++;
//                else cnt = 1;
//                if (cnt >= 5) {
//                    System.out.println("Yes");
//                    return;
//                }
//            }
//        }
//
//        // ---- Проверка столбцов ----
//        for (int j = 0; j < m; j++) {
//            int cnt = 1;
//            for (int i = 1; i < n; i++) {
//                if (a[i][j] != '.' && a[i][j] == a[i - 1][j]) cnt++;
//                else cnt = 1;
//                if (cnt >= 5) {
//                    System.out.println("Yes");
//                    return;
//                }
//            }
//        }
//
//        // ---- Проверка диагоналей ↘️ (i-j = const) ----
//        for (int d = -(m - 1); d <= n - 1; d++) {
//            int cnt = 1;
//            char prev = 0;
//            for (int i = 0; i < n; i++) {
//                int j = i - d;
//                if (j < 0 || j >= m) continue;
//                char c = a[i][j];
//                if (c != '.' && c == prev) cnt++;
//                else cnt = 1;
//                prev = c;
//                if (cnt >= 5) {
//                    System.out.println("Yes");
//                    return;
//                }
//            }
//        }
//
//        // ---- Проверка диагоналей ↙️ (i+j = const) ----
//        for (int s = 0; s <= n + m - 2; s++) {
//            int cnt = 1;
//            char prev = 0;
//            for (int i = 0; i < n; i++) {
//                int j = s - i;
//                if (j < 0 || j >= m) continue;
//                char c = a[i][j];
//                if (c != '.' && c == prev) cnt++;
//                else cnt = 1;
//                prev = c;
//                if (cnt >= 5) {
//                    System.out.println("Yes");
//                    return;
//                }
//            }
//        }
//
//        System.out.println("No");
//    }
//}
