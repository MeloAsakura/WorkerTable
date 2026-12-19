package worktable.service;

import jakarta.transaction.Transactional;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.stereotype.Service;
import worktable.dto.user.requestUser.CriarUsuarioDTO;
import worktable.dto.user.responseUserDTO.responseUserDTO;
import worktable.model.Box;
import worktable.model.User;
import worktable.repository.BoxRepository;
import worktable.repository.UserRepository;

@Service
public class UserService {

    private UserRepository userRepository;
    private BoxRepository boxRepository;


    public UserService(UserRepository userRepository, BoxRepository boxRepository) {
        this.userRepository=userRepository;
        this.boxRepository=boxRepository;
    }

    @Transactional
    public responseUserDTO criarUser(CriarUsuarioDTO dto){
        User user = new User(dto.firstName(),  dto.lastName(), dto.email(), dto.password());
        User userSave=userRepository.save(user);

         return new responseUserDTO(userSave.getFirstName(), userSave.getId());

    }

}
