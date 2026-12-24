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
    void testSaveAndLoadAllConcreteTypes() {
        List<Book> original = new ArrayList<>();
        original.add(new EBook("Дюна", "Френк Герберт", 280, 1965, "США", 896, Genre.FANTASY, "epub", 5.4));
        original.add(new PaperBook("1984", "Джордж Орвелл", 420, 1949, "Велика Британія", 328, Genre.FICTION, "Тверда", 480));
        original.add(new AudioBook("Відьмак", "Анджей Сапковський", 390, 1993, "Польща", 320, Genre.FANTASY, "Петро Іванов", 640));
        original.add(new InteractiveBook("Java для початківців", "Іван Петренко", 500, 2024, "Україна", 250, Genre.SCIENCE, "Web", 35));

        Path file = tempDir.resolve("input.json");
        BookJsonStorage.saveToJson(original, file.toString());

        List<Book> loaded = BookJsonStorage.loadFromJson(file.toString());
        assertEquals(original.size(), loaded.size());
        assertEquals(original, loaded);
        assertInstanceOf(EBook.class, loaded.get(0));
        assertInstanceOf(PaperBook.class, loaded.get(1));
        assertInstanceOf(AudioBook.class, loaded.get(2));
        assertInstanceOf(InteractiveBook.class, loaded.get(3));
    }

    @Test
    void testLoadMissingFileReturnsEmptyList() {
        Path missing = tempDir.resolve("missing.json");
        List<Book> loaded = BookJsonStorage.loadFromJson(missing.toString());
        assertTrue(loaded.isEmpty());
    }

    @Test
    void testLoadSkipsInvalidAndAbstractRecords() throws IOException {
        Path file = tempDir.resolve("mixed.json");
        String json = """
                [
                  {
                    "type": "PaperBook",
                    "title": "Захар Беркут",
                    "author": "Іван Франко",
                    "price": 200,
                    "year": 1883,
                    "country": "Україна",
                    "pages": 256,
                    "genre": "HISTORY",
                    "coverType": "Тверда",
                    "weightGrams": 320
                  },
                  {
                    "type": "Book",
                    "title": "Кобзар",
                    "author": "Тарас Шевченко",
                    "price": 350,
                    "year": 1840,
                    "country": "Україна",
                    "pages": 720,
                    "genre": "POETRY"
                  },
                  {
                    "type": "PaperBook",
                    "title": "",
                    "author": "Іван Франко",
                    "price": -50,
                    "year": 2020,
                    "country": "Україна",
                    "pages": 100,
                    "genre": "FICTION",
                    "coverType": "М'яка",
                    "weightGrams": 150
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
        Files.writeString(file, "{ некоректний json", StandardCharsets.UTF_8);

        List<Book> loaded = BookJsonStorage.loadFromJson(file.toString());
        assertTrue(loaded.isEmpty());
    }
}