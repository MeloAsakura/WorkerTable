package worktable.mapper;

import worktable.dto.user.requestUser.CriarUsuarioDTO;
import worktable.dto.user.responseUserDTO.responseUserDTO;
import worktable.model.User;

public class UserMapper {

    public User toEntity(CriarUsuarioDTO dto,User user){
        return new User(
                dto.firstName(),
                dto.lastName(),
                dto.email()
        );
    }

    public responseUserDTO toResponse(User user){
        return new responseUserDTO(user.getFirstName(), user.)
    }
}
