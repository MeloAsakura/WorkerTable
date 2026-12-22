package worktable.service;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import worktable.dto.box.requestBox.AtualizarBoxResquestDto;
import worktable.dto.box.requestBox.responseBoxDTO.responseBoxDTO;
import worktable.dto.task.requestTarefaDTO.AdicionarParticipanteDTO;
import worktable.dto.task.requestTarefaDTO.AtualizarTarefaRequestDTO;
import worktable.dto.task.requestTarefaDTO.CriarTarefaRequestDTO;
import worktable.dto.task.requestTarefaDTO.responseTaskDTO.TarefaResponseDTO;
import worktable.mapper.TaskMapper;
import worktable.model.Box;
import worktable.model.Task;
import worktable.model.User;
import worktable.repository.BoxRepository;
import worktable.repository.TaskRepository;
import worktable.repository.UserRepository;

import java.util.Optional;


@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final BoxRepository boxRepository;
    private final TaskMapper taskMapper;
    private final UserRepository userRepository;

    public TaskService(TaskRepository taskRepository, TaskMapper taskMapper, BoxRepository boxRepository, UserRepository userRepository) {
        this.taskRepository = taskRepository;
        this.boxRepository = boxRepository;
        this.taskMapper = taskMapper;
        this.userRepository = userRepository;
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

    @Transactional
    public TarefaResponseDTO adicionarDescricao(AtualizarTarefaRequestDTO dto){
        Task task =taskRepository.findByTaskIdAndBox_User_UserId(dto.idTarefa(), dto.userId())
                .orElseThrow(() -> new EntityNotFoundException("Task nao encontrada"));

        if (dto.novoNome() != null && !dto.novoNome().isBlank()) {
            task.setNomeTask(dto.novoNome());
        }
        if (dto.descricao() != null && !dto.descricao().isBlank()) {
            task.setDescricaoTask(dto.descricao());
        }
        if (dto.status() != null) {
            task.complete();
        }
        if (dto.horario() != null) {
            task.setHour(dto.horario());
        }
        return taskMapper.toResponse(task);
    }

    @Transactional
    public void deleteTask(Long userId, Long idTask){
        Task task = taskRepository
                .findByTaskIdAndBox_User_UserId(idTask, userId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Tarefa não encontrada")
                );
        taskRepository.delete(task);
    }

    @Transactional
    public TarefaResponseDTO adicionarParticipante(AdicionarParticipanteDTO dto){
        Task task = taskRepository.findByTaskIdAndBox_User_UserId(dto.idTarefa(),dto.idUser())
                .orElseThrow(() -> new EntityNotFoundException("Task nao encontrada"));

        if(task.getParticipante(dto.email()).isPresent()){
            throw new IllegalStateException("Usuário já participa da tarefa");
        }

        User participante = userRepository.findByEmail(dto.email())
                .orElseThrow(() ->
                        new EntityNotFoundException("Usuario nao encontrado")
                );
        task.addParticipante(participante);

        return taskMapper.toResponse(task);
    }
}
