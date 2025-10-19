package ru.ya.practic.translate;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import com.fasterxml.jackson.databind.*;

public class CsvTranslateRuFiltered {

    // Количество потоков для параллельного перевода
    private static final int THREADS = 10;

    public static void main(String[] args) throws Exception {
        // Путь к исходному и целевому CSV
        Path source = Paths.get("src/main/java/ru/ya/practic/translate/messages_en.csv");
        Path target = Paths.get("src/main/java/ru/ya/practic/translate/messages_ru.csv");

        System.out.println("Исходный файл: " + source.toAbsolutePath());
        System.out.println("Целевой файл: " + target.toAbsolutePath());

        List<String> lines = Files.readAllLines(source);
        List<String> resultLines = new ArrayList<>(Collections.nCopies(lines.size(), ""));

        ExecutorService executor = Executors.newFixedThreadPool(THREADS);
        List<Future<?>> futures = new ArrayList<>();

        // Обрабатываем заголовок CSV
        resultLines.set(0, lines.get(0));
        System.out.println("Заголовок CSV обработан.");

        // Переводим строки начиная с 1 (пропускаем заголовок)
        for (int i = 1; i < lines.size(); i++) {
            final int idx = i;
            String line = lines.get(i);

            futures.add(executor.submit(() -> {
                try {
                    List<String> columns = parseCsvLine(line);
                    while (columns.size() < 4) columns.add("");

                    String key = columns.get(0);

                    if (key.isEmpty() || !shouldTranslate(key)) {
                        columns.set(1, "");
                        System.out.println("Строка " + (idx + 1) + " пропущена: " + key);
                    } else {
                        System.out.println("Строка " + (idx + 1) + " переводится: " + key);
                        String translation = translateText(key, "en", "ru");
                        columns.set(1, translation);
                        System.out.println("Строка " + (idx + 1) + " переведена: " + translation);
                    }

                    resultLines.set(idx, toCsvLine(columns));

                } catch (Exception e) {
                    System.err.println("Ошибка строки " + (idx + 1) + ": " + e.getMessage());
                }
            }));
        }

        // Ждём завершения всех потоков
        for (Future<?> f : futures) f.get();
        executor.shutdown();

        // Записываем результат в CSV
        Files.write(target, resultLines, StandardCharsets.UTF_8);

        System.out.println("Файл messages_ru.csv создан!");
        System.out.println("Всего строк: " + (lines.size() - 1));
        long translatedCount = resultLines.stream().filter(l -> l.contains("\"\"") == false).count() - 1;
        System.out.println("Переведено строк: " + translatedCount);
    }

    // Фильтр: пропускаем шаблоны, HTML, спецсимволы
    private static boolean shouldTranslate(String key) {
        if (key.contains("${") || key.contains("}")) return false;
        if (key.contains("<") || key.contains(">")) return false;
        if (key.matches(".*[\\d%$\\{\\}\"].*")) return false;
        return true;
    }

    // Парсер CSV строки
    private static List<String> parseCsvLine(String line) {
        List<String> result = new ArrayList<>();
        boolean inQuotes = false;
        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') inQuotes = !inQuotes;
            else if (c == ',' && !inQuotes) {
                result.add(sb.toString().trim());
                sb.setLength(0);
            } else sb.append(c);
        }
        result.add(sb.toString().trim());
        return result;
    }

    // Сборка CSV строки
    private static String toCsvLine(List<String> columns) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < columns.size(); i++) {
            sb.append("\"").append(columns.get(i).replace("\"", "\"\"")).append("\"");
            if (i < columns.size() - 1) sb.append(",");
        }
        return sb.toString();
    }

    // Перевод текста через бесплатный Google Translate API
    private static String translateText(String text, String sourceLang, String targetLang) {
        try {
            String urlStr = "https://translate.googleapis.com/translate_a/single?client=gtx&sl="
                    + sourceLang + "&tl=" + targetLang + "&dt=t&q="
                    + URLEncoder.encode(text, StandardCharsets.UTF_8);

            URL url = new URL(urlStr);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestProperty("User-Agent", "Mozilla/5.0");

            try (BufferedReader in = new BufferedReader(
                    new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {

                StringBuilder sb = new StringBuilder();
                String inputLine;
                while ((inputLine = in.readLine()) != null) sb.append(inputLine);

                ObjectMapper mapper = new ObjectMapper();
                return mapper.readTree(sb.toString()).get(0).get(0).get(0).asText();
            }
        } catch (Exception e) {
            System.err.println("Ошибка перевода: " + text + " | " + e.getMessage());
            return "";
        }
    }
}