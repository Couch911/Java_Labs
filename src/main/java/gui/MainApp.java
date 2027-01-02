package org.example.gui;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.example.AudioBook;
import org.example.Book;
import org.example.BookJsonStorage;
import org.example.EBook;
import org.example.Genre;
import org.example.InteractiveBook;
import org.example.InvalidFieldValueException;
import org.example.Library;
import org.example.ObjectNotFoundException;
import org.example.PaperBook;

import java.util.List;
import java.util.UUID;

/** JavaFX-застосунок для перегляду бібліотеки книг, додавання, видалення та пошуку за UUID. */
public class MainApp extends Application {

    private static final String DATA_FILE = "input.json";
    private final Library library = new Library("Центральна бібліотека", "м. Суми, вул. Соборна, 1");

    private final ListView<String> shortListView = new ListView<>();
    private final TextArea detailsArea = new TextArea();
    private final Label statusLabel = new Label("Готово до роботи.");

    @Override
    public void start(Stage stage) {
        BookJsonStorage.loadLibraryFromJson(library, DATA_FILE);

        ComboBox<String> typeBox = new ComboBox<>();
        typeBox.getItems().addAll("EBook", "PaperBook", "AudioBook", "InteractiveBook");
        typeBox.setValue("EBook");

        TextField titleField = new TextField();
        titleField.setPromptText("Назва книги");
        TextField authorField = new TextField();
        authorField.setPromptText("Автор");
        TextField priceField = new TextField();
        priceField.setPromptText("Ціна (ціле число)");
        TextField yearField = new TextField();
        yearField.setPromptText("Рік видання");
        TextField countryField = new TextField("Україна");
        TextField pagesField = new TextField();
        pagesField.setPromptText("Сторінки");
        TextField quantityField = new TextField("1");

        ComboBox<Genre> genreBox = new ComboBox<>();
        genreBox.getItems().addAll(Genre.values());
        genreBox.setValue(Genre.FICTION);

        Label extra1Label = new Label("Формат файлу:");
        TextField extra1Field = new TextField("EPUB");
        Label extra2Label = new Label("Розмір (МБ):");
        TextField extra2Field = new TextField("2.5");

        typeBox.setOnAction(event -> {
            String selected = typeBox.getValue();
            if ("EBook".equals(selected)) {
                extra1Label.setText("Формат файлу:");
                extra1Field.setText("EPUB");
                extra2Label.setText("Розмір (МБ):");
                extra2Field.setText("2.5");
            } else if ("PaperBook".equals(selected)) {
                extra1Label.setText("Тип обкладинки:");
                extra1Field.setText("Тверда");
                extra2Label.setText("Вага (г):");
                extra2Field.setText("450");
            } else if ("AudioBook".equals(selected)) {
                extra1Label.setText("Диктор:");
                extra1Field.setText("Олег Сидоров");
                extra2Label.setText("Тривалість (хв):");
                extra2Field.setText("320");
            } else {
                extra1Label.setText("Платформа:");
                extra1Field.setText("Web");
                extra2Label.setText("Елементи:");
                extra2Field.setText("25");
            }
        });

        Button addButton = new Button("Додати");
        addButton.setOnAction(event -> {
            try {
                String type = typeBox.getValue();
                String title = titleField.getText();
                String author = authorField.getText();
                int price = Integer.parseInt(priceField.getText().trim());
                int year = Integer.parseInt(yearField.getText().trim());
                String country = countryField.getText();
                int pages = Integer.parseInt(pagesField.getText().trim());
                int quantity = Integer.parseInt(quantityField.getText().trim());
                Genre genre = genreBox.getValue();
                String extra1 = extra1Field.getText();
                String extra2Raw = extra2Field.getText().trim().replace(',', '.');

                Book book;
                if ("EBook".equals(type)) {
                    book = new EBook(title, author, price, year, country, pages, genre,
                            extra1, Double.parseDouble(extra2Raw));
                } else if ("PaperBook".equals(type)) {
                    book = new PaperBook(title, author, price, year, country, pages, genre,
                            extra1, Integer.parseInt(extra2Raw));
                } else if ("AudioBook".equals(type)) {
                    book = new AudioBook(title, author, price, year, country, pages, genre,
                            extra1, Integer.parseInt(extra2Raw));
                } else {
                    book = new InteractiveBook(title, author, price, year, country, pages, genre,
                            extra1, Integer.parseInt(extra2Raw));
                }

                library.addNewBook(book, quantity);
                refreshShortList();
                statusLabel.setText("Додано: " + book.getTitle() + " | UUID: " + book.getUuid());
                titleField.clear();
                authorField.clear();
                priceField.clear();
                yearField.clear();
                pagesField.clear();
            } catch (NumberFormatException e) {
                statusLabel.setText("Помилка: перевірте числові поля.");
            } catch (InvalidFieldValueException e) {
                statusLabel.setText("Помилка валідації: " + e.getMessage());
            } catch (IllegalArgumentException e) {
                statusLabel.setText("Помилка: " + e.getMessage());
            }
        });

        GridPane formGrid = new GridPane();
        formGrid.setHgap(8);
        formGrid.setVgap(6);
        formGrid.addRow(0, new Label("Тип:"), typeBox, new Label("Жанр:"), genreBox);
        formGrid.addRow(1, new Label("Назва:"), titleField, new Label("Автор:"), authorField);
        formGrid.addRow(2, new Label("Ціна:"), priceField, new Label("Рік:"), yearField);
        formGrid.addRow(3, new Label("Країна:"), countryField, new Label("Сторінки:"), pagesField);
        formGrid.addRow(4, extra1Label, extra1Field, extra2Label, extra2Field);
        formGrid.addRow(5, new Label("Кількість:"), quantityField, addButton);

        TextField uuidSearchField = new TextField();
        uuidSearchField.setPromptText("Введіть UUID для пошуку");
        HBox.setHgrow(uuidSearchField, Priority.ALWAYS);

        Button searchButton = new Button("Знайти");
        searchButton.setOnAction(event -> {
            String raw = uuidSearchField.getText().trim();
            if (raw.isEmpty()) {
                detailsArea.setText("Помилка: введіть UUID.");
                return;
            }
            try {
                UUID target = UUID.fromString(raw);
                Book found = library.findByUuid(target);
                if (found == null) {
                    detailsArea.setText("Об'єкт з UUID " + target + " не знайдено.");
                } else {
                    detailsArea.setText(formatFullBookInfo(found));
                }
            } catch (IllegalArgumentException e) {
                detailsArea.setText("Помилка: некоректний формат UUID.");
            }
        });

        Button deleteButton = new Button("Видалити обрану");
        deleteButton.setOnAction(event -> {
            int idx = shortListView.getSelectionModel().getSelectedIndex();
            if (idx < 0 || idx >= library.size()) {
                statusLabel.setText("Оберіть книгу зі списку для видалення.");
                return;
            }
            Book selected = library.getBooks().get(idx);
            try {
                library.delete(selected);
                refreshShortList();
                uuidSearchField.clear();
                detailsArea.clear();
                statusLabel.setText("Видалено: " + selected.getTitle());
            } catch (ObjectNotFoundException e) {
                statusLabel.setText("Помилка видалення: " + e.getMessage());
            }
        });

        shortListView.setOnMouseClicked(event -> {
            int idx = shortListView.getSelectionModel().getSelectedIndex();
            if (idx >= 0 && idx < library.size()) {
                Book selected = library.getBooks().get(idx);
                uuidSearchField.setText(selected.getUuid().toString());
            }
        });

        detailsArea.setEditable(false);
        detailsArea.setWrapText(true);
        detailsArea.setPrefRowCount(5);

        HBox searchRow = new HBox(8, uuidSearchField, searchButton, deleteButton);
        VBox root = new VBox(10,
                new Label("Додавання книги до бібліотеки"),
                formGrid,
                statusLabel,
                new Label("Колекція книг (коротко):"),
                shortListView,
                new Label("Пошук за UUID / видалення:"),
                searchRow,
                detailsArea
        );
        root.setPadding(new Insets(12));
        VBox.setVgrow(shortListView, Priority.ALWAYS);

        refreshShortList();

        stage.setTitle("Бібліотека — UUID та пошук");
        stage.setScene(new Scene(root, 720, 620));
        stage.show();
    }

    @Override
    public void stop() {
        BookJsonStorage.saveLibraryToJson(library, DATA_FILE);
    }

    private void refreshShortList() {
        shortListView.getItems().clear();
        List<Book> books = library.getBooks();
        for (int i = 0; i < books.size(); i++) {
            Book book = books.get(i);
            shortListView.getItems().add(book.toShortString() + " | К-сть: " + library.getQuantity(i));
        }
    }

    private String formatFullBookInfo(Book book) {
        return "UUID: " + book.getUuid() + "\n"
                + "Тип: " + book.getClass().getSimpleName() + "\n"
                + "Назва: " + book.getTitle() + "\n"
                + "Автор: " + book.getAuthor() + "\n"
                + "Жанр: " + book.getGenre().getDisplayName() + "\n"
                + "Ціна: " + book.getPrice() + "\n"
                + "Рік: " + book.getYear() + "\n"
                + "Країна: " + book.getCountry() + "\n"
                + "Сторінок: " + book.getPages() + "\n"
                + "Кількість у бібліотеці: " + library.getQuantity(book) + "\n"
                + "Повні дані: " + book;
    }

    public static void main(String[] args) {
        launch(args);
    }
}