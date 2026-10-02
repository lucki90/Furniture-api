package pl.lucki.furniture_api.kitchen.api.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.domain.board.grain.FrontGrainDirectionEnum;
import pl.lucki.furniture_api.domain.board.grain.SideGrainDirectionEnum;
import pl.lucki.furniture_api.domain.board.grain.PanelGrainDirectionEnum;

/**
 * Response DTO for user global settings.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserSettingsResponse {

    private Integer defaultPlinthHeightMm;
    private Integer defaultCountertopThicknessMm;
    private Integer defaultUpperFillerHeightMm;

    // Ustawienia obudowy szafek
    private Integer defaultDistanceFromWallMm;
    private Integer defaultPlinthSetbackMm;
    private Integer defaultFillerWidthMm;
    private Integer defaultFrontGapMm;
    private Integer defaultSupportHeightReductionMm;

    // Konfigurowalne wymiary techniczne szafek
    private Integer hdfThicknessMm;
    private Integer hdfGrooveDistanceMm;
    private Integer hdfGrooveDepthMm;
    private Integer hdfBorderDistanceMm;
    private Integer frontShiftMm;
    private Integer extendedFrontMm;
    private Integer veneerMm;
    private Integer spaceBetweenSideAndFrontMm;
    private Integer spaceBetweenWreathAndFrontMm;
    private Integer verticallySpaceBetweenTwoFrontsMm;
    private Integer horizontallySpaceBetweenTwoFrontsMm;
    private Integer shelfCutoutWidthMm;
    private Integer shelfCutoutDepthMm;

    // Grubości płyt szuflad
    /**
     * Grubość płyt Blum Antaro / Tandembox (stała 16mm — tylko do odczytu).
     */
    private Integer antaroTandemboxDrawerThicknessMm;
    /**
     * Grubość płyt Sevroll Ball Slide (konfigurowalna 16–22mm).
     */
    private Integer ballSlideSevrollDrawerThicknessMm;

    // Ustawienia kalkulacji odpadu i kierunku słoi
    private Boolean wasteChipboardEnabled;
    private Boolean wasteHdfEnabled;
    private Boolean wasteMdfEnabled;
    private Boolean grainContinuityEnabled;

    // Parametry rozkroju gilotynowego
    /**
     * Rzaz, czyli grubość tarczy piły (mm).
     */
    private Integer cuttingKerfMm;
    /**
     * Nazwa wartości {@code OptimizationPriority} — czego pilnujemy przy wyborze zwycięskiego rozkroju.
     */
    private String cuttingOptimizationPriority;

    // Łączenie blatów
    /**
     * Wcięcie łyżwy: o ile blat męski (dochodzący) wchodzi w blat żeński (przechodzący) za jego front (mm).
     */
    private Integer countertopLyzwaRecessMm;
    /**
     * Zapas na docięcie doliczany do każdego końca formatki blatu (mm).
     */
    private Integer countertopCutAllowanceMm;

    /** Domyślne kierunki słoja frontów, boków i płyt poziomych (projekt może je nadpisać). */
    private FrontGrainDirectionEnum frontGrainDirection;
    private SideGrainDirectionEnum sideGrainDirection;
    private PanelGrainDirectionEnum panelGrainDirection;

    // Marże i rabaty
    private java.math.BigDecimal markupMaterialsPct;
    private java.math.BigDecimal markupComponentsPct;
    private java.math.BigDecimal markupJobsPct;
    private java.math.BigDecimal defaultDiscountPct;

    // Domyślne materiały i kolory płyt
    private String defaultBoxMaterial;
    private Integer defaultBoxBoardThickness;
    private String defaultBoxColor;
    private String defaultFrontMaterial;
    private Integer defaultFrontBoardThickness;
    private String defaultFrontColor;
    private String defaultBackMaterial;
    private Integer defaultBackBoardThickness;
    private String defaultSheetSizeMode;
    private Boolean defaultVarnishedFront;
    private String defaultMaterialPresetCode;

    // Dane firmy (dla ofert PDF)
    private String companyName;
    private String companyAddress;
    private String companyPhone;
    private String companyEmail;
    private Integer offerValidityDays;
}
