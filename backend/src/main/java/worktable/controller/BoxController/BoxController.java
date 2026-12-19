package worktable.controller.BoxController;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import worktable.dto.box.requestBox.CriarBoxRequestDTO;
import worktable.model.Box;

@RestController
public class BoxController {

    private final BoxSer

    @GetMapping("/worktable")
    public ResponseEntity<Box> criarBox(@Valid @RequestBody CriarBoxRequestDTO dto){


    }
}
