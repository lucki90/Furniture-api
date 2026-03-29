package pl.lucki.furniture_api.domain.material.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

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
    private BigDecimal densityKgDm3;
    private boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}