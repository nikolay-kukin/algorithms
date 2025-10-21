package ru.ya.training.topic_7_8;

/*
* B. Транспортные налоги
* */

import java.io.*;
import java.util.*;

public class TransportationTaxes {

    static final long MOD = 1_000_000_001L;

    public static void main(String[] args) throws Exception {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));

        int n = readNextInt(br);

        long[] b = new long[n];
        long[] t = new long[n];
        for (int i = 0; i < n; i++) {
            StringTokenizer st = new StringTokenizer(readNextNonEmptyLine(br));
            b[i] = Long.parseLong(st.nextToken());
            t[i] = Long.parseLong(st.nextToken());
        }

        int m = readNextInt(br);
        StringBuilder out = new StringBuilder();

        for (int i = 0; i < m; i++) {
            long q = Long.parseLong(readNextNonEmptyLine(br));
            long rate = findRate(b, t, q);
            long tax = ((q % MOD) * (rate % MOD)) % MOD;
            out.append(tax).append('\n');
        }

        System.out.print(out);
    }

    // Поиск нужной ставки по мощности q.
    // Ищем наибольший индекс i, где b[i] < q.
    static long findRate(long[] b, long[] t, long q) {
        int i = upperBoundLT(b, q); // наибольший индекс, где b[i] < q
        if (i == -1) {
            // q <= b[0] → нет ни одного меньшего порога, но b[0]==0 и q>=1, значит ставка t[0]
            return t[0];
        }
        return t[i];
    }

    // Возвращает наибольший индекс i, где a[i] < key.
    // Если все элементы >= key, возвращает -1.
    static int upperBoundLT(long[] a, long key) {
        int l = 0, r = a.length - 1, ans = -1;
        while (l <= r) {
            int mid = (l + r) >>> 1;
            if (a[mid] < key) {
                ans = mid;
                l = mid + 1;
            } else {
                r = mid - 1;
            }
        }
        return ans;
    }

    // читаем следующую непустую строку
    static String readNextNonEmptyLine(BufferedReader br) throws IOException {
        String line;
        while ((line = br.readLine()) != null) {
            line = line.trim();
            if (!line.isEmpty()) return line;
        }
        throw new EOFException("Неожиданный конец ввода");
    }

    // читаем целое число
    static int readNextInt(BufferedReader br) throws IOException {
        return Integer.parseInt(readNextNonEmptyLine(br));
    }
}
