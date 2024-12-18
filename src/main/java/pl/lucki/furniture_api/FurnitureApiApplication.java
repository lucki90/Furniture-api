package pl.lucki.furniture_api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class FurnitureApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(FurnitureApiApplication.class, args);
    }

}
