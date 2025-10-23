package ru.ya.practic.translate;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.*;
        import java.net.HttpURLConnection;
import java.net.URLEncoder;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
        import java.util.*;
        import java.util.concurrent.*;
        import java.util.regex.*;

public class CsvTranslateRuFiltered {

    private static final int THREADS = 10;
    private static final ObjectMapper mapper = new ObjectMapper();

    // Регекс для выделения HTML и спецсимволов.
    // ВАЖНО: апострофы ' и ’ исключены из списка спецсимволов,
    // чтобы "I'm", "l'avion" и т.п. оставались единым текстовым фрагментом.
    private static final Pattern HTML_TAG_PATTERN = Pattern.compile("<[^>]+>");
    private static final Pattern SPECIAL_PATTERN = Pattern.compile(
            "([%$#@{}\\d\"()\\[\\]:;.,!?=&+/\\\\_\\-]+)"); // апострофы убраны

    // Общий матчер в splitMessage (HTML | спец-символы (без апострофа) | пробелы)
    private static final Pattern SPLIT_PATTERN = Pattern.compile(
            "(<[^>]+>|[%$#@{}\\d\"()\\[\\]:;.,!?=&+/\\\\_\\-]+|\\s+)"
    );

    public static void main(String[] args) throws Exception {
        Path source = Paths.get("src/main/java/ru/ya/practic/translate/messages_fr.csv");
        Path target = Paths.get("src/main/java/ru/ya/practic/translate/messages_ru.csv");

        System.out.println("Исходный файл: " + source.toAbsolutePath());
        System.out.println("Целевой файл: " + target.toAbsolutePath());

        List<String> lines = Files.readAllLines(source, StandardCharsets.UTF_8);
        if (lines.isEmpty()) {
            System.err.println("Файл пустой!");
            return;
        }

        List<String> resultLines = new ArrayList<>(Collections.nCopies(lines.size(), ""));
        resultLines.set(0, lines.get(0));

        ExecutorService executor = Executors.newFixedThreadPool(THREADS);
        List<Future<?>> futures = new ArrayList<>();

        for (int i = 1; i < lines.size(); i++) {
            final int idx = i;
            final String line = lines.get(i);

            futures.add(executor.submit(() -> {
                try {
                    List<String> cols = parseCsvLine(line);
                    while (cols.size() < 4) cols.add("");

                    String message = cols.get(1);
                    if (message == null || message.trim().isEmpty() || message.trim().equalsIgnoreCase("null")) {
                        resultLines.set(idx, line);
                        return;
                    }

                    // Разбиваем на текст и теги/спецсимволы
                    List<Segment> parts = splitMessage(message);
                    StringBuilder translatedMsg = new StringBuilder();

                    for (Segment part : parts) {
                        if (part.isTranslatable) {
                            String tr = translateText(part.text, "fr", "ru");
                            translatedMsg.append(tr);
                        } else {
                            translatedMsg.append(part.text);
                        }
                    }

                    cols.set(1, translatedMsg.toString());
                    resultLines.set(idx, toCsvLine(cols));

                    System.out.println("[OK] " + idx + ": " + message + " → " + translatedMsg);

                } catch (Exception e) {
                    System.err.println("[ERR] строка " + (idx + 1) + ": " + e.getMessage());
                    resultLines.set(idx, line);
                }
            }));
        }

        for (Future<?> f : futures) f.get();
        executor.shutdown();

        Files.write(target, resultLines, StandardCharsets.UTF_8);
        System.out.println("✅ Перевод завершён. Файл сохранён в: " + target);
    }

    /**
     * Разбивает сообщение на фрагменты:
     *  - HTML-теги (не переводим)
     *  - спецсимволы (не переводим) -- апострофы исключены, т.е. они остаются в текстовых фрагментах
     *  - пробелы (не переводим, просто добавляем)
     *  - остальной текст (переводим)
     */
    private static List<Segment> splitMessage(String message) {
        List<Segment> parts = new ArrayList<>();
        Matcher matcher = SPLIT_PATTERN.matcher(message);

        int lastEnd = 0;
        while (matcher.find()) {
            if (matcher.start() > lastEnd) {
                String text = message.substring(lastEnd, matcher.start());
                parts.add(new Segment(text, true)); // текст для перевода
            }
            String token = matcher.group();
            parts.add(new Segment(token, false)); // HTML / спец / пробел
            lastEnd = matcher.end();
        }
        if (lastEnd < message.length()) {
            parts.add(new Segment(message.substring(lastEnd), true));
        }
        return parts;
    }

    /** Перевод текста через публичный Google Translate API */
    private static String translateText(String text, String sourceLang, String targetLang) {
        try {
            if (text.trim().isEmpty()) return text;
            String urlStr = "https://translate.googleapis.com/translate_a/single?client=gtx&sl="
                    + sourceLang + "&tl=" + targetLang + "&dt=t&q="
                    + URLEncoder.encode(text, StandardCharsets.UTF_8);

            URL url = new URL(urlStr);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestProperty("User-Agent", "Mozilla/5.0");
            conn.setConnectTimeout(15_000);
            conn.setReadTimeout(15_000);

            try (BufferedReader in = new BufferedReader(
                    new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {

                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = in.readLine()) != null) sb.append(line);

                JsonNode node = mapper.readTree(sb.toString());
                return node.get(0).get(0).get(0).asText();
            }
        } catch (Exception e) {
            // при ошибке возвращаем исходный текст (чтобы не потерять данные)
            System.err.println("[WARN] Ошибка перевода: \"" + text + "\" → " + e.getMessage());
            return text;
        }
    }

    /** Парсер CSV строки (работает с кавычками, простой) */
    private static List<String> parseCsvLine(String line) {
        List<String> result = new ArrayList<>();
        boolean inQuotes = false;
        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                // если следующий символ тоже ", то это escape -> добавляем "
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    sb.append('"');
                    i++; // пропускаем второй "
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (c == ',' && !inQuotes) {
                result.add(sb.toString());
                sb.setLength(0);
            } else {
                sb.append(c);
            }
        }
        result.add(sb.toString());
        return result;
    }

    /** Сборка CSV строки с экранированием кавычек */
    private static String toCsvLine(List<String> columns) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < columns.size(); i++) {
            String val = columns.get(i).replace("\"", "\"\"");
            sb.append("\"").append(val).append("\"");
            if (i < columns.size() - 1) sb.append(",");
        }
        return sb.toString();
    }

    private static class Segment {
        final String text;
        final boolean isTranslatable;

        Segment(String text, boolean isTranslatable) {
            this.text = text;
            this.isTranslatable = isTranslatable;
        }
    }
}