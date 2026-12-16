package worktable.service;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import worktable.model.Box;
import worktable.repository.UserRepository;

@Service
public class UserService {

    private UserRepository userRepository;

    public UserService(UserRepository userRepository){
        this.userRepository=userRepository;
    }

    @Transactional
    public Box criarBox(Box box){
        userRepository.save(box)
    }
}
