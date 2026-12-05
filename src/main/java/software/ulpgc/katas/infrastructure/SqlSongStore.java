package software.ulpgc.katas.infrastructure;

import software.ulpgc.katas.architecture.Song;
import software.ulpgc.katas.architecture.SongStore;

import java.io.IOException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SqlSongStore implements SongStore {
    private final Connection connection;
    private final Statement statement;
    private final SqlDialect dialect;
    private final PreparedStatement insertStatement;
    private final PreparedStatement deleteStatement;

    public SqlSongStore(String connection, SqlDialect dialect) throws SQLException {
        this.connection = DriverManager.getConnection(connection);
        this.connection.setAutoCommit(false);
        this.statement = this.connection.createStatement();
        this.statement.execute(dialect.createTable());
        this.insertStatement = this.connection.prepareStatement(dialect.insertSong());
        this.deleteStatement = this.connection.prepareStatement(dialect.deleteSong());
        this.dialect = dialect;
    }

    @Override
    public List<Song> loadAll() {
        try {
            return loadFrom(statement.executeQuery(dialect.loadSongs()));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private List<Song> loadFrom(ResultSet resultSet) throws SQLException {
        List<Song> list = new ArrayList<>();
        while (resultSet.next())
            list.add(toSong(resultSet));
        return list;
    }

    private Song toSong(ResultSet resultSet) throws SQLException {
        return new Song(
                resultSet.getInt(1),
                resultSet.getString(2),
                resultSet.getString(3),
                resultSet.getInt(4)
        );
    }

    @Override
    public Song load(int id) {
        try {
            return loadFrom(statement.executeQuery(dialect.loadSong(id))).stream().findFirst().orElse(null);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void store(Song song) {
        try {
            save(song);
            connection.commit();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void store(List<Song> songs) {
        try {
            for (Song song : songs) save(song);
            connection.commit();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private void save(Song song) throws SQLException {
        insertStatement.setInt(1, song.id());
        insertStatement.setString(2, song.artist());
        insertStatement.setString(3, song.title());
        insertStatement.setInt(4, song.year());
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
        String insertSong();
        String deleteSong();
        default String loadSong(int id) {
            return loadSongs() + " WHERE id = " + id;
        }
        default String loadSongs() {
            return "SELECT * FROM songs";
        };
    } 
}
