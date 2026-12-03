package software.ulpgc.katas;

import software.ulpgc.katas.architecture.Person;
import software.ulpgc.katas.architecture.PersonStore;
import software.ulpgc.katas.infrastructure.SqlPersonStore;
import software.ulpgc.katas.infrastructure.dialects.MySqlDialect;
import software.ulpgc.katas.infrastructure.dialects.SqliteDialect;

import java.io.IOException;
import java.sql.*;
import java.time.Instant;
import java.util.List;

public class Main {
    static void main() throws SQLException, IOException {
        try (PersonStore source = new SqlPersonStore("jdbc:sqlite:db/sqlite/miapp.db", new SqliteDialect());
             PersonStore target = new SqlPersonStore("jdbc:mysql://localhost:3306/people?user=user&password=1234", new MySqlDialect());
        ) {
            target.store(source.loadAll());
        }
    }
}
