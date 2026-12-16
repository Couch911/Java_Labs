package org.example;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

/** Драйвер програми для роботи з ієрархією книг, файлами та пошуком у колекції ArrayList. */
public class Main {

    private static final Scanner SCANNER = new Scanner(System.in);
    private static final List<Book> BOOKS = new ArrayList<>();
    private static final String DATA_FILE = "input.json";

    /** Допоміжний запис для спільних базових полів книги. */
    private record BaseBookData(String title, String author, int price, int year,
                                String country, int pages, Genre genre) {
    }

    /** Запускає програму, виводить шапку, завантажує дані з файлу та обробляє меню. */
    public static void main(String[] args) {
        printHeader();
        BOOKS.addAll(BookJsonStorage.loadFromJson(DATA_FILE));

        try {
            boolean working = true;
            while (working) {
                printMenu();
                String choice = readLine("Вибрано: ");

                switch (choice) {
                    case "1" -> searchObjectMenu();
                    case "2" -> createObjectMenu();
                    case "3" -> printAllBooks();
                    case "4" -> working = false;
                    default -> System.out.println("Виберіть вірний пункт меню.");
                }
            }
        } catch (NoSuchElementException e) {
            System.out.println("\nВведення завершено.");
        }

        BookJsonStorage.saveToJson(BOOKS, DATA_FILE);
        System.out.println("Роботу закінчено.");
        SCANNER.close();
    }

    /** Виводить інформаційну шапку програми. */
    private static void printHeader() {
        System.out.println("Практична робота №10");
        System.out.println("Виконав: Бондаренко К.О., група ІН-41/1");
    }

    /** Виводить пункти головного меню. */
    private static void printMenu() {
        System.out.println("\n1. Пошук об'єкта");
        System.out.println("2. Створити новий об'єкт");
        System.out.println("3. Вивести інформацію про всі об'єкти");
        System.out.println("4. Завершити роботу програми");
    }

    /** Відображає підменю пошуку об'єктів за різними критеріями. */
    private static void searchObjectMenu() {
        if (BOOKS.isEmpty()) {
            System.out.println("Список книг порожній. Пошук неможливий.");
            return;
        }

        boolean inSearchMenu = true;
        while (inSearchMenu) {
            System.out.println("\nОберіть критерій пошуку:");
            System.out.println("1. Пошук за назвою");
            System.out.println("2. Пошук за автором");
            System.out.println("3. Пошук за жанром");
            System.out.println("4. Пошук за максимальною ціною");
            System.out.println("0. Повернутися до головного меню");

            String choice = readLine("Вибрано: ");
            switch (choice) {
                case "1" -> {
                    String query = readNonEmptyLine("Введіть назву або частину назви: ");
                    printSearchResults(findByTitle(BOOKS, query));
                }
                case "2" -> {
                    String query = readNonEmptyLine("Введіть автора або частину імені: ");
                    printSearchResults(findByAuthor(BOOKS, query));
                }
                case "3" -> {
                    Genre genre = readGenre();
                    printSearchResults(findByGenre(BOOKS, genre));
                }
                case "4" -> {
                    int maxPrice = readInt("Введіть максимальну ціну: ");
                    if (maxPrice <= 0) {
                        System.out.println("Ціна має бути більшою за 0.");
                    } else {
                        printSearchResults(findByMaxPrice(BOOKS, maxPrice));
                    }
                }
                case "0" -> {
                    System.out.println("Повернення до головного меню.");
                    inSearchMenu = false;
                }
                default -> System.out.println("Виберіть вірний пункт меню.");
            }
        }
    }

    /** Шукає книги за частковим збігом назви без урахування регістру. */
    public static List<Book> findByTitle(List<Book> books, String query) {
        List<Book> results = new ArrayList<>();
        String normalized = query.trim().toLowerCase();
        for (int i = 0; i < books.size(); i++) {
            Book book = books.get(i);
            if (book.getTitle().toLowerCase().contains(normalized)) {
                results.add(book);
            }
        }
        return results;
    }

    /** Шукає книги за частковим збігом автора без урахування регістру. */
    public static List<Book> findByAuthor(List<Book> books, String query) {
        List<Book> results = new ArrayList<>();
        String normalized = query.trim().toLowerCase();
        for (int i = 0; i < books.size(); i++) {
            Book book = books.get(i);
            if (book.getAuthor().toLowerCase().contains(normalized)) {
                results.add(book);
            }
        }
        return results;
    }

    /** Шукає книги за точним збігом жанру. */
    public static List<Book> findByGenre(List<Book> books, Genre genre) {
        List<Book> results = new ArrayList<>();
        for (int i = 0; i < books.size(); i++) {
            Book book = books.get(i);
            if (book.getGenre() == genre) {
                results.add(book);
            }
        }
        return results;
    }

    /** Шукає книги, ціна яких не перевищує задану межу. */
    public static List<Book> findByMaxPrice(List<Book> books, int maxPrice) {
        List<Book> results = new ArrayList<>();
        for (int i = 0; i < books.size(); i++) {
            Book book = books.get(i);
            if (book.getPrice() <= maxPrice) {
                results.add(book);
            }
        }
        return results;
    }

    /** Виводить результати пошуку або повідомлення про їх відсутність. */
    private static void printSearchResults(List<Book> results) {
        if (results.isEmpty()) {
            System.out.println("Жоден об'єкт не відповідає умовам пошуку.");
            return;
        }
        System.out.println("\nЗнайдено об'єктів: " + results.size());
        for (int i = 0; i < results.size(); i++) {
            System.out.println((i + 1) + ". " + results.get(i));
        }
    }

    /** Відображає підменю вибору типу об'єкта з можливістю повернення. */
    private static void createObjectMenu() {
        System.out.println("\nОберіть тип об'єкта:");
        System.out.println("1. Базова книга Book");
        System.out.println("2. Електронна книга EBook");
        System.out.println("3. Паперова книга PaperBook");
        System.out.println("4. Аудіокнига AudioBook");
        System.out.println("5. Інтерактивна книга InteractiveBook");
        System.out.println("0. Повернутися до головного меню");

        String choice = readLine("Вибрано: ");
        switch (choice) {
            case "1" -> createBook();
            case "2" -> createEBook();
            case "3" -> createPaperBook();
            case "4" -> createAudioBook();
            case "5" -> createInteractiveBook();
            case "0" -> System.out.println("Повернення до головного меню.");
            default -> System.out.println("Виберіть вірний пункт меню.");
        }
    }

    /** Зчитує спільні базові поля для будь-якого типу книги. */
    private static BaseBookData readBaseBookData() {
        String title = readNonEmptyLine("Назва: ");
        String author = readNonEmptyLine("Автор: ");
        int price = readInt("Ціна: ");
        int year = readInt("Рік видання: ");
        String country = readNonEmptyLine("Країна видання: ");
        int pages = readInt("Сторінки: ");
        Genre genre = readGenre();
        return new BaseBookData(title, author, price, year, country, pages, genre);
    }

    /** Створює базову книгу та додає її до спільної колекції. */
    private static void createBook() {
        System.out.println("\nВведіть дані для базової книги:");
        BaseBookData base = readBaseBookData();

        try {
            Book book = new Book(base.title(), base.author(), base.price(), base.year(),
                    base.country(), base.pages(), base.genre());
            BOOKS.add(book);
            System.out.println("Книгу додано: " + book);
        } catch (IllegalArgumentException e) {
            System.out.println("Помилка: " + e.getMessage());
            System.out.println("Книгу не створено.");
        }
    }

    /** Створює електронну книгу та додає її до спільної колекції. */
    private static void createEBook() {
        System.out.println("\nВведіть дані для електронної книги:");
        BaseBookData base = readBaseBookData();
        String fileFormat = readNonEmptyLine("Формат файлу: ");
        double fileSizeMb = readDouble("Розмір файлу МБ: ");

        try {
            Book eBook = new EBook(base.title(), base.author(), base.price(), base.year(),
                    base.country(), base.pages(), base.genre(), fileFormat, fileSizeMb);
            BOOKS.add(eBook);
            System.out.println("Електронну книгу додано: " + eBook);
        } catch (IllegalArgumentException e) {
            System.out.println("Помилка: " + e.getMessage());
            System.out.println("Електронну книгу не створено.");
        }
    }

    /** Створює паперову книгу та додає її до спільної колекції. */
    private static void createPaperBook() {
        System.out.println("\nВведіть дані для паперової книги:");
        BaseBookData base = readBaseBookData();
        String coverType = readNonEmptyLine("Тип обкладинки: ");
        int weightGrams = readInt("Вага книги г: ");

        try {
            Book paperBook = new PaperBook(base.title(), base.author(), base.price(), base.year(),
                    base.country(), base.pages(), base.genre(), coverType, weightGrams);
            BOOKS.add(paperBook);
            System.out.println("Паперову книгу додано: " + paperBook);
        } catch (IllegalArgumentException e) {
            System.out.println("Помилка: " + e.getMessage());
            System.out.println("Паперову книгу не створено.");
        }
    }

    /** Створює аудіокнигу та додає її до спільної колекції. */
    private static void createAudioBook() {
        System.out.println("\nВведіть дані для аудіокниги:");
        BaseBookData base = readBaseBookData();
        String narrator = readNonEmptyLine("Диктор: ");
        int durationMinutes = readInt("Тривалість (хв): ");

        try {
            Book audioBook = new AudioBook(base.title(), base.author(), base.price(), base.year(),
                    base.country(), base.pages(), base.genre(), narrator, durationMinutes);
            BOOKS.add(audioBook);
            System.out.println("Аудіокнигу додано: " + audioBook);
        } catch (IllegalArgumentException e) {
            System.out.println("Помилка: " + e.getMessage());
            System.out.println("Аудіокнигу не створено.");
        }
    }

    /** Створює інтерактивну книгу та додає її до спільної колекції. */
    private static void createInteractiveBook() {
        System.out.println("\nВведіть дані для інтерактивної книги:");
        BaseBookData base = readBaseBookData();
        String platform = readNonEmptyLine("Платформа книги: ");
        int interactiveElements = readInt("Кількість інтерактивних елементів: ");

        try {
            Book interactiveBook = new InteractiveBook(base.title(), base.author(), base.price(), base.year(),
                    base.country(), base.pages(), base.genre(), platform, interactiveElements);
            BOOKS.add(interactiveBook);
            System.out.println("Інтерактивну книгу додано: " + interactiveBook);
        } catch (IllegalArgumentException e) {
            System.out.println("Помилка: " + e.getMessage());
            System.out.println("Інтерактивну книгу не створено.");
        }
    }

    /** Виводить список жанрів та повертає обраний елемент Genre. */
    private static Genre readGenre() {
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

            for (Genre candidate : genres) {
                if (candidate.getDisplayName().equalsIgnoreCase(input)
                        || candidate.name().equalsIgnoreCase(input)) {
                    return candidate;
                }
            }
            System.out.println("Невідомий жанр. Введіть номер від 1 до " + genres.length + " або назву.");
        }
    }

    /** Поліморфно виводить список усіх створених книг через базовий тип Book. */
    private static void printAllBooks() {
        if (BOOKS.isEmpty()) {
            System.out.println("Список книг порожній.");
            return;
        }
        System.out.println("\nСписок книг:");
        for (int i = 0; i < BOOKS.size(); i++) {
            Book book = BOOKS.get(i);
            System.out.println((i + 1) + ". " + book);
        }
    }

    /** Зчитує рядок з клавіатури без крайніх пробілів. */
    private static String readLine(String prompt) {
        System.out.print(prompt);
        return SCANNER.nextLine().trim();
    }

    /** Зчитує непорожній рядок з клавіатури. */
    private static String readNonEmptyLine(String prompt) {
        while (true) {
            String line = readLine(prompt);
            if (!line.isEmpty()) {
                return line;
            }
            System.out.println("Значення повинно бути заповненим.");
        }
    }

    /** Зчитує ціле число з обробкою некоректного введення. */
    private static int readInt(String prompt) {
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
    private static double readDouble(String prompt) {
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