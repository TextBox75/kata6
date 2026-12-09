package software.ulpgc.katas.architecture;

import java.io.Closeable;
import java.util.List;

public interface CarStore extends Closeable {
    List<Car> loadAll();
    Car load(int id);
    void store(Car song);
    void store(List<Car> songs);
}
