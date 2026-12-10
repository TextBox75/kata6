package software.ulpgc.katas.infrastructure.dialects;

import software.ulpgc.katas.infrastructure.SqlCarStore;

public class SqliteDialect implements SqlCarStore.SqlDialect {

    private static final String CREATE_TABLE = """
            CREATE TABLE IF NOT EXISTS cars (
                id INTEGER PRIMARY KEY,
                brand TEXT NOT NULL,
                model TEXT NOT NULL,
                year INTEGER NOT NULL
            );
            """;

    private static final String INSERT_CAR = """
            INSERT INTO cars (id, brand, model, year) VALUES
                (?, ?, ?, ?)
            ON CONFLICT(id) DO UPDATE SET
                brand = excluded.brand,
                model = excluded.model,
                year = excluded.year;
            """;

    private static final String DELETE_CAR = "DELETE FROM cars WHERE id = ?;";

    @Override
    public String createTable() {
        return CREATE_TABLE;
    }

    @Override
    public String insertCar() {
        return INSERT_CAR;
    }

    @Override
    public String deleteCar() {
        return DELETE_CAR;
    }
}