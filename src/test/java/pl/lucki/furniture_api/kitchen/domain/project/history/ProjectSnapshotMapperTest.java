package pl.lucki.furniture_api.kitchen.domain.project.history;

import static org.assertj.core.api.Assertions.assertThat;
import static pl.lucki.furniture_api.kitchen.domain.cabinet.KitchenCabinetTypeEnum.BASE_ONE_DOOR;
import static pl.lucki.furniture_api.kitchen.domain.cabinet.KitchenCabinetTypeEnum.UPPER_ONE_DOOR;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.infrastructure.persistence.entity.kitchen.KitchenProjectEntity;
import pl.lucki.furniture_api.kitchen.domain.project.WallTypeEnum;

/**
 * Migawka projektu: pola projektu, ściany i szafki z konfiguracją i kosztami; JSON czytelny także z polami dodanymi
 * w przyszłych wersjach migawki.
 */
@DisplayName("ProjectSnapshotMapper")
class ProjectSnapshotMapperTest {

    @Test
    @DisplayName("szafki w kolejności displayOrder z konfiguracją i kosztami; JSON w obie strony")
    void snapshotRoundTrip() throws Exception {
        KitchenProjectEntity project = ProjectHistoryFixtures.project(3, "Kowalski", BASE_ONE_DOOR, UPPER_ONE_DOOR);
        project.getWalls().iterator().next().getCabinetPlacements().iterator().next().setDisplayOrder(5);
        ObjectMapper objectMapper = new ObjectMapper();

        ProjectSnapshot snapshot = ProjectSnapshotMapper.toSnapshot(project);
        ProjectSnapshot read = objectMapper.readerFor(ProjectSnapshot.class)
                .without(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                .readValue(objectMapper.writeValueAsString(snapshot));

        assertThat(read).isEqualTo(snapshot);
        assertThat(read.schemaVersion()).isEqualTo(ProjectSnapshot.SCHEMA_VERSION);
        assertThat(read.clientName()).isEqualTo("Kowalski");
        assertThat(read.walls()).singleElement().satisfies(wall -> {
            assertThat(wall.wallType()).isEqualTo(WallTypeEnum.MAIN);
            assertThat(wall.cabinets()).extracting(ProjectSnapshot.CabinetSnapshot::cabinetType)
                    .containsExactly(UPPER_ONE_DOOR, BASE_ONE_DOOR);
            assertThat(wall.cabinets().get(1).configurationJson()).contains("BASE_ONE_DOOR");
        });
    }

    @Test
    @DisplayName("encje z migawki odtwarzają tę samą migawkę (odczyt wersji i klon)")
    void entityRoundTrip() {
        ProjectSnapshot snapshot = ProjectSnapshotMapper.toSnapshot(
                ProjectHistoryFixtures.project(2, "Nowak", BASE_ONE_DOOR, UPPER_ONE_DOOR));

        KitchenProjectEntity entity = ProjectSnapshotMapper.toEntity(snapshot);

        assertThat(entity.getId()).isNull();
        assertThat(ProjectSnapshotMapper.toSnapshot(entity)).isEqualTo(snapshot);
    }

    @Test
    @DisplayName("H10: JSON migawki z nieznanym polem z nowszej wersji jest czytany")
    void unknownFieldsIgnored() throws Exception {
        String json = "{\"schemaVersion\":1,\"name\":\"Stara\",\"futureField\":42,"
                + "\"walls\":[{\"wallType\":\"MAIN\",\"widthMm\":3000,\"cabinets\":[{\"cabinetType\":\"BASE_ONE_DOOR\","
                + "\"futureCabinetField\":\"x\"}]}]}";

        ProjectSnapshot snapshot = new ObjectMapper().readValue(json, ProjectSnapshot.class);

        assertThat(snapshot.name()).isEqualTo("Stara");
        assertThat(snapshot.cabinetCount()).isEqualTo(1);
    }
}
