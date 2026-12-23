package worktable.service;

import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import worktable.dto.guest.guestRequestDTO.CriarGuestRequestDTO;
import worktable.dto.guest.guestResponseDTO.CriarGuestResponseDTO;
import worktable.model.Guest;
import worktable.model.Task;
import worktable.repository.GuestRepository;
import worktable.repository.TaskRepository;

import java.util.List;
import java.util.Set;

@Service
public class GuestService {

    private final TaskRepository taskRepository;
    private final GuestRepository guestRepository;

    public GuestService(TaskRepository taskRepository, GuestRepository guestRepository) {
        this.taskRepository = taskRepository;
        this.guestRepository = guestRepository;
    }

    @Transactional
    public CriarGuestResponseDTO addGuest(CriarGuestRequestDTO dto) {
        if (dto.nome() == null || dto.nome().isBlank()
                || dto.email() == null || dto.email().isBlank()
                || dto.id_task() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Nome, e-mail e task são obrigatórios");
        }

        Task task = taskRepository.findById(dto.id_task())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Task não encontrada"));

        if (guestRepository.existsByEmailGuestAndTaskId(dto.email())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Este e-mail já foi convidado para esta task");
        }

        Guest guest = new Guest(dto.nome(), dto.email(), task);
        Guest guestSave = guestRepository.save(guest);

        return new CriarGuestResponseDTO(guestSave.getNameGuest(), guestSave.getEmailGuest());
    }

    public void deleteGuest(Long idGuest) {
        Guest guest = guestRepository.findById(idGuest)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Convidade nao encontrado"));

        guestRepository.delete(guest);
    }

    public Set<Task> TaskByGuest(String email) {
        if(email==null || email.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "E-mail é obrigatório");
        }
        Guest guest= guestRepository.findByEmailGuest(email);

        taskRepository.findById(guest.ge)

    }
}
