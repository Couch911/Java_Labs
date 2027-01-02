package org.example;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;
import java.util.UUID;

/** Драйвер програми для роботи з бібліотекою книг, модифікацією, видаленням, пошуком та сортуванням. */
public class Main {

    private static final Scanner SCANNER = new Scanner(System.in);
    private static final ConsoleInput INPUT = new ConsoleInput(SCANNER);
    private static final Library LIBRARY = new Library("Центральна бібліотека", "м. Суми, вул. Соборна, 1");
    private static final String DATA_FILE = "input.json";

    /** Запускає програму, виводить шапку, завантажує дані у бібліотеку та обробляє меню. */
    public static void main(String[] args) {
        printHeader();
        BookJsonStorage.loadLibraryFromJson(LIBRARY, DATA_FILE);

        try {
            boolean working = true;
            while (working) {
                printMenu();
                String choice = INPUT.readLine("Вибрано: ");

                switch (choice) {
                    case "1" -> searchObjectMenu();
                    case "2" -> createObjectMenu();
                    case "3" -> modifyBookMenu();
                    case "4" -> deleteBookMenu();
                    case "5" -> printAllBooks();
                    case "6" -> sortBooksMenu();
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
        System.out.println("Лабораторна робота №18");
        System.out.println("Виконав: Бондаренко К.О., група ІН-41/1");
        System.out.println(LIBRARY.getName() + " (" + LIBRARY.getAddress() + ")");
    }

    /** Виводить пункти головного меню. */
    private static void printMenu() {
        System.out.println("\n1. Пошук об'єкта");
        System.out.println("2. Створити новий об'єкт");
        System.out.println("3. Модифікувати книгу");
        System.out.println("4. Видалити книгу");
        System.out.println("5. Вивести інформацію про всі об'єкти");
        System.out.println("6. Вивести відсортовану інформацію про всі книги");
        System.out.println("0. Завершити роботу програми");
    }

    /** Дозволяє обрати книгу, змінити один із її атрибутів та оновити через Library.update(). */
    private static void modifyBookMenu() {
        if (LIBRARY.isEmpty()) {
            System.out.println("Бібліотека порожня. Модифікація неможлива.");
            return;
        }

        printAllBooks();
        int number = INPUT.readInt("Введіть номер книги для модифікації (0 для повернення): ");
        if (number == 0) {
            System.out.println("Повернення до головного меню.");
            return;
        }
        if (number < 1 || number > LIBRARY.size()) {
            System.out.println("Книгу з таким номером не знайдено.");
            return;
        }

        Book existing = LIBRARY.getBooks().get(number - 1);
        Book updated = copyBook(existing);

        System.out.println("\nОберіть атрибут для зміни:");
        System.out.println("1. Назва");
        System.out.println("2. Автор");
        System.out.println("3. Ціна");
        System.out.println("4. Рік видання");
        System.out.println("5. Країна видання");
        System.out.println("6. Кількість сторінок");
        System.out.println("7. Жанр");
        if (updated instanceof EBook) {
            System.out.println("8. Формат файлу");
            System.out.println("9. Розмір файлу (МБ)");
        } else if (updated instanceof PaperBook) {
            System.out.println("8. Тип обкладинки");
            System.out.println("9. Вага книги (г)");
        } else if (updated instanceof AudioBook) {
            System.out.println("8. Диктор");
            System.out.println("9. Тривалість (хв)");
        } else if (updated instanceof InteractiveBook) {
            System.out.println("8. Платформа");
            System.out.println("9. Кількість інтерактивних елементів");
        }
        System.out.println("0. Скасувати");

        String fieldChoice = INPUT.readLine("Вибрано: ");
        if ("0".equals(fieldChoice)) {
            System.out.println("Модифікацію скасовано.");
            return;
        }

        try {
            boolean applied = applyFieldChange(updated, fieldChoice);
            if (!applied) {
                System.out.println("Невірний пункт атрибута.");
                return;
            }

            LIBRARY.update(existing, updated);
            System.out.println("Книгу успішно оновлено: " + updated);
        } catch (InvalidFieldValueException e) {
            System.out.println("Помилка валідації: " + e.getMessage());
            System.out.println("Зміни не збережено.");
        } catch (ObjectNotFoundException e) {
            System.out.println("Помилка пошуку: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.println("Помилка: " + e.getMessage());
            System.out.println("Зміни не збережено.");
        }
    }

    /** Застосовує зміну обраного поля до копії книги. */
    private static boolean applyFieldChange(Book book, String choice) {
        switch (choice) {
            case "1" -> book.setTitle(INPUT.readNonEmptyLine("Нова назва: "));
            case "2" -> book.setAuthor(INPUT.readNonEmptyLine("Новий автор: "));
            case "3" -> book.setPrice(INPUT.readInt("Нова ціна: "));
            case "4" -> book.setYear(INPUT.readInt("Новий рік видання: "));
            case "5" -> book.setCountry(INPUT.readNonEmptyLine("Нова країна видання: "));
            case "6" -> book.setPages(INPUT.readInt("Нова кількість сторінок: "));
            case "7" -> book.setGenre(INPUT.readGenre());
            case "8" -> {
                if (book instanceof EBook) {
                    ((EBook) book).setFileFormat(INPUT.readNonEmptyLine("Новий формат файлу: "));
                } else if (book instanceof PaperBook) {
                    ((PaperBook) book).setCoverType(INPUT.readNonEmptyLine("Новий тип обкладинки: "));
                } else if (book instanceof AudioBook) {
                    ((AudioBook) book).setNarrator(INPUT.readNonEmptyLine("Новий диктор: "));
                } else if (book instanceof InteractiveBook) {
                    ((InteractiveBook) book).setPlatform(INPUT.readNonEmptyLine("Нова платформа: "));
                } else {
                    return false;
                }
            }
            case "9" -> {
                if (book instanceof EBook) {
                    ((EBook) book).setFileSizeMb(INPUT.readDouble("Новий розмір файлу (МБ): "));
                } else if (book instanceof PaperBook) {
                    ((PaperBook) book).setWeightGrams(INPUT.readInt("Нова вага книги (г): "));
                } else if (book instanceof AudioBook) {
                    ((AudioBook) book).setDurationMinutes(INPUT.readInt("Нова тривалість (хв): "));
                } else if (book instanceof InteractiveBook) {
                    ((InteractiveBook) book).setInteractiveElements(INPUT.readInt("Нова кількість інтерактивних елементів: "));
                } else {
                    return false;
                }
            }
            default -> {
                return false;
            }
        }
        return true;
    }

    /** Створює копію книги відповідного підкласу для безпечної модифікації. */
    private static Book copyBook(Book original) {
        if (original instanceof EBook) {
            return new EBook((EBook) original);
        } else if (original instanceof PaperBook) {
            return new PaperBook((PaperBook) original);
        } else if (original instanceof AudioBook) {
            return new AudioBook((AudioBook) original);
        } else if (original instanceof InteractiveBook) {
            return new InteractiveBook((InteractiveBook) original);
        }
        throw new InvalidFieldValueException("Непідтримуваний тип книги для копіювання.");
    }

    /** Дозволяє обрати книгу, підтвердити дію та видалити її через Library.delete(). */
    private static void deleteBookMenu() {
        if (LIBRARY.isEmpty()) {
            System.out.println("Бібліотека порожня. Видалення неможливе.");
            return;
        }

        printAllBooks();
        int number = INPUT.readInt("Введіть номер книги для видалення (0 для повернення): ");
        if (number == 0) {
            System.out.println("Повернення до головного меню.");
            return;
        }
        if (number < 1 || number > LIBRARY.size()) {
            System.out.println("Книгу з таким номером не знайдено.");
            return;
        }

        Book target = LIBRARY.getBooks().get(number - 1);
        System.out.println("Обрано для видалення: " + target);
        String confirm = INPUT.readLine("Підтвердити видалення? (так/ні): ");
        if (!confirm.equalsIgnoreCase("так") && !confirm.equalsIgnoreCase("yes") && !confirm.equalsIgnoreCase("y")) {
            System.out.println("Видалення скасовано.");
            return;
        }

        try {
            LIBRARY.delete(target);
            System.out.println("Книгу успішно видалено.");
        } catch (ObjectNotFoundException e) {
            System.out.println("Помилка видалення: " + e.getMessage());
        }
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
            System.out.println("5. Пошук за UUID");
            System.out.println("0. Повернутися до головного меню");

            String choice = INPUT.readLine("Вибрано: ");
            switch (choice) {
                case "1" -> printSearchResults(LIBRARY.findByTitle(INPUT.readNonEmptyLine("Введіть назву або частину назви: ")));
                case "2" -> printSearchResults(LIBRARY.findByAuthor(INPUT.readNonEmptyLine("Введіть автора або частину імені: ")));
                case "3" -> printSearchResults(LIBRARY.findByGenre(INPUT.readGenre()));
                case "4" -> {
                    int maxPrice = INPUT.readInt("Введіть максимальну ціну: ");
                    if (maxPrice <= 0) {
                        System.out.println("Ціна має бути більшою за 0.");
                    } else {
                        printSearchResults(LIBRARY.findByMaxPrice(maxPrice));
                    }
                }
                case "5" -> searchByUuid();
                case "0" -> {
                    System.out.println("Повернення до головного меню.");
                    inSearchMenu = false;
                }
                default -> System.out.println("Виберіть вірний пункт меню.");
            }
        }
    }

    /** Шукає книгу в бібліотеці за введеним рядком UUID. */
    private static void searchByUuid() {
        String rawUuid = INPUT.readNonEmptyLine("Введіть UUID: ");
        try {
            UUID targetUuid = UUID.fromString(rawUuid);
            Book found = LIBRARY.findByUuid(targetUuid);
            if (found == null) {
                System.out.println("Книгу з UUID " + targetUuid + " не знайдено.");
            } else {
                System.out.println("Знайдено: [Кількість: " + LIBRARY.getQuantity(found) + "] " + found);
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Некоректний формат UUID. Приклад: 550e8400-e29b-41d4-a716-446655440000");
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
            System.out.println((i + 1) + ". [Кількість: " + LIBRARY.getQuantity(book) + "] " + book);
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

        String choice = INPUT.readLine("Вибрано: ");
        switch (choice) {
            case "1" -> createEBook();
            case "2" -> createPaperBook();
            case "3" -> createAudioBook();
            case "4" -> createInteractiveBook();
            case "0" -> System.out.println("Повернення до головного меню.");
            default -> System.out.println("Виберіть вірний пункт меню.");
        }
    }

    /** Створює електронну книгу та додає її до бібліотеки. */
    private static void createEBook() {
        System.out.println("\nВведіть дані для електронної книги:");
        ConsoleInput.BaseBookData base = INPUT.readBaseBookData();
        String fileFormat = INPUT.readNonEmptyLine("Формат файлу: ");
        double fileSizeMb = INPUT.readDouble("Розмір файлу МБ: ");
        int quantity = INPUT.readInt("Кількість примірників: ");

        try {
            Book eBook = new EBook(base.title(), base.author(), base.price(), base.year(),
                    base.country(), base.pages(), base.genre(), fileFormat, fileSizeMb);
            LIBRARY.addNewBook(eBook, quantity);
            System.out.println("Електронну книгу додано (кількість: " + LIBRARY.getQuantity(eBook) + "): " + eBook);
        } catch (InvalidFieldValueException e) {
            System.out.println("Помилка валідації: " + e.getMessage());
            System.out.println("Електронну книгу не створено.");
        } catch (IllegalArgumentException e) {
            System.out.println("Помилка: " + e.getMessage());
            System.out.println("Електронну книгу не створено.");
        }
    }

    /** Створює паперову книгу та додає її до бібліотеки. */
    private static void createPaperBook() {
        System.out.println("\nВведіть дані для паперової книги:");
        ConsoleInput.BaseBookData base = INPUT.readBaseBookData();
        String coverType = INPUT.readNonEmptyLine("Тип обкладинки: ");
        int weightGrams = INPUT.readInt("Вага книги г: ");
        int quantity = INPUT.readInt("Кількість примірників: ");

        try {
            Book paperBook = new PaperBook(base.title(), base.author(), base.price(), base.year(),
                    base.country(), base.pages(), base.genre(), coverType, weightGrams);
            LIBRARY.addNewBook(paperBook, quantity);
            System.out.println("Паперову книгу додано (кількість: " + LIBRARY.getQuantity(paperBook) + "): " + paperBook);
        } catch (InvalidFieldValueException e) {
            System.out.println("Помилка валідації: " + e.getMessage());
            System.out.println("Паперову книгу не створено.");
        } catch (IllegalArgumentException e) {
            System.out.println("Помилка: " + e.getMessage());
            System.out.println("Паперову книгу не створено.");
        }
    }

    /** Створює аудіокнигу та додає її до бібліотеки. */
    private static void createAudioBook() {
        System.out.println("\nВведіть дані для аудіокниги:");
        ConsoleInput.BaseBookData base = INPUT.readBaseBookData();
        String narrator = INPUT.readNonEmptyLine("Диктор: ");
        int durationMinutes = INPUT.readInt("Тривалість (хв): ");
        int quantity = INPUT.readInt("Кількість примірників: ");

        try {
            Book audioBook = new AudioBook(base.title(), base.author(), base.price(), base.year(),
                    base.country(), base.pages(), base.genre(), narrator, durationMinutes);
            LIBRARY.addNewBook(audioBook, quantity);
            System.out.println("Аудіокнигу додано (кількість: " + LIBRARY.getQuantity(audioBook) + "): " + audioBook);
        } catch (InvalidFieldValueException e) {
            System.out.println("Помилка валідації: " + e.getMessage());
            System.out.println("Аудіокнигу не створено.");
        } catch (IllegalArgumentException e) {
            System.out.println("Помилка: " + e.getMessage());
            System.out.println("Аудіокнигу не створено.");
        }
    }

    /** Створює інтерактивну книгу та додає її до бібліотеки. */
    private static void createInteractiveBook() {
        System.out.println("\nВведіть дані для інтерактивної книги:");
        ConsoleInput.BaseBookData base = INPUT.readBaseBookData();
        String platform = INPUT.readNonEmptyLine("Платформа книги: ");
        int interactiveElements = INPUT.readInt("Кількість інтерактивних елементів: ");
        int quantity = INPUT.readInt("Кількість примірників: ");

        try {
            Book interactiveBook = new InteractiveBook(base.title(), base.author(), base.price(), base.year(),
                    base.country(), base.pages(), base.genre(), platform, interactiveElements);
            LIBRARY.addNewBook(interactiveBook, quantity);
            System.out.println("Інтерактивну книгу додано (кількість: " + LIBRARY.getQuantity(interactiveBook) + "): " + interactiveBook);
        } catch (InvalidFieldValueException e) {
            System.out.println("Помилка валідації: " + e.getMessage());
            System.out.println("Інтерактивну книгу не створено.");
        } catch (IllegalArgumentException e) {
            System.out.println("Помилка: " + e.getMessage());
            System.out.println("Інтерактивну книгу не створено.");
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

            String choice = INPUT.readLine("Вибрано: ");
            switch (choice) {
                case "1" -> printSortedResult(sortByPrice(LIBRARY.getBooks()), "за ціною");
                case "2" -> printSortedResult(sortByYear(LIBRARY.getBooks()), "за роком видання");
                case "3" -> printSortedResult(sortByPages(LIBRARY.getBooks()), "за кількістю сторінок");
                case "4" -> printSortedResult(sortByAuthor(LIBRARY.getBooks()), "за автором");
                case "0" -> {
                    System.out.println("Повернення до головного меню.");
                    inSortMenu = false;
                }
                default -> System.out.println("Виберіть вірний пункт меню.");
            }
        }
    }

    /** Сортує копію списку книг за ціною за допомогою лямбда-виразу. */
    public static List<Book> sortByPrice(List<Book> books) {
        List<Book> sorted = new ArrayList<>(books);
        Comparator<Book> cmp = (o1, o2) -> Integer.compare(o1.getPrice(), o2.getPrice());
        Collections.sort(sorted, cmp);
        return sorted;
    }

    /** Сортує копію списку книг за роком видання за допомогою лямбда-виразу. */
    public static List<Book> sortByYear(List<Book> books) {
        List<Book> sorted = new ArrayList<>(books);
        Comparator<Book> cmp = (o1, o2) -> Integer.compare(o1.getYear(), o2.getYear());
        Collections.sort(sorted, cmp);
        return sorted;
    }

    /** Сортує копію списку книг за кількістю сторінок за допомогою лямбда-виразу. */
    public static List<Book> sortByPages(List<Book> books) {
        List<Book> sorted = new ArrayList<>(books);
        Comparator<Book> cmp = (o1, o2) -> Integer.compare(o1.getPages(), o2.getPages());
        Collections.sort(sorted, cmp);
        return sorted;
    }

    /** Сортує копію списку книг за автором за допомогою лямбда-виразу. */
    public static List<Book> sortByAuthor(List<Book> books) {
        List<Book> sorted = new ArrayList<>(books);
        Comparator<Book> cmp = (o1, o2) -> o1.getAuthor().compareToIgnoreCase(o2.getAuthor());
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
}