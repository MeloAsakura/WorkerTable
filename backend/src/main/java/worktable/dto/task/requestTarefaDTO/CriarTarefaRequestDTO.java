package worktable.dto.task.requestTarefaDTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CriarTarefaRequestDTO(
        @NotNull Long idBox,
        @NotBlank String nomeTarefa
) {}

