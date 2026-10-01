package pl.lucki.furniture_api.kitchen.domain.countertop;

/**
 * Sposób łączenia blatów dwóch ścian w narożniku.
 *
 * <p>Wyznacza kawałki blatu: blat przechodzący zawsze dochodzi do ściany, a blat dosuwany kończy się na froncie blatu
 * przechodzącego ({@link #LYZWA}, {@link #ALUMINUM_STRIP}) albo również dochodzi do ściany i jest cięty po przekątnej
 * ({@link #MITER_45}).</p>
 */
public enum CornerJointType {

    /**
     * Łączenie na łyżwę: blat przechodzący biegnie do ściany, blat dosuwany jest docięty do jego frontu z frezowaniem
     * profilu krawędzi. Domyślne.
     */
    LYZWA,

    /**
     * Cięcie pod kątem 45°: oba blaty dochodzą do ściany i są cięte po przekątnej kwadratu narożnego.
     */
    MITER_45,

    /**
     * Łączenie doczołowe z aluminiową listwą narożną.
     */
    ALUMINUM_STRIP
}
