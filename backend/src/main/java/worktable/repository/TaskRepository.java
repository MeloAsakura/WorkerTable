package worktable.repository;
import java.util.Optional;

import worktable.model.Task;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRepository extends JpaRepository<Task,Long> {

    Optional<Task> findByNameTask(String nameTask);

}
