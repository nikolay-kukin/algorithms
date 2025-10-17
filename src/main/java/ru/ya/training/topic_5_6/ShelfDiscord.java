package ru.ya.training.topic_5_6;

import java.util.Scanner;

public class ShelfDiscord {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        long a = sc.nextLong();
        long b = sc.nextLong();
        long S = sc.nextLong();
        sc.close();

        long diff = a - b; // нужно, чтобы (L - b) - (L - a) = a - b
        long ans = -1;

        for (long i = 1; i * i <= S; i++) {
            if (S % i != 0) continue;
            long x = i;
            long y = S / i;

            // вариант 1: x = L - a, y = L - b
            if (y - x == diff) {
                long L = x + a;
                if (L > 0) {
                    ans = L;
                    break;
                }
            }

            // вариант 2: x = L - b, y = L - a
            if (x - y == diff) {
                long L = y + a;
                if (L > 0) {
                    ans = L;
                    break;
                }
            }
        }

        System.out.println(ans);
    }
}