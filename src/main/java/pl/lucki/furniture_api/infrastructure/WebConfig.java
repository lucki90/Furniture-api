package pl.lucki.furniture_api.infrastructure;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        //TODO w przyszlosci dopracowac
        registry.addMapping("/**") // Dotyczy wszystkich endpointów
                .allowedOrigins("http://localhost:4200") // Domena frontendu
                .allowedMethods("GET", "POST", "PUT", "DELETE") // Dozwolone metody HTTP
                .allowedHeaders("*"); // Dozwolone nagłówki
    }
}