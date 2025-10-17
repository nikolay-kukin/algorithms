package ru.ya.training.topic_5_6;

/*
* H. Пункт выдачи*
* */

import java.util.ArrayList;
import java.util.Scanner;

public class PickupPoint {
    static int n;
    static long[] people, subTreeSum;
    static ArrayList<Integer>[] tree;
    static long total;

    static long minMaxQueue;
    static int answer;

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        n = sc.nextInt();
        people = new long[n];
        subTreeSum = new long[n];
        tree = new ArrayList[n];

        for(int i = 0; i < n; i++) {
            tree[i] = new ArrayList<>();
        }

        for(int i = 0; i < n; i++) {
            people[i] = sc.nextLong();
        }

        for(int i=0;i<n-1;i++) {
            int u = sc.nextInt()-1;
            int v = sc.nextInt()-1;
            tree[u].add(v);
            tree[v].add(u);
        }

        total = 0;
        for(long x: people) total += x;

        minMaxQueue = Long.MAX_VALUE;
        dfs(0,-1);

        System.out.println(answer+1);
    }

    static long dfs(int node, int parent) {
        subTreeSum[node] = people[node];
        long maxSub = 0;

        for(int child: tree[node]) {
            if(child == parent) continue;
            long s = dfs(child, node);
            subTreeSum[node] += s;
            maxSub = Math.max(maxSub, s);
        }

        // Очередь со стороны родителя
        long fromParent = total - subTreeSum[node];
        maxSub = Math.max(maxSub, fromParent);

        if(maxSub < minMaxQueue) {
            minMaxQueue = maxSub;
            answer = node;
        }

        return subTreeSum[node];
    }
}
