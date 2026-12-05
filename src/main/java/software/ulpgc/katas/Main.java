package software.ulpgc.katas;

import software.ulpgc.katas.architecture.SongStore;
import software.ulpgc.katas.infrastructure.SqlSongStore;
import software.ulpgc.katas.infrastructure.SqlScript;
import software.ulpgc.katas.infrastructure.dialects.SqliteDialect;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.*;

public class Main {
    static void main() throws SQLException, IOException {
        Files.createDirectories(Path.of("db", "sqlite"));
        String url = "jdbc:sqlite:db/sqlite/miapp.db";

        SqlScript.run(url, "./res/script.sql");

        try (SongStore store = new SqlSongStore(url, new SqliteDialect())) {
            store.loadAll().forEach(System.out::println);
        }
    }
}
