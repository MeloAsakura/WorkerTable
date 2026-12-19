package worktable.controller.UserController;


import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import worktable.dto.user.requestUser.CriarUsuarioDTO;
import worktable.dto.user.responseUserDTO.responseUserDTO;
import worktable.service.UserService;

import java.net.URI;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }


    @PostMapping
    public ResponseEntity<responseUserDTO> criar(@Valid @RequestBody CriarUsuarioDTO dto){

        responseUserDTO userDto = userService.criarUser(dto);

        URI location=URI.create("/users"+userDto.userId());
        return ResponseEntity.created(location).body(userDto);
    }

}
