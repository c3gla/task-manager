package tasks;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class TaskFileStorage {

    public void save(List<Task> tasks, Path path) throws IOException {
        List<String> lines = tasks.stream()
                .map(t -> t.getId() + ";" + t.getDescription() + ";"
                        + t.isDone() + ";" + t.getPriority() + ";"
                        + t.getDueDate().map(LocalDate::toString).orElse(""))
                .toList();

        Files.write(path, lines);
    }

    public List<Task> load(Path path) throws IOException {
        if (!Files.exists(path)) return new ArrayList<>();

        List<String> lines = Files.readAllLines(path);
        List<Task> tasks = new ArrayList<>();

        for(String line : lines) {
            String[] arguments = line.split(";", -1);
            Task t = Task.restore(Integer.parseInt(arguments[0]),
                    arguments[1], Boolean.parseBoolean(arguments[2]),
                    Priority.valueOf(arguments[3]),
                    Objects.equals(arguments[4], "") ? null : LocalDate.parse(arguments[4]));
            tasks.add(t);
        }

        return tasks;
    }
}
