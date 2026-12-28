package org.example;

import java.util.Scanner;

/** Допоміжний клас для зчитування та первинної перевірки даних із консолі. */
public class ConsoleInput {

    private final Scanner scanner;

    /** Запис для спільних базових полів книги. */
    public record BaseBookData(String title, String author, int price, int year,
                               String country, int pages, Genre genre) {
    }

    /** Створює об'єкт для читання з переданого Scanner. */
    public ConsoleInput(Scanner scanner) {
        this.scanner = scanner;
    }

    /** Зчитує спільні базові поля для будь-якого типу книги. */
    public BaseBookData readBaseBookData() {
        String title = readNonEmptyLine("Назва: ");
        String author = readNonEmptyLine("Автор: ");
        int price = readInt("Ціна: ");
        int year = readInt("Рік видання: ");
        String country = readNonEmptyLine("Країна видання: ");
        int pages = readInt("Сторінки: ");
        Genre genre = readGenre();
        return new BaseBookData(title, author, price, year, country, pages, genre);
    }

    /** Виводить список жанрів та повертає обраний елемент Genre. */
    public Genre readGenre() {
        Genre[] genres = Genre.values();
        System.out.println("Доступні жанри:");
        for (int i = 0; i < genres.length; i++) {
            System.out.println("  " + (i + 1) + ". " + genres[i].getDisplayName());
        }

        while (true) {
            String input = readNonEmptyLine("Жанр (номер або назва): ");
            try {
                int index = Integer.parseInt(input);
                if (index >= 1 && index <= genres.length) {
                    return genres[index - 1];
                }
            } catch (NumberFormatException ignored) {
            }

            for (int i = 0; i < genres.length; i++) {
                Genre candidate = genres[i];
                if (candidate.getDisplayName().equalsIgnoreCase(input)
                        || candidate.name().equalsIgnoreCase(input)) {
                    return candidate;
                }
            }
            System.out.println("Невідомий жанр. Введіть номер від 1 до " + genres.length + " або назву.");
        }
    }

    /** Зчитує рядок з клавіатури без крайніх пробілів. */
    public String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    /** Зчитує непорожній рядок з клавіатури. */
    public String readNonEmptyLine(String prompt) {
        while (true) {
            String line = readLine(prompt);
            if (!line.isEmpty()) {
                return line;
            }
            System.out.println("Значення повинно бути заповненим.");
        }
    }

    /** Зчитує ціле число з обробкою некоректного введення. */
    public int readInt(String prompt) {
        while (true) {
            String line = readLine(prompt);
            if (line.isEmpty()) {
                System.out.println("Значення не може бути порожнім.");
                continue;
            }
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Введіть ціле число.");
            }
        }
    }

    /** Зчитує дробове число з обробкою некоректного введення. */
    public double readDouble(String prompt) {
        while (true) {
            String line = readLine(prompt).replace(',', '.');
            if (line.isEmpty()) {
                System.out.println("Значення не може бути порожнім.");
                continue;
            }
            try {
                return Double.parseDouble(line);
            } catch (NumberFormatException e) {
                System.out.println("Введіть число, наприклад 5");
            }
        }
    }
}