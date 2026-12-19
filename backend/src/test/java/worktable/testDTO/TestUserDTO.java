package worktable.testDTO;

import org.junit.jupiter.api.Test;
import worktable.dto.user.requestUser.CriarUsuarioDTO;
import worktable.mapper.UserMapper;
import worktable.model.User;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class TestUserDTO {

    String email= "email@gmail.com";
    String password ="1234";
    String firstName= "User";
    String lastName="MM";

    private final UserMapper userMapper = new UserMapper();

    @Test
    void testCriarUsuarioDTO() {
        CriarUsuarioDTO criar = new CriarUsuarioDTO(email, password, firstName, lastName);

        User user = userMapper.toEntity(criar);

        assertEquals("User", user.getFirstName());

    }

}
