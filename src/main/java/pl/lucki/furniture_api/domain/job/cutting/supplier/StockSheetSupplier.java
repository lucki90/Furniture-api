package pl.lucki.furniture_api.domain.job.cutting.supplier;

import pl.lucki.furniture_api.domain.job.cutting.BoardGroupingKey;
import pl.lucki.furniture_api.domain.job.cutting.WasteSheetSizeMode;
import pl.lucki.furniture_api.domain.job.cutting.model.StockSheetSpec;

import java.util.List;

/**
 * Dostawca arkuszy dla jednego klucza materiałowego.
 *
 * <p>To jest szew między silnikiem rozkroju a źródłem materiału. Packer nigdy nie pyta bazy ani konfiguracji, co ma
 * do dyspozycji — dostaje gotową listę i tnie to, co na niej stoi. Dzięki temu podpięcie realnego magazynu
 * sprowadza się do podmiany implementacji, a nie do przepisania pakera.</p>
 *
 * <p>Kolejność listy jest <b>decyzją dostawcy</b>, nie pakera: to dostawca wie, czy najpierw zużywamy zrzynki,
 * czy najtańszy format handlowy. Packer bierze arkusze w podanej kolejności.</p>
 */
public interface StockSheetSupplier {

    /**
     * Arkusze dostępne dla zadanego materiału, w kolejności zużycia narzuconej przez dostawcę.
     *
     * <p>Lista jest skończona i niejednorodna — każdy wpis niesie własną liczbę sztuk. Wyczerpany typ arkusza po
     * prostu nie pojawia się na liście, bo {@link StockSheetSpec} zabrania zerowej liczby sztuk. Pusta lista jest
     * poprawną odpowiedzią i oznacza brak materiału, a nie błąd.</p>
     *
     * <p>Tryb arkusza jest parametrem, a nie ustawieniem dostawcy, bo to klient decyduje, czy godzi się na format
     * docinany „na żądanie”, czy chce wyłącznie pełne płyty handlowe. Katalog formatów zależy od tej decyzji.</p>
     *
     * @param key           grubość, kolor i materiał płyty
     * @param sheetSizeMode pełny arkusz czy format „na żądanie”
     * @return lista dostępnych arkuszy, możliwie pusta
     */
    List<StockSheetSpec> sheetsFor(BoardGroupingKey key, WasteSheetSizeMode sheetSizeMode);
}
