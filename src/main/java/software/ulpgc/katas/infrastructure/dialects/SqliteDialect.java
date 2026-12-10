package software.ulpgc.katas.infrastructure.dialects;

import software.ulpgc.katas.infrastructure.SqlSongStore;

public class SqliteDialect implements SqlSongStore.SqlDialect {

    private static final String CREATE_TABLE = """
            CREATE TABLE IF NOT EXISTS songs (
                id INTEGER PRIMARY KEY,
                artist TEXT NOT NULL,
                title TEXT NOT NULL,
                year INTEGER NOT NULL
            );
            """;

    private static final String INSERT_SONG = """
            INSERT INTO songs (id, artist, title, year) VALUES
                (?, ?, ?, ?)
            ON CONFLICT(id) DO UPDATE SET
                artist = excluded.artist,
                title = excluded.title,
                year = excluded.year;
            """;

    private static final String DELETE_SONG = "DELETE FROM songs WHERE id = ?;";

    @Override
    public String createTable() {
        return CREATE_TABLE;
    }

    @Override
    public String insertSong() {
        return INSERT_SONG;
    }

    @Override
    public String deleteSong() {
        return DELETE_SONG;
    }
}