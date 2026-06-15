package pl.lucki.furniture_api.kitchen.domain.cabinet;

/**
 * Typ podnośnika zastosowanego we froncie otwieranym do góry (klapa, {@code FrontTypeEnum.UPWARDS}).
 *
 * <p>Sam {@code FrontTypeEnum.UPWARDS} nie wystarcza, by policzyć komponenty (podnośnik + zawiasy) —
 * o doborze siły, liczbie jednostek i tym, czy front wymaga klasycznych zawiasów, decyduje konkretny mechanizm. Każda
 * wartość tego enuma odpowiada osobnej strategii doboru BOM ({@code LiftMechanismStrategy}).</p>
 *
 * <ul>
 *   <li>{@link #GAS_GTV} – budżetowy siłownik gazowy (GTV, 50–180N). Wymaga klasycznych zawiasów,
 *       2–4 jednostki na front. Dobór z matrycy {@code gas_lift_matrix}. To domyślny mechanizm
 *       (zgodność wsteczna ze starymi szafkami {@code UPPER_ONE_DOOR + isLiftUp}).</li>
 *   <li>{@link #AVENTOS_HK_TOP} – Blum Aventos HK top dla jednego frontu uchylnego do góry
 *       (KH 205–600, FG = front + 2× uchwyt). Montaż wyłącznie na froncie — bez klasycznych zawiasów.</li>
 *   <li>{@link #AVENTOS_HK_S} – Blum Aventos HK-S dla małych frontów uchylnych (np. nad lodówką),
 *       KH 180–600, FG = front + 2× uchwyt, opcja Tip-On. Montaż na froncie — bez klasycznych zawiasów.</li>
 *   <li>{@link #AVENTOS_HF_TOP} – Blum Aventos HF top dla frontu łamanego (harmonijka z dwóch frontów),
 *       KH 480–1200, FG = suma frontów + uchwyt. Ma własne zawiasy (CLIP top 120° + zawias środkowy
 *       z zabezpieczeniem palców) — nie używa klasycznych zawiasów dodawanych dla zwykłych frontów.</li>
 * </ul>
 *
 * <p>Dobór konkretnego modelu, ramienia, liczby zawiasów oraz ostrzeżeń granicznych odbywa się w warstwie
 * strategii ({@code domain.component.lift}) na podstawie zakresów BLUM (współczynnik mocy {@code LF = KH × FG}).</p>
 */
public enum LiftMechanismTypeEnum {

    GAS_GTV(true, false, false),
    AVENTOS_HK_TOP(false, false, false),
    AVENTOS_HK_S(false, true, false),
    AVENTOS_HF_TOP(false, false, true);

    private final boolean requiresClassicHinges;
    private final boolean supportsIntegratedTipOn;
    private final boolean foldingFront;

    LiftMechanismTypeEnum(boolean requiresClassicHinges, boolean supportsIntegratedTipOn, boolean foldingFront) {
        this.requiresClassicHinges = requiresClassicHinges;
        this.supportsIntegratedTipOn = supportsIntegratedTipOn;
        this.foldingFront = foldingFront;
    }

    /**
     * Domyślny mechanizm — używany dla legacy szafek bez jawnie wybranego podnośnika.
     */
    public static LiftMechanismTypeEnum defaultMechanism() {
        return GAS_GTV;
    }

    /**
     * Czy front z tym mechanizmem wymaga dodatkowo klasycznych zawiasów (puszek). Systemy Aventos montują się na
     * froncie (HK top / HK-S) albo mają własne dedykowane zawiasy (HF top), więc klasycznych zawiasów nie używają.
     *
     * @return {@code true} tylko dla GAS_GTV, {@code false} dla wszystkich systemów Aventos
     */
    public boolean requiresClassicHinges() {
        return requiresClassicHinges;
    }

    /**
     * Czy mechanizm ma osobne warianty SKU z wbudowanym Tip-On dla frontu push-to-open.
     *
     * <p>Dla takich mechanizmów nie dodajemy dodatkowego generycznego komponentu {@code OPENING CLICK}, bo koszt i
     * osprzęt push-to-open są już reprezentowane przez wybrany wariant podnośnika.</p>
     */
    public boolean supportsIntegratedTipOn() {
        return supportsIntegratedTipOn;
    }

    /**
     * Czy front z tym mechanizmem jest frontem składanym z DWÓCH skrzydeł (harmonijka), a więc w BOM zawsze powstają
     * dwie osobne płyty {@code FRONT_NAME} (jedna nad drugą).
     *
     * <p>Dotyczy wyłącznie Aventos HF top. Gdy użytkownik nie poda wysokości górnego frontu
     * ({@code hfUpperFrontHeightMm == null}), oba skrzydła dzielimy symetrycznie (50/50); gdy poda — asymetrycznie.
     * Pozostałe mechanizmy (GAS_GTV, HK top, HK-S) to pojedyncza klapa → jedna płyta frontu.</p>
     *
     * @return {@code true} tylko dla AVENTOS_HF_TOP
     */
    public boolean isFoldingFront() {
        return foldingFront;
    }
}
