package org.mvel.permuplate.example.drools;

import java.util.List;

public record Room(String name, List<Book> books, List<Shelf> shelves) {
}
