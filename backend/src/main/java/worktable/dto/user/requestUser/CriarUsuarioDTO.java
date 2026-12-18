package worktable.dto.user.requestUser;

import jakarta.validation.constraints.NotBlank;

public record CriarUsuarioDTO(
        @NotBlank String email,
        @NotBlank String password,
        @NotBlank String firstName,
        @NotBlank String lastName
) {
}
