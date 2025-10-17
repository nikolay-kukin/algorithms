package ru.ya.training.topic_5_6;

/*
 * J. Запись на собеседование
 * */

import java.util.*;

public class InterviewScheduling {
    static int n;
    static int[] a;
    static int[] b;

    // вспомогательные массивы
    static int[] head;
    static int[] next;
    static int[] R;
    static int[] cnt;   // рабочая копия a
    static int[] heap;  // 1-based binary heap (хранит индексы 0..n-1)
    static int heapSize;

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        n = sc.nextInt();
        a = new int[n];
        b = new int[n];
        long sumA = 0L, sumB = 0L;
        for (int i = 0; i < n; i++) {
            a[i] = sc.nextInt();
            sumA += a[i];
        }
        for (int i = 0; i < n; i++) {
            b[i] = sc.nextInt();
            sumB += b[i];
        }
        sc.close();

        if (sumA > sumB) {
            System.out.println(-1);
            return;
        }

        // выделяем вспомогательные структуры один раз
        head = new int[n + 2];
        next = new int[n];
        R = new int[n];
        cnt = new int[n];
        heap = new int[n + 5];

        int lo = -1, hi = n; // ищем минимальный k (0..n)
        while (lo + 1 < hi) {
            int mid = (lo + hi) >>> 1;
            if (feasible(mid)) hi = mid;
            else lo = mid;
        }
        System.out.println(hi);
    }

    static boolean feasible(int k) {
        // подготовка списков: head[L] -> цепочка индексов i с L = max(1, i+1-k)
        Arrays.fill(head, -1);

        // копируем a -> cnt (рабочая копия)
        System.arraycopy(a, 0, cnt, 0, n);

        for (int i = 0; i < n; i++) {
            int L = i + 1 - k;
            if (L < 1) L = 1;
            int RR = i + 1 + k;
            if (RR > n) RR = n;
            next[i] = head[L];
            head[L] = i;
            R[i] = RR;
        }

        // сброс кучи
        heapSize = 0;

        for (int day = 1; day <= n; day++) {
            // добавляем все группы, у которых L == day
            for (int j = head[day]; j != -1; j = next[j]) {
                if (cnt[j] > 0) heapPush(j);
            }

            // если у самой срочной группы дедлайн уже прошёл -> неуспех
            if (heapSize > 0 && R[heap[1]] < day) return false;

            long cap = b[day - 1]; // вместимость дня
            while (cap > 0 && heapSize > 0) {
                int idx = heap[1]; // самый маленький R
                if (R[idx] < day) return false;
                int take = (int) Math.min((long) cnt[idx], cap);
                cnt[idx] -= take;
                cap -= take;
                if (cnt[idx] == 0) {
                    heapPop();
                } else {
                    // если осталась часть этой группы, значит cap == 0 и мы выйдем
                    break;
                }
            }
        }

        // после всех дней всё должно быть обработано
        return heapSize == 0;
    }

    // примитивная куча по ключу R[idx] (минимум)
    static void heapPush(int idx) {
        heapSize++;
        heap[heapSize] = idx;
        int cur = heapSize;
        while (cur > 1) {
            int par = cur >> 1;
            if (R[heap[par]] <= R[heap[cur]]) break;
            int tmp = heap[par]; heap[par] = heap[cur]; heap[cur] = tmp;
            cur = par;
        }
    }

    static int heapPop() {
        if (heapSize == 0) return -1;
        int res = heap[1];
        heap[1] = heap[heapSize--];
        int cur = 1;
        while (true) {
            int l = cur << 1;
            int r = l + 1;
            int smallest = cur;
            if (l <= heapSize && R[heap[l]] < R[heap[smallest]]) smallest = l;
            if (r <= heapSize && R[heap[r]] < R[heap[smallest]]) smallest = r;
            if (smallest == cur) break;
            int tmp = heap[cur]; heap[cur] = heap[smallest]; heap[smallest] = tmp;
            cur = smallest;
        }
        return res;
    }
}