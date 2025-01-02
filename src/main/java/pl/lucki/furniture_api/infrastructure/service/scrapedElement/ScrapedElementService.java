package pl.lucki.furniture_api.infrastructure.service.scrapedElement;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.infrastructure.mapper.ModelMapperFactory;
import pl.lucki.furniture_api.infrastructure.service.scrapedElement.exception.ScrapedElementNotExistsException;
import pl.lucki.furniture_api.infrastructure.service.scrapedElement.mapper.ToDtoScrapedElementMapper;
import pl.lucki.furniture_api.infrastructure.service.scrapedElement.mapper.ToEntityScrapedElementMapper;
import pl.lucki.furniture_api.infrastructure.service.scrapedElement.model.ScrapedElementDto;
import pl.lucki.furniture_api.infrastructure.service.scrapedElement.model.ScrapedElementEntity;
import pl.lucki.furniture_api.infrastructure.service.scrapedElement.model.ScrapedElementHistoryEntity;
import pl.lucki.furniture_api.infrastructure.service.scrapedElement.model.ScrapedElementId;
import pl.lucki.furniture_api.infrastructure.service.scrapedElement.repository.ScrapedElementHistoryRepository;
import pl.lucki.furniture_api.infrastructure.service.scrapedElement.repository.ScrapedElementRepository;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ScrapedElementService {

    private static final String NOT_EXISTS_MESSAGE = "Element does not exist|id=";
    private final ScrapedElementRepository scrapedElementRepository;
    private final ScrapedElementHistoryRepository scrapedElementHistoryRepository;

    private static final ModelMapper modelMapper = createModelMapper();

    private static ModelMapper createModelMapper() {
        ModelMapper modelMapper = ModelMapperFactory.getStrictMapper();
        modelMapper.addMappings(new ToDtoScrapedElementMapper());
        modelMapper.addMappings(new ToEntityScrapedElementMapper());
        return modelMapper;
    }

    @Transactional
    public ScrapedElementEntity updatePrice(final ScrapedElementDto priceDto) {
        ScrapedElementEntity priceEntity = getPriceEntity(new ScrapedElementId(priceDto.getCategory(), priceDto.getKey()));
        priceEntity.setPrice(priceDto.getPrice());
        return scrapedElementRepository.save(priceEntity);
    }

    @Transactional
    public ScrapedElementHistoryEntity addScrapedElementHistory(ScrapedElementEntity scrapedElementEntity) {
        ScrapedElementHistoryEntity entity = modelMapper.map(scrapedElementEntity, ScrapedElementHistoryEntity.class);
        return scrapedElementHistoryRepository.save(entity);
    }

    public ScrapedElementDto getScrapedElementById(String category, String key) {

        Optional<ScrapedElementEntity> priceEntity = findPriceEntity(new ScrapedElementId(category, key));
        return priceEntity
                .map(entity -> modelMapper.map(entity, ScrapedElementDto.class))
                .orElseGet(() -> ScrapedElementDto.builder().build());
    }

    public ScrapedElementEntity getPriceEntity(final ScrapedElementId scrapedElementId) {
        return findPriceEntity(scrapedElementId)
                .orElseThrow(() -> new ScrapedElementNotExistsException(NOT_EXISTS_MESSAGE + scrapedElementId));
    }

    public Optional<ScrapedElementEntity> findPriceEntity(ScrapedElementId scrapedElementId) {
        return scrapedElementRepository.findById(scrapedElementId);
    }

    public List<ScrapedElementDto> findAllDtos() {
        return findAllEntities().stream()
                .map(entity -> modelMapper.map(entity, ScrapedElementDto.class))
                .toList();
    }

    public List<ScrapedElementEntity> findAllEntities() {
        return scrapedElementRepository.findAll();
    }

}
