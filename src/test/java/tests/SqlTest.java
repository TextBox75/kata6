package tests;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.sqlite.SQLiteConfig;
import software.ulpgc.katas.architecture.Song;
import software.ulpgc.katas.architecture.SongStore;
import software.ulpgc.katas.infrastructure.FileSongStore;
import software.ulpgc.katas.infrastructure.SqlScript;
import software.ulpgc.katas.infrastructure.SqlSongStore;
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
    private static final String TABLE = "songs";

    private static final List<Song> SONGS = List.of(
            new Song(1, "Queen", "Bohemian Rhapsody", 1975),
            new Song(2, "The Beatles", "Hey Jude", 1968),
            new Song(3, "The Beatles", "Let It Be", 1970)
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
        try (SongStore store = new SqlSongStore(sqliteUrl(), new SqliteDialect())) {
            store.store(SONGS);
            assertEquals(SONGS, store.loadAll());
        }
    }

    @Test
    void sqliteStoreLoadsById() throws Exception {
        try (SongStore store = new SqlSongStore(sqliteUrl(), new SqliteDialect())) {
            store.store(SONGS);
            assertEquals(SONGS.get(1), store.load(2));
        }
    }

    @Test
    void sqliteStoreReturnsNullWhenIdDoesNotExist() throws Exception {
        try (SongStore store = new SqlSongStore(sqliteUrl(), new SqliteDialect())) {
            store.store(SONGS);
            assertNull(store.load(999));
        }
    }

    @Test
    void storingSameIdUpdatesInsteadOfDuplicating() throws Exception {
        try (SongStore store = new SqlSongStore(sqliteUrl(), new SqliteDialect())) {
            store.store(SONGS);
            store.store(new Song(1, "Queen", "Another One Bites the Dust", 1980));
            assertEquals(3, store.loadAll().size());
            assertEquals("Another One Bites the Dust", store.load(1).title());
        }
    }

    // ---------- 2. Fallos controlados ----------

    @Test
    void connectionFailsWhenDatabaseFolderDoesNotExist() {
        String url = "jdbc:sqlite:" + temp.resolve("no-existe").resolve("x.db");
        assertThrows(SQLException.class,
                () -> new SqlSongStore(url, new SqliteDialect()));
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
        try (SongStore store = new SqlSongStore(sqliteUrl(), new SqliteDialect())) {
            store.store(SONGS);
        }
        Files.move(db, temp.resolve("test.db.bak"));

        try (SongStore store = new SqlSongStore(sqliteUrl(), new SqliteDialect())) {
            assertTrue(store.loadAll().isEmpty());
        }
    }

    @Test
    void deletedDatabaseIsRecreatedEmpty() throws Exception {
        Path db = temp.resolve("test.db");
        try (SongStore store = new SqlSongStore(sqliteUrl(), new SqliteDialect())) {
            store.store(SONGS);
        }
        Files.delete(db);

        try (SongStore store = new SqlSongStore(sqliteUrl(), new SqliteDialect())) {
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
        File json = temp.resolve("data").resolve("songs.json").toFile();

        try (SongStore sqlite = new SqlSongStore(sqliteUrl(), new SqliteDialect());
             SongStore file = new FileSongStore(json)) {
            sqlite.store(SONGS);
            file.store(sqlite.loadAll());

            assertEquals(sqlite.loadAll(), file.loadAll());
            assertEquals(sqlite.load(2), file.load(2));
            assertEquals(sqlite.load(999), file.load(999));
        }
    }

    @Test
    void fileStoreCreatesMissingFolders() {
        File json = temp.resolve("a").resolve("b").resolve("songs.json").toFile();
        new FileSongStore(json).store(SONGS);
        assertTrue(json.exists());
    }

    @Test
    void fileStoreAppendsSingleSong() {
        FileSongStore store = new FileSongStore(temp.resolve("songs.json").toFile());
        store.store(SONGS.get(0));
        store.store(SONGS.get(1));
        assertEquals(SONGS.subList(0, 2), store.loadAll());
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