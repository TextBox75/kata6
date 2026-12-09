package software.ulpgc.katas.infrastructure.dialects;

import software.ulpgc.katas.infrastructure.SqlCarStore;

public class SqliteDialect implements SqlCarStore.SqlDialect {

    private static final String CREATE_TABLE = """
            CREATE TABLE IF NOT EXISTS people (
                id INTEGER PRIMARY KEY,
                name TEXT NOT NULL,
                birthday INTEGER
            );            
            """;
    private static final String INSERT_PERSON = """            
            INSERT INTO people (id, name, birthday) VALUES\s
                (?, ?, ?)
            ON CONFLICT(id) DO UPDATE SET\s
                name = excluded.name,
                birthday = excluded.birthday;""";

    private static final String DELETE_PERSON = "DELETE FROM people WHERE id = ?;";

    @Override
    public String createTable() {
        return CREATE_TABLE;
    }

    @Override
    public String insertCar() {
        return INSERT_PERSON;
    }

    @Override
    public String deleteCar() {
        return DELETE_PERSON;
    }
}
