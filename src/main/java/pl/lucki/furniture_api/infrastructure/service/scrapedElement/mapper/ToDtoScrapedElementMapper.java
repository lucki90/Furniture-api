package pl.lucki.furniture_api.infrastructure.service.scrapedElement.mapper;

import org.modelmapper.PropertyMap;
import pl.lucki.furniture_api.infrastructure.service.scrapedElement.model.ScrapedElementDto;
import pl.lucki.furniture_api.infrastructure.service.scrapedElement.model.ScrapedElementEntity;

public class ToDtoScrapedElementMapper extends PropertyMap<ScrapedElementEntity, ScrapedElementDto> {
    @Override
    protected void configure() {
        map(source.getScrapedElementId().getCategory(), destination.getCategory());
        map(source.getScrapedElementId().getKey(), destination.getKey());
    }
}
