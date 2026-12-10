package software.ulpgc.katas.infrastructure;

import com.google.gson.*;
import software.ulpgc.katas.architecture.Car;
import software.ulpgc.katas.architecture.CarStore;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class FileCarStore implements CarStore {

    private final File file;
    private final Gson gson;

    public FileCarStore(File file) {
        this.file = file;
        this.gson = new Gson().newBuilder().setPrettyPrinting().create();
    }

    @Override
    public List<Car> loadAll() {
        if (!file.exists()) return new ArrayList<>();
        try (FileInputStream is = new FileInputStream(file)) {
            return loadAll(is);
        } catch (IOException e) {
            throw new RuntimeException("No se pudo leer " + file.getAbsolutePath(), e);
        }
    }

    public List<Car> loadAll(FileInputStream is) {
        try {
            return loadAll(is.readAllBytes());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public List<Car> loadAll(byte[] bytes) {
        return loadAll(new String(bytes));
    }

    private List<Car> loadAll(String s) {
        return readSongs(JsonParser.parseString(s).getAsJsonArray());
    }

    private List<Car> readSongs(JsonArray jsonArray) {
        List<Car> songs = new ArrayList<>();
        for (JsonElement jsonElement : jsonArray) {
            songs.add(readSong(jsonElement));
        }
        return songs;
    }

    private Car readSong(JsonElement jsonElement) {
        return gson.fromJson(jsonElement, Car.class);
    }

    @Override
    public Car load(int id) {
        for (Car song : loadAll()) {
            if (song.id() == id) return song;
        }
        return null;
    }

    @Override
    public void store(Car song) {
        List<Car> songs = loadAll();
        songs.add(song);
        store(songs);
    }

    @Override
    public void store(List<Car> cars) {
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