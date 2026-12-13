package tests;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.sqlite.SQLiteConfig;
import software.ulpgc.katas.architecture.Book;
import software.ulpgc.katas.architecture.BookStore;
import software.ulpgc.katas.infrastructure.FileBookStore;
import software.ulpgc.katas.infrastructure.SqlBookStore;
import software.ulpgc.katas.infrastructure.dialects.SqliteDialect;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SqlTest {
    private static final List<Book> BOOKS = List.of(
            new Book(1, "George Orwell", "1984", 1949),
            new Book(2, "Ray Bradbury", "Fahrenheit 451", 1953),
            new Book(3, "Franz Kafka", "La metamorfosis", 1915)
    );

    @TempDir
    Path temp;

    private String sqliteUrl() {
        return "jdbc:sqlite:" + temp.resolve("test.db");
    }

    // ---------- 1. Ejecutar la consulta contra la base ----------

    @Test
    void sqliteStoreSavesAndLoadsAll() throws Exception {
        try (BookStore store = new SqlBookStore(sqliteUrl(), new SqliteDialect())) {
            store.store(BOOKS);
            assertEquals(BOOKS, store.loadAll());
        }
    }

    @Test
    void sqliteStoreLoadsById() throws Exception {
        try (BookStore store = new SqlBookStore(sqliteUrl(), new SqliteDialect())) {
            store.store(BOOKS);
            assertEquals(BOOKS.get(1), store.load(2));
        }
    }

    @Test
    void sqliteStoreReturnsNullWhenIdDoesNotExist() throws Exception {
        try (BookStore store = new SqlBookStore(sqliteUrl(), new SqliteDialect())) {
            store.store(BOOKS);
            assertNull(store.load(999));
        }
    }

    @Test
    void storingSameIdUpdatesInsteadOfDuplicating() throws Exception {
        try (BookStore store = new SqlBookStore(sqliteUrl(), new SqliteDialect())) {
            store.store(BOOKS);
            store.store(new Book(1, "George Orwell", "Animal Farm", 1945));
            assertEquals(3, store.loadAll().size());
            assertEquals("Animal Farm", store.load(1).title());
        }
    }

    // ---------- 2. Fallos controlados ----------

    @Test
    void connectionFailsWhenDatabaseFolderDoesNotExist() {
        String url = "jdbc:sqlite:" + temp.resolve("no-existe").resolve("x.db");
        assertThrows(SQLException.class,
                () -> new SqlBookStore(url, new SqliteDialect()));
    }

    @Test
    void renamedDatabaseIsRecreatedEmpty() throws Exception {
        Path db = temp.resolve("test.db");
        try (BookStore store = new SqlBookStore(sqliteUrl(), new SqliteDialect())) {
            store.store(BOOKS);
        }
        Files.move(db, temp.resolve("test.db.bak"));

        try (BookStore store = new SqlBookStore(sqliteUrl(), new SqliteDialect())) {
            assertTrue(store.loadAll().isEmpty());
        }
    }

    @Test
    void deletedDatabaseIsRecreatedEmpty() throws Exception {
        Path db = temp.resolve("test.db");
        try (BookStore store = new SqlBookStore(sqliteUrl(), new SqliteDialect())) {
            store.store(BOOKS);
        }
        Files.delete(db);

        try (BookStore store = new SqlBookStore(sqliteUrl(), new SqliteDialect())) {
            assertTrue(store.loadAll().isEmpty());
        }
    }

    @Test
    void readOnlyConnectionFailsWhenDatabaseIsMissing() {
        SQLiteConfig config = new SQLiteConfig();
        config.setReadOnly(true);
        assertThrows(SQLException.class,
                () -> DriverManager.getConnection(sqliteUrl(), config.toProperties()));
    }

    // ---------- 3. Comparar adaptadores ----------

    @Test
    void sqliteAndFileAdaptersReturnTheSameData() throws Exception {
        File json = temp.resolve("data").resolve("books.json").toFile();

        try (BookStore sqlite = new SqlBookStore(sqliteUrl(), new SqliteDialect());
             BookStore file = new FileBookStore(json)) {
            sqlite.store(BOOKS);
            file.store(sqlite.loadAll());

            assertEquals(sqlite.loadAll(), file.loadAll());
            assertEquals(sqlite.load(2), file.load(2));
            assertEquals(sqlite.load(999), file.load(999));
        }
    }

    @Test
    void fileStoreCreatesMissingFolders() {
        File json = temp.resolve("a").resolve("b").resolve("books.json").toFile();
        new FileBookStore(json).store(BOOKS);
        assertTrue(json.exists());
    }

    @Test
    void fileStoreAppendsSingleBook() {
        FileBookStore store = new FileBookStore(temp.resolve("books.json").toFile());
        store.store(BOOKS.get(0));
        store.store(BOOKS.get(1));
        assertEquals(BOOKS.subList(0, 2), store.loadAll());
    }
}