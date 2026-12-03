package software.ulpgc.katas.infrastructure;

import software.ulpgc.katas.architecture.Person;
import software.ulpgc.katas.architecture.PersonStore;

import java.io.IOException;
import java.sql.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class SqlPersonStore implements PersonStore {
    private final Connection connection;
    private final Statement statement;
    private final SqlDialect dialect;
    private final PreparedStatement insertStatement;
    private final PreparedStatement deleteStatement;

    public SqlPersonStore(String connection, SqlDialect dialect) throws SQLException {
        this.connection = DriverManager.getConnection(connection);
        this.connection.setAutoCommit(false);
        this.statement = this.connection.createStatement();
        this.statement.execute(dialect.createTable());
        this.insertStatement = this.connection.prepareStatement(dialect.insertPerson());
        this.deleteStatement = this.connection.prepareStatement(dialect.deletePerson());
        this.dialect = dialect;
    }

    @Override
    public List<Person> loadAll() {
        try {
            return loadFrom(statement.executeQuery(dialect.loadPeople()));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private List<Person> loadFrom(ResultSet resultSet) throws SQLException {
        List<Person> list = new ArrayList<>();
        while (resultSet.next())
            list.add(toPerson(resultSet));
        return list;
    }

    private Person toPerson(ResultSet resultSet) throws SQLException {
        return new Person(
                resultSet.getInt(1),
                resultSet.getString(2),
                Instant.ofEpochSecond(resultSet.getLong(3))
        );
    }

    @Override
    public Person load(int id) {
        try {
            return loadFrom(statement.executeQuery(dialect.loadPerson(id))).stream().findFirst().orElse(null);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void store(Person person) {
        try {
            save(person);
            connection.commit();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void store(List<Person> people) {
        try {
            for (Person person : people) save(person);
            connection.commit();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private void save(Person person) throws SQLException {
        insertStatement.setInt(1, person.id());
        insertStatement.setString(2, person.name());
        insertStatement.setLong(3, person.birthday().getEpochSecond());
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
        String insertPerson();
        String deletePerson();
        default String loadPerson(int id) {
            return loadPeople() + " WHERE id = " + id;
        }
        default String loadPeople() {
            return "SELECT * FROM people";         
        };
    } 
}
