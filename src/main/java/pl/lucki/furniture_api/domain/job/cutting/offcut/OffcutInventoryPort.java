package pl.lucki.furniture_api.domain.job.cutting.offcut;

import pl.lucki.furniture_api.domain.job.cutting.model.OffcutCandidate;

import java.util.List;

/**
 * Wyjście silnika rozkroju do magazynu zrzynek.
 *
 * <p>To druga połowa szwu, którego pierwszą jest
 * {@link pl.lucki.furniture_api.domain.job.cutting.supplier.StockSheetSupplier}: dostawca mówi, co mamy do cięcia,
 * a ten port przyjmuje to, co po cięciu zostało. Podpięcie realnego magazynu to podmiana dwóch beanów, a nie
 * zmiana w pakerze.</p>
 *
 * <p>Zgłoszenie zrzynek jest świadomie oddzielone od samego rozkroju: dopóki nikt ich nie zapisuje, silnik liczy
 * dokładnie to samo. Implementacja decyduje, czy i kiedy zrzynka faktycznie wróci do puli arkuszy — port niczego
 * nie obiecuje na ten temat.</p>
 */
public interface OffcutInventoryPort {

    /**
     * Zgłasza zrzynki powstałe z jednego rozkroju.
     *
     * @param offcuts zrzynki uznane za użyteczne, możliwie pusta lista
     */
    void report(List<OffcutCandidate> offcuts);
}
