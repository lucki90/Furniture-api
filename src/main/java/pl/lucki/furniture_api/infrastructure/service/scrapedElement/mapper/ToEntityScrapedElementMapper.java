package pl.lucki.furniture_api.infrastructure.service.scrapedElement.mapper;

import org.modelmapper.PropertyMap;
import pl.lucki.furniture_api.infrastructure.service.scrapedElement.model.ScrapedElementDto;
import pl.lucki.furniture_api.infrastructure.service.scrapedElement.model.ScrapedElementEntity;

public class ToEntityScrapedElementMapper extends PropertyMap<ScrapedElementDto, ScrapedElementEntity> {
    @Override
    protected void configure() {
        map(source.getCategory(), destination.getScrapedElementId().getCategory());
        map(source.getKey(), destination.getScrapedElementId().getKey());
    }
}
