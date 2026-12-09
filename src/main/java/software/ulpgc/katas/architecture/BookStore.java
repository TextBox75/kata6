package software.ulpgc.katas.architecture;

import java.io.Closeable;
import java.util.List;

public interface BookStore extends Closeable {
    List<Book> loadAll();
    Book load(int id);
    void store(Book song);
    void store(List<Book> songs);
}
