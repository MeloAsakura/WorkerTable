package worktable.repository;
import java.lang.ScopedValue;
import java.util.Optional;

import jakarta.validation.constraints.NotNull;
import worktable.model.Task;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRepository extends JpaRepository<Task,Long> {

    Optional<Task> findByNameTask(String nameTask);

    Optional<Task> findByTaskIdAndBox_User_UserId(
            Long taskId,
            Long userId
    );
}
