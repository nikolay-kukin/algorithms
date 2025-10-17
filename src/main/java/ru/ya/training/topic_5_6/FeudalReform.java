package ru.ya.training.topic_5_6;

/*
* E. Феодальная реформа
* */

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class FeudalReform {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt();

        List<Integer>[] children = new ArrayList[n];
        for (int i = 0; i < n; i++) children[i] = new ArrayList<>();

        for (int i = 1; i < n; i++) {
            int p = sc.nextInt();
            children[p].add(i);
        }

        long[] a = new long[n];
        for (int i = 0; i < n; i++) a[i] = sc.nextLong();

        // Получим порядок вершин: сначала обычный стекный обход (preorder), затем развернём -> postorder
        int[] stack = new int[n];
        int sp = 0;
        stack[sp++] = 0;
        int orderSize = 0;
        int[] order = new int[n];

        while (sp > 0) {
            int v = stack[--sp];
            order[orderSize++] = v;
            // push children
            for (int child : children[v]) {
                stack[sp++] = child;
            }
        }

        // теперь order[0..orderSize-1] — preorder, обратим его для получения postorder
        long[] pos = new long[n];
        long[] neg = new long[n];

        for (int idx = orderSize - 1; idx >= 0; idx--) {
            int v = order[idx];
            long sumPos = 0L;
            long sumNeg = 0L;
            for (int ch : children[v]) {
                sumPos += pos[ch];
                sumNeg += neg[ch];
            }
            long cur = a[v] + sumPos - sumNeg;
            if (cur > 0) {
                sumNeg += cur;
            } else if (cur < 0) {
                sumPos += -cur;
            }
            pos[v] = sumPos;
            neg[v] = sumNeg;
        }

        // ответ — суммарное количество +1 и -1
        System.out.println(pos[0] + neg[0]);
    }
}
