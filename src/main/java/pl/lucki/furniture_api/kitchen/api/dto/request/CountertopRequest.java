package pl.lucki.furniture_api.kitchen.api.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.kitchen.domain.countertop.CountertopEdgeType;
import pl.lucki.furniture_api.kitchen.domain.countertop.CountertopJointType;
import pl.lucki.furniture_api.kitchen.domain.countertop.CountertopMaterialType;

/**
 * Request konfiguracji blatu dla ściany kuchennej. Blat jest obliczany automatycznie na podstawie szafek dolnych, ale
 * użytkownik może ręcznie dostosować parametry.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CountertopRequest {

    /**
     * Czy blat jest włączony dla tej ściany. Domyślnie true dla ścian z szafkami dolnymi.
     */
    @Builder.Default
    private boolean enabled = true;

    /**
     * Typ materiału blatu.
     */
    @Builder.Default
    private CountertopMaterialType materialType = CountertopMaterialType.LAMINATE;

    /**
     * Kod koloru blatu (z katalogu materiałów).
     */
    private String colorCode;

    /**
     * Grubość blatu w mm. Standardowo: 28mm, 38mm (laminat), 20-40mm (drewno), 20-30mm (kamień).
     */
    @Min(value = 18, message = "Countertop thickness must be at least 18mm")
    @Max(value = 60, message = "Countertop thickness must be at most 60mm")
    @Builder.Default
    private int thicknessMm = 38;

    /**
     * Ręczne nadpisanie długości blatu (mm). Jeśli null - obliczana automatycznie na podstawie szafek dolnych.
     */
    @Min(value = 100, message = "Countertop length must be at least 100mm")
    @Max(value = 6000, message = "Countertop length must be at most 6000mm")
    private Integer manualLengthMm;

    /**
     * Ręczne nadpisanie głębokości blatu (mm). Jeśli null - obliczana automatycznie (głębokość szafki + wysunięcie).
     */
    @Min(value = 100, message = "Countertop depth must be at least 100mm")
    @Max(value = 1200, message = "Countertop depth must be at most 1200mm")
    private Integer manualDepthMm;

    /**
     * Wysunięcie blatu przed front szafki (mm). Standardowo 20-40mm.
     */
    @Min(value = 0, message = "Front overhang cannot be negative")
    @Max(value = 300, message = "Front overhang cannot exceed 300mm")
    @Builder.Default
    private int frontOverhangMm = 30;

    /**
     * Wysunięcie blatu za tylnią część szafki (mm). Zwykle 0, czasem ujemne jeśli blat nie dochodzi do ściany.
     */
    @Min(value = -50, message = "Back overhang cannot be less than -50mm")
    @Max(value = 50, message = "Back overhang cannot exceed 50mm")
    @Builder.Default
    private int backOverhangMm = 0;

    /**
     * Wysunięcie blatu na lewym boku (mm). Zwykle 0 lub małe jeśli blat wychodzi poza szafkę.
     */
    @Min(value = 0, message = "Left overhang cannot be negative")
    @Max(value = 100, message = "Left overhang cannot exceed 100mm")
    @Builder.Default
    private int leftOverhangMm = 0;

    /**
     * Wysunięcie blatu na prawym boku (mm).
     */
    @Min(value = 0, message = "Right overhang cannot be negative")
    @Max(value = 100, message = "Right overhang cannot exceed 100mm")
    @Builder.Default
    private int rightOverhangMm = 0;

    /**
     * Typ łączenia blatu w narożniku (jeśli są dwie ściany). NONE jeśli tylko jedna ściana lub brak łączenia.
     */
    @Builder.Default
    private CountertopJointType jointType = CountertopJointType.NONE;

    /**
     * Typ wykończenia krawędzi przedniej.
     */
    @Builder.Default
    private CountertopEdgeType frontEdgeType = CountertopEdgeType.ABS_EDGE;

    /**
     * Typ wykończenia krawędzi lewej (jeśli widoczna).
     */
    @Builder.Default
    private CountertopEdgeType leftEdgeType = CountertopEdgeType.NONE;

    /**
     * Typ wykończenia krawędzi prawej (jeśli widoczna).
     */
    @Builder.Default
    private CountertopEdgeType rightEdgeType = CountertopEdgeType.NONE;

    /**
     * Typ wykończenia krawędzi tylnej (rzadko używane).
     */
    @Builder.Default
    private CountertopEdgeType backEdgeType = CountertopEdgeType.NONE;

    /**
     * Połączenie blatów w narożniku, w którym ta ściana jest ścianą boczną (LEFT/RIGHT). Brak — ustawienia domyślne.
     */
    private CornerJointRequest cornerJoint;
}
