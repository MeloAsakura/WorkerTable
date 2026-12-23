package worktable.dto.guest.guestRequestDTO;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;

public record CriarGuestRequestDTO(
        @NotNull Long id_guest,
        @NotNull Long id_task,
        @NotNull String nome,
        @NotNull @Email String email
){}
