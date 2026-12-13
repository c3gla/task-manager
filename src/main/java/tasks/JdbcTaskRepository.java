package tasks;

import org.h2.jdbcx.JdbcDataSource;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

public class JdbcTaskRepository implements TaskRepository{

    private final DataSource dataSource;

    public JdbcTaskRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public void createTableIfNotExists() {
        String createTable = "CREATE TABLE IF NOT EXISTS tasks (" +
                "id INT PRIMARY KEY," +
                "description VARCHAR NOT NULL," +
                "done BOOLEAN DEFAULT false NOT NULL," +
                "priority VARCHAR NOT NULL," +
                "due_date DATE NULL)";

        try(Connection conn = dataSource.getConnection();
            PreparedStatement stmt = conn.prepareStatement(createTable)){
                stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Nie udało się stworzyć tabeli", e);
        }
    }


    @Override
    public void add(Task task) {
        String addTask = "INSERT INTO tasks (id, description, done, priority, due_date) VALUES (?, ?, ?, ?, ?)";

        try(Connection conn = dataSource.getConnection();
        PreparedStatement stmt = conn.prepareStatement(addTask)){
            stmt.setInt(1, task.getId());
            stmt.setString(2, task.getDescription());
            stmt.setBoolean(3, task.isDone());
            stmt.setString(4, task.getPriority().toString());
            stmt.setObject(5, task.getDueDate().orElse(null));
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Nie udało się dodać zadania " + e);
        }

    }

    private Task mapRow(ResultSet rs) throws SQLException {
        return Task.restore(rs.getInt("id"),
                rs.getString("description"),
                rs.getBoolean("done"),
                Priority.valueOf(rs.getString("priority")),
                rs.getObject("due_date", LocalDate.class));
    }

    @Override
    public List<Task> findAll() {
        String select = "SELECT * FROM tasks";
        List<Task> tasks = new ArrayList<>();

        try(Connection conn = dataSource.getConnection();
            PreparedStatement stmt = conn.prepareStatement(select);
            ResultSet rs = stmt.executeQuery()){
                while(rs.next()) {
                    tasks.add(mapRow(rs));
                }
        }catch (SQLException e) {
            throw new RuntimeException("Nie udało się odczytać zadań" + e);
        }

        return tasks;
    }

    @Override
    public List<Task> findAll(Predicate<Task> condition) {
        return List.of();
    }

    @Override
    public boolean deleteById(int id) {
        return false;
    }

    @Override
    public Optional<Task> findById(int id) {
        return Optional.empty();
    }
}
