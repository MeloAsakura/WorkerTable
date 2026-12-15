package org.example.worktable.repository;
import java.util.List;
import java.util.Optional;

import org.example.worktable.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.scheduling.config.Task;

public interface TaskRepository extends JpaRepository<Task,Long> {

    Optional<Task> findByName(String nameTask);

    @Query("""SELECT U FROM User U JOIN U.TaskParticipadas t WHERE U.ID = T.ID""")
    List<User> findParticipantesByTaskId(long id);
}
