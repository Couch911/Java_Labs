package org.example;

import java.util.Objects;
public class InteractiveBook extends Book {

    private String platform;
    private int interactiveElements;

    public InteractiveBook(String title, String author, int price, int year,
                           String country, int pages, Genre genre,
                           String platform, int interactiveElements) {
        super(title, author, price, year, country, pages, genre);
        setPlatform(platform);
        setInteractiveElements(interactiveElements);
    }

    public InteractiveBook(InteractiveBook other) {
        super(other);
        this.platform = other.platform;
        this.interactiveElements = other.interactiveElements;
    }

    public String getPlatform() {
        return platform;
    }

    public void setPlatform(String platform) {
        this.platform = checkEmpty(platform, "Платформа книги");
    }


    public int getInteractiveElements() {
        return interactiveElements;
    }

    public void setInteractiveElements(int interactiveElements) {
        if (interactiveElements <= 0) {
            throw new IllegalArgumentException("Кількість елементів має бути більше 0, наразі " + interactiveElements);
        }
        this.interactiveElements = interactiveElements;

    }
    @Override
    public String toString() {
        return "InteractiveBook{title='" + getTitle() + "', author='" + getAuthor() + "', "
                + "price=" + getPrice()
                + ", year=" + getYear() + ", country='" + getCountry() + "', pages=" + getPages()
                + ", genre='" + getGenre() + "', platform='" + platform
                + "', interactiveElements=" + interactiveElements + "}";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        InteractiveBook that = (InteractiveBook) o;
        return interactiveElements == that.interactiveElements
                && Objects.equals(platform, that.platform);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), platform, interactiveElements);
    }
}