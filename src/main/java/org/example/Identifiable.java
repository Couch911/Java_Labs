package org.example;

import java.util.UUID;

/** Контракт для об'єктів, які мають унікальний ідентифікатор UUID. */
public interface Identifiable {
    UUID getUuid();
}