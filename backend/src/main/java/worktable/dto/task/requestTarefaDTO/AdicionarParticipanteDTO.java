package worktable.dto.task.requestTarefaDTO;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;

public record AdicionarParticipanteDTO(
        @NotNull Long idTarefa,
        @NotNull Long idUser,
        @NotNull String nomeParticipante,
        @NotNull @Email String email
) {
}
