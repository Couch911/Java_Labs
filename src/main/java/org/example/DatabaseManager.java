package org.example;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Types;
import java.util.Properties;

/** Клас для збереження об'єктів ієрархії Book у реляційній базі даних через JDBC. */
public class DatabaseManager {

    private static final String INSERT_BOOK_SQL =
            "INSERT INTO books (type, title, author, price, year, country, pages, genre, quantity, "
                    + "file_format, file_size_mb, cover_type, weight_grams, narrator, duration_minutes, "
                    + "platform, interactive_elements) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private final String url;
    private final String user;
    private final String password;

    /** Зчитує параметри підключення до БД із конфігураційного файлу. */
    public DatabaseManager(String configPath) {
        if (configPath == null || configPath.isBlank()) {
            throw new IllegalArgumentException("Шлях до конфігураційного файлу не може бути порожнім.");
        }

        Properties properties = new Properties();
        try (FileInputStream input = new FileInputStream(configPath)) {
            properties.load(input);
        } catch (IOException e) {
            throw new IllegalArgumentException("Не вдалося прочитати файл конфігурації '" + configPath + "': " + e.getMessage(), e);
        }

        this.url = requireProperty(properties, "db.url");
        this.user = requireProperty(properties, "db.user");
        this.password = requireProperty(properties, "db.password");
    }

    /** Виконує INSERT створеного об'єкта книги в таблицю books через PreparedStatement. */
    public void insertBook(Book book, int quantity) {
        if (book == null) {
            throw new IllegalArgumentException("Книга не може бути null.");
        }

        try (Connection connection = DriverManager.getConnection(url, user, password);
             PreparedStatement statement = connection.prepareStatement(INSERT_BOOK_SQL)) {

            statement.setString(1, book.getClass().getSimpleName());
            statement.setString(2, book.getTitle());
            statement.setString(3, book.getAuthor());
            statement.setInt(4, book.getPrice());
            statement.setInt(5, book.getYear());
            statement.setString(6, book.getCountry());
            statement.setInt(7, book.getPages());
            statement.setString(8, book.getGenre().name());
            statement.setInt(9, quantity);

            setNullDefaults(statement);

            if (book instanceof EBook) {
                EBook eBook = (EBook) book;
                statement.setString(10, eBook.getFileFormat());
                statement.setDouble(11, eBook.getFileSizeMb());
            } else if (book instanceof PaperBook) {
                PaperBook paperBook = (PaperBook) book;
                statement.setString(12, paperBook.getCoverType());
                statement.setInt(13, paperBook.getWeightGrams());
            } else if (book instanceof AudioBook) {
                AudioBook audioBook = (AudioBook) book;
                statement.setString(14, audioBook.getNarrator());
                statement.setInt(15, audioBook.getDurationMinutes());
            } else if (book instanceof InteractiveBook) {
                InteractiveBook interactiveBook = (InteractiveBook) book;
                statement.setString(16, interactiveBook.getPlatform());
                statement.setInt(17, interactiveBook.getInteractiveElements());
            }

            statement.executeUpdate();
            System.out.println("Запис збережено в БД (type=" + book.getClass().getSimpleName() + ").");
        } catch (SQLException e) {
            System.out.println("Помилка роботи з БД: " + e.getMessage());
        }
    }

    private static void setNullDefaults(PreparedStatement statement) throws SQLException {
        statement.setNull(10, Types.VARCHAR);
        statement.setNull(11, Types.DOUBLE);
        statement.setNull(12, Types.VARCHAR);
        statement.setNull(13, Types.INTEGER);
        statement.setNull(14, Types.VARCHAR);
        statement.setNull(15, Types.INTEGER);
        statement.setNull(16, Types.VARCHAR);
        statement.setNull(17, Types.INTEGER);
    }

    private static String requireProperty(Properties properties, String key) {
        String value = properties.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("У конфігурації відсутній параметр '" + key + "'.");
        }
        return value.trim();
    }
}