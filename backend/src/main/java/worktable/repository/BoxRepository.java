package worktable.repository;

import worktable.model.Box;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BoxRepository extends JpaRepository<Box,Long> {

    //SELECT * FROM BOX WHERE='?'
    Optional<Box> findByName(String nameBox);

    Optional<Box> findByBoxIdAndUser_UserId(Long boxId,Long userID);

}
