package software.ulpgc.katas.infrastructure.dialects;

import software.ulpgc.katas.infrastructure.SqlBookStore;

public class MySqlDialect implements SqlBookStore.SqlDialect {

    private static final String CREATE_TABLE = """
            CREATE TABLE IF NOT EXISTS people (
                id INT PRIMARY KEY,
                name VARCHAR(255) NOT NULL,
                birthday BIGINT
            );
            """;

    private static final String INSERT_PERSON = """
            INSERT INTO people (id, name, birthday) VALUES
                (?, ?, ?)
            ON DUPLICATE KEY UPDATE
                name = VALUES(name),
                birthday = VALUES(birthday);
            """;

    private static final String DELETE_PERSON = "DELETE FROM people WHERE id = ?;";

    @Override
    public String createTable() {
        return CREATE_TABLE;
    }

    @Override
    public String insertBook() {
        return INSERT_PERSON;
    }

    @Override
    public String deleteBook() {
        return DELETE_PERSON;
    }
}
