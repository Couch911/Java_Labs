package org.example;

import java.time.Year;
import java.util.Objects;
import java.util.UUID;

/** Абстрактний базовий клас, що описує книгу з UUID, валідацією полів та підтримкою сортування. */
public abstract class Book implements Comparable<Book>, Identifiable {

    private UUID uuid;
    private String title;
    private String author;
    private int price;
    private int year;
    private String country;
    private int pages;
    private Genre genre;

    /** Створює книгу із заданими параметрами та генерує UUID. */
    public Book(String title, String author, int price, int year,
                String country, int pages, Genre genre) {
        this.uuid = UUID.randomUUID();
        setTitle(title);
        setAuthor(author);
        setPrice(price);
        setYear(year);
        setCountry(country);
        setPages(pages);
        setGenre(genre);
    }

    /** Створює копію існуючої книги з новим UUID. */
    public Book(Book other) {
        if (other == null) {
            throw new InvalidFieldValueException("Об'єкт для копіювання не може бути null");
        }
        this.uuid = UUID.randomUUID();
        this.title = other.title;
        this.author = other.author;
        this.price = other.price;
        this.year = other.year;
        this.country = other.country;
        this.pages = other.pages;
        this.genre = other.genre;
    }

    /** Повертає унікальний ідентифікатор книги. */
    @Override
    public UUID getUuid() {
        return uuid;
    }

    /** Встановлює UUID при відновленні книги з файлу. */
    void setUuid(UUID uuid) {
        if (uuid == null) {
            throw new InvalidFieldValueException("UUID не може бути null");
        }
        this.uuid = uuid;
    }

    /** Повертає коротке представлення книги з її UUID. */
    public String toShortString() {
        return getClass().getSimpleName() + ": " + title + " | UUID: " + uuid;
    }

    /** Повертає назву книги. */
    public String getTitle() {
        return title;
    }

    /** Встановлює назву книги. */
    public void setTitle(String title) {
        this.title = checkEmpty(title, "Назва");
    }

    /** Повертає автора книги. */
    public String getAuthor() {
        return author;
    }

    /** Встановлює автора книги. */
    public void setAuthor(String author) {
        this.author = checkEmpty(author, "Автор");
    }

    /** Повертає ціну книги. */
    public int getPrice() {
        return price;
    }

    /** Встановлює ціну книги. */
    public void setPrice(int price) {
        if (price <= 0) {
            throw new InvalidFieldValueException("Ціна повинна бути більшою за 0, отримано: " + price);
        }
        this.price = price;
    }

    /** Повертає рік видання книги. */
    public int getYear() {
        return year;
    }

    /** Встановлює рік видання книги. */
    public void setYear(int year) {
        int currentYear = Year.now().getValue();
        if (year < 1 || year > currentYear) {
            throw new InvalidFieldValueException("Рік видання повинен бути в межах 1-"
                    + currentYear + ", отримано: " + year);
        }
        this.year = year;
    }

    /** Повертає країну видання книги. */
    public String getCountry() {
        return country;
    }

    /** Встановлює країну видання книги. */
    public void setCountry(String country) {
        this.country = checkEmpty(country, "Країна");
    }

    /** Повертає кількість сторінок книги. */
    public int getPages() {
        return pages;
    }

    /** Встановлює кількість сторінок книги. */
    public void setPages(int pages) {
        if (pages <= 0) {
            throw new InvalidFieldValueException("Кількість сторінок повинна бути більшою за 0, отримано: " + pages);
        }
        this.pages = pages;
    }

    /** Повертає жанр книги. */
    public Genre getGenre() {
        return genre;
    }

    /** Встановлює жанр книги. */
    public void setGenre(Genre genre) {
        if (genre == null) {
            throw new InvalidFieldValueException("Жанр не може бути порожнім");
        }
        this.genre = genre;
    }

    /** Перевіряє, що рядок не null і не порожній. */
    protected String checkEmpty(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new InvalidFieldValueException(fieldName + " не може бути порожнім значенням");
        }
        return value.trim();
    }

    /** Порівнює книги за назвою, а при збігу — за автором і роком видання. */
    @Override
    public int compareTo(Book other) {
        if (other == null) {
            throw new NullPointerException("Неможливо порівняти книгу з null");
        }
        int titleComparison = this.title.compareToIgnoreCase(other.title);
        if (titleComparison != 0) {
            return titleComparison;
        }
        int authorComparison = this.author.compareToIgnoreCase(other.author);
        if (authorComparison != 0) {
            return authorComparison;
        }
        return Integer.compare(this.year, other.year);
    }

    /** Повертає текстове представлення книги. */
    @Override
    public String toString() {
        return "Book{title='" + title + "', author='" + author + "', price=" + price
                + ", year=" + year + ", country='" + country + "', pages=" + pages
                + ", genre='" + genre + "', uuid=" + uuid + "}";
    }

    /** Порівнює книгу з іншим об'єктом за всіма полями (без UUID). */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Book book = (Book) o;
        return price == book.price && year == book.year && pages == book.pages
                && Objects.equals(title, book.title)
                && Objects.equals(author, book.author)
                && Objects.equals(country, book.country)
                && genre == book.genre;
    }

    /** Обчислює хеш-код книги. */
    @Override
    public int hashCode() {
        return Objects.hash(title, author, price, year, country, pages, genre);
    }
}