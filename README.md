# Algorithms

Репозиторий с Java-решениями алгоритмических задач для подготовки к техническим собеседованиям.

## Стек

- Java 17
- Maven
- JUnit 4 для тестов, если они добавляются к задаче

## Темы

- массивы и строки;
- связные списки;
- деревья и графы;
- бинарный поиск;
- динамическое программирование;
- префиксные суммы и два указателя;
- задачи CodeRun и LeetCode.

## Структура

```text
src/main/java/ru/ya/leetcode/   решения LeetCode
src/main/java/ru/ya/coderun/    решения CodeRun
src/main/java/ru/ya/training/   задачи тренировок Яндекса
src/main/java/ru/ya/structures/ общие структуры данных
```

## Запуск

Собрать проект:

```bash
mvn test
```

Отдельные задачи запускаются как обычные Java-классы из IDE или через Maven/Java CLI, если у класса есть `main`.

## Источники задач

- [LeetCode](https://leetcode.com/problemset/)
- [CodeRun](https://coderun.yandex.ru)
- [Тренировки по алгоритмам от Яндекса](https://yandex.ru/yaintern/training/algorithm-training)

Копии PDF с условиями задач не хранятся в репозитории; вместо этого используются ссылки на публичные источники.

## Примеры задач

- [TwoSum](src/main/java/ru/ya/leetcode/TwoSum.java)
- [ValidParentheses](src/main/java/ru/ya/leetcode/ValidParentheses.java)
- [BinarySearch](src/main/java/ru/ya/leetcode/BinarySearch.java)
- [KnightsMove](src/main/java/ru/ya/coderun/KnightsMove.java)
- [Fleas](src/main/java/ru/ya/coderun/Fleas.java)
