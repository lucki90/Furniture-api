package pl.lucki.furniture_api.domain.component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.front.FrontTypeEnum;
import pl.lucki.furniture_api.domain.board.util.BoardNameEnum;
import pl.lucki.furniture_api.domain.component.feet.FeetComponent;
import pl.lucki.furniture_api.domain.component.feet.FeetModelEnum;
import pl.lucki.furniture_api.domain.component.gasLift.GasLiftCalculator;
import pl.lucki.furniture_api.domain.component.hanger.HangerComponent;
import pl.lucki.furniture_api.domain.component.hanger.HangerModelEnum;
import pl.lucki.furniture_api.domain.component.hinge.HingeCalculator;
import pl.lucki.furniture_api.domain.component.hinge.HingeComponent;
import pl.lucki.furniture_api.domain.component.hinge.HingeTypeEnum;
import pl.lucki.furniture_api.domain.component.opening.OpeningComponent;
import pl.lucki.furniture_api.domain.component.opening.OpeningModelEnum;
import pl.lucki.furniture_api.domain.component.veneer.VeneerComponent;
import pl.lucki.furniture_api.domain.component.veneer.VeneerModelEnum;
import pl.lucki.furniture_api.domain.rest.dto.CabinetRequest;
import pl.lucki.furniture_api.infrastructure.data.dto.ComponentDto;
import pl.lucki.furniture_api.infrastructure.mapper.ModelMapperFactory;
import pl.lucki.furniture_api.infrastructure.service.scrapedElement.ScrapedElementFacade;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

import static pl.lucki.furniture_api.domain.board.front.FrontTypeEnum.ONE_DOOR;
import static pl.lucki.furniture_api.domain.board.front.FrontTypeEnum.TWO_DOORS;
import static pl.lucki.furniture_api.domain.board.front.FrontTypeEnum.UPWARDS;

@Slf4j
@Service
@RequiredArgsConstructor
public class ComponentService {
    private static final String DASH = "_";
    private static final ModelMapper modelMapper = createModelMapper();

    private static ModelMapper createModelMapper() {
        return ModelMapperFactory.getStrictMapper();
    }

    public Set<ComponentDto> getAllComponents(CabinetRequest cabinetRequest, Set<BoardDto> boardSet, List<ComponentDto> componentList, ScrapedElementFacade scrapedElementFacade) {
        calculateVeneerLength(boardSet, componentList);
        calculateHinges(cabinetRequest, boardSet, componentList);
        calculateHangers(cabinetRequest, componentList);
        calculateFeet(cabinetRequest, componentList);
        calculateGasLift(cabinetRequest, boardSet, componentList);
        calculateOpenings(cabinetRequest, boardSet, componentList);

        Set<ComponentDto> componentSet = sumDuplicatesAndCastToSet(componentList);
        assignPriceInfoToComponents(componentSet, scrapedElementFacade);
        return componentSet;
    }

    private static void calculateGasLift(CabinetRequest cabinetRequest, Set<BoardDto> boardSet, List<ComponentDto> componentList) {
        if (UPWARDS.equals(cabinetRequest.getFrontType())) {
            boardSet.stream()
                    .filter(board -> board.getBoardName().equals(BoardNameEnum.FRONT_NAME.getKey()))
                    .forEach(boardDto -> componentList.add(GasLiftCalculator.calcGTV(boardDto.getSideY(), boardDto.getSideX())));
        }
    }

    private void calculateHangers(CabinetRequest cabinetRequest, List<ComponentDto> componentList) {
        if (!cabinetRequest.isHanging()) {
            return;
        }
        //TODO tutaj moglbym liczyc wage szafki jesli za ciezka
        componentList.add(HangerComponent.builder()
                .category(ComponentCategoryEnum.HANGER.getKey())
                .model(HangerModelEnum.BLUM_STANDARD.getName())
                .quantity(2) //TODO zastanwoic jak rozwiazac liczenie zawieszek dla bardziej skomplikowanych szafek
                .build());
    }

    private void calculateFeet(CabinetRequest cabinetRequest, List<ComponentDto> componentList) {
        if (cabinetRequest.isHanging() || !cabinetRequest.isStandingOnFeet()) {
            return;
        }
        componentList.add(FeetComponent.builder()
                .category(ComponentCategoryEnum.FEET.getKey())
                .model(FeetModelEnum.KITCHEN_STANDARD.getName())
                .quantity(4)
                .build());
    }
    private void calculateOpenings(CabinetRequest cabinetRequest, Set<BoardDto> boardSet, List<ComponentDto> componentList) {
        if (cabinetRequest.getOpeningType() == OpeningModelEnum.NONE
        || cabinetRequest.getFrontType() == FrontTypeEnum.OPEN) {
            return;
        }

        if (cabinetRequest.getOpeningType() == OpeningModelEnum.HANDLE) {
            componentList.add(OpeningComponent.builder()
                    .category(ComponentCategoryEnum.OPENING.getKey())
                    .model(OpeningModelEnum.HANDLE.getName())
                    .quantity(boardSet.stream()
                            .filter(board -> board.getBoardName().equals(BoardNameEnum.FRONT_NAME.getKey()))
                            .mapToInt(BoardDto::getQuantity)
                            .sum())
                    .build());
        } else if (cabinetRequest.getOpeningType() == OpeningModelEnum.CLICK) {
            componentList.add(OpeningComponent.builder()
                    .category(ComponentCategoryEnum.OPENING.getKey())
                    .model(OpeningModelEnum.CLICK.getName())
                    .quantity(boardSet.stream()
                            .filter(board -> board.getBoardName().equals(BoardNameEnum.FRONT_NAME.getKey()))
                            .mapToInt(BoardDto::getQuantity)
                            .sum())
                    .build());
        } else if (cabinetRequest.getOpeningType() == OpeningModelEnum.MILLED) {
            boardSet.stream()
                    .filter(board -> board.getBoardName().equals(BoardNameEnum.FRONT_NAME.getKey()))
                    .forEach(boardDto -> componentList.add(HingeComponent.builder()
                            .category(ComponentCategoryEnum.OPENING.getKey())
                            .model(OpeningModelEnum.MILLED.getName())
                            .quantity(getFrontMillingLength(cabinetRequest, boardDto))
                            .build()));
        }

    }

    private static int getFrontMillingLength(CabinetRequest cabinetRequest, BoardDto boardDto) {
        return BigDecimal.valueOf((long) (UPWARDS.equals(cabinetRequest.getFrontType())
                        ? boardDto.getSideX()
                        : boardDto.getSideY()) * boardDto.getQuantity())//in standard sideY=width
                .divide(new BigDecimal(1000), 2, RoundingMode.HALF_UP)
                .setScale(0, RoundingMode.CEILING)
                .intValue();
    }


    private void calculateHinges(CabinetRequest cabinetRequest, Set<BoardDto> boardSet, List<ComponentDto> componentList) {
        if (!Arrays.asList(ONE_DOOR, TWO_DOORS, UPWARDS).contains(cabinetRequest.getFrontType())) {
            return;
        }
        boardSet.stream()
                .filter(board -> board.getBoardName().equals(BoardNameEnum.FRONT_NAME.getKey()))
                .forEach(boardDto -> {
                    boolean upwards = UPWARDS.equals(cabinetRequest.getFrontType());
                    componentList.add(HingeComponent.builder()
                            .category(ComponentCategoryEnum.HINGE.getKey())
                            .model(HingeTypeEnum.BLUM_STANDARD_QUIET.getName())
                            .quantity(boardDto.getQuantity() * HingeCalculator.hingeQuantityCalc(
                                    upwards ? boardDto.getSideY() : boardDto.getSideX(),//in standard sideX=height
                                    upwards ? boardDto.getSideX() : boardDto.getSideY(),//in standard sideY=width
                                    cabinetRequest.getMaterialRequest().getFrontBoardThickness(), cabinetRequest.getMaterialRequest().getFrontMaterial()))
                            .build());
                });
    }

    //dodanie cen do komponentow
    //TODO przy wielu dla sheet_waste nie znajduje ceny, bo szuka jej po kategori sheet_waste a tworzony jest z chipboard
    public void assignPriceInfoToComponents(Set<ComponentDto> componentSet, ScrapedElementFacade scrapedElementFacade) {
        componentSet.forEach(componentDto -> {
                    componentDto.setScrapedElement(scrapedElementFacade.getScrapedElementById(componentDto.getCategory(), componentDto.getModel()));
                    if (componentDto.getScrapedElement().getPrice() != null) {
                        componentDto.setTotalPrice(componentDto.getScrapedElement().getPrice().multiply(BigDecimal.valueOf(componentDto.getQuantity()))
                                .setScale(2, RoundingMode.HALF_UP));
                    }
                }
        );
    }

    public Set<ComponentDto> sumDuplicatesAndCastToSet(List<ComponentDto> componentList) {
        Set<ComponentDto> existsComponents = new TreeSet<>();
        handleDuplicates(componentList, existsComponents);
        return existsComponents;
    }

    public Set<ComponentDto> sumDuplicates(Collection<ComponentDto> newComponents, Set<ComponentDto> existsComponents) {
        handleDuplicates(newComponents, existsComponents);
        return existsComponents;
    }

    private static void handleDuplicates(Collection<ComponentDto> newComponents, Set<ComponentDto> existsComponents) {
        for (ComponentDto newComponent : newComponents) {
            // Szukamy czy w existsComponents już istnieje taki sam element
            Optional<ComponentDto> existingComponent = existsComponents.stream()
                    .filter(item -> item.equals(newComponent))
                    .findFirst();

            if (existingComponent.isPresent()) {
                // Jeśli istnieje, zwiększamy quantity
                existingComponent.get().setQuantity(existingComponent.get().getQuantity() + newComponent.getQuantity());
            } else {
                // Jeśli nie istnieje, dodajemy nowy element
                existsComponents.add(newComponent.copy());
            }
        }
    }

    public void calculateVeneerLength(Set<BoardDto> boardSet, List<ComponentDto> componentList) {
        boardSet.stream()
                .collect(Collectors.toMap(
                        board -> board.getVeneerColor() + DASH + board.getBoardThickness(),
                        board -> (double) (board.getVeneerX() * board.getSideX() + board.getVeneerY() * board.getSideY()),
                        Double::sum // Sumowanie wartości dla tego samego klucza
                ))
                .forEach((key, length) -> {
                    if (length > 0) {
                        componentList.add(VeneerComponent.builder()
                                .category(ComponentCategoryEnum.VENEER.getKey())
                                .model(VeneerModelEnum.getVeneerModelEnum(key).getName())
                                .quantity(millimetersToMeters(length))
                                .build());
                    }
                });
    }

    private static double millimetersToMeters(Double length) {
        return length / 1000d;
    }
}
