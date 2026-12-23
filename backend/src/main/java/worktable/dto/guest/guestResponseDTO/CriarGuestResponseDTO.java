package worktable.dto.guest.guestResponseDTO;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record CriarGuestResponseDTO(
    String guestName,
    String email
) {}
