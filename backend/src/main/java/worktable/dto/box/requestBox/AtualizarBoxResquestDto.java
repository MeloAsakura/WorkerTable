package worktable.dto.box.requestBox;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalTime;

public record AtualizarBoxResquestDto(
        @NotBlank String novoNome,
        @NotNull Long boxId,
        @NotNull Long userId
        ) {
}
