package software.ulpgc.katas.infrastructure;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public final class SqlScript {
    public static void run(String url, String resource) throws SQLException, IOException {
        String script = read(resource);

        try (Connection connection = DriverManager.getConnection(url);
             Statement statement = connection.createStatement()) {

            connection.setAutoCommit(false);
            for (String sql : script.split(";"))
                if (!sql.isBlank()) statement.execute(sql);
            connection.commit();
        }
    }

    private static String read(String resource) throws IOException {
        try (InputStream in = SqlScript.class.getResourceAsStream(resource)) {
            if (in == null)
                throw new FileNotFoundException("Script no encontrado: " + resource);
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}