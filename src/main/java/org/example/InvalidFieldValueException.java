package org.example;

/** Власний виняток для некоректних значень полів об'єктів предметної області. */
public class InvalidFieldValueException extends IllegalArgumentException {

    /** Створює виняток із повідомленням про помилку. */
    public InvalidFieldValueException(String message) {
        super(message);
    }
}