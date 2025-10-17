package ru.ya.training.topic_5_6;

import java.util.*;

public class FromDeadEndToDeadEnd {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        int n = scanner.nextInt();

        // Строим граф как список смежности
        List<List<Integer>> graph = new ArrayList<>();
        for (int i = 0; i <= n; i++) {
            graph.add(new ArrayList<>());
        }

        // Читаем рёбра и заполняем граф
        for (int i = 0; i < n - 1; i++) {
            int a = scanner.nextInt();
            int b = scanner.nextInt();
            graph.get(a).add(b);
            graph.get(b).add(a);
        }

        // Инициализируем массивы для хранения минимальных расстояний до листьев
        int[] min1 = new int[n + 1]; // минимальное расстояние до листа
        int[] min2 = new int[n + 1]; // второе минимальное расстояние до листа
        Arrays.fill(min1, Integer.MAX_VALUE);
        Arrays.fill(min2, Integer.MAX_VALUE);

        // Строим дерево с корнем в вершине 1
        List<List<Integer>> children = new ArrayList<>();
        for (int i = 0; i <= n; i++) {
            children.add(new ArrayList<>());
        }
        int[] level = new int[n + 1];
        Arrays.fill(level, -1);
        Queue<Integer> queue = new LinkedList<>();
        queue.offer(1);
        level[1] = 0;

        // BFS для построения дерева и определения родитель-детских отношений
        while (!queue.isEmpty()) {
            int u = queue.poll();
            for (int v : graph.get(u)) {
                if (level[v] == -1) {
                    level[v] = level[u] + 1;
                    children.get(u).add(v);
                    queue.offer(v);
                }
            }
        }

        // Создаем порядок обработки вершин (от листьев к корню)
        Integer[] order = new Integer[n];
        for (int i = 1; i <= n; i++) {
            order[i - 1] = i;
        }
        Arrays.sort(order, (a, b) -> level[b] - level[a]);

        // Инициализируем листья (вершины со степенью 1 в исходном графе)
        for (int i = 1; i <= n; i++) {
            if (graph.get(i).size() == 1) {
                min1[i] = 0;
            }
        }

        int answer = Integer.MAX_VALUE;

        // Обрабатываем вершины в порядке от листьев к корню
        for (int u : order) {
            for (int v : children.get(u)) {
                int distance = min1[v] + 1;
                if (distance < min1[u]) {
                    min2[u] = min1[u];
                    min1[u] = distance;
                } else if (distance < min2[u]) {
                    min2[u] = distance;
                }
            }
            // Обновляем ответ, если нашли два минимальных расстояния
            if (min1[u] != Integer.MAX_VALUE && min2[u] != Integer.MAX_VALUE) {
                answer = Math.min(answer, min1[u] + min2[u]);
            }
        }

        System.out.println(answer);
    }
}
