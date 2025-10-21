package ru.ya.training.topic_7_8;

/*
* C. Очередь из кандидатов
* */

import java.io.*;
import java.util.*;

public class QueueCandidates {
    public static void main(String[] args) throws IOException {
        FastReader fr = new FastReader();
        StringBuilder out = new StringBuilder();

        int n = fr.nextInt();
        int x = fr.nextInt();

        List<Integer> a = new ArrayList<>(n + 100000);
        for (int i = 0; i < n; i++) {
            a.add(fr.nextInt());
        }

        int m = fr.nextInt();

        // prefix[i] = число подходящих среди первых i элементов (1-based)
        List<Integer> prefix = new ArrayList<>(n + m + 1);
        prefix.add(0); // prefix[0] = 0

        for (int i = 0; i < n; i++) {
            int prev = prefix.get(prefix.size() - 1);
            prefix.add(prev + (a.get(i) >= x ? 1 : 0));
        }

        int offset = 0; // сколько человек ушло из начала

        for (int i = 0; i < m; i++) {
            int type = fr.nextInt();
            if (type == 1) {
                int val = fr.nextInt();
                a.add(val);
                int prev = prefix.get(prefix.size() - 1);
                prefix.add(prev + (val >= x ? 1 : 0));
            } else if (type == 2) {
                offset++;
            } else if (type == 3) {
                int k = fr.nextInt();
                int right = offset + k + 1;
                int left = offset;
                int ans = prefix.get(right - 1) - prefix.get(left);
                out.append(ans).append('\n');
            }
        }

        System.out.print(out);
    }

    // Быстрый ввод
    static class FastReader {
        BufferedReader br;
        StringTokenizer st;

        FastReader() {
            br = new BufferedReader(new InputStreamReader(System.in));
        }

        String next() throws IOException {
            while (st == null || !st.hasMoreElements()) {
                st = new StringTokenizer(br.readLine());
            }
            return st.nextToken();
        }

        int nextInt() throws IOException {
            return Integer.parseInt(next());
        }
    }
}

