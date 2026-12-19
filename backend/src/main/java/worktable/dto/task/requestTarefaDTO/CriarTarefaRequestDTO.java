package worktable.dto.task.requestTarefaDTO;

import jakarta.validation.constraints.NotBlank;

public record CriarTarefaRequestDTO(
        @NotBlank String nomeTarefa
) {}