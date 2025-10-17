package ru.ya.training.topic_5_6;

/*
* F. Предок
* */

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Ancestor {
    static List<Integer>[] g;
    static int[] tin, tout;
    static int timer = 0;

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt();

        g = new ArrayList[n + 1];
        for (int i = 1; i <= n; i++) g[i] = new ArrayList<>();

        int root = -1;
        for (int i = 1; i <= n; i++) {
            int p = sc.nextInt();
            if (p == 0) root = i;
            else g[p].add(i);
        }

        tin = new int[n + 1];
        tout = new int[n + 1];

        dfs(root);

        int m = sc.nextInt();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < m; i++) {
            int a = sc.nextInt();
            int b = sc.nextInt();
            if (isAncestor(a, b)) sb.append("1\n");
            else sb.append("0\n");
        }
        System.out.print(sb);
    }

    static void dfs(int v) {
        tin[v] = ++timer;
        for (int u : g[v]) dfs(u);
        tout[v] = ++timer;
    }

    static boolean isAncestor(int a, int b) {
        return tin[a] <= tin[b] && tout[a] >= tout[b];
    }
}
