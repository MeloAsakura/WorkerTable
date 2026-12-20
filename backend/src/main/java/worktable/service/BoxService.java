package worktable.service;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import worktable.dto.box.requestBox.AlterarNomeDto;
import worktable.dto.box.requestBox.CriarBoxRequestDTO;
import worktable.dto.box.requestBox.responseBoxDTO.responseBoxDTO;
import worktable.model.Box;
import worktable.model.User;
import worktable.repository.BoxRepository;
import worktable.repository.UserRepository;

@Service
public class BoxService {

       private final BoxRepository boxRepository;
       private final UserRepository userRepository;
       public BoxService(BoxRepository boxRepository,UserRepository userRepository){
           this.boxRepository=boxRepository;
           this.userRepository=userRepository;
       }

       @Transactional
       public responseBoxDTO criarBox(CriarBoxRequestDTO dto){
           User user = userRepository.findByUserId(dto.userId())
                   .orElseThrow(()->new EntityNotFoundException("Usuario nao encontrado"));

           Box box = new Box(dto.nomeBox());
           box.setUser(user);

          Box saveBox= boxRepository.save(box);
          return new responseBoxDTO(saveBox.getId(), saveBox.getNameBox());
       }

       @Transactional
       public responseBoxDTO alterarNomeBox(AlterarNomeDto dto){
            Box box= boxRepository.findByBoxIdAndUser_UserId(dto.boxId(),dto.userId())
                    .orElseThrow(() -> new EntityNotFoundException("Box nao encontrado"));

            box.setName(dto.novoNome());

            return new responseBoxDTO(box.getId(),box.getNameBox());
       }

}
