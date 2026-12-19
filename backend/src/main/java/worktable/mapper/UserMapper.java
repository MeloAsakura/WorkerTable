package worktable.mapper;

import org.springframework.stereotype.Component;
import worktable.dto.user.requestUser.CriarUsuarioDTO;
import worktable.dto.user.responseUserDTO.responseUserDTO;
import worktable.model.User;

@Component
public class UserMapper {

    public User toEntity(CriarUsuarioDTO dto){
        return new User(
                dto.firstName(),
                dto.lastName(),
                dto.email(),
                dto.password()
        );
    }

    public responseUserDTO toResponse(User user){
        return new responseUserDTO(user.getFirstName(), user.getId());
    }
}
