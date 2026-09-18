package pl.lucki.furniture_api.domain.job.cutting.engine;

import pl.lucki.furniture_api.domain.job.cutting.model.CutNode;

/**
 * Wybór wolnego prostokąta, w którym wyląduje kolejna formatka.
 *
 * <p>Polityka zwraca ocenę dopasowania — <b>im mniejsza, tym lepsza</b>. Packer liczy ocenę dla każdego wolnego liścia
 * mieszczącego formatkę i bierze minimum; remisy rozstrzyga kolejność liści w drzewie, więc wynik nie zależy od
 * kolejności sprawdzania.</p>
 */
public enum FreeRectPolicy {

    /** Najmniejsza reszta pola — zostawia jak najmniej niewykorzystanej powierzchni w wybranej strefie. */
    BEST_AREA_FIT {
        @Override
        public long score(CutNode zone, int panelWidth, int panelHeight) {
            return zone.area() - (long) panelWidth * panelHeight;
        }
    },

    /** Najciaśniejszy krótszy bok — preferuje strefy pasujące wymiarem, nawet gdy zostaje w nich sporo pola. */
    BEST_SHORT_SIDE_FIT {
        @Override
        public long score(CutNode zone, int panelWidth, int panelHeight) {
            return Math.min(zone.width() - panelWidth, zone.height() - panelHeight);
        }
    },

    /** Pierwsza pasująca strefa — stała ocena sprawia, że wygrywa najwcześniejszy liść w drzewie. */
    FIRST_FIT {
        @Override
        public long score(CutNode zone, int panelWidth, int panelHeight) {
            return 0L;
        }
    };

    /**
     * Ocenia dopasowanie formatki do strefy; mniejsza wartość oznacza lepsze dopasowanie.
     *
     * @param zone        wolny liść drzewa cięć, w którym formatka na pewno się mieści
     * @param panelWidth  szerokość formatki w orientacji, w jakiej ma zostać ułożona
     * @param panelHeight wysokość formatki w orientacji, w jakiej ma zostać ułożona
     */
    public abstract long score(CutNode zone, int panelWidth, int panelHeight);
}
