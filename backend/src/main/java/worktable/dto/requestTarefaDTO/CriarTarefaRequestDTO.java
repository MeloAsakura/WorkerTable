package worktable.dto.requestTarefaDTO;

import jakarta.validation.constraints.NotBlank;

public record CriarTarefaRequestDTO(
        @NotBlank String nomeTask
) {
}
