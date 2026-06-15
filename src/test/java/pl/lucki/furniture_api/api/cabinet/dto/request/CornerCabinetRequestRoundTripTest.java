package pl.lucki.furniture_api.api.cabinet.dto.request;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Codex review fix 2026-05-28 (P2 round-trip): Test serializacji / deserializacji {@link CornerCabinetRequest} przez
 * Jackson.
 *
 * <p>Persistencja konfiguracji szafki w bazie odbywa się przez {@code configurationJson} (TEXT column)
 * w {@code KitchenCabinetPlacementEntity}. {@code KitchenProjectManagementService.serializeConfig()} serializuje cały
 * {@code ProjectCabinetRequest} (zawierający {@code CornerCabinetRequest}) do JSON, a
 * {@code applySerializedConfiguration()} czyta z powrotem.</p>
 *
 * <p>Ten test weryfikuje że nowe pola dodane w Iteracjach 1B/2/4 round-trip-ują poprawnie:</p>
 * <ul>
 *   <li>Iter.1B [B11]: {@code cornerHandleType}</li>
 *   <li>Iter.2 [B1]: {@code blindPanelVisibleWidthMm}</li>
 *   <li>Iter.4 [A2 opcja C]: {@code wreathConstructionType}</li>
 * </ul>
 */
@DisplayName("CornerCabinetRequest JSON round-trip (Codex P2 fix)")
class CornerCabinetRequestRoundTripTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    @DisplayName("L_SHAPE_CNC wreathConstructionType: serialize → JSON → deserialize → ten sam request")
    void shouldRoundTripWreathConstructionType() throws Exception {
        CornerCabinetRequest original = CornerCabinetRequest.builder()
                .widthA(878).widthB(730)
                .mechanism(CornerMechanismTypeEnum.FIXED_SHELVES)
                .wreathConstructionType(CornerWreathConstructionTypeEnum.L_SHAPE_CNC)
                .build();

        String json = objectMapper.writeValueAsString(original);
        CornerCabinetRequest restored = objectMapper.readValue(json, CornerCabinetRequest.class);

        assertThat(restored.getWreathConstructionType()).isEqualTo(CornerWreathConstructionTypeEnum.L_SHAPE_CNC);
        assertThat(json).contains("\"wreathConstructionType\":\"L_SHAPE_CNC\"");
    }

    @Test
    @DisplayName("null wreathConstructionType (default) round-trip-uje jako null")
    void shouldRoundTripNullWreathConstructionType() throws Exception {
        CornerCabinetRequest original = CornerCabinetRequest.builder()
                .widthA(878).widthB(730)
                .mechanism(CornerMechanismTypeEnum.FIXED_SHELVES)
                .build();

        String json = objectMapper.writeValueAsString(original);
        CornerCabinetRequest restored = objectMapper.readValue(json, CornerCabinetRequest.class);

        assertThat(restored.getWreathConstructionType()).isNull();
    }

    @Test
    @DisplayName("Wszystkie nowe pola (Iter.1B + 2 + 4) round-trip-ują razem")
    void shouldRoundTripAllNewFields() throws Exception {
        CornerCabinetRequest original = CornerCabinetRequest.builder()
                .widthA(1180)
                .mechanism(CornerMechanismTypeEnum.BLIND_CORNER)
                .frontUchylnyWidthMm(500)
                .cornerHandleType(CornerHandleTypeEnum.SCREWED)
                .blindPanelVisibleWidthMm(150)
                .wreathConstructionType(CornerWreathConstructionTypeEnum.SPLIT_RECTANGLES)
                .build();

        String json = objectMapper.writeValueAsString(original);
        CornerCabinetRequest restored = objectMapper.readValue(json, CornerCabinetRequest.class);

        assertThat(restored.getCornerHandleType()).isEqualTo(CornerHandleTypeEnum.SCREWED);
        assertThat(restored.getBlindPanelVisibleWidthMm()).isEqualTo(150);
        assertThat(restored.getWreathConstructionType()).isEqualTo(CornerWreathConstructionTypeEnum.SPLIT_RECTANGLES);
    }
}
