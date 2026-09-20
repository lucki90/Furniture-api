package pl.lucki.furniture_api.api.cutting;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.lucki.furniture_api.api.cutting.dto.CuttingLayoutResponse;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.job.cutting.CuttingLayoutService;

/** Udostępnia obliczany na żądanie layout rozkroju formatek z BOM-u. */
@RestController
@RequestMapping("/api/furniture/cutting")
@RequiredArgsConstructor
public class CuttingLayoutController {

    private final CuttingLayoutService cuttingLayoutService;

    /**
     * Liczy layout dopiero po otwarciu widoku rozkroju.
     *
     * @param boards lista formatek z BOM-u zwróconego przez backend
     * @return layouty arkuszy wraz z metrykami
     */
    @PostMapping("/layout")
    public ResponseEntity<CuttingLayoutResponse> calculateLayout(@RequestBody List<BoardDto> boards) {
        return ResponseEntity.ok(cuttingLayoutService.calculate(boards));
    }
}
