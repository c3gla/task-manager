package tasks;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Integer> {

  List<Task> findByPriorityOrderById(Priority priority);
  List<Task> findByDescriptionContainingIgnoreCaseOrderById(String description);
  List<Task> findByDoneFalseAndDueDateBeforeOrderById(LocalDate date);
  List<Task> findAllByOrderById();



}
