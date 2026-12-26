package tasks;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

public interface TaskRepository extends JpaRepository<Task, Integer> {

  List<Task> findByPriority(Priority priority);
  List<Task> findByDescriptionContainingIgnoreCase(String description);
  List<Task> findByDoneFalseAndDueDateBefore(LocalDate date);



}
