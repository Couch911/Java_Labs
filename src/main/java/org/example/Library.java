package org.example;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/** Клас-контейнер, що описує бібліотеку та зберігає колекцію книг із кількістю примірників. */
public class Library {

    private String name;
    private String address;
    private final ArrayList<Book> books;
    private final ArrayList<Integer> quantities;

    /** Створює бібліотеку із заданою назвою та адресою. */
    public Library(String name, String address) {
        setName(name);
        setAddress(address);
        this.books = new ArrayList<>();
        this.quantities = new ArrayList<>();
    }

    /** Повертає назву бібліотеки. */
    public String getName() {
        return name;
    }

    /** Встановлює назву бібліотеки. */
    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new InvalidFieldValueException("Назва бібліотеки не може бути порожньою");
        }
        this.name = name.trim();
    }

    /** Повертає адресу бібліотеки. */
    public String getAddress() {
        return address;
    }

    /** Встановлює адресу бібліотеки. */
    public void setAddress(String address) {
        if (address == null || address.isBlank()) {
            throw new InvalidFieldValueException("Адреса бібліотеки не може бути порожньою");
        }
        this.address = address.trim();
    }

    /** Додає книгу з указаною кількістю або збільшує кількість існуючої книги. */
    public void addNewBook(Book bk, int quantity) {
        if (bk == null) {
            throw new InvalidFieldValueException("Книга не може бути null");
        }
        if (quantity <= 0) {
            throw new InvalidFieldValueException("Кількість примірників має бути більшою за 0, отримано: " + quantity);
        }

        for (int i = 0; i < books.size(); i++) {
            if (books.get(i).equals(bk)) {
                quantities.set(i, quantities.get(i) + quantity);
                return;
            }
        }

        books.add(bk);
        quantities.add(quantity);
    }

    /** Оновлює існуючий об'єкт книги в колекції на новий або кидає ObjectNotFoundException. */
    public boolean update(Book existingObject, Book newObject) {
        if (newObject == null) {
            throw new InvalidFieldValueException("Новий об'єкт книги не може бути null");
        }
        if (existingObject == null) {
            throw new ObjectNotFoundException("Книгу для оновлення не знайдено");
        }

        int existingIndex = findIndex(existingObject);
        if (existingIndex == -1) {
            throw new ObjectNotFoundException("Книгу '" + existingObject.getTitle() + "' не знайдено в бібліотеці");
        }

        UUID originalUuid = books.get(existingIndex).getUuid();
        newObject.setUuid(originalUuid);

        for (int i = 0; i < books.size(); i++) {
            if (i != existingIndex && books.get(i).equals(newObject)) {
                quantities.set(i, quantities.get(i) + quantities.get(existingIndex));
                books.remove(existingIndex);
                quantities.remove(existingIndex);
                return true;
            }
        }

        books.set(existingIndex, newObject);
        return true;
    }

    /** Видаляє існуючий об'єкт книги з колекції або кидає ObjectNotFoundException. */
    public boolean delete(Book existingObject) {
        if (existingObject == null) {
            throw new ObjectNotFoundException("Книгу для видалення не знайдено");
        }

        int existingIndex = findIndex(existingObject);
        if (existingIndex == -1) {
            throw new ObjectNotFoundException("Книгу '" + existingObject.getTitle() + "' не знайдено в бібліотеці");
        }

        books.remove(existingIndex);
        quantities.remove(existingIndex);
        return true;
    }

    /** Знаходить індекс книги в колекції за equals або UUID. */
    private int findIndex(Book target) {
        for (int i = 0; i < books.size(); i++) {
            Book current = books.get(i);
            if (current.equals(target) || current.getUuid().equals(target.getUuid())) {
                return i;
            }
        }
        return -1;
    }

    /** Повертає незмінний список книг у бібліотеці. */
    public List<Book> getBooks() {
        return Collections.unmodifiableList(books);
    }

    /** Повертає кількість примірників книги за індексом у колекції. */
    public int getQuantity(int index) {
        return quantities.get(index);
    }

    /** Повертає кількість примірників для заданої книги або 0, якщо її немає. */
    public int getQuantity(Book bk) {
        for (int i = 0; i < books.size(); i++) {
            if (books.get(i).equals(bk)) {
                return quantities.get(i);
            }
        }
        return 0;
    }

    /** Повертає кількість унікальних позицій книг у бібліотеці. */
    public int size() {
        return books.size();
    }

    /** Перевіряє, чи порожня бібліотека. */
    public boolean isEmpty() {
        return books.isEmpty();
    }

    /** Шукає книгу в бібліотеці за її унікальним UUID. */
    public Book findByUuid(UUID uuid) {
        if (uuid == null) {
            return null;
        }
        for (int i = 0; i < books.size(); i++) {
            Book book = books.get(i);
            if (book.getUuid().equals(uuid)) {
                return book;
            }
        }
        return null;
    }

    /** Шукає книги за частковим збігом назви без урахування регістру. */
    public List<Book> findByTitle(String query) {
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
    public List<Book> findByAuthor(String query) {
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
    public List<Book> findByGenre(Genre genre) {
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
    public List<Book> findByMaxPrice(int maxPrice) {
        List<Book> results = new ArrayList<>();
        for (int i = 0; i < books.size(); i++) {
            Book book = books.get(i);
            if (book.getPrice() <= maxPrice) {
                results.add(book);
            }
        }
        return results;
    }
}