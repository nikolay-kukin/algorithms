package ru.ya.training.topic_1_2;

/*
* На табло было написано число n. Каждую секунду к числу прибавляется последняя цифра этого числа. Определите, какое
* число будет отображаться на табло через k секунд.
*
* В единственной строке записаны два числа n и k (0 ≤ n, k ≤ 10^9) — начальное число и количество секунд соответственно.
*
* Выведите одно число x, которое будет отображаться на табло через k секунд.
* */

import java.util.Scanner;

public class ScoreboardIncrement {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        long n = sc.nextLong(); // начальное число
        long k = sc.nextLong(); // количество итераций

        // Получаем последнюю цифру
        int last = (int) (n % 10);

        // Если последняя цифра 0, число не изменяется
        if (last == 0) {
            System.out.println(n);
            return;
        }

        // Если итераций 0 тоже не изменяется
        if (k == 0) {
            System.out.println(n);
            return;
        }

        // Если последняя цифра 5, после первой итерации число перестанет расти
        if (last == 5) {
            if (k >= 1) n += 5;
            System.out.println(n);
            return;
        }

        // Если последняя цифра 1,3,7,9 — делаем первую итерацию
        if (last == 1 || last == 3 || last == 7 || last == 9) {
            n += last;
            k--;
        }

        // Цикл последних цифр (2,4,8,6), сумма полного цикла = 20
        long cycleSum = 20;
        long fullCycles = k / 4;
        n += fullCycles * cycleSum;
        k -= fullCycles * 4;

        // Остаток итераций после полных циклов
        for (int i = 0; i < k; i++) {
            n += n % 10;
        }

        System.out.println(n);
    }
}

