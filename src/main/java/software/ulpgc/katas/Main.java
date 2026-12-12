package software.ulpgc.katas;

import software.ulpgc.katas.architecture.Book;
import software.ulpgc.katas.architecture.BookStore;
import software.ulpgc.katas.infrastructure.FileBookStore;
import software.ulpgc.katas.infrastructure.SqlBookStore;
import software.ulpgc.katas.infrastructure.dialects.SqliteDialect;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.*;
import java.util.List;

public class Main {
    static void main() throws SQLException, IOException {
        Files.createDirectories(Path.of("db", "sqlite"));
        String url = "jdbc:sqlite:db/sqlite/miapp.db";

        try (BookStore store = new SqlBookStore(url, new SqliteDialect())) {
            store.store(List.of(
                    new Book (1,  "Gabriel García Márquez", "Cien años de soledad",        1967),
                    new Book (2,  "Miguel de Cervantes",    "Don Quijote de la Mancha",    1605),
                    new Book (3,  "George Orwell",          "1984",                        1949),
                    new Book (4,  "George Orwell",          "Rebelión en la granja",       1945),
                    new Book (5,  "Jane Austen",            "Orgullo y prejuicio",         1813),
                    new Book (6,  "Franz Kafka",            "La metamorfosis",             1915),
                    new Book (7,  "Antoine de Saint-Exupéry", "El principito",             1943),
                    new Book (8,  "Mary Shelley",           "Frankenstein",                1818),
                    new Book (9,  "Ray Bradbury",           "Fahrenheit 451",              1953),
                    new Book (10, "Aldous Huxley",          "Un mundo feliz",              1932),
                    new Book (11, "Carlos Ruiz Zafón",      "La sombra del viento",        2001),
                    new Book (12, "Isabel Allende",         "La casa de los espíritus",    1982)
            ));

            List<Book> songs = store.loadAll();
            BookStore fileStore = new FileBookStore(new File("out/books.json"));
            fileStore.store(songs);
        }
    }
}
