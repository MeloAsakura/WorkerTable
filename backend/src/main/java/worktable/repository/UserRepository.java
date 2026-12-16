package worktable.repository;

import worktable.model.User;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User,Long> {

    //SELECT * FROM USERS WHERE='?'
    Optional<User> findByEmail(String email);

    List<User> findByTaskParticipadas_TaskId(long taskId);

}
