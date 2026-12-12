package software.ulpgc.katas;

import software.ulpgc.katas.architecture.Car;
import software.ulpgc.katas.architecture.CarStore;
import software.ulpgc.katas.infrastructure.FileCarStore;
import software.ulpgc.katas.infrastructure.SqlCarStore;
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

        try (CarStore store = new SqlCarStore(url, new SqliteDialect())) {
            store.store(List.of(
                new Car(1,  "Toyota",        "Corolla",     2018),
                new Car(2,  "Volkswagen",    "Golf",        2015),
                new Car(3,  "Ford",          "Focus",       2012),
                new Car(4,  "Seat",          "Ibiza",       2020),
                new Car(5,  "Renault",       "Clio",        2017),
                new Car(6,  "BMW",           "Serie 3",     2019),
                new Car(7,  "Audi",          "A4",          2016),
                new Car(8,  "Mercedes-Benz", "Clase A",     2021),
                new Car(9,  "Honda",         "Civic",       2014),
                new Car(10, "Peugeot",       "208",         2022),
                new Car(11, "Tesla",         "Model 3",     2023),
                new Car(12, "Nissan",        "Qashqai",     2013)
            ));

            List<Car> songs = store.loadAll();
            CarStore fileStore = new FileCarStore(new File("out/cars.json"));
            fileStore.store(songs);
        }
    }
}
