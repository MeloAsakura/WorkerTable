package worktable.service;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import worktable.dto.task.requestTarefaDTO.AtualizarTarefaRequestDTO;
import worktable.dto.task.requestTarefaDTO.CriarTarefaRequestDTO;
import worktable.dto.task.requestTarefaDTO.responseTaskDTO.TarefaResponseDTO;
import worktable.mapper.TaskMapper;
import worktable.model.Box;
import worktable.model.Task;
import worktable.repository.BoxRepository;
import worktable.repository.TaskRepository;


@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final BoxRepository boxRepository;
    private final TaskMapper taskMapper;

    public TaskService(TaskRepository taskRepository, TaskMapper taskMapper, BoxRepository boxRepository) {
        this.taskRepository = taskRepository;
        this.boxRepository = boxRepository;
        this.taskMapper = taskMapper;
    }

    @Transactional
    public TarefaResponseDTO criarTarefa(Long idBox,CriarTarefaRequestDTO dto) {
        Box box =boxRepository.findById(idBox)
                .orElseThrow(()->new EntityNotFoundException());

        Task task = taskMapper.toEntity(dto);
        task.setBox(box);

        Task taskSave=taskRepository.save(task);

        return taskMapper.toResponse(taskSave);
    }


    @Transactional
    public TarefaResponseDTO attStatus(AtualizarTarefaRequestDTO dto){
        Task task = taskRepository.findById(dto.idTarefa())
                .orElseThrow(()->new EntityNotFoundException("Tarefa nao encontrada"));

        task.complete();

        return taskMapper.toResponse(task);
    }
}
