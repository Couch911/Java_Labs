package org.example;

import org.junit.jupiter.api.Test;

import java.time.Year;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BookTest {

    @Test
    void testBaseFieldsAndValidationThroughPaperBook() {
        Book book = new PaperBook("Кобзар", "Тарас Шевченко", 350, 1840, "Україна", 720, Genre.POETRY, "Тверда", 650);

        assertEquals("Кобзар", book.getTitle());
        assertEquals("Тарас Шевченко", book.getAuthor());
        assertEquals(350, book.getPrice());
        assertEquals(1840, book.getYear());
        assertEquals("Україна", book.getCountry());
        assertEquals(720, book.getPages());
        assertEquals(Genre.POETRY, book.getGenre());

        assertThrows(IllegalArgumentException.class, () ->
                new PaperBook("", "Тарас Шевченко", 100, 2020, "Україна", 200, Genre.FICTION, "Тверда", 300));
        assertThrows(IllegalArgumentException.class, () ->
                new PaperBook("Кобзар", "   ", 100, 2020, "Україна", 200, Genre.FICTION, "Тверда", 300));
        assertThrows(IllegalArgumentException.class, () ->
                new PaperBook("Кобзар", "Тарас Шевченко", 0, 2020, "Україна", 200, Genre.FICTION, "Тверда", 300));
        assertThrows(IllegalArgumentException.class, () ->
                new PaperBook("Кобзар", "Тарас Шевченко", 100, 0, "Україна", 200, Genre.FICTION, "Тверда", 300));
        assertThrows(IllegalArgumentException.class, () ->
                new PaperBook("Кобзар", "Тарас Шевченко", 100, Year.now().getValue() + 1, "Україна", 200, Genre.FICTION, "Тверда", 300));
        assertThrows(IllegalArgumentException.class, () ->
                new PaperBook("Кобзар", "Тарас Шевченко", 100, 2020, null, 200, Genre.FICTION, "Тверда", 300));
        assertThrows(IllegalArgumentException.class, () ->
                new PaperBook("Кобзар", "Тарас Шевченко", 100, 2020, "Україна", -10, Genre.FICTION, "Тверда", 300));
        assertThrows(IllegalArgumentException.class, () ->
                new PaperBook("Кобзар", "Тарас Шевченко", 100, 2020, "Україна", 200, null, "Тверда", 300));
    }

    @Test
    void testCreateValidEBookAndCopy() {
        EBook eBook = new EBook("Дюна", "Френк Герберт", 280, 1965, "США", 896, Genre.FANTASY, "epub", 5.4);

        assertEquals("EPUB", eBook.getFileFormat());
        assertEquals(5.4, eBook.getFileSizeMb(), 0.001);

        EBook copy = new EBook(eBook);
        assertEquals(eBook, copy);
        assertNotSame(eBook, copy);
    }

    @Test
    void testEBookValidationThrowsException() {
        assertThrows(IllegalArgumentException.class, () ->
                new EBook("Дюна", "Френк Герберт", 280, 1965, "США", 896, Genre.FANTASY, "", 5.4));
        assertThrows(IllegalArgumentException.class, () ->
                new EBook("Дюна", "Френк Герберт", 280, 1965, "США", 896, Genre.FANTASY, "PDF", 0));
        assertThrows(IllegalArgumentException.class, () ->
                new EBook("Дюна", "Френк Герберт", 280, 1965, "США", 896, Genre.FANTASY, "PDF", -2.5));
    }

    @Test
    void testCreateValidPaperBookAndCopy() {
        PaperBook paperBook = new PaperBook("1984", "Джордж Орвелл", 420, 1949, "Велика Британія", 328, Genre.FICTION, "Тверда", 480);

        assertEquals("Тверда", paperBook.getCoverType());
        assertEquals(480, paperBook.getWeightGrams());

        PaperBook copy = new PaperBook(paperBook);
        assertEquals(paperBook, copy);
        assertNotSame(paperBook, copy);
    }

    @Test
    void testPaperBookValidationThrowsException() {
        assertThrows(IllegalArgumentException.class, () ->
                new PaperBook("1984", "Джордж Орвелл", 420, 1949, "Велика Британія", 328, Genre.FICTION, " ", 480));
        assertThrows(IllegalArgumentException.class, () ->
                new PaperBook("1984", "Джордж Орвелл", 420, 1949, "Велика Британія", 328, Genre.FICTION, "М'яка", 0));
        assertThrows(IllegalArgumentException.class, () ->
                new PaperBook("1984", "Джордж Орвелл", 420, 1949, "Велика Британія", 328, Genre.FICTION, "М'яка", -150));
    }

    @Test
    void testCreateValidAudioBookAndCopy() {
        AudioBook audioBook = new AudioBook("Відьмак", "Анджей Сапковський", 390, 1993, "Польща", 320, Genre.FANTASY, "Петро Іванов", 640);

        assertEquals("Петро Іванов", audioBook.getNarrator());
        assertEquals(640, audioBook.getDurationMinutes());

        AudioBook copy = new AudioBook(audioBook);
        assertEquals(audioBook, copy);
        assertNotSame(audioBook, copy);
    }

    @Test
    void testAudioBookValidationThrowsException() {
        assertThrows(IllegalArgumentException.class, () ->
                new AudioBook("Відьмак", "Анджей Сапковський", 390, 1993, "Польща", 320, Genre.FANTASY, "", 640));
        assertThrows(IllegalArgumentException.class, () ->
                new AudioBook("Відьмак", "Анджей Сапковський", 390, 1993, "Польща", 320, Genre.FANTASY, "Петро Іванов", 0));
        assertThrows(IllegalArgumentException.class, () ->
                new AudioBook("Відьмак", "Анджей Сапковський", 390, 1993, "Польща", 320, Genre.FANTASY, "Петро Іванов", -120));
    }

    @Test
    void testCreateValidInteractiveBookAndCopy() {
        InteractiveBook interactiveBook = new InteractiveBook("Java для початківців", "Іван Петренко", 500, 2024, "Україна", 250, Genre.SCIENCE, "Web", 35);

        assertEquals("Web", interactiveBook.getPlatform());
        assertEquals(35, interactiveBook.getInteractiveElements());

        InteractiveBook copy = new InteractiveBook(interactiveBook);
        assertEquals(interactiveBook, copy);
        assertNotSame(interactiveBook, copy);
    }

    @Test
    void testInteractiveBookValidationThrowsException() {
        assertThrows(IllegalArgumentException.class, () ->
                new InteractiveBook("Java для початківців", "Іван Петренко", 500, 2024, "Україна", 250, Genre.SCIENCE, "  ", 35));
        assertThrows(IllegalArgumentException.class, () ->
                new InteractiveBook("Java для початківців", "Іван Петренко", 500, 2024, "Україна", 250, Genre.SCIENCE, "Web", 0));
        assertThrows(IllegalArgumentException.class, () ->
                new InteractiveBook("Java для початківців", "Іван Петренко", 500, 2024, "Україна", 250, Genre.SCIENCE, "Web", -5));
    }

    @Test
    void testPolymorphismInListAndToString() {
        List<Book> library = new ArrayList<>();
        library.add(new EBook("Чистий код", "Роберт Мартін", 550, 2008, "США", 464, Genre.SCIENCE, "pdf", 12.8));
        library.add(new PaperBook("Шерлок Холмс", "Артур Конан Дойл", 490, 1892, "Велика Британія", 610, Genre.DETECTIVE, "Тверда", 750));
        library.add(new AudioBook("Гобіт", "Дж. Р. Р. Толкін", 410, 1937, "Велика Британія", 310, Genre.FANTASY, "Олег Сидоров", 680));
        library.add(new InteractiveBook("Алгоритми", "Тарас Коваль", 620, 2023, "Україна", 300, Genre.SCIENCE, "iOS", 42));

        assertEquals(4, library.size());
        assertTrue(library.get(0).toString().startsWith("EBook{"));
        assertTrue(library.get(1).toString().startsWith("PaperBook{"));
        assertTrue(library.get(2).toString().startsWith("AudioBook{"));
        assertTrue(library.get(3).toString().startsWith("InteractiveBook{"));
    }

    @Test
    void testEqualsAndHashCodeAcrossHierarchy() {
        EBook eBook1 = new EBook("Дюна", "Френк Герберт", 280, 1965, "США", 896, Genre.FANTASY, "EPUB", 2.0);
        EBook eBook2 = new EBook("Дюна", "Френк Герберт", 280, 1965, "США", 896, Genre.FANTASY, "epub", 2.0);
        PaperBook paperBook = new PaperBook("Дюна", "Френк Герберт", 280, 1965, "США", 896, Genre.FANTASY, "Тверда", 500);
        AudioBook audioBook = new AudioBook("Дюна", "Френк Герберт", 280, 1965, "США", 896, Genre.FANTASY, "Олег Сидоров", 640);
        InteractiveBook interactiveBook = new InteractiveBook("Дюна", "Френк Герберт", 280, 1965, "США", 896, Genre.FANTASY, "Web", 10);

        assertEquals(eBook1, eBook2);
        assertEquals(eBook1.hashCode(), eBook2.hashCode());
        assertNotEquals(eBook1, paperBook);
        assertNotEquals(audioBook, interactiveBook);
    }

    @Test
    void testComparableSortingEmptySingleAndMultiple() {
        List<Book> emptyList = new ArrayList<>();
        Collections.sort(emptyList);
        assertTrue(emptyList.isEmpty());

        List<Book> singleList = new ArrayList<>();
        singleList.add(new EBook("Дюна", "Френк Герберт", 280, 1965, "США", 896, Genre.FANTASY, "EPUB", 5.4));
        Collections.sort(singleList);
        assertEquals("Дюна", singleList.get(0).getTitle());

        List<Book> multipleList = new ArrayList<>();
        multipleList.add(new PaperBook("Шерлок Холмс", "Артур Конан Дойл", 490, 1892, "Велика Британія", 610, Genre.DETECTIVE, "Тверда", 750));
        multipleList.add(new AudioBook("Відьмак", "Анджей Сапковський", 390, 1993, "Польща", 320, Genre.FANTASY, "Петро Іванов", 640));
        multipleList.add(new InteractiveBook("Алгоритми", "Тарас Коваль", 620, 2023, "Україна", 300, Genre.SCIENCE, "iOS", 42));
        multipleList.add(new EBook("Дюна", "Френк Герберт", 280, 1965, "США", 896, Genre.FANTASY, "EPUB", 5.4));

        Collections.sort(multipleList);

        assertEquals("Алгоритми", multipleList.get(0).getTitle());
        assertEquals("Відьмак", multipleList.get(1).getTitle());
        assertEquals("Дюна", multipleList.get(2).getTitle());
        assertEquals("Шерлок Холмс", multipleList.get(3).getTitle());
    }
}