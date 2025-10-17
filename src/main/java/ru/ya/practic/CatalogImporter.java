package ru.ya.practic;

import java.nio.file.*;
import java.sql.*;
import java.util.*;

/**
 * Импортирует иерархический каталог категорий из текстового файла в базу данных.
 * <p>
 * Реализован подход с построением дерева категорий, генерацией уникальных UUID для каждой категории,
 * хранением ссылки на родителя (pcid) и поддержкой нескольких локалей для переводов.
 * Используются транзакции и батчевые вставки для эффективной работы с PostgreSQL.
 */
public class CatalogImporter {

    // === настройка файла каталога ===
    private static final String INPUT_FILE_PATH =
            "C:\\_Intellij\\Algorithms\\src\\main\\java\\ru\\ya\\practic\\Классификатор_средств_тех_обеспечения_1.txt";

    // === настройки подключения к БД ===
    private static final String DB_URL = "jdbc:postgresql://10.33.1.4:5432/marketplace";
    private static final String DB_USER = "postgres";
    private static final String DB_PASS = "root";

    // === параметры схемы и таблиц ===
    private static final String SCHEMA = "catalog";
    private static final String ENTITY_TABLE = "entity";
    private static final String TRANSLATION_TABLE = "translation";

    // === структура для хранения дерева категорий ===
    private static final Map<String, UUID> pathToCid = new HashMap<>();

    public static void main(String[] args) {
        Path file = Paths.get(INPUT_FILE_PATH);
        System.out.println("Загружаем файл: " + file.toAbsolutePath());

        if (!Files.exists(file)) {
            System.err.println("Файл не найден!");
            return;
        }

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {
            conn.setAutoCommit(false);
            System.out.println("Подключено к базе данных: " + DB_URL);

            try (PreparedStatement insertEntity = conn.prepareStatement(
                    "INSERT INTO " + SCHEMA + "." + ENTITY_TABLE +
                    " (cid, pcid, slug, logo, active) VALUES (?, ?, ?, NULL, true)");
                 PreparedStatement insertTranslation = conn.prepareStatement(
                         "INSERT INTO " + SCHEMA + "." + TRANSLATION_TABLE +
                         " (cid, locale, name) VALUES (?, ?, ?)")) {

                int lineCount = 0;
                int categoryCount = 0;

                for (String line : Files.readAllLines(file)) {
                    lineCount++;
                    if (line.trim().isEmpty()) continue;

                    String[] parts = line.split("\\|#\\|");
                    if (parts.length < 2) {
                        System.err.println("Строка #" + lineCount + " пропущена: неверный формат → " + line);
                        continue;
                    }

                    String fullPath = parts[1].trim();

                    categoryCount += addCategoryHierarchy(fullPath, insertEntity, insertTranslation);
                }

                // Выполняем накопленные батчи
                System.out.println("Отправляем INSERT'ы в базу...");
                insertEntity.executeBatch();
                insertTranslation.executeBatch();

                conn.commit();
                System.out.println("Импорт успешно завершён!");
                System.out.println("Всего строк: " + lineCount + ", добавлено категорий: " + categoryCount);

                // Проверка количества строк после вставки
                try (Statement st = conn.createStatement()) {
                    ResultSet rs1 = st.executeQuery("SELECT COUNT(*) FROM " + SCHEMA + "." + ENTITY_TABLE);
                    rs1.next();
                    System.out.println("В таблице entity теперь: " + rs1.getInt(1));

                    ResultSet rs2 = st.executeQuery("SELECT COUNT(*) FROM " + SCHEMA + "." + TRANSLATION_TABLE);
                    rs2.next();
                    System.out.println("В таблице translation теперь: " + rs2.getInt(1));
                }

            } catch (Exception e) {
                conn.rollback();
                System.err.println("Ошибка при импорте, откат транзакции!");
                e.printStackTrace();
            }

        } catch (Exception e) {
            System.err.println("Ошибка подключения к базе:");
            e.printStackTrace();
        }
    }

    private static int addCategoryHierarchy(String fullPath,
                                            PreparedStatement insertEntity,
                                            PreparedStatement insertTranslation
    ) throws SQLException {

        String[] levels = fullPath.split("\\\\");
        StringBuilder pathBuilder = new StringBuilder();
        UUID parentCid = null;
        int added = 0;

        for (String level : levels) {
            String current = level
                    .replace("|", "")
                    .replaceAll("\\s+", " ")
                    .trim();
            if (current.isEmpty()) continue;

            if (!pathBuilder.isEmpty()) pathBuilder.append("\\");
            pathBuilder.append(current);

            String currentPath = pathBuilder.toString();

            // Если уже добавлено — просто обновляем parentCid
            if (pathToCid.containsKey(currentPath)) {
                parentCid = pathToCid.get(currentPath);
                continue;
            }

            // Новый элемент
            UUID cid = UUID.randomUUID();
            pathToCid.put(currentPath, cid);

            String slug = makeSlug(current);

            // Вставка в entity
            insertEntity.setObject(1, cid);
            insertEntity.setObject(2, parentCid);
            insertEntity.setString(3, slug);
            insertEntity.addBatch();

            // Вставка в translation для всех локалей
            String[] locales = {"ru", "en", "cn"};
            for (String locale : locales) {
                insertTranslation.setObject(1, cid);
                insertTranslation.setString(2, locale);
                insertTranslation.setString(3, current); // пока русское название для всех
                insertTranslation.addBatch();
            }

            System.out.printf("➕ Добавлена категория: %-40s [slug=%s, parent=%s, locales=%s]%n",
                    current, slug, parentCid == null ? "NULL" : parentCid, String.join(",", locales));

            parentCid = cid; // этот уровень становится родителем для следующего
            added++;
        }

        return added;
    }

    private static String makeSlug(String text) {
        // транслитерируем кириллицу в латиницу
        return toEnglishSlug(text.toLowerCase()
                .replaceAll("[^a-z0-9а-яё_]+", "_")
                .replaceAll("_+", "_")
                .replaceAll("^_|_$", "")
        );
    }

    private static String toEnglishSlug(String text) {
        Map<Character, String> map = Map.ofEntries(
                Map.entry('а',"a"), Map.entry('б',"b"), Map.entry('в',"v"),
                Map.entry('г',"g"), Map.entry('д',"d"), Map.entry('е',"e"),
                Map.entry('ё',"e"), Map.entry('ж',"zh"), Map.entry('з',"z"),
                Map.entry('и',"i"), Map.entry('й',"i"), Map.entry('к',"k"),
                Map.entry('л',"l"), Map.entry('м',"m"), Map.entry('н',"n"),
                Map.entry('о',"o"), Map.entry('п',"p"), Map.entry('р',"r"),
                Map.entry('с',"s"), Map.entry('т',"t"), Map.entry('у',"u"),
                Map.entry('ф',"f"), Map.entry('х',"h"), Map.entry('ц',"c"),
                Map.entry('ч',"ch"), Map.entry('ш',"sh"), Map.entry('щ',"shch"),
                Map.entry('ы',"y"), Map.entry('э',"e"), Map.entry('ю',"yu"),
                Map.entry('я',"ya"), Map.entry('ь',""), Map.entry('ъ',"")
        );

        text = text.toLowerCase(Locale.ROOT);

        StringBuilder sb = new StringBuilder();
        for (char c : text.toCharArray()) {
            if (map.containsKey(c)) {
                sb.append(map.get(c));
            } else if ((c >= 'a' && c <= 'z') || (c >= '0' && c <= '9') || c == '_') {
                sb.append(c); // оставляем латиницу, цифры и _
            } else {
                sb.append('_'); // прочие символы заменяем на _
            }
        }

        // убираем повторяющиеся _
        return sb.toString().replaceAll("_+", "_").replaceAll("^_|_$", "");
    }

}
