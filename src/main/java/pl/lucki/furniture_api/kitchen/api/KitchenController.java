package pl.lucki.furniture_api.kitchen.api;

import jakarta.validation.Valid;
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
import pl.lucki.furniture_api.kitchen.api.dto.request.KitchenProjectRequest;
import pl.lucki.furniture_api.kitchen.api.dto.response.KitchenLayoutResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.KitchenProjectResponse;
import pl.lucki.furniture_api.kitchen.domain.KitchenService;
import pl.lucki.furniture_api.kitchen.domain.project.KitchenProjectService;

@RestController
@RequestMapping("/kitchen")
@RequiredArgsConstructor
@Slf4j
public class KitchenController {

  private final KitchenService kitchenService;
  private final KitchenProjectService kitchenProjectService;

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

  /**
   * Kalkuluje cały projekt kuchni - waliduje placement szafek,
   * oblicza każdą szafkę i agreguje wyniki.
   *
   * @param request wymiary ściany + lista szafek z pozycjami
   * @return layout + podsumowanie kosztów
   */
  @PostMapping(value = "/project/calculate", consumes = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<KitchenProjectResponse> calculateProject(
      @Valid @RequestBody KitchenProjectRequest request) {

    log.info("Received kitchen project calculation request with {} cabinets",
        request.getCabinets().size());

    KitchenProjectResponse response = kitchenProjectService.calculateProject(request);

    return ResponseEntity.ok(response);
  }

}
