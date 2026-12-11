package tasks;

import java.util.Map;

public record TaskStatistics(long numberOfTasks, long numberOfCompletedTasks, Map<Priority, Long> tasksPerPriority) {
}
