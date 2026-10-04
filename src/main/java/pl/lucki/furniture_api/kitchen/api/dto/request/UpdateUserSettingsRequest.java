package pl.lucki.furniture_api.kitchen.api.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.domain.board.grain.FrontGrainDirectionEnum;
import pl.lucki.furniture_api.domain.board.grain.SideGrainDirectionEnum;
import pl.lucki.furniture_api.domain.board.grain.PanelGrainDirectionEnum;

/**
 * Request DTO for updating user global settings.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateUserSettingsRequest {

    @NotNull
    @Min(80)
    @Max(200)
    private Integer defaultPlinthHeightMm;

    @NotNull
    @Min(18)
    @Max(80)
    private Integer defaultCountertopThicknessMm;

    @NotNull
    @Min(0)
    @Max(150)
    private Integer defaultUpperFillerHeightMm;

    // Ustawienia obudowy szafek
    @NotNull
    @Min(400)
    @Max(700)
    private Integer defaultDistanceFromWallMm;

    @NotNull
    @Min(0)
    @Max(100)
    private Integer defaultPlinthSetbackMm;

    @NotNull
    @Min(20)
    @Max(150)
    private Integer defaultFillerWidthMm;

    @NotNull
    @Min(0)
    @Max(20)
    private Integer defaultFrontGapMm;

    @NotNull
    @Min(0)
    @Max(100)
    private Integer defaultSupportHeightReductionMm;

    // === Konfigurowalne wymiary techniczne szafek ===

    @NotNull
    @Min(1)
    @Max(5)
    private Integer hdfThicknessMm;

    @NotNull
    @Min(10)
    @Max(35)
    private Integer hdfGrooveDistanceMm;

    @NotNull
    @Min(5)
    @Max(15)
    private Integer hdfGrooveDepthMm;

    @NotNull
    @Min(2)
    @Max(15)
    private Integer hdfBorderDistanceMm;

    @NotNull
    @Min(0)
    @Max(10)
    private Integer frontShiftMm;

    @NotNull
    @Min(15)
    @Max(35)
    private Integer extendedFrontMm;

    @NotNull
    @Min(0)
    @Max(3)
    private Integer veneerMm;

    @NotNull
    @Min(0)
    @Max(10)
    private Integer spaceBetweenSideAndFrontMm;

    @NotNull
    @Min(1)
    @Max(10)
    private Integer spaceBetweenWreathAndFrontMm;

    @NotNull
    @Min(2)
    @Max(10)
    private Integer verticallySpaceBetweenTwoFrontsMm;

    @NotNull
    @Min(2)
    @Max(10)
    private Integer horizontallySpaceBetweenTwoFrontsMm;

    @NotNull
    @Min(0)
    @Max(5)
    private Integer shelfCutoutWidthMm;

    @NotNull
    @Min(0)
    @Max(10)
    private Integer shelfCutoutDepthMm;

    // === Grubości płyt szuflad ===

    /**
     * Grubość płyt szuflad Sevroll Ball Slide (16–22mm, domyślnie 18mm). Konfigurowalna per użytkownik zależnie od
     * modelu szuflad.
     */
    @NotNull
    @Min(16)
    @Max(22)
    private Integer ballSlideSevrollDrawerThicknessMm;

    // === Ustawienia kalkulacji odpadu i kierunku słoi ===

    @NotNull
    private Boolean wasteChipboardEnabled;

    @NotNull
    private Boolean wasteHdfEnabled;

    @NotNull
    private Boolean wasteMdfEnabled;

    @NotNull
    private Boolean grainContinuityEnabled;

    // === Parametry rozkroju gilotynowego ===

    /**
     * Rzaz, czyli grubość tarczy piły. Zakres 1–10 mm obejmuje zarówno cienkie tarcze do formatówek, jak i grube
     * piły warsztatowe; zera nie dopuszczamy, bo każde cięcie mechaniczne zabiera materiał.
     */
    @NotNull
    @Min(1)
    @Max(10)
    private Integer cuttingKerfMm;

    /**
     * Nazwa wartości {@code OptimizationPriority} — czego pilnujemy przy wyborze zwycięskiego rozkroju.
     */
    @NotBlank
    @Size(max = 30)
    private String cuttingOptimizationPriority;

    // === Łączenie blatów ===

    /**
     * Wcięcie łyżwy: o ile blat męski wchodzi w blat żeński za jego front. Brak — bez zmiany zapisanej wartości.
     */
    @Min(0)
    @Max(100)
    private Integer countertopLyzwaRecessMm;

    /**
     * Zapas na docięcie każdego końca formatki blatu. Brak — bez zmiany zapisanej wartości.
     */
    @Min(0)
    @Max(50)
    private Integer countertopCutAllowanceMm;

    /** Kierunek słoja frontów, boków i płyt poziomych. Brak — bez zmiany zapisanej wartości. */
    private FrontGrainDirectionEnum frontGrainDirection;
    private SideGrainDirectionEnum sideGrainDirection;
    private PanelGrainDirectionEnum panelGrainDirection;

    // === Marże i rabaty ===

    @NotNull
    @jakarta.validation.constraints.DecimalMin("0.00")
    @jakarta.validation.constraints.DecimalMax("200.00")
    private java.math.BigDecimal markupMaterialsPct;

    @NotNull
    @jakarta.validation.constraints.DecimalMin("0.00")
    @jakarta.validation.constraints.DecimalMax("200.00")
    private java.math.BigDecimal markupComponentsPct;

    @NotNull
    @jakarta.validation.constraints.DecimalMin("0.00")
    @jakarta.validation.constraints.DecimalMax("200.00")
    private java.math.BigDecimal markupJobsPct;

    @NotNull
    @jakarta.validation.constraints.DecimalMin("0.00")
    @jakarta.validation.constraints.DecimalMax("100.00")
    private java.math.BigDecimal defaultDiscountPct;

    // === Domyślne materiały i kolory płyt ===

    @NotBlank
    @Size(max = 50)
    private String defaultBoxMaterial;

    @NotNull
    @Min(12)
    @Max(40)
    private Integer defaultBoxBoardThickness;

    @NotBlank
    @Size(max = 100)
    private String defaultBoxColor;

    @NotBlank
    @Size(max = 50)
    private String defaultFrontMaterial;

    @NotNull
    @Min(12)
    @Max(40)
    private Integer defaultFrontBoardThickness;

    @NotBlank
    @Size(max = 100)
    private String defaultFrontColor;

    @NotBlank
    @Size(max = 50)
    private String defaultBackMaterial;

    @NotNull
    @Min(2)
    @Max(6)
    private Integer defaultBackBoardThickness;

    /**
     * Nazwa wartości {@code WasteSheetSizeMode}. Nowe zapisy akceptują dokładnie FULL, HALF lub QUARTER — bez
     * normalizacji wielkości liter i białych znaków, bo kalkulacja dla nieznanej wartości cicho użyłaby pełnego arkusza.
     */
    @NotBlank
    @Size(max = 20)
    @Pattern(regexp = "FULL|HALF|QUARTER", message = "ex.validation.sheet.size.mode.invalid")
    private String defaultSheetSizeMode;

    private Boolean defaultVarnishedFront;

    @Size(max = 100)
    private String defaultMaterialPresetCode;

    // === Dane firmy (dla ofert PDF) ===

    @jakarta.validation.constraints.Size(max = 255)
    private String companyName;

    @jakarta.validation.constraints.Size(max = 500)
    private String companyAddress;

    @jakarta.validation.constraints.Size(max = 50)
    private String companyPhone;

    @jakarta.validation.constraints.Size(max = 255)
    private String companyEmail;

    @NotNull
    @Min(1)
    @Max(365)
    private Integer offerValidityDays;
}
