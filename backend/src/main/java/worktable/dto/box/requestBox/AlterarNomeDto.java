package worktable.dto.box.requestBox;


import jakarta.validation.constraints.NotBlank;

public record AlterarNomeDto(@NotBlank String novoNome,@NotBlank Long boxId,@NotBlank Long userId) {
}
