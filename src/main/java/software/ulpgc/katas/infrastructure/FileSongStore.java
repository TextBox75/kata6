package software.ulpgc.katas.infrastructure;

import software.ulpgc.katas.architecture.Song;
import software.ulpgc.katas.architecture.SongStore;

import java.io.IOException;
import java.util.List;

public class FileSongStore implements SongStore {
    @Override
    public List<Song> loadAll() {
        return List.of();
    }

    @Override
    public Song load(int id) {
        return null;
    }

    @Override
    public void store(Song song) {

    }

    @Override
    public void store(List<Song> songs) {

    }

    @Override
    public void close() throws IOException {

    }
}
