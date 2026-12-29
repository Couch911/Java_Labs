package org.example;

import java.util.Objects;

/** Клас, що описує інтерактивну книгу. */
public class InteractiveBook extends Book {

    private String platform;
    private int interactiveElements;

    /** Створює інтерактивну книгу із заданими параметрами. */
    public InteractiveBook(String title, String author, int price, int year,
                           String country, int pages, Genre genre,
                           String platform, int interactiveElements) {
        super(title, author, price, year, country, pages, genre);
        setPlatform(platform);
        setInteractiveElements(interactiveElements);
    }

    /** Створює копію існуючої інтерактивної книги. */
    public InteractiveBook(InteractiveBook other) {
        super(other);
        this.platform = other.platform;
        this.interactiveElements = other.interactiveElements;
    }

    /** Повертає платформу інтерактивної книги. */
    public String getPlatform() {
        return platform;
    }

    /** Встановлює платформу інтерактивної книги. */
    public void setPlatform(String platform) {
        this.platform = checkEmpty(platform, "Платформа книги");
    }

    /** Повертає кількість інтерактивних елементів. */
    public int getInteractiveElements() {
        return interactiveElements;
    }

    /** Встановлює кількість інтерактивних елементів. */
    public void setInteractiveElements(int interactiveElements) {
        if (interactiveElements <= 0) {
            throw new IllegalArgumentException("Кількість елементів має бути більше 0, наразі " + interactiveElements);
        }
        this.interactiveElements = interactiveElements;
    }

    /** Повертає текстове представлення інтерактивної книги. */
    @Override
    public String toString() {
        return "InteractiveBook{title='" + getTitle() + "', author='" + getAuthor() + "', price=" + getPrice()
                + ", year=" + getYear() + ", country='" + getCountry() + "', pages=" + getPages()
                + ", genre='" + getGenre() + "', platform='" + platform
                + "', interactiveElements=" + interactiveElements + ", uuid=" + getUuid() + "}";
    }

    /** Порівнює інтерактивну книгу з іншим об'єктом за всіма полями. */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        InteractiveBook that = (InteractiveBook) o;
        return interactiveElements == that.interactiveElements
                && Objects.equals(platform, that.platform);
    }

    /** Обчислює хеш-код інтерактивної книги. */
    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), platform, interactiveElements);
    }
}