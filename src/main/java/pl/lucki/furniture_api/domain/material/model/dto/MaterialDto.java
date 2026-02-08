package pl.lucki.furniture_api.domain.material.model.dto;

import lombok.*;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MaterialDto {

  private Long id;
  private Long materialTypeId;
  private String code;
  private String translationKey;
  private boolean active;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;
}