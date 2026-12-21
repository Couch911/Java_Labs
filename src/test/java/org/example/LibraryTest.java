package org.example;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LibraryTest {

    @TempDir
    Path tempDir;

    @Test
    void testAddNewBookIncreasesQuantityForDuplicate() {
        Library library = new Library("Центральна бібліотека", "м. Суми");
        Book book1 = new Book("Кобзар", "Тарас Шевченко", 350, 1840, "Україна", 720, Genre.POETRY);
        Book book1Copy = new Book("Кобзар", "Тарас Шевченко", 350, 1840, "Україна", 720, Genre.POETRY);
        EBook eBook = new EBook("Дюна", "Френк Герберт", 280, 1965, "США", 896, Genre.FANTASY, "EPUB", 5.4);

        library.addNewBook(book1, 2);
        library.addNewBook(eBook, 4);
        library.addNewBook(book1Copy, 3);

        assertEquals(2, library.size());
        assertEquals(5, library.getQuantity(book1));
        assertEquals(4, library.getQuantity(eBook));
    }

    @Test
    void testAddNewBookValidationThrowsException() {
        Library library = new Library("Центральна бібліотека", "м. Суми");
        Book book = new Book("1984", "Джордж Орвелл", 420, 1949, "Велика Британія", 328, Genre.FICTION);

        assertThrows(IllegalArgumentException.class, () -> library.addNewBook(null, 2));
        assertThrows(IllegalArgumentException.class, () -> library.addNewBook(book, 0));
        assertThrows(IllegalArgumentException.class, () -> library.addNewBook(book, -5));
        assertThrows(IllegalArgumentException.class, () -> new Library("  ", "Адреса"));
        assertThrows(IllegalArgumentException.class, () -> new Library("Назва", ""));
    }

    @Test
    void testSearchMethodsInLibrary() {
        Library library = new Library("Центральна бібліотека", "м. Суми");
        library.addNewBook(new Book("Кобзар", "Тарас Шевченко", 350, 1840, "Україна", 720, Genre.POETRY), 2);
        library.addNewBook(new EBook("Дюна", "Френк Герберт", 280, 1965, "США", 896, Genre.FANTASY, "EPUB", 5.4), 1);
        library.addNewBook(new AudioBook("Відьмак", "Анджей Сапковський", 390, 1993, "Польща", 320, Genre.FANTASY, "Петро Іванов", 640), 3);

        List<Book> byTitle = library.findByTitle("дюна");
        List<Book> byAuthor = library.findByAuthor("шевченко");
        List<Book> byGenre = library.findByGenre(Genre.FANTASY);
        List<Book> byPrice = library.findByMaxPrice(350);

        assertEquals(1, byTitle.size());
        assertEquals(1, byAuthor.size());
        assertEquals(2, byGenre.size());
        assertEquals(2, byPrice.size());
        assertEquals(3, library.size());
    }

    @Test
    void testSaveAndLoadLibraryWithQuantities() {
        Library original = new Library("Центральна бібліотека", "м. Суми");
        Book book = new Book("Кобзар", "Тарас Шевченко", 350, 1840, "Україна", 720, Genre.POETRY);
        EBook eBook = new EBook("Дюна", "Френк Герберт", 280, 1965, "США", 896, Genre.FANTASY, "EPUB", 5.4);
        InteractiveBook interactiveBook = new InteractiveBook("Java", "Іван Петренко", 500, 2024, "Україна", 250, Genre.SCIENCE, "Web", 35);

        original.addNewBook(book, 5);
        original.addNewBook(eBook, 2);
        original.addNewBook(interactiveBook, 7);

        Path file = tempDir.resolve("library.json");
        BookJsonStorage.saveLibraryToJson(original, file.toString());

        Library loaded = new Library("Центральна бібліотека", "м. Суми");
        BookJsonStorage.loadLibraryFromJson(loaded, file.toString());

        assertEquals(3, loaded.size());
        assertEquals(5, loaded.getQuantity(book));
        assertEquals(2, loaded.getQuantity(eBook));
        assertEquals(7, loaded.getQuantity(interactiveBook));
        assertInstanceOf(EBook.class, loaded.getBooks().get(1));
        assertInstanceOf(InteractiveBook.class, loaded.getBooks().get(2));
    }
}