package worktable.dto.task.requestTarefaDTO;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;

public record AdicionarParticipantesRequestDTO(
        @NotNull String nomeParticipante,
        @NotNull @Email String email
) {
}
