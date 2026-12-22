package worktable.dto.task.requestTarefaDTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import worktable.enums.Completed;

import java.time.LocalTime;

public record AtualizarTarefaRequestDTO(
        @NotNull Long userId,
        @NotNull Long idTarefa,
        String novoNome,
        String descricao,
        Completed status,
        LocalTime horario
)
{}
