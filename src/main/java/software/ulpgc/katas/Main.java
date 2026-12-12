package software.ulpgc.katas;

import software.ulpgc.katas.architecture.Song;
import software.ulpgc.katas.architecture.SongStore;
import software.ulpgc.katas.infrastructure.FileSongStore;
import software.ulpgc.katas.infrastructure.SqlSongStore;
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

        try (SongStore store = new SqlSongStore(url, new SqliteDialect())) {
            store.store(List.of(
                    new Song(1,  "Queen",           "Bohemian Rhapsody",       1975),
                    new Song(2,  "Led Zeppelin",    "Stairway to Heaven",      1971),
                    new Song(3,  "Pink Floyd",      "Comfortably Numb",        1979),
                    new Song(4,  "The Beatles",     "Hey Jude",                1968),
                    new Song(5,  "The Beatles",     "Let It Be",               1970),
                    new Song(6,  "Nirvana",         "Smells Like Teen Spirit", 1991),
                    new Song(7,  "Michael Jackson", "Billie Jean",             1982),
                    new Song(8,  "Prince",          "Purple Rain",             1984),
                    new Song(9,  "David Bowie",     "Heroes",                  1977),
                    new Song(10, "Radiohead",       "Karma Police",            1997),
                    new Song(11, "Amy Winehouse",   "Rehab",                   2006),
                    new Song(12, "Daft Punk",       "Get Lucky",               2013)
            ));

            List<Song> songs = store.loadAll();
            SongStore fileStore = new FileSongStore(new File("out/songs.json"));
            fileStore.store(songs);
        }
    }
}
