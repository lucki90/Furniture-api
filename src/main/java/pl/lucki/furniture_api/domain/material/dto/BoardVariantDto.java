package pl.lucki.furniture_api.domain.material.dto;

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
public class BoardVariantDto {

    private Long id;
    private Long materialId;
    private Integer thicknessMm;
    private String colorCode;
    private boolean varnished;
    private Long priceEntryId;
    private String translationKey;
    private boolean active;
    private Long createdBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
