package pl.lucki.furniture_api.infrastructure.service.scrapedElement.model;

import jakarta.persistence.Embeddable;
import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Embeddable
public class ScrapedElementId implements Serializable {

  private String category;
  private String key;
}
