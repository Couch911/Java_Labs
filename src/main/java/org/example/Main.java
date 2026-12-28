package org.example;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

/** Драйвер програми для роботи з бібліотекою книг, файлами JSON, пошуком та сортуванням. */
public class Main {

    private static final Scanner SCANNER = new Scanner(System.in);
    private static final Library LIBRARY = new Library("Центральна бібліотека", "м. Суми, вул. Соборна, 1");
    private static final String DATA_FILE = "input.json";

    /** Допоміжний запис для спільних базових полів книги. */
    private record BaseBookData(String title, String author, int price, int year,
                                String country, int pages, Genre genre) {
    }

    /** Запускає програму, виводить шапку, завантажує дані у бібліотеку та обробляє меню. */
    public static void main(String[] args) {
        printHeader();
        BookJsonStorage.loadLibraryFromJson(LIBRARY, DATA_FILE);

        try {
            boolean working = true;
            while (working) {
                printMenu();
                String choice = readLine("Вибрано: ");

                switch (choice) {
                    case "1" -> searchObjectMenu();
                    case "2" -> createObjectMenu();
                    case "3" -> printAllBooks();
                    case "4" -> sortBooksMenu();
                    case "0" -> working = false;
                    default -> System.out.println("Виберіть вірний пункт меню.");
                }
            }
        } catch (NoSuchElementException e) {
            System.out.println("\nВведення завершено.");
        }

        BookJsonStorage.saveLibraryToJson(LIBRARY, DATA_FILE);
        System.out.println("Роботу закінчено.");
        SCANNER.close();
    }

    /** Виводить інформаційну шапку програми. */
    private static void printHeader() {
        System.out.println("Практична робота №14");
        System.out.println("Виконав: Бондаренко К.О., група ІН-41/1");
        System.out.println(LIBRARY.getName() + " (" + LIBRARY.getAddress() + ")");
    }

    /** Виводить пункти головного меню. */
    private static void printMenu() {
        System.out.println("\n1. Пошук об'єкта");
        System.out.println("2. Створити новий об'єкт");
        System.out.println("3. Вивести інформацію про всі об'єкти");
        System.out.println("4. Вивести відсортовану інформацію про всі книги");
        System.out.println("0. Завершити роботу програми");
    }

    /** Відображає підменю пошуку об'єктів у бібліотеці за різними критеріями. */
    private static void searchObjectMenu() {
        if (LIBRARY.isEmpty()) {
            System.out.println("Бібліотека порожня. Пошук неможливий.");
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
                    printSearchResults(LIBRARY.findByTitle(query));
                }
                case "2" -> {
                    String query = readNonEmptyLine("Введіть автора або частину імені: ");
                    printSearchResults(LIBRARY.findByAuthor(query));
                }
                case "3" -> {
                    Genre genre = readGenre();
                    printSearchResults(LIBRARY.findByGenre(genre));
                }
                case "4" -> {
                    int maxPrice = readInt("Введіть максимальну ціну: ");
                    if (maxPrice <= 0) {
                        System.out.println("Ціна має бути більшою за 0.");
                    } else {
                        printSearchResults(LIBRARY.findByMaxPrice(maxPrice));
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

    /** Шукає книги за частковим збігом назви у переданому списку. */
    public static List<Book> findByTitle(List<Book> books, String query) {
        Library temp = new Library(LIBRARY.getName(), LIBRARY.getAddress());
        for (int i = 0; i < books.size(); i++) {
            temp.addNewBook(books.get(i), 1);
        }
        return temp.findByTitle(query);
    }

    /** Шукає книги за частковим збігом автора у переданому списку. */
    public static List<Book> findByAuthor(List<Book> books, String query) {
        Library temp = new Library(LIBRARY.getName(), LIBRARY.getAddress());
        for (int i = 0; i < books.size(); i++) {
            temp.addNewBook(books.get(i), 1);
        }
        return temp.findByAuthor(query);
    }

    /** Шукає книги за точним збігом жанру у переданому списку. */
    public static List<Book> findByGenre(List<Book> books, Genre genre) {
        Library temp = new Library(LIBRARY.getName(), LIBRARY.getAddress());
        for (int i = 0; i < books.size(); i++) {
            temp.addNewBook(books.get(i), 1);
        }
        return temp.findByGenre(genre);
    }

    /** Шукає книги за максимальною ціною у переданому списку. */
    public static List<Book> findByMaxPrice(List<Book> books, int maxPrice) {
        Library temp = new Library(LIBRARY.getName(), LIBRARY.getAddress());
        for (int i = 0; i < books.size(); i++) {
            temp.addNewBook(books.get(i), 1);
        }
        return temp.findByMaxPrice(maxPrice);
    }

    /** Виводить результати пошуку із зазначенням кількості примірників у бібліотеці. */
    private static void printSearchResults(List<Book> results) {
        if (results.isEmpty()) {
            System.out.println("Жоден об'єкт не відповідає умовам пошуку.");
            return;
        }
        System.out.println("\nЗнайдено об'єктів: " + results.size());
        for (int i = 0; i < results.size(); i++) {
            Book book = results.get(i);
            int quantity = LIBRARY.getQuantity(book);
            System.out.println((i + 1) + ". [Кількість: " + quantity + "] " + book);
        }
    }

    /** Відображає підменю вибору типу об'єкта з можливістю повернення. */
    private static void createObjectMenu() {
        System.out.println("\nОберіть тип об'єкта:");
        System.out.println("1. Електронна книга EBook");
        System.out.println("2. Паперова книга PaperBook");
        System.out.println("3. Аудіокнига AudioBook");
        System.out.println("4. Інтерактивна книга InteractiveBook");
        System.out.println("0. Повернутися до головного меню");

        String choice = readLine("Вибрано: ");
        switch (choice) {
            case "1" -> createEBook();
            case "2" -> createPaperBook();
            case "3" -> createAudioBook();
            case "4" -> createInteractiveBook();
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

    /** Створює електронну книгу та додає її до бібліотеки. */
    private static void createEBook() {
        System.out.println("\nВведіть дані для електронної книги:");
        BaseBookData base = readBaseBookData();
        String fileFormat = readNonEmptyLine("Формат файлу: ");
        double fileSizeMb = readDouble("Розмір файлу МБ: ");
        int quantity = readInt("Кількість примірників: ");

        try {
            Book eBook = new EBook(base.title(), base.author(), base.price(), base.year(),
                    base.country(), base.pages(), base.genre(), fileFormat, fileSizeMb);
            LIBRARY.addNewBook(eBook, quantity);
            System.out.println("Електронну книгу додано (кількість: " + LIBRARY.getQuantity(eBook) + "): " + eBook);
        } catch (IllegalArgumentException e) {
            System.out.println("Помилка: " + e.getMessage());
            System.out.println("Електронну книгу не створено.");
        }
    }

    /** Створює паперову книгу та додає її до бібліотеки. */
    private static void createPaperBook() {
        System.out.println("\nВведіть дані для паперової книги:");
        BaseBookData base = readBaseBookData();
        String coverType = readNonEmptyLine("Тип обкладинки: ");
        int weightGrams = readInt("Вага книги г: ");
        int quantity = readInt("Кількість примірників: ");

        try {
            Book paperBook = new PaperBook(base.title(), base.author(), base.price(), base.year(),
                    base.country(), base.pages(), base.genre(), coverType, weightGrams);
            LIBRARY.addNewBook(paperBook, quantity);
            System.out.println("Паперову книгу додано (кількість: " + LIBRARY.getQuantity(paperBook) + "): " + paperBook);
        } catch (IllegalArgumentException e) {
            System.out.println("Помилка: " + e.getMessage());
            System.out.println("Паперову книгу не створено.");
        }
    }

    /** Створює аудіокнигу та додає її до бібліотеки. */
    private static void createAudioBook() {
        System.out.println("\nВведіть дані для аудіокниги:");
        BaseBookData base = readBaseBookData();
        String narrator = readNonEmptyLine("Диктор: ");
        int durationMinutes = readInt("Тривалість (хв): ");
        int quantity = readInt("Кількість примірників: ");

        try {
            Book audioBook = new AudioBook(base.title(), base.author(), base.price(), base.year(),
                    base.country(), base.pages(), base.genre(), narrator, durationMinutes);
            LIBRARY.addNewBook(audioBook, quantity);
            System.out.println("Аудіокнигу додано (кількість: " + LIBRARY.getQuantity(audioBook) + "): " + audioBook);
        } catch (IllegalArgumentException e) {
            System.out.println("Помилка: " + e.getMessage());
            System.out.println("Аудіокнигу не створено.");
        }
    }

    /** Створює інтерактивну книгу та додає її до бібліотеки. */
    private static void createInteractiveBook() {
        System.out.println("\nВведіть дані для інтерактивної книги:");
        BaseBookData base = readBaseBookData();
        String platform = readNonEmptyLine("Платформа книги: ");
        int interactiveElements = readInt("Кількість інтерактивних елементів: ");
        int quantity = readInt("Кількість примірників: ");

        try {
            Book interactiveBook = new InteractiveBook(base.title(), base.author(), base.price(), base.year(),
                    base.country(), base.pages(), base.genre(), platform, interactiveElements);
            LIBRARY.addNewBook(interactiveBook, quantity);
            System.out.println("Інтерактивну книгу додано (кількість: " + LIBRARY.getQuantity(interactiveBook) + "): " + interactiveBook);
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

    /** Поліморфно виводить усі книги бібліотеки разом із кількістю примірників. */
    private static void printAllBooks() {
        if (LIBRARY.isEmpty()) {
            System.out.println("Бібліотека порожня.");
            return;
        }
        List<Book> books = LIBRARY.getBooks();
        System.out.println("\nКниги у бібліотеці \"" + LIBRARY.getName() + "\":");
        for (int i = 0; i < books.size(); i++) {
            System.out.println((i + 1) + ". [Кількість: " + LIBRARY.getQuantity(i) + "] " + books.get(i));
        }
    }

    /** Відображає підменю вибору критерію сортування книг. */
    private static void sortBooksMenu() {
        if (LIBRARY.isEmpty()) {
            System.out.println("Бібліотека порожня.");
            return;
        }

        boolean inSortMenu = true;
        while (inSortMenu) {
            System.out.println("\nОберіть критерій сортування:");
            System.out.println("1. Сортувати за ціною");
            System.out.println("2. Сортувати за роком видання");
            System.out.println("3. Сортувати за кількістю сторінок");
            System.out.println("4. Сортувати за автором");
            System.out.println("0. Повернутися в головне меню");

            String choice = readLine("Вибрано: ");
            switch (choice) {
                case "1":
                    printSortedResult(sortByPrice(LIBRARY.getBooks()), "за ціною");
                    break;
                case "2":
                    printSortedResult(sortByYear(LIBRARY.getBooks()), "за роком видання");
                    break;
                case "3":
                    printSortedResult(sortByPages(LIBRARY.getBooks()), "за кількістю сторінок");
                    break;
                case "4":
                    printSortedResult(sortByAuthor(LIBRARY.getBooks()), "за автором");
                    break;
                case "0":
                    System.out.println("Повернення до головного меню.");
                    inSortMenu = false;
                    break;
                default:
                    System.out.println("Виберіть вірний пункт меню.");
                    break;
            }
        }
    }

    /** Сортує копію списку книг за ціною за допомогою анонімного Comparator. */
    public static List<Book> sortByPrice(List<Book> books) {
        List<Book> sorted = new ArrayList<>(books);
        Comparator<Book> cmp = new Comparator<Book>() {
            @Override
            public int compare(Book o1, Book o2) {
                return Integer.compare(o1.getPrice(), o2.getPrice());
            }
        };
        Collections.sort(sorted, cmp);
        return sorted;
    }

    /** Сортує копію списку книг за роком видання за допомогою анонімного Comparator. */
    public static List<Book> sortByYear(List<Book> books) {
        List<Book> sorted = new ArrayList<>(books);
        Comparator<Book> cmp = new Comparator<Book>() {
            @Override
            public int compare(Book o1, Book o2) {
                return Integer.compare(o1.getYear(), o2.getYear());
            }
        };
        Collections.sort(sorted, cmp);
        return sorted;
    }

    /** Сортує копію списку книг за кількістю сторінок за допомогою анонімного Comparator. */
    public static List<Book> sortByPages(List<Book> books) {
        List<Book> sorted = new ArrayList<>(books);
        Comparator<Book> cmp = new Comparator<Book>() {
            @Override
            public int compare(Book o1, Book o2) {
                return Integer.compare(o1.getPages(), o2.getPages());
            }
        };
        Collections.sort(sorted, cmp);
        return sorted;
    }

    /** Сортує копію списку книг за автором за допомогою анонімного Comparator. */
    public static List<Book> sortByAuthor(List<Book> books) {
        List<Book> sorted = new ArrayList<>(books);
        Comparator<Book> cmp = new Comparator<Book>() {
            @Override
            public int compare(Book o1, Book o2) {
                return o1.getAuthor().compareToIgnoreCase(o2.getAuthor());
            }
        };
        Collections.sort(sorted, cmp);
        return sorted;
    }

    /** Виводить відсортований список книг разом із кількістю примірників. */
    private static void printSortedResult(List<Book> sortedBooks, String criteriaLabel) {
        System.out.println("\nВідсортовані книги (" + criteriaLabel + "):");
        for (int i = 0; i < sortedBooks.size(); i++) {
            Book book = sortedBooks.get(i);
            System.out.println((i + 1) + ". [Кількість: " + LIBRARY.getQuantity(book) + "] " + book);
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