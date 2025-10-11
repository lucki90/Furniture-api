package pl.lucki.furniture_api.domain.board.calculator;

import pl.lucki.furniture_api.domain.rest.dto.CabinetRequest;

public interface BoardCalculatorInterface {
    //wewnetrze wymiary
    int internalWidth(CabinetRequest request);

    int internalHeight(CabinetRequest request);

    int internalDepth(CabinetRequest request);

    //bok szafki
    int sideHeight(CabinetRequest request);

    int sideDepth(CabinetRequest request);

    //wieniec
    int wreathWidth(CabinetRequest request);

    int wreathDepth(CabinetRequest request);

    //polka
    int shelfWidth(CabinetRequest request);

    int shelfDepth(CabinetRequest request);

    // 1 front
    int frontHeight(CabinetRequest request, int veneersNumber);

    int singleFrontWidth(CabinetRequest request, int veneersNumber);

    // 2 fronty
    int doubleFrontWidth(CabinetRequest request, int veneersNumber);

    // szuflada
    int totalDrawerFrontsHeight(CabinetRequest request, int veneerQuantity);

    int backWidthHDF(CabinetRequest request);

    int backHeightHDF(CabinetRequest request);
}
