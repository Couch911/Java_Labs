package org.example;

import java.util.Objects;

/** Клас, що описує аудіокнигу. */
public class AudioBook extends Book {

    private String narrator;
    private int durationMinutes;

    /** Створює аудіокнигу із заданими параметрами. */
    public AudioBook(String title, String author, int price, int year,
                     String country, int pages, Genre genre,
                     String narrator, int durationMinutes) {
        super(title, author, price, year, country, pages, genre);
        setNarrator(narrator);
        setDurationMinutes(durationMinutes);
    }

    /** Створює копію існуючої аудіокниги. */
    public AudioBook(AudioBook other) {
        super(other);
        this.narrator = other.narrator;
        this.durationMinutes = other.durationMinutes;
    }

    /** Повертає диктора аудіокниги. */
    public String getNarrator() {
        return narrator;
    }

    /** Встановлює диктора аудіокниги. */
    public void setNarrator(String narrator) {
        this.narrator = checkEmpty(narrator, "Диктор");
    }

    /** Повертає тривалість аудіокниги в хвилинах. */
    public int getDurationMinutes() {
        return durationMinutes;
    }

    /** Встановлює тривалість аудіокниги в хвилинах. */
    public void setDurationMinutes(int durationMinutes) {
        if (durationMinutes <= 0) {
            throw new IllegalArgumentException("Тривалість має бути більшою за 0, отримано: " + durationMinutes);
        }
        this.durationMinutes = durationMinutes;
    }

    /** Повертає текстове представлення аудіокниги. */
    @Override
    public String toString() {
        return "AudioBook{title='" + getTitle() + "', author='" + getAuthor() + "', price=" + getPrice()
                + ", year=" + getYear() + ", country='" + getCountry() + "', pages=" + getPages()
                + ", genre='" + getGenre() + "', narrator='" + narrator
                + "', durationMinutes=" + durationMinutes + ", uuid=" + getUuid() + "}";
    }

    /** Порівнює аудіокнигу з іншим об'єктом за всіма полями. */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        AudioBook audioBook = (AudioBook) o;
        return durationMinutes == audioBook.durationMinutes
                && Objects.equals(narrator, audioBook.narrator);
    }

    /** Обчислює хеш-код аудіокниги. */
    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), narrator, durationMinutes);
    }
}