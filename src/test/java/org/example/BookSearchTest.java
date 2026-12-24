package org.example;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BookSearchTest {

    private List<Book> createSampleBooks() {
        List<Book> books = new ArrayList<>();
        books.add(new PaperBook("Кобзар", "Тарас Шевченко", 350, 1840, "Україна", 720, Genre.POETRY, "Тверда", 650));
        books.add(new EBook("Дюна", "Френк Герберт", 280, 1965, "США", 896, Genre.FANTASY, "epub", 5.4));
        books.add(new PaperBook("1984", "Джордж Орвелл", 420, 1949, "Велика Британія", 328, Genre.FICTION, "Тверда", 480));
        books.add(new AudioBook("Відьмак", "Анджей Сапковський", 390, 1993, "Польща", 320, Genre.FANTASY, "Петро Іванов", 640));
        books.add(new InteractiveBook("Java для початківців", "Іван Петренко", 500, 2024, "Україна", 250, Genre.SCIENCE, "Web", 35));
        return books;
    }

    @Test
    void testFindByTitleCaseInsensitive() {
        List<Book> books = createSampleBooks();
        List<Book> found = Main.findByTitle(books, "дюна");

        assertEquals(1, found.size());
        assertEquals("Дюна", found.get(0).getTitle());
        assertEquals(5, books.size());
    }

    @Test
    void testFindByAuthorPartialMatch() {
        List<Book> books = createSampleBooks();
        List<Book> found = Main.findByAuthor(books, "шевченко");

        assertEquals(1, found.size());
        assertEquals("Тарас Шевченко", found.get(0).getAuthor());
    }

    @Test
    void testFindByGenreReturnsAllMatching() {
        List<Book> books = createSampleBooks();
        List<Book> found = Main.findByGenre(books, Genre.FANTASY);

        assertEquals(2, found.size());
        assertEquals("Дюна", found.get(0).getTitle());
        assertEquals("Відьмак", found.get(1).getTitle());
    }

    @Test
    void testFindByMaxPriceAndNoMatches() {
        List<Book> books = createSampleBooks();
        List<Book> found = Main.findByMaxPrice(books, 390);
        List<Book> none = Main.findByTitle(books, "Неіснуюча книга");

        assertEquals(3, found.size());
        assertTrue(none.isEmpty());
    }
}