package ru.ya.training.topic_1_2;

/*
* На работе у Васи требуют менять пароль каждую неделю, причём новый пароль не должен совпадать ни с одним из
* предыдущих. Любимый Васин пароль — это строка s, состоящая из строчных английских букв. Этот пароль он использует
* первую неделю. Придумывать и запоминать новые пароли Васе лень. Поэтому он решил менять местами пару букв в
* исходном пароле s и получать новый пароль. Определите, сколько недель Вася сможет генерировать новые пароли
* с учетом пароля s на первой неделе.
*
* Вводится строка s (1 ≤ ∣s∣ ≤10^5), состоящая из строчных английских букв — начальный пароль Васи.
* Выведите одно число — количество недель, в течение которых Вася сможет использовать исходный и измененные пароли.
*
* Пример 1
* Ввод abacaba
* Вывод 15
*
* Пример 2
* Ввод aaaaaa
* Вывод 1
* */

import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

public class Cybersecurity {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        String s = sc.nextLine().trim();
        int n = s.length();

        // Общее число всех возможных пар позиций (i < j)
        long totalPairs = 1L * n * (n - 1) / 2;

        // Считаем, сколько раз встречается каждая буква
        Map<Character, Long> freq = new HashMap<>();
        for (char ch : s.toCharArray()) {
            freq.put(ch, freq.getOrDefault(ch, 0L) + 1);
        }

        // Количество пар одинаковых символов
        long samePairs = 0;
        for (long count : freq.values()) {
            samePairs += count * (count - 1) / 2;
        }

        // Финальный результат
        long result = 1 + totalPairs - samePairs;
        System.out.println(result);
    }
}
