package org.example;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BookJsonStorageTest {

    @TempDir
    Path tempDir;

    @Test
    void testSaveAndLoadAllFiveTypes() {
        List<Book> original = new ArrayList<>();
        original.add(new Book("Кобзар", "Тарас Шевченко", 350, 1840, "Україна", 720, Genre.POETRY));
        original.add(new EBook("Дюна", "Френк Герберт", 280, 1965, "США", 896, Genre.FANTASY, "epub", 5.4));
        original.add(new PaperBook("1984", "Джордж Орвелл", 420, 1949, "Велика Британія", 328, Genre.FICTION, "Тверда", 480));
        original.add(new AudioBook("Відьмак", "Анджей Сапковський", 390, 1993, "Польща", 320, Genre.FANTASY, "Петро Іванов", 640));
        original.add(new InteractiveBook("Java", "Іван Петренко", 500, 2024, "Україна", 250, Genre.SCIENCE, "Web", 35));

        Path file = tempDir.resolve("input.json");
        BookJsonStorage.saveToJson(original, file.toString());

        List<Book> loaded = BookJsonStorage.loadFromJson(file.toString());
        assertEquals(original.size(), loaded.size());
        assertEquals(original, loaded);
        assertInstanceOf(Book.class, loaded.get(0));
        assertInstanceOf(EBook.class, loaded.get(1));
        assertInstanceOf(PaperBook.class, loaded.get(2));
        assertInstanceOf(AudioBook.class, loaded.get(3));
        assertInstanceOf(InteractiveBook.class, loaded.get(4));
    }

    @Test
    void testLoadMissingFileReturnsEmptyList() {
        Path missing = tempDir.resolve("missing.json");
        List<Book> loaded = BookJsonStorage.loadFromJson(missing.toString());
        assertTrue(loaded.isEmpty());
    }

    @Test
    void testLoadSkipsInvalidRecordsAndKeepsValidOnes() throws IOException {
        Path file = tempDir.resolve("mixed.json");
        String json = """
                [
                  {
                    "type": "Book",
                    "title": "Захар Беркут",
                    "author": "Іван Франко",
                    "price": 200,
                    "year": 1883,
                    "country": "Україна",
                    "pages": 256,
                    "genre": "HISTORY"
                  },
                  {
                    "type": "Book",
                    "title": "",
                    "author": "Автор",
                    "price": -50,
                    "year": 2020,
                    "country": "Україна",
                    "pages": 100,
                    "genre": "FICTION"
                  },
                  {
                    "type": "UnknownBook",
                    "title": "Тест",
                    "author": "Автор",
                    "price": 100,
                    "year": 2020,
                    "country": "Україна",
                    "pages": 100,
                    "genre": "FICTION"
                  }
                ]
                """;
        Files.writeString(file, json, StandardCharsets.UTF_8);

        List<Book> loaded = BookJsonStorage.loadFromJson(file.toString());
        assertEquals(1, loaded.size());
        assertEquals("Захар Беркут", loaded.get(0).getTitle());
    }

    @Test
    void testLoadMalformedJsonReturnsEmptyList() throws IOException {
        Path file = tempDir.resolve("broken.json");
        Files.writeString(file, "{ це не валідний json", StandardCharsets.UTF_8);

        List<Book> loaded = BookJsonStorage.loadFromJson(file.toString());
        assertTrue(loaded.isEmpty());
    }
}