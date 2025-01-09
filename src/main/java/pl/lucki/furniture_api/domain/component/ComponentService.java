package pl.lucki.furniture_api.domain.component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.component.veneer.VeneerComponent;
import pl.lucki.furniture_api.domain.component.veneer.VeneerModelEnum;
import pl.lucki.furniture_api.infrastructure.data.dto.ComponentDto;
import pl.lucki.furniture_api.infrastructure.mapper.ModelMapperFactory;
import pl.lucki.furniture_api.infrastructure.service.scrapedElement.ScrapedElementFacade;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ComponentService {
    private static final String DASH = "_";
    private static final ModelMapper modelMapper = createModelMapper();

    private static ModelMapper createModelMapper() {
        return ModelMapperFactory.getStrictMapper();
    }

    public Set<ComponentDto> getAllComponents(Set<BoardDto> boardSet, List<ComponentDto> componentList, ScrapedElementFacade scrapedElementFacade) {
        calculateVeneerLength(boardSet, componentList);
        Set<ComponentDto> componentSet = sumDuplicatesAndCastToSet(componentList);
        assignPriceInfoToComponents(componentSet, scrapedElementFacade);
        return componentSet;
    }

    //dodanie cen do komponentow
    public void assignPriceInfoToComponents(Set<ComponentDto> componentSet, ScrapedElementFacade scrapedElementFacade) {
        componentSet.forEach(componentDto ->
                {
                    if (componentDto.getScrapedElement() == null) {
                        componentDto.setScrapedElement(scrapedElementFacade.getScrapedElementById(componentDto.getCategory(), componentDto.getModel()));
                        if (componentDto.getScrapedElement().getPrice() != null) {
                            componentDto.setTotalPrice(componentDto.getScrapedElement().getPrice().multiply(BigDecimal.valueOf(componentDto.getQuantity()))
                                    .setScale(2, RoundingMode.HALF_UP));
                        }
                    }
                }
        );
    }

    public Set<ComponentDto> sumDuplicatesAndCastToSet(List<ComponentDto> componentList) {
        Set<ComponentDto> componentSet = new TreeSet<>();
        componentList.stream().filter(component -> componentSet.stream()
                        .noneMatch(item -> item.equals(component)))
                .forEach(component -> {
                    ComponentDto mapped = modelMapper.map(component, ComponentDto.class);
                    mapped.setQuantity(componentList.stream()
                            .filter(currentComponent -> currentComponent.equals(component))
                            .mapToDouble(ComponentDto::getQuantity)
                            .sum());
                    componentSet.add(mapped);
                });
        return componentSet;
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
