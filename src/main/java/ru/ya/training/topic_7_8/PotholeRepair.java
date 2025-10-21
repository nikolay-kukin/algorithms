package ru.ya.training.topic_7_8;

/*
* E. Ремонт выбоин
* */

import java.util.*;

public class PotholeRepair {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        int n = sc.nextInt(); // количество участков
        int m = sc.nextInt(); // количество маршрутов
        long k = sc.nextLong(); // количество выбоин, которые можно починить

        long[] a = new long[n]; // выбоины на участках
        for (int i = 0; i < n; i++) {
            a[i] = sc.nextLong();
        }

        long[] freq = new long[n + 1]; // частота использования участков маршрутами

        // считываем маршруты и считаем, сколько раз каждый участок входит в маршруты
        for (int i = 0; i < m; i++) {
            int l = sc.nextInt() - 1; // переводим в 0-индексацию
            int r = sc.nextInt() - 1;
            freq[l] += 1;       // начало диапазона
            if (r + 1 < n) {
                freq[r + 1] -= 1; // конец диапазона +1 для разницы
            }
        }

        // формируем префиксную сумму частот для каждого участка
        for (int i = 1; i < n; i++) {
            freq[i] += freq[i - 1];
        }

        // создаем массив участков с их влиянием на дискомфорт
        long[][] sections = new long[n][2]; // [частота, индекс]
        for (int i = 0; i < n; i++) {
            sections[i][0] = freq[i]; // сколько раз этот участок участвует в маршрутах
            sections[i][1] = i;       // индекс участка
        }

        // сортируем участки по убыванию частоты (чем чаще используется, тем выгоднее ремонтировать)
        Arrays.sort(sections, (x, y) -> Long.compare(y[0], x[0]));

        // применяем ремонт по доступному бюджету k
        for (int i = 0; i < n && k > 0; i++) {
            int idx = (int) sections[i][1];
            if (sections[i][0] == 0) break; // участок не влияет на маршруты
            long repair = Math.min(a[idx], k); // сколько выбоин можем починить на участке
            a[idx] -= repair;
            k -= repair;
        }

        // считаем суммарный дискомфорт после ремонта
        long totalDiscomfort = 0;
        for (int i = 0; i < n; i++) {
            totalDiscomfort += a[i] * freq[i];
        }

        System.out.println(totalDiscomfort);
    }
}

