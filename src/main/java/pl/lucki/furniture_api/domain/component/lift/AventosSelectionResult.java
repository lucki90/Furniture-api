package pl.lucki.furniture_api.domain.component.lift;

import java.util.List;
import pl.lucki.furniture_api.kitchen.domain.cabinet.LiftMechanismTypeEnum;

/**
 * Wynik doboru systemu Blum Aventos dla pojedynczego frontu uchylnego.
 *
 * <p>Odpowiada strukturze wyniku z dokumentacji ({@code _systems_doc/aventos_v1.md} §12): mechanizm rekomendowany +
 * alternatywne, waga frontu (surowa i efektywna FG), współczynnik mocy {@code LF}, dla HF top wymagane ramię i liczba
 * zawiasów, a także ostrzeżenia/błędy oraz flagi opcji zaawansowanych (trzeci mechanizm, Tip-On).</p>
 *
 * <p>{@code compatible == false} oznacza, że dla danej konfiguracji nie da się dobrać mechanizmu — lista
 * {@link #errors()} (lub przy systemach „warning-only" — {@link #warnings()}) zawiera przyczynę. Strategia podnośnika
 * mapuje taki wynik na błąd 422 (user-input error), a NIE na zmyślony komponent.</p>
 *
 * @param systemType               typ systemu Aventos, dla którego liczony był dobór
 * @param compatible               czy udało się dobrać mechanizm (brak błędów i mechanizm niepusty)
 * @param recommendedMechanismSku  numer katalogowy rekomendowanego mechanizmu (Tip-On gdy wymagany), {@code null} gdy
 *                                 brak
 * @param alternativeMechanismSkus pozostałe mechanizmy, których zakres również obejmuje LF
 * @param calculatedFrontWeightKg  surowa waga frontu (ze wzoru lub nadpisana)
 * @param effectiveFrontWeightKg   efektywna waga frontu FG (z doliczoną wagą uchwytu wg trybu systemu)
 * @param powerFactorLf            współczynnik mocy {@code LF = KH × FG}
 * @param requiredArmSku           numer katalogowy kompletu ramion (tylko HF top), {@code null} dla HK
 * @param requiredHingeCount       liczba zawiasów górnych/środkowych (tylko HF top), {@code 0} dla HK
 * @param warnings                 ostrzeżenia (granica zakresu, sugestia Tip-On, przekroczenie zakresu HK-S)
 * @param errors                   błędy blokujące dobór (wymiary, waga, brak mechanizmu)
 * @param requiresThirdMechanism   czy dobór wymaga trzeciego mechanizmu (opcja zaawansowana HK-S / HF top)
 * @param requiresTipOn            czy zwrócono wariant Tip-On
 * @param frontQuantity            liczba frontów (kompletów) reprezentowanych przez wynik — do ilości w BOM
 */
public record AventosSelectionResult(
        LiftMechanismTypeEnum systemType,
        boolean compatible,
        String recommendedMechanismSku,
        List<String> alternativeMechanismSkus,
        double calculatedFrontWeightKg,
        double effectiveFrontWeightKg,
        double powerFactorLf,
        String requiredArmSku,
        int requiredHingeCount,
        List<String> warnings,
        List<String> errors,
        boolean requiresThirdMechanism,
        boolean requiresTipOn,
        int frontQuantity) {

    public AventosSelectionResult {
        alternativeMechanismSkus = List.copyOf(alternativeMechanismSkus != null ? alternativeMechanismSkus : List.of());
        warnings = List.copyOf(warnings != null ? warnings : List.of());
        errors = List.copyOf(errors != null ? errors : List.of());
    }
}
