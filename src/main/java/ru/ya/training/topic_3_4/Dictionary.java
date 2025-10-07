package ru.ya.training.topic_3_4;

import java.util.*;

public class Dictionary {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String s = scanner.nextLine().trim();

        int n = Integer.parseInt(scanner.nextLine().trim()); // Количество слов в словаре

        List<String> dictionary = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            dictionary.add(scanner.nextLine().trim());
        }

        System.out.println(String.join(" ", splitText(s, dictionary)));
    }

    public static List<String> splitText(String s, List<String> dictionary) {
        Set<Integer> memo = new HashSet<>(); // Мемоизация: запоминаем неудачные позиции
        return dfs(s, 0, dictionary, memo);
    }

    private static List<String> dfs(String s, int start, List<String> dictionary, Set<Integer> memo) {
        // Если дошли до конца строки - возвращаем пустой список
        if (start == s.length()) {
            return new ArrayList<>();
        }

        // Если эту позицию уже проверяли и не нашли решения - возвращаем null
        if (memo.contains(start)) {
            return null;
        }

        // Перебираем все слова из словаря
        for (String word : dictionary) {
            int end = start + word.length();

            // Проверяем, подходит ли слово
            if (end <= s.length() && s.substring(start, end).equals(word)) {
                // Рекурсивно ищем решение для оставшейся части строки
                List<String> result = dfs(s, end, dictionary, memo);

                if (result != null) {
                    // Нашли решение - добавляем текущее слово в начало результата
                    List<String> newResult = new ArrayList<>();
                    newResult.add(word);
                    newResult.addAll(result);
                    return newResult;
                }
            }
        }

        // Если ни одно слово не подошло - помечаем позицию как неудачную
        memo.add(start);
        return null;
    }
}
