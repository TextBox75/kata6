package tests;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.sqlite.SQLiteConfig;
import software.ulpgc.katas.architecture.Car;
import software.ulpgc.katas.architecture.CarStore;
import software.ulpgc.katas.infrastructure.FileCarStore;
import software.ulpgc.katas.infrastructure.SqlCarStore;
import software.ulpgc.katas.infrastructure.SqlScript;
import software.ulpgc.katas.infrastructure.dialects.SqliteDialect;

import java.io.File;
import java.io.FileNotFoundException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SqlTest {
    private static final String TABLE = "cars";

    private static final List<Car> CARS = List.of(
            new Car(1, "Toyota", "Corolla", 2018),
            new Car(2, "Volkswagen", "Golf", 2015),
            new Car(3, "Ford", "Focus", 2012)
    );

    @TempDir
    Path temp;

    private String sqliteUrl() {
        return "jdbc:sqlite:" + temp.resolve("test.db");
    }

    // ---------- 1. Ejecutar la consulta contra la base ----------

    @Test
    void scriptCreatesTableWithData() throws Exception {
        SqlScript.run(sqliteUrl(), "/script.sql");

        try (Connection c = DriverManager.getConnection(sqliteUrl());
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM " + TABLE)) {
            assertTrue(rs.next());
            assertTrue(rs.getInt(1) > 0, "El script debe insertar filas");
        }
    }

    @Test
    void scriptIsIdempotent() throws Exception {
        SqlScript.run(sqliteUrl(), "/script.sql");
        int first = count();
        SqlScript.run(sqliteUrl(), "/script.sql");
        assertEquals(first, count());
    }

    @Test
    void sqliteStoreSavesAndLoadsAll() throws Exception {
        try (CarStore store = new SqlCarStore(sqliteUrl(), new SqliteDialect())) {
            store.store(CARS);
            assertEquals(CARS, store.loadAll());
        }
    }

    @Test
    void sqliteStoreLoadsById() throws Exception {
        try (CarStore store = new SqlCarStore(sqliteUrl(), new SqliteDialect())) {
            store.store(CARS);
            assertEquals(CARS.get(1), store.load(2));
        }
    }

    @Test
    void sqliteStoreReturnsNullWhenIdDoesNotExist() throws Exception {
        try (CarStore store = new SqlCarStore(sqliteUrl(), new SqliteDialect())) {
            store.store(CARS);
            assertNull(store.load(999));
        }
    }

    @Test
    void storingSameIdUpdatesInsteadOfDuplicating() throws Exception {
        try (CarStore store = new SqlCarStore(sqliteUrl(), new SqliteDialect())) {
            store.store(CARS);
            store.store(new Car(1, "Toyota", "Supra", 2021));
            assertEquals(3, store.loadAll().size());
            assertEquals("Supra", store.load(1).model());
        }
    }

    // ---------- 2. Fallos controlados ----------

    @Test
    void connectionFailsWhenDatabaseFolderDoesNotExist() {
        String url = "jdbc:sqlite:" + temp.resolve("no-existe").resolve("x.db");
        assertThrows(SQLException.class,
                () -> new SqlCarStore(url, new SqliteDialect()));
    }

    @Test
    void scriptFailsClearlyWhenResourceDoesNotExist() {
        FileNotFoundException e = assertThrows(FileNotFoundException.class,
                () -> SqlScript.run(sqliteUrl(), "/no-existe.sql"));
        assertTrue(e.getMessage().contains("no-existe.sql"));
    }

    @Test
    void renamedDatabaseIsRecreatedEmpty() throws Exception {
        Path db = temp.resolve("test.db");
        try (CarStore store = new SqlCarStore(sqliteUrl(), new SqliteDialect())) {
            store.store(CARS);
        }
        Files.move(db, temp.resolve("test.db.bak"));

        try (CarStore store = new SqlCarStore(sqliteUrl(), new SqliteDialect())) {
            assertTrue(store.loadAll().isEmpty());
        }
    }

    @Test
    void deletedDatabaseIsRecreatedEmpty() throws Exception {
        Path db = temp.resolve("test.db");
        try (CarStore store = new SqlCarStore(sqliteUrl(), new SqliteDialect())) {
            store.store(CARS);
        }
        Files.delete(db);

        try (CarStore store = new SqlCarStore(sqliteUrl(), new SqliteDialect())) {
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

    @Test
    void fileStoreLoadsEmptyWhenFileDoesNotExist() {
        CarStore store = new FileCarStore(temp.resolve("nada.json").toFile());
        assertTrue(store.loadAll().isEmpty());
    }

    // ---------- 3. Comparar adaptadores ----------

    @Test
    void sqliteAndFileAdaptersReturnTheSameData() throws Exception {
        File json = temp.resolve("data").resolve("cars.json").toFile();

        try (CarStore sqlite = new SqlCarStore(sqliteUrl(), new SqliteDialect());
             CarStore file = new FileCarStore(json)) {
            sqlite.store(CARS);
            file.store(sqlite.loadAll());

            assertEquals(sqlite.loadAll(), file.loadAll());
            assertEquals(sqlite.load(2), file.load(2));
            assertEquals(sqlite.load(999), file.load(999));
        }
    }

    @Test
    void fileStoreCreatesMissingFolders() {
        File json = temp.resolve("a").resolve("b").resolve("cars.json").toFile();
        new FileCarStore(json).store(CARS);
        assertTrue(json.exists());
    }

    @Test
    void fileStoreAppendsSingleCar() {
        FileCarStore store = new FileCarStore(temp.resolve("cars.json").toFile());
        store.store(CARS.get(0));
        store.store(CARS.get(1));
        assertEquals(CARS.subList(0, 2), store.loadAll());
    }

    // ---------- auxiliar ----------

    private int count() throws SQLException {
        try (Connection c = DriverManager.getConnection(sqliteUrl());
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM " + TABLE)) {
            rs.next();
            return rs.getInt(1);
        }
    }
}