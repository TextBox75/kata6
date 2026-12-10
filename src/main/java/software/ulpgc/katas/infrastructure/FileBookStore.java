package software.ulpgc.katas.infrastructure;

import com.google.gson.*;
import software.ulpgc.katas.architecture.Book;
import software.ulpgc.katas.architecture.BookStore;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class FileBookStore implements BookStore {

    private final File file;
    private final Gson gson;

    public FileBookStore(File file) {
        this.file = file;
        this.gson = new Gson().newBuilder().setPrettyPrinting().create();
    }

    @Override
    public List<Book> loadAll() {
        if (!file.exists()) return new ArrayList<>();
        try (FileInputStream is = new FileInputStream(file)) {
            return loadAll(is);
        } catch (IOException e) {
            throw new RuntimeException("No se pudo leer " + file.getAbsolutePath(), e);
        }
    }

    public List<Book> loadAll(FileInputStream is) {
        try {
            return loadAll(is.readAllBytes());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public List<Book> loadAll(byte[] bytes) {
        return loadAll(new String(bytes));
    }

    private List<Book> loadAll(String s) {
        return readSongs(JsonParser.parseString(s).getAsJsonArray());
    }

    private List<Book> readSongs(JsonArray jsonArray) {
        List<Book> songs = new ArrayList<>();
        for (JsonElement jsonElement : jsonArray) {
            songs.add(readSong(jsonElement));
        }
        return songs;
    }

    private Book readSong(JsonElement jsonElement) {
        return gson.fromJson(jsonElement, Book.class);
    }

    @Override
    public Book load(int id) {
        for (Book song : loadAll()) {
            if (song.id() == id) return song;
        }
        return null;
    }

    @Override
    public void store(Book song) {
        List<Book> songs = loadAll();
        songs.add(song);
        store(songs);
    }

    @Override
    public void store(List<Book> cars) {
        try {
            File parent = file.getParentFile();
            if (parent != null) parent.mkdirs();
            try (FileOutputStream fos = new FileOutputStream(file)) {
                fos.write(gson.toJson(cars).getBytes());
            }
        } catch (IOException e) {
            throw new RuntimeException("No se pudo escribir " + file.getAbsolutePath(), e);
        }
    }

    @Override
    public void close() throws IOException { }
}