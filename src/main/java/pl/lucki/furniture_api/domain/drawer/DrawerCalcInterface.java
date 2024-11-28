package pl.lucki.furniture_api.domain.drawer;

import pl.lucki.furniture_api.domain.dto.CabinetRequest;
import pl.lucki.furniture_api.domain.dto.FurnitureBoard;
import pl.lucki.furniture_api.domain.dto.FurnitureComponent;

import java.util.List;

public interface DrawerCalcInterface {

    void calc(CabinetRequest cabinetRequest,
              List<FurnitureBoard> resultBordList,
              List<FurnitureComponent> componentList);

    void addBoardsAndComponents(CabinetRequest cabinetRequest,
                                List<FurnitureBoard> resultBordList,
                                List<FurnitureComponent> componentList,
                                int drawerSlideLength,
                                int frontHeight,
                                int frontWidth,
                                int intWidth);

    int drawerSlideLength(int internalDepth);

    int drawerBackHeight(int frontHeight);
}
