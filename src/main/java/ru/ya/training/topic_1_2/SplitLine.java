package ru.ya.training.topic_1_2;

/*
* Строка s была разрезана на k частей одинаковой длины. По строке s и перемешанным частям определите, в каком порядке
* их нужно склеить, чтобы получить строку s.
*
* В первой строке записано два числа n и m (1 ≤ n, m ≤ 10^6) — длина строки и количество кусков соответственно.
* Во второй строке записана строка s (1 ≤ ∣s∣ ≤ 10^6) — строка, которую необходимо получить.
* В i-й из следующих m строк дана строка t(i) — описание i-го куска исходной строки.
* Гарантируется, что n делится на m и из данных кусков можно составить исходную строку.
*
* Выведите m различных целых чисел a(i)  (1 ≤ a(i) ≤ m), таких, что если заменить число на i-й позиции куском с
* номером a(i) и склеить получившиеся куски, получится исходная строка. Если ответов несколько, выведите любой.
*
* Пример:
* 12 3
* cabacaqwerty
* erty
* caba
* caqw
*
* Вывод:
* 2 3 1
* */

import java.util.*;

public class SplitLine {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        int n = sc.nextInt();
        int m = sc.nextInt();
        String s = sc.next();

        int len = n / m;

        Map<String, Queue<Integer>> map = new HashMap<>();

        // Разбиваем исходную строку на куски и сохраняем все позиции
        for (int i = 0; i < m; i++) {
            String part = s.substring(i * len, (i + 1) * len);
            map.computeIfAbsent(part, k -> new ArrayDeque<>()).add(i + 1);
        }

        int[] order = new int[m];
        sc.nextLine(); // пропускаем остаток

        for (int i = 0; i < m; i++) {
            String t = sc.nextLine().trim();
            Queue<Integer> queue = map.get(t);
            order[queue.poll() - 1] = i + 1;
        }

        for (int x : order)
            System.out.print(x + " ");
    }
}
