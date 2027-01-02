package org.example;

/** Власний виняток, який викидається при спробі змінити або видалити неіснуючий об'єкт. */
public class ObjectNotFoundException extends RuntimeException {

    /** Створює виняток із повідомленням про помилку. */
    public ObjectNotFoundException(String message) {
        super(message);
    }
}