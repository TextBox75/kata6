package software.ulpgc.katas.architecture;

import java.io.Closeable;
import java.util.List;

public interface SongStore extends Closeable {
    List<Song> loadAll();
    Song load(int id);
    void store(Song song);
    void store(List<Song> songs);
}
