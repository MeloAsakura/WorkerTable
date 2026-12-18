package worktable.mapper;

import org.springframework.stereotype.Component;
import worktable.dto.box.requestBox.CriarBoxRequestDTO;
import worktable.dto.box.requestBox.responseBoxDTO.responseBoxDTO;
import worktable.model.Box;
import worktable.model.User;

@Component
public class BoxMapper {

    public Box toEntity(CriarBoxRequestDTO dto, User user){
        Box box = new Box(dto.nomeBox());
        box.setUser(user);
        return box;
    }

    public responseBoxDTO toResponse(Box box){
        return new responseBoxDTO(box.getId(),box.getNameBox());
    }
}
