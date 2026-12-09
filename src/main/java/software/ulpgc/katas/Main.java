package software.ulpgc.katas;

import software.ulpgc.katas.architecture.Car;
import software.ulpgc.katas.architecture.CarStore;
import software.ulpgc.katas.infrastructure.FileCarStore;
import software.ulpgc.katas.infrastructure.SqlCarStore;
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

        try (CarStore store = new SqlCarStore(url, new SqliteDialect())) {
            List<Car> songs = store.loadAll();
            CarStore fileStore = new FileCarStore(new File("out/cars.json"));
            fileStore.store(songs);
        }
    }
}
