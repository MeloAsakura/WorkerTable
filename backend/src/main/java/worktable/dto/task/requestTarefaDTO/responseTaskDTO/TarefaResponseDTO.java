package worktable.dto.task.requestTarefaDTO.responseTaskDTO;

import com.fasterxml.jackson.annotation.JsonInclude;
import worktable.enums.Completed;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record TarefaResponseDTO(
        String nomeTarefa,
        Long idTarefa,
        String descricao,
        Completed status
){}
