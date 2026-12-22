package tasks;

import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;

@Repository
public class JdbcTaskRepository implements TaskRepository{

    private final DataSource dataSource;

    public JdbcTaskRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public Task add(Task task) {
        if (!Objects.isNull(task.getId())) throw new IllegalArgumentException("Task cannot have an id.");

        String addTask = "INSERT INTO tasks (description, done, priority, due_date) VALUES (?, ?, ?, ?)";

        try(Connection conn = dataSource.getConnection();
            PreparedStatement stmt = conn.prepareStatement(addTask, Statement.RETURN_GENERATED_KEYS)){

            stmt.setString(1, task.getDescription());
            stmt.setBoolean(2, task.isDone());
            stmt.setString(3, task.getPriority().toString());
            stmt.setObject(4, task.getDueDate().orElse(null));

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (!rs.next()) throw new SQLException("No generated id returned.");

                int newId = rs.getInt(1);
                return Task.restore(newId, task.getDescription(), task.isDone(), task.getPriority(), task.getDueDate().orElse(null));

            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to add the task: ", e);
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
            throw new RuntimeException("Failed to find the task: ", e);
        }

        return tasks;
    }

    @Override
    public List<Task> findAll(Predicate<Task> condition) {
        List<Task> tasks = findAll();
        List<Task> newTasks = new ArrayList<>();

        for(Task t : tasks) {
            if(condition.test(t)){
                newTasks.add(t);
            }
        }

        return newTasks;
    }

    @Override
    public boolean deleteById(int id) {
        String delete = "DELETE FROM tasks WHERE id = ?";
        int taskBeenDeleted;

        try(Connection conn = dataSource.getConnection();
        PreparedStatement stmt = conn.prepareStatement(delete)){
            stmt.setInt(1, id);
            taskBeenDeleted = stmt.executeUpdate();
            return taskBeenDeleted > 0;

        }catch (SQLException e) {
            throw new RuntimeException("Failed to delete the task: ", e);
        }

    }

    @Override
    public Optional<Task> findById(int id) {
        String find = "SELECT * FROM tasks WHERE id = ?";
        Optional<Task> task;

        try(Connection conn = dataSource.getConnection();
        PreparedStatement stmt = conn.prepareStatement(find)){
            stmt.setInt(1, id);
            try(ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    task = Optional.of(mapRow(rs));
                } else {
                    task = Optional.empty();
                }
            }

        } catch (SQLException e){
            throw new RuntimeException("Failed to find the task: ", e);
        }


        return task;
    }

    @Override
    public void update(Task task) {

        String update = "UPDATE tasks SET description = ?, done = ?, priority = ?, due_date = ? WHERE id = ?";

        try(Connection conn = dataSource.getConnection();
        PreparedStatement stmt = conn.prepareStatement(update)){
            stmt.setString(1, task.getDescription());
            stmt.setBoolean(2, task.isDone());
            stmt.setString(3, task.getPriority().toString());
            stmt.setObject(4, task.getDueDate().orElse(null));
            stmt.setInt(5, task.getId());
            if(stmt.executeUpdate() < 1) throw new TaskNotFoundException("There is nothing to update.");

        } catch (SQLException e) {
            throw new RuntimeException("Failed to update the task: ", e);
        }
    }
}
