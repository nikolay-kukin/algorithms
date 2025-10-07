package ru.ya.training.topic_1_2;

/*
* Дана таблица из n m символов, каждый символ может быть либо «+», либо «-», либо «?». Символ «+» означает число +1,
* символ «-» — число −1, а символ «?» может быть заменён на «+» или «-».
*
* Определите максимальную достижимую разность суммы в строке с наибольшей суммой и суммы в столбце с наименьшей суммой
* после замены всех символов «?».
*
* В первой строке записаны два числа n и m (1 ≤ n, m ≤ 1000) — количество строк и столбцов в таблице соответственно.
* Далее идут n строк по m символов, содержащие только «+», «-» и «?».
*
* Выведите одно число — максимально возможную разность.
*
* Пример 1
* 4 3
* +-+
* ??-
* ?-?
* ++?
* Ответ: 5
*
* Пример 2
* 6 10
* ??+++-?-?-
* -??+???--+
* ?-+?+-?+--
* ??????--?+
* ++--?--+-?
* ?-?+++?+-?
* Ответ: 12
* */

import java.util.Scanner;

public class ProsConsQuestions {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt();
        int m = sc.nextInt();
        sc.nextLine();

        int[] rowFixed = new int[n];
        int[] rowQ = new int[n];
        int[] colFixed = new int[m];
        int[] colQ = new int[m];
        char[][] grid = new char[n][m];

        for (int i = 0; i < n; i++) {
            String line = sc.nextLine();
            for (int j = 0; j < m; j++) {
                char c = line.charAt(j);
                grid[i][j] = c;
                if (c == '+') {
                    rowFixed[i] += 1;
                    colFixed[j] += 1;
                } else if (c == '-') {
                    rowFixed[i] -= 1;
                    colFixed[j] -= 1;
                } else { // '?'
                    rowQ[i] += 1;
                    colQ[j] += 1;
                }
            }
        }

        int answer = Integer.MIN_VALUE;
        for (int r = 0; r < n; r++) {
            for (int c = 0; c < m; c++) {
                int isQ = (grid[r][c] == '?') ? 1 : 0;
                int val = rowFixed[r] - colFixed[c] + rowQ[r] + colQ[c] - 2 * isQ;
                if (val > answer) answer = val;
            }
        }

        System.out.println(answer);
    }
}
