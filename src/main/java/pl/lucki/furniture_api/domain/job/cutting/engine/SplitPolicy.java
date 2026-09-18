package pl.lucki.furniture_api.domain.job.cutting.engine;

import pl.lucki.furniture_api.domain.job.cutting.model.CutAxis;
import pl.lucki.furniture_api.domain.job.cutting.model.CutNode;

/**
 * Oś pierwszego cięcia po wybraniu strefy dla formatki.
 *
 * <p>Formatka odcinana jest zawsze dwoma cięciami gilotynowymi: jedno oddziela resztę wzdłuż szerokości strefy, drugie
 * wzdłuż jej wysokości. Kolejność nie zmienia sumy pól, ale decyduje o kształcie reszt: cięcie na osi X zostawia jedną
 * resztę na pełną wysokość strefy, cięcie na osi Y — na pełną szerokość. Dlatego ta sama lista formatek potrafi dać
 * różny uzysk zależnie od wybranej polityki i każda z trzech trafia do katalogu heurystyk.</p>
 */
public enum SplitPolicy {

    /** Najpierw oś, po której zostaje mniejsza reszta — reszty rosną „w jednym kawałku”, zamiast rozdrabniać się. */
    SHORTER_AXIS {
        @Override
        public CutAxis firstAxis(CutNode zone, int panelWidth, int panelHeight) {
            return zone.width() - panelWidth <= zone.height() - panelHeight ? CutAxis.SPLIT_X : CutAxis.SPLIT_Y;
        }
    },

    /** Najpierw oś, po której zostaje większa reszta — sprzyja szerokim pasom pod kolejne formatki tej samej serii. */
    LONGER_AXIS {
        @Override
        public CutAxis firstAxis(CutNode zone, int panelWidth, int panelHeight) {
            return zone.width() - panelWidth > zone.height() - panelHeight ? CutAxis.SPLIT_X : CutAxis.SPLIT_Y;
        }
    },

    /** Zawsze najpierw oś X — układ pionowych pasów, najbliższy temu, jak piła formatowa pracuje w praktyce. */
    SPLIT_X_FIRST {
        @Override
        public CutAxis firstAxis(CutNode zone, int panelWidth, int panelHeight) {
            return CutAxis.SPLIT_X;
        }
    };

    /**
     * Wskazuje oś pierwszego cięcia dla formatki ułożonej w lewym dolnym rogu strefy.
     *
     * @param zone        wolny liść drzewa cięć, w którym formatka na pewno się mieści
     * @param panelWidth  szerokość formatki w orientacji, w jakiej ma zostać ułożona
     * @param panelHeight wysokość formatki w orientacji, w jakiej ma zostać ułożona
     */
    public abstract CutAxis firstAxis(CutNode zone, int panelWidth, int panelHeight);
}
