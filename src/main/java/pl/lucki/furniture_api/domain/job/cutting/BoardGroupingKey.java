package pl.lucki.furniture_api.domain.job.cutting;

/**
 * Klucz materiałowy rozkroju — formatki o tej samej grubości, kolorze i materiale tniemy z jednej puli arkuszy.
 *
 * <p>Ten sam klucz identyfikuje później arkusze u dostawcy materiału i zrzynki w magazynie, więc musi być publiczny:
 * bez niego nie da się zapytać „jakie arkusze mam dla tego materiału”, a to jest wejście całego silnika.</p>
 *
 * @param boardThickness grubość płyty w mm
 * @param color          kod koloru / dekoru
 * @param material       symbol materiału
 */
public record BoardGroupingKey(int boardThickness, String color, String material) {

}
