package software.ulpgc.katas.infrastructure;

import com.google.gson.*;
import software.ulpgc.katas.architecture.Song;
import software.ulpgc.katas.architecture.SongStore;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class FileSongStore implements SongStore {

    private final File file;
    private final Gson gson;

    public FileSongStore(File file) {
        this.file = file;
        this.gson = new Gson().newBuilder().setPrettyPrinting().create();
    }

    @Override
    public List<Song> loadAll() {
        if (!file.exists()) return new ArrayList<>();
        try (FileInputStream is = new FileInputStream(file)) {
            return loadAll(is);
        } catch (IOException e) {
            throw new RuntimeException("No se pudo leer " + file.getAbsolutePath(), e);
        }
    }

    public List<Song> loadAll(FileInputStream is) {
        try {
            return loadAll(is.readAllBytes());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public List<Song> loadAll(byte[] bytes) {
        return loadAll(new String(bytes));
    }

    private List<Song> loadAll(String s) {
        return readSongs(JsonParser.parseString(s).getAsJsonArray());
    }

    private List<Song> readSongs(JsonArray jsonArray) {
        List<Song> songs = new ArrayList<>();
        for (JsonElement jsonElement : jsonArray) {
            songs.add(readSong(jsonElement));
        }
        return songs;
    }

    private Song readSong(JsonElement jsonElement) {
        return gson.fromJson(jsonElement, Song.class);
    }

    @Override
    public Song load(int id) {
        for (Song song : loadAll()) {
            if (song.id() == id) return song;
        }
        return null;
    }

    @Override
    public void store(Song song) {
        List<Song> songs = loadAll();
        songs.add(song);
        store(songs);
    }

    @Override
    public void store(List<Song> songs) {
        try {
            File parent = file.getParentFile();
            if (parent != null) parent.mkdirs();
            try (FileOutputStream fos = new FileOutputStream(file)) {
                fos.write(gson.toJson(songs).getBytes());
            }
        } catch (IOException e) {
            throw new RuntimeException("No se pudo escribir " + file.getAbsolutePath(), e);
        }
    }

    @Override
    public void close() throws IOException { }
}