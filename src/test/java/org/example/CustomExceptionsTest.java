package org.example;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

class CustomExceptionsTest {

    @Test
    void shouldThrowObjectNotFoundExceptionWhenDeletingNonExistingBook() {
        Library library = new Library("Центральна бібліотека", "м. Суми");
        EBook book = new EBook("Дюна", "Френк Герберт", 280, 1965, "США", 896, Genre.FANTASY, "EPUB", 5.4);

        assertThrows(ObjectNotFoundException.class, () -> {
            library.delete(book);
        });
    }

    @Test
    void shouldThrowObjectNotFoundExceptionWhenUpdatingNonExistingBook() {
        Library library = new Library("Центральна бібліотека", "м. Суми");
        PaperBook existing = new PaperBook("1984", "Джордж Орвелл", 420, 1949, "Велика Британія", 328, Genre.FICTION, "Тверда", 480);
        PaperBook updated = new PaperBook("1984", "Джордж Орвелл", 450, 1949, "Велика Британія", 328, Genre.FICTION, "Тверда", 480);

        assertThrows(ObjectNotFoundException.class, () -> {
            library.update(existing, updated);
        });
    }

    @Test
    void shouldThrowInvalidFieldValueExceptionWhenBookHasInvalidFields() {
        assertThrows(InvalidFieldValueException.class, () -> {
            new PaperBook("", "Тарас Шевченко", 350, 1840, "Україна", 720, Genre.POETRY, "Тверда", 650);
        });

        assertThrows(InvalidFieldValueException.class, () -> {
            new EBook("Дюна", "Френк Герберт", -100, 1965, "США", 896, Genre.FANTASY, "EPUB", 5.4);
        });
    }

    @Test
    void shouldThrowInvalidFieldValueExceptionWhenLibraryReceivesInvalidArguments() {
        Library library = new Library("Центральна бібліотека", "м. Суми");
        AudioBook book = new AudioBook("Відьмак", "Анджей Сапковський", 390, 1993, "Польща", 320, Genre.FANTASY, "Петро Іванов", 640);

        assertThrows(InvalidFieldValueException.class, () -> {
            library.addNewBook(book, 0);
        });

        assertThrows(InvalidFieldValueException.class, () -> {
            library.addNewBook(null, 2);
        });
    }
}