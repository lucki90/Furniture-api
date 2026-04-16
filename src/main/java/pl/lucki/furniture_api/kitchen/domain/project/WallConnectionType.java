package pl.lucki.furniture_api.kitchen.domain.project;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Typ połączenia między dwiema ścianami kuchni.
 * Określa geometrię narożnika — która ściana jest "ścianą główną" a która "boczną",
 * co wpływa na obliczenia narożnego segmentu blatu.
 *
 * <pre>
 * L_CORNER_LEFT:         L_CORNER_RIGHT:
 *   ┌──── LEFT ────        MAIN ───────┐
 *   │                                  │
 *   MAIN                            RIGHT
 * </pre>
 */
@Getter
@RequiredArgsConstructor
public enum WallConnectionType {

    /**
     * Ściana A (MAIN lub CORNER_LEFT) łączy się ze ścianą B (LEFT) w narożniku po lewej stronie.
     * Blat ściany A ma skrócony lewy koniec; blat ściany B ma skrócony prawy koniec (przy ścianie A).
     */
    L_CORNER_LEFT("Narożnik lewy (L)"),

    /**
     * Ściana A (MAIN lub CORNER_RIGHT) łączy się ze ścianą B (RIGHT) w narożniku po prawej stronie.
     * Blat ściany A ma skrócony prawy koniec; blat ściany B ma skrócony lewy koniec (przy ścianie A).
     */
    L_CORNER_RIGHT("Narożnik prawy (L)");

    private final String description;
}
