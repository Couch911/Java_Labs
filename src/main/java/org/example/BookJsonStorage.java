package org.example;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Утилітний клас для збереження та завантаження ієрархії книг і бібліотеки у форматі JSON. */
public class BookJsonStorage {

    private static final Gson PLAIN_GSON = new Gson();
    private static final Gson PRETTY_GSON = new GsonBuilder().setPrettyPrinting().create();

    /** Зберігає бібліотеку з книгами та їх кількістю у JSON-файл. */
    public static void saveLibraryToJson(Library library, String fileName) {
        JsonArray array = new JsonArray();
        List<Book> books = library.getBooks();
        for (int i = 0; i < books.size(); i++) {
            Book book = books.get(i);
            JsonObject obj = toJsonObject(book);
            obj.addProperty("quantity", library.getQuantity(i));
            array.add(obj);
        }

        try (FileWriter writer = new FileWriter(fileName, StandardCharsets.UTF_8)) {
            PRETTY_GSON.toJson(array, writer);
            System.out.println("Дані бібліотеки збережено у файл " + fileName + " (" + books.size() + " позицій).");
        } catch (IOException e) {
            System.out.println("Помилка запису у файл " + fileName + ": " + e.getMessage());
        }
    }

    /** Зчитує книги з JSON-файлу та додає їх у бібліотеку через addNewBook. */
    public static void loadLibraryFromJson(Library library, String fileName) {
        File file = new File(fileName);
        if (!file.exists()) {
            System.out.println("Файл " + fileName + " не знайдено. Починаємо з порожньої бібліотеки.");
            return;
        }

        try (FileReader reader = new FileReader(file, StandardCharsets.UTF_8)) {
            JsonElement root = JsonParser.parseReader(reader);
            if (root == null || root.isJsonNull()) {
                return;
            }
            if (!root.isJsonArray()) {
                System.out.println("Помилка формату JSON: очікувався масив об'єктів.");
                return;
            }

            int loadedCount = 0;
            JsonArray array = root.getAsJsonArray();
            for (int i = 0; i < array.size(); i++) {
                try {
                    JsonElement element = array.get(i);
                    if (!element.isJsonObject()) {
                        throw new IllegalArgumentException("елемент не є JSON-об'єктом");
                    }
                    JsonObject obj = element.getAsJsonObject();
                    Book book = parseBook(obj);
                    int quantity = getOptionalQuantity(obj);
                    library.addNewBook(book, quantity);
                    loadedCount++;
                } catch (Exception e) {
                    System.out.println("Пропущено некоректний запис #" + (i + 1) + " у файлі: " + e.getMessage());
                }
            }
            System.out.println("Завантажено записів із " + fileName + ": " + loadedCount);
        } catch (IOException e) {
            System.out.println("Помилка читання файлу " + fileName + ": " + e.getMessage());
        } catch (JsonParseException e) {
            System.out.println("Помилка розбору JSON у файлі " + fileName + ": " + e.getMessage());
        }
    }

    /** Зберігає список книг у JSON-файл із зазначенням конкретного типу кожного об'єкта. */
    public static void saveToJson(List<Book> books, String fileName) {
        JsonArray array = new JsonArray();
        for (int i = 0; i < books.size(); i++) {
            array.add(toJsonObject(books.get(i)));
        }

        try (FileWriter writer = new FileWriter(fileName, StandardCharsets.UTF_8)) {
            PRETTY_GSON.toJson(array, writer);
            System.out.println("Дані успішно збережено у файл " + fileName + " (" + books.size() + " об'єктів).");
        } catch (IOException e) {
            System.out.println("Помилка запису у файл " + fileName + ": " + e.getMessage());
        }
    }

    /** Зчитує книги з JSON-файлу та повертає список валідних об'єктів. */
    public static List<Book> loadFromJson(String fileName) {
        List<Book> books = new ArrayList<>();
        File file = new File(fileName);
        if (!file.exists()) {
            System.out.println("Файл " + fileName + " не знайдено. Починаємо з порожнього списку.");
            return books;
        }

        try (FileReader reader = new FileReader(file, StandardCharsets.UTF_8)) {
            JsonElement root = JsonParser.parseReader(reader);
            if (root == null || root.isJsonNull()) {
                return books;
            }
            if (!root.isJsonArray()) {
                System.out.println("Помилка формату JSON: очікувався масив об'єктів.");
                return books;
            }

            JsonArray array = root.getAsJsonArray();
            for (int i = 0; i < array.size(); i++) {
                try {
                    JsonElement element = array.get(i);
                    if (!element.isJsonObject()) {
                        throw new IllegalArgumentException("елемент не є JSON-об'єктом");
                    }
                    Book book = parseBook(element.getAsJsonObject());
                    books.add(book);
                } catch (Exception e) {
                    System.out.println("Пропущено некоректний запис #" + (i + 1) + " у файлі: " + e.getMessage());
                }
            }
            System.out.println("Завантажено об'єктів із " + fileName + ": " + books.size());
        } catch (IOException e) {
            System.out.println("Помилка читання файлу " + fileName + ": " + e.getMessage());
        } catch (JsonParseException e) {
            System.out.println("Помилка розбору JSON у файлі " + fileName + ": " + e.getMessage());
        }

        return books;
    }

    private static JsonObject toJsonObject(Book book) {
        JsonObject obj = new JsonObject();
        obj.addProperty("type", book.getClass().getSimpleName());

        JsonObject fields = PLAIN_GSON.toJsonTree(book).getAsJsonObject();
        for (Map.Entry<String, JsonElement> entry : fields.entrySet()) {
            obj.add(entry.getKey(), entry.getValue());
        }
        return obj;
    }

    /** Відновлює конкретний об'єкт ієрархії Book із JSON-об'єкта з валідацією полів. */
    private static Book parseBook(JsonObject obj) {
        String type = getRequiredString(obj, "type");
        String title = getRequiredString(obj, "title");
        String author = getRequiredString(obj, "author");
        int price = getRequiredInt(obj, "price");
        int year = getRequiredInt(obj, "year");
        String country = getRequiredString(obj, "country");
        int pages = getRequiredInt(obj, "pages");
        Genre genre = parseGenre(getRequiredString(obj, "genre"));

        switch (type) {
            case "Book":
                throw new IllegalArgumentException("абстрактний клас Book не можна створити напряму");
            case "EBook":
                String fileFormat = getRequiredString(obj, "fileFormat");
                double fileSizeMb = getRequiredDouble(obj, "fileSizeMb");
                return new EBook(title, author, price, year, country, pages, genre, fileFormat, fileSizeMb);
            case "PaperBook":
                String coverType = getRequiredString(obj, "coverType");
                int weightGrams = getRequiredInt(obj, "weightGrams");
                return new PaperBook(title, author, price, year, country, pages, genre, coverType, weightGrams);
            case "AudioBook":
                String narrator = getRequiredString(obj, "narrator");
                int durationMinutes = getRequiredInt(obj, "durationMinutes");
                return new AudioBook(title, author, price, year, country, pages, genre, narrator, durationMinutes);
            case "InteractiveBook":
                String platform = getRequiredString(obj, "platform");
                int interactiveElements = getRequiredInt(obj, "interactiveElements");
                return new InteractiveBook(title, author, price, year, country, pages, genre, platform, interactiveElements);
            default:
                throw new IllegalArgumentException("невідомий тип книги '" + type + "'");
        }
    }

    private static int getOptionalQuantity(JsonObject obj) {
        JsonElement el = obj.get("quantity");
        if (el == null || el.isJsonNull()) {
            return 1;
        }
        if (!el.isJsonPrimitive() || !el.getAsJsonPrimitive().isNumber()) {
            throw new IllegalArgumentException("некоректне поле 'quantity'");
        }
        return el.getAsInt();
    }

    private static String getRequiredString(JsonObject obj, String key) {
        JsonElement el = obj.get(key);
        if (el == null || el.isJsonNull() || !el.isJsonPrimitive()) {
            throw new IllegalArgumentException("відсутнє або некоректне текстове поле '" + key + "'");
        }
        return el.getAsString();
    }

    private static int getRequiredInt(JsonObject obj, String key) {
        JsonElement el = obj.get(key);
        if (el == null || el.isJsonNull() || !el.isJsonPrimitive() || !el.getAsJsonPrimitive().isNumber()) {
            throw new IllegalArgumentException("відсутнє або некоректне ціле число '" + key + "'");
        }
        return el.getAsInt();
    }

    private static double getRequiredDouble(JsonObject obj, String key) {
        JsonElement el = obj.get(key);
        if (el == null || el.isJsonNull() || !el.isJsonPrimitive() || !el.getAsJsonPrimitive().isNumber()) {
            throw new IllegalArgumentException("відсутнє або некоректне дробове число '" + key + "'");
        }
        return el.getAsDouble();
    }

    private static Genre parseGenre(String value) {
        String trimmed = value.trim();
        Genre[] genres = Genre.values();
        for (int i = 0; i < genres.length; i++) {
            if (genres[i].name().equalsIgnoreCase(trimmed)
                    || genres[i].getDisplayName().equalsIgnoreCase(trimmed)) {
                return genres[i];
            }
        }
        throw new IllegalArgumentException("невідомий жанр '" + value + "'");
    }
}