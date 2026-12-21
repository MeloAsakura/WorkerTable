package worktable.dto.task.requestTarefaDTO;

import worktable.enums.Completed;

public record AtualizarTarefaRequestDTO(
        Long idTarefa,
        Completed status
)
{}
