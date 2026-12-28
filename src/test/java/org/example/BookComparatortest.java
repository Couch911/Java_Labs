package org.example;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BookComparatorTest {

    private List<Book> createSampleBooks() {
        List<Book> books = new ArrayList<>();
        books.add(new PaperBook("Шерлок Холмс", "Артур Конан Дойл", 490, 1892, "Велика Британія", 610, Genre.DETECTIVE, "Тверда", 750));
        books.add(new EBook("Дюна", "Френк Герберт", 280, 1965, "США", 896, Genre.FANTASY, "EPUB", 5.4));
        books.add(new AudioBook("Відьмак", "Анджей Сапковський", 390, 1993, "Польща", 320, Genre.FANTASY, "Петро Іванов", 640));
        return books;
    }

    @Test
    void testSortByPrice() {
        List<Book> sorted = Main.sortByPrice(createSampleBooks());

        assertEquals(280, sorted.get(0).getPrice());
        assertEquals(390, sorted.get(1).getPrice());
        assertEquals(490, sorted.get(2).getPrice());
    }

    @Test
    void testSortByYear() {
        List<Book> sorted = Main.sortByYear(createSampleBooks());

        assertEquals(1892, sorted.get(0).getYear());
        assertEquals(1965, sorted.get(1).getYear());
        assertEquals(1993, sorted.get(2).getYear());
    }

    @Test
    void testSortByPages() {
        List<Book> sorted = Main.sortByPages(createSampleBooks());

        assertEquals(320, sorted.get(0).getPages());
        assertEquals(610, sorted.get(1).getPages());
        assertEquals(896, sorted.get(2).getPages());
    }

    @Test
    void testSortByAuthor() {
        List<Book> sorted = Main.sortByAuthor(createSampleBooks());

        assertEquals("Анджей Сапковський", sorted.get(0).getAuthor());
        assertEquals("Артур Конан Дойл", sorted.get(1).getAuthor());
        assertEquals("Френк Герберт", sorted.get(2).getAuthor());
    }

    @Test
    void testSortEmptySingleAndEqualValues() {
        assertTrue(Main.sortByPrice(new ArrayList<>()).isEmpty());

        List<Book> single = new ArrayList<>();
        single.add(new EBook("Дюна", "Френк Герберт", 280, 1965, "США", 896, Genre.FANTASY, "EPUB", 5.4));
        assertEquals(1, Main.sortByYear(single).size());

        List<Book> equalPrices = new ArrayList<>();
        equalPrices.add(new PaperBook("Кобзар", "Тарас Шевченко", 350, 1840, "Україна", 720, Genre.POETRY, "Тверда", 650));
        equalPrices.add(new EBook("Захар Беркут", "Іван Франко", 350, 1883, "Україна", 256, Genre.HISTORY, "PDF", 3.2));
        List<Book> sorted = Main.sortByPrice(equalPrices);

        assertEquals(350, sorted.get(0).getPrice());
        assertEquals(350, sorted.get(1).getPrice());
    }
}