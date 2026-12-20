package worktable.controller.BoxController;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import org.springframework.web.util.UriBuilder;
import worktable.dto.box.requestBox.CriarBoxRequestDTO;
import worktable.dto.box.requestBox.responseBoxDTO.responseBoxDTO;
import worktable.model.Box;
import worktable.service.BoxService;

import java.net.URI;

@RestController
public class BoxController {

    private final BoxService boxService;

    public BoxController(BoxService boxService){
        this.boxService=boxService;
    }

    @PostMapping("/worktable")
    public ResponseEntity<responseBoxDTO> criarBox(@Valid @RequestBody CriarBoxRequestDTO dto){

         responseBoxDTO boxDTO = boxService.criarBox(dto);

        URI uri = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(boxDTO.boxId())
                .toUri();
        
        return ResponseEntity.created(uri).body(boxDTO);
    }
}
