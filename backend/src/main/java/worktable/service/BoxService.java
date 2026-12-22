package worktable.service;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import worktable.dto.box.requestBox.AtualizarBoxResquestDto;
import worktable.dto.box.requestBox.CriarBoxRequestDTO;
import worktable.dto.box.requestBox.responseBoxDTO.responseBoxDTO;
import worktable.mapper.BoxMapper;
import worktable.model.Box;
import worktable.model.User;
import worktable.repository.BoxRepository;
import worktable.repository.UserRepository;

@Service
public class BoxService {

       private final BoxRepository boxRepository;
       private final UserRepository userRepository;
       private final BoxMapper boxMapper;
       public BoxService(BoxRepository boxRepository,UserRepository userRepository,BoxMapper boxMapper) {
           this.boxRepository=boxRepository;
           this.userRepository=userRepository;
           this.boxMapper=boxMapper;
       }

       @Transactional
       public responseBoxDTO criarBox(CriarBoxRequestDTO dto){
           User user = userRepository.findByUserId(dto.userId())
                   .orElseThrow(()->new EntityNotFoundException("Usuario nao encontrado"));

           Box box = boxMapper.toEntity(dto,user);
           box.setUser(user);

          Box saveBox= boxRepository.save(box);
          return boxMapper.toResponse(saveBox);
       }

       @Transactional
       public responseBoxDTO alterarNomeBox(AtualizarBoxResquestDto dto){
            Box box= boxRepository.findByBoxIdAndUser_UserId(dto.boxId(),dto.userId())
                    .orElseThrow(() -> new EntityNotFoundException("Box nao encontrado"));

            if(dto.novoNome()!= null && !dto.novoNome().isBlank()) {
                box.setName(dto.novoNome());
            }
            return boxMapper.toResponse(box);
       }

       @Transactional
    public void deleteBox(Long boxId,Long userId){
          Box box = boxRepository.findByBoxIdAndUser_UserId(boxId,userId)
                  .orElseThrow(() -> new EntityNotFoundException("Box nao encontrado"));

          boxRepository.delete(box);
       }

}
