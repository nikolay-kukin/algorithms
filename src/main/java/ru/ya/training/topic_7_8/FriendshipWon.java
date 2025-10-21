package ru.ya.training.topic_7_8;

/*
* D. Победила Дружба
* */

import java.util.*;

public class FriendshipWon {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        int n = sc.nextInt(); // количество столов
        long[] a = new long[n];
        for (int i = 0; i < n; i++) {
            a[i] = sc.nextLong(); // количество сырков на каждом столе
        }

        // Вася идет слева, Маша справа
        int l = 0; // индекс для Васи
        int r = n - 1; // индекс для Маши
        long sumV = a[l]; // съеденные сырки Васей
        long sumM = a[r]; // съеденные сырки Машей
        long bestDiff = Math.abs(sumV - sumM); // минимальная разница
        int bestL = l + 1; // сохраняем l (индексы в ответе с 1)
        int bestR = r + 1; // сохраняем r (индексы в ответе с 1)

        // Алгоритм "два указателя" (движемся навстречу)
        while (l < r - 1) { // между Васей и Машей должен быть хотя бы один стол
            if (sumV <= sumM) {
                // Вася съедает следующий стол
                l++;
                sumV += a[l];
            } else {
                // Маша съедает следующий стол с конца
                r--;
                sumM += a[r];
            }

            // Проверяем текущую разницу
            long diff = Math.abs(sumV - sumM);
            if (diff < bestDiff) {
                bestDiff = diff;
                bestL = l + 1;
                bestR = r + 1;
            }
        }

        System.out.println(bestDiff + " " + bestL + " " + bestR);
    }
}
