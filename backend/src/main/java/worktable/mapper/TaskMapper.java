package worktable.mapper;

import org.springframework.stereotype.Component;
import worktable.dto.task.requestTarefaDTO.CriarTarefaRequestDTO;
import worktable.dto.task.requestTarefaDTO.responseTaskDTO.TarefaResponseDTO;
import worktable.model.Task;

@Component
public class TaskMapper {

    //Transforma o dto recebido pelo front em entidade task
    public Task toEntity(CriarTarefaRequestDTO dto){

        return new Task(dto.nomeTarefa());
    }

    public TarefaResponseDTO toResponse(Task task){
        return new
                TarefaResponseDTO(task.getNameTask(),
                task.getId(),task.getDescricao(),task.getStatus(),task.getHora());
    }
}
