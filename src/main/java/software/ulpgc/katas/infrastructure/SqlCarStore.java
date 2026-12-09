package software.ulpgc.katas.infrastructure;

import software.ulpgc.katas.architecture.Car;
import software.ulpgc.katas.architecture.CarStore;

import java.io.IOException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SqlCarStore implements CarStore {
    private final Connection connection;
    private final Statement statement;
    private final SqlDialect dialect;
    private final PreparedStatement insertStatement;
    private final PreparedStatement deleteStatement;

    public SqlCarStore(String connection, SqlDialect dialect) throws SQLException {
        this.connection = DriverManager.getConnection(connection);
        this.connection.setAutoCommit(false);
        this.statement = this.connection.createStatement();
        this.statement.execute(dialect.createTable());
        this.insertStatement = this.connection.prepareStatement(dialect.insertCar());
        this.deleteStatement = this.connection.prepareStatement(dialect.deleteCar());
        this.dialect = dialect;
    }

    @Override
    public List<Car> loadAll() {
        try {
            return loadFrom(statement.executeQuery(dialect.loadCars()));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private List<Car> loadFrom(ResultSet resultSet) throws SQLException {
        List<Car> list = new ArrayList<>();
        while (resultSet.next())
            list.add(toCar(resultSet));
        return list;
    }

    private Car toCar(ResultSet resultSet) throws SQLException {
        return new Car(
                resultSet.getInt(1),
                resultSet.getString(2),
                resultSet.getString(3),
                resultSet.getInt(4)
        );
    }

    @Override
    public Car load(int id) {
        try {
            return loadFrom(statement.executeQuery(dialect.loadCar(id))).stream().findFirst().orElse(null);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void store(Car Car) {
        try {
            save(Car);
            connection.commit();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void store(List<Car> cars) {
        try {
            for (Car Car : cars) save(Car);
            connection.commit();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private void save(Car car) throws SQLException {
        insertStatement.setInt(1, car.id());
        insertStatement.setString(2, car.brand());
        insertStatement.setString(3, car.model());
        insertStatement.setInt(4, car.year());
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
        String insertCar();
        String deleteCar();
        default String loadCar(int id) {
            return loadCars() + " WHERE id = " + id;
        }
        default String loadCars() {
            return "SELECT * FROM Cars";
        };
    } 
}
