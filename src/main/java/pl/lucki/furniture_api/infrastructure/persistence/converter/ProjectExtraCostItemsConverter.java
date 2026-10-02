package pl.lucki.furniture_api.infrastructure.persistence.converter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import java.util.ArrayList;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import pl.lucki.furniture_api.kitchen.domain.project.ProjectExtraCostItem;

/**
 * Pozycje ceny projektu poza szafkami zapisane jako JSON. Pusta lista — {@code NULL}; brak kolumny w starszym
 * projekcie albo nieczytelny JSON — pusta lista (oferta pokazuje wtedy same szafki).
 */
@Slf4j
@Converter
public class ProjectExtraCostItemsConverter implements AttributeConverter<List<ProjectExtraCostItem>, String> {

    private static final ObjectMapper MAPPER = new ObjectMapper().findAndRegisterModules();
    private static final TypeReference<List<ProjectExtraCostItem>> TYPE = new TypeReference<>() {
    };

    @Override
    public String convertToDatabaseColumn(List<ProjectExtraCostItem> items) {
        if (items == null || items.isEmpty()) {
            return null;
        }
        try {
            return MAPPER.writeValueAsString(items);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Cannot serialize project extra cost items", e);
        }
    }

    @Override
    public List<ProjectExtraCostItem> convertToEntityAttribute(String json) {
        if (json == null || json.isBlank()) {
            return new ArrayList<>();
        }
        try {
            return new ArrayList<>(MAPPER.readValue(json, TYPE));
        } catch (JsonProcessingException e) {
            log.warn("Unreadable project extra cost items JSON — offer will list cabinets only: {}", e.getMessage());
            return new ArrayList<>();
        }
    }
}
