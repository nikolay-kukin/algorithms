package ru.ya.training.topic_3_4;

/*
* 5
* W.W
* C.C
* WW.
* CC.
* CWW
*
* */

import java.util.*;

public class CollectingCoins {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = Integer.parseInt(sc.nextLine().trim());

        int[] dp = {-1, -1, -1}; // изначально всё недостижимо

        for (int i = 0; i < n; i++) {
            char[] row = sc.nextLine().trim().toCharArray();
            int[] tmp = new int[3];
            Arrays.fill(tmp, -1);

            for (int j = 0; j < 3; j++) {
                if (row[j] == 'W') continue; // нельзя стоять на стене

                int maxPrev = -1;
                // переходим из трёх клеток сверху (если они существуют)
                for (int d = -1; d <= 1; d++) {
                    int prev = j + d;
                    if (prev >= 0 && prev < 3 && dp[prev] != -1) {
                        maxPrev = Math.max(maxPrev, dp[prev]);
                    }
                }

                // если это первая строка — можно начать прямо с неё
                if (i == 0 && dp[0] == -1 && dp[1] == -1 && dp[2] == -1) {
                    tmp[j] = (row[j] == 'W') ? -1 : (row[j] == 'C' ? 1 : 0);
                } else if (maxPrev != -1) {
                    tmp[j] = maxPrev + (row[j] == 'C' ? 1 : 0);
                }
            }

            // если все недостижимы — можно завершить
            if (tmp[0] + tmp[1] + tmp[2] == -3) break;

            dp = tmp;
        }

        int answer = Math.max(dp[0], Math.max(dp[1], dp[2]));
        System.out.println(Math.max(answer, 0));
    }
}
