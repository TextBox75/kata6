package software.ulpgc.katas.infrastructure;

import software.ulpgc.katas.architecture.Book;
import software.ulpgc.katas.architecture.BookStore;

import java.io.IOException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SqlBookStore implements BookStore {
    private final Connection connection;
    private final Statement statement;
    private final SqlDialect dialect;
    private final PreparedStatement insertStatement;
    private final PreparedStatement deleteStatement;

    public SqlBookStore(String connection, SqlDialect dialect) throws SQLException {
        this.connection = DriverManager.getConnection(connection);
        this.connection.setAutoCommit(false);
        this.statement = this.connection.createStatement();
        this.statement.execute(dialect.createTable());
        this.insertStatement = this.connection.prepareStatement(dialect.insertBook());
        this.deleteStatement = this.connection.prepareStatement(dialect.deleteBook());
        this.dialect = dialect;
    }

    @Override
    public List<Book> loadAll() {
        try {
            return loadFrom(statement.executeQuery(dialect.loadBooks()));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private List<Book> loadFrom(ResultSet resultSet) throws SQLException {
        List<Book> list = new ArrayList<>();
        while (resultSet.next())
            list.add(toBook(resultSet));
        return list;
    }

    private Book toBook(ResultSet resultSet) throws SQLException {
        return new Book(
                resultSet.getInt(1),
                resultSet.getString(2),
                resultSet.getString(3),
                resultSet.getInt(4)
        );
    }

    @Override
    public Book load(int id) {
        try {
            return loadFrom(statement.executeQuery(dialect.loadBook(id))).stream().findFirst().orElse(null);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void store(Book book) {
        try {
            save(book);
            connection.commit();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void store(List<Book> books) {
        try {
            for (Book Book : books) save(Book);
            connection.commit();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private void save(Book book) throws SQLException {
        insertStatement.setInt(1, book.id());
        insertStatement.setString(2, book.author());
        insertStatement.setString(3, book.title());
        insertStatement.setInt(4, book.year());
        insertStatement.execute();
    }

    @Override
    public void close() throws IOException {
        try {
            statement.close();
            insertStatement.close();
            deleteStatement.close();
            connection.close();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
    
    public interface SqlDialect {
        String createTable();
        String insertBook();
        String deleteBook();
        default String loadBook(int id) {
            return loadBooks() + " WHERE id = " + id;
        }
        default String loadBooks() {
            return "SELECT * FROM Books";
        };
    } 
}
