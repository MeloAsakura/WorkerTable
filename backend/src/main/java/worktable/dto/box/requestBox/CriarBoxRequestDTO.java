package worktable.dto.box.requestBox;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CriarBoxRequestDTO(
        @NotBlank String nomeBox,
        @NotNull Long userId
) {
}
