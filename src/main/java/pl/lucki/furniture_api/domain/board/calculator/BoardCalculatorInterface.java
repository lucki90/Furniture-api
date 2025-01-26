package pl.lucki.furniture_api.domain.board.calculator;

public interface BoardCalculatorInterface {
    //wewnetrze wymiary
    int internalWidth(int externalWidth, int thickness);

    int internalHeight(int externalHeight, int thickness);

    int internalDepth(int externalDepth, int frontThickness, boolean needBacks);

    //bok szafki
    int sideHeight(int externalHeight);

    int sideDepth(int externalDepth, int frontThickness, boolean needBacks);

    //wieniec
    int wreathWidth(int externalWidth, int thickness);

    int wreathDepth(int externalDepth, int frontThickness, boolean needBacks);

    //polka
    int shelfWidth(int externalWidth, int thickness);

    int shelfDepth(int externalDepth, int frontThickness, boolean needBacks);

    // 1 front
    int frontHeight(int externalHeight, int boxThickness, int veneersNumber);

    int singleFrontWidth(int externalWidth, int boxThickness, int veneersNumber);

    // 2 fronty
    int doubleFrontWidth(int externalWidth, int boxThickness, int veneersNumber);

    // szuflada
    int totalDrawerFrontsHeight(int externalHeight, int boxThickness,
                                int veneersNumber, int drawerQuantity);

    int backHDF(int external);
}
