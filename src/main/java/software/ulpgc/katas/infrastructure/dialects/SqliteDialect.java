package software.ulpgc.katas.infrastructure.dialects;

import software.ulpgc.katas.infrastructure.SqlBookStore;

public class SqliteDialect implements SqlBookStore.SqlDialect {

    private static final String CREATE_TABLE = """
            CREATE TABLE IF NOT EXISTS books (
                id INTEGER PRIMARY KEY,
                author TEXT NOT NULL,
                title TEXT NOT NULL,
                year INTEGER NOT NULL
            );
            """;

    private static final String INSERT_BOOK = """
            INSERT INTO books (id, author, title, year) VALUES
                (?, ?, ?, ?)
            ON CONFLICT(id) DO UPDATE SET
                author = excluded.author,
                title = excluded.title,
                year = excluded.year;
            """;

    private static final String DELETE_BOOK = "DELETE FROM books WHERE id = ?;";

    @Override
    public String createTable() {
        return CREATE_TABLE;
    }

    @Override
    public String insertBook() {
        return INSERT_BOOK;
    }

    @Override
    public String deleteBook() {
        return DELETE_BOOK;
    }
}