package pl.lucki.furniture_api.infrastructure.service.scrapedElement;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor

@RequestMapping("/test")
public class TestController {

    private final ScrapedElementFacade facade;

    @GetMapping(value = "/test")
    public void test() {
        facade.updateScrapedElements();
    }
}
//
//}