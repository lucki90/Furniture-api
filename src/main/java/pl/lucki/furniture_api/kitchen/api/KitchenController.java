package pl.lucki.furniture_api.kitchen.api;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.response.CabinetResponse;
import pl.lucki.furniture_api.kitchen.api.dto.request.KitchenLayoutRequest;
import pl.lucki.furniture_api.kitchen.api.dto.response.KitchenLayoutResponse;
import pl.lucki.furniture_api.kitchen.domain.KitchenService;

@RestController
@RequestMapping("/kitchen")
@RequiredArgsConstructor
@Slf4j
public class KitchenController {

  private final KitchenService kitchenService;

  @PostMapping(value = "/add", consumes = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<CabinetResponse> calculate(@RequestBody CabinetRequest request) {
    return ResponseEntity.ok(kitchenService.calculate(request));
  }

  //todo
  @GetMapping(value = "/list", consumes = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<CabinetResponse> list(@RequestBody CabinetRequest request) {
    return ResponseEntity.ok(kitchenService.calculate(request));
  }

  //todo
  @DeleteMapping(value = "/remove", consumes = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<CabinetResponse> remove(@RequestBody CabinetRequest request) {
    return ResponseEntity.ok(kitchenService.calculate(request));
  }

  ///  kitchen wall
  @PostMapping("/layout")
  public KitchenLayoutResponse calculateLayout(
      @RequestBody KitchenLayoutRequest request) {

    return kitchenService.calculateLayout(request);
  }

}
