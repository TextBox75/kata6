package software.ulpgc.katas;

import software.ulpgc.katas.architecture.Book;
import software.ulpgc.katas.architecture.BookStore;
import software.ulpgc.katas.infrastructure.FileBookStore;
import software.ulpgc.katas.infrastructure.SqlBookStore;
import software.ulpgc.katas.infrastructure.SqlScript;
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

        SqlScript.run(url, "/script.sql");

        try (BookStore store = new SqlBookStore(url, new SqliteDialect())) {
            List<Book> songs = store.loadAll();
            BookStore fileStore = new FileBookStore(new File("out/books.json"));
            fileStore.store(songs);
        }
    }
}
