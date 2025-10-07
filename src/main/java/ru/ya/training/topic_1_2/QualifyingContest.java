package ru.ya.training.topic_1_2;

/*
* Вася составляет отборочный контест на стажировку. Сотрудники компании подготовили n задач, для каждой из задач
* определена тема, к которой она относится. Отборочный контест состоит ровно из k задач. Помогите Васе выбрать k задач
* из n так, чтобы они покрывали как можно больше различных тем
*
* В первой строке вводится два целых числа n, k (1 ≤ k ≤ n ≤ 100000 — количество задач, придуманных сотрудниками, и
* количество задач в контесте. В следующей строке записано n чисел a(i) (1 ≤ a(i) ≤ 10^9) — тема, к которой относится
* задача с номером
*
* Выведите ровно k целых чисел через пробел — темы задач, которые нужно взять в контест. Если правильных ответов
* несколько — выведите любой из них.
*
* */

import java.util.*;

public class QualifyingContest {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        int n = sc.nextInt();
        int k = sc.nextInt();

        int[] bucket = new int[n];
        for (int i = 0; i < n; i++) bucket[i] = sc.nextInt();

        List<Integer> answer = new ArrayList<>();
        Set<Integer> used = new HashSet<>(k); // для проверки уникальности

        // 1. Сначала добавляем уникальные темы
        for (int i = 0; i < n && answer.size() < k; i++) {
            int topic = bucket[i];
            if (used.add(topic)) { // add() вернёт false, если элемент уже есть
                answer.add(topic);
                bucket[i] = -1; // отмечаем задачу как использованную
            }
        }

        // Если уникальных меньше k, добавляем оставшиеся задачи (любые) до k
        for (int i = 0; answer.size() < k; i++) {
            if (bucket[i] != -1) {
                answer.add(bucket[i]);
            }
        }

        for (int t : answer) System.out.print(t + " ");
        System.out.println();
    }
}