package pl.lucki.furniture_api.api.admin.material.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response z danymi wariantu płyty dla panelu administracyjnego.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BoardVariantAdminResponse {

    private Long id;
    private Long materialId;
    private String materialCode;
    private String materialName;
    private Integer thicknessMm;
    private String colorCode;
    private String colorName;
    private String colorHex;
    private boolean varnished;
    private BigDecimal densityKgDm3;
    private boolean materialActive;
    private Long priceEntryId;
    private BigDecimal currentPrice;
    private String translationKey;
    private boolean active;
    private Long createdById;
    private String createdByName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
