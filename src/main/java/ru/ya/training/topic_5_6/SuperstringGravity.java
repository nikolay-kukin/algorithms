package ru.ya.training.topic_5_6;

/*
 * G. Суперструнная гравитация*
 * */

import java.util.*;

public class SuperstringGravity {
    private static int upperBound(int[] arr, int x) {
        int l = 0, r = arr.length;
        while (l < r) {
            int mid = (l + r) >>> 1;

            if (arr[mid] <= x) {
                l = mid + 1;
            } else {
                r = mid;
            }
        }
        return l;
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        int n = sc.nextInt();
        int[] a = new int[n];
        for (int i = 0; i < n; i++) {
            a[i] = sc.nextInt();
        }

        int m = sc.nextInt();
        int[] b = new int[m];
        for (int i = 0; i < m; i++) {
            b[i] = sc.nextInt();
        }

        int[] sortedA = Arrays.copyOf(a, n);
        int[] sortedB = Arrays.copyOf(b, m);
        Arrays.sort(sortedA);
        Arrays.sort(sortedB);

        long[] prefA = new long[n + 1];
        for (int i = 0; i < n; i++) {
            prefA[i + 1] = prefA[i] + sortedA[i];
        }

        long[] prefB = new long[m + 1];
        for (int i = 0; i < m; i++) {
            prefB[i + 1] = prefB[i] + sortedB[i];
        }

        long S1 = 0;
        for (int i = 0; i < n; i++) {
            int x = a[i];
            int k = upperBound(sortedB, x);
            long sumLe = prefB[k];
            long sumGt = prefB[m] - sumLe;
            long sumAbs = (long) k * x - sumLe + sumGt - (long) (m - k) * x;
            S1 += (long) (i + 1) * sumAbs;
        }

        long S2 = 0;
        for (int j = 0; j < m; j++) {
            int y = b[j];
            int k = upperBound(sortedA, y);
            long sumLe = prefA[k];
            long sumGt = prefA[n] - sumLe;
            long sumAbs = (long) k * y - sumLe + sumGt - (long) (n - k) * y;
            S2 += (long) (j + 1) * sumAbs;
        }

        long ans = S1 - S2;
        System.out.println(ans);
    }
}