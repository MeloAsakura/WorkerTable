package worktable.repository;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.jpa.repository.JpaRepository;
import worktable.model.Guest;
import worktable.model.Task;

import java.util.Optional;


public interface GuestRepository extends JpaRepository<Guest,Long> {

    boolean existsByEmailGuestAndTaskId(@NotNull @Email String email);

    Guest findByEmailGuest(String emailGuest);
}
