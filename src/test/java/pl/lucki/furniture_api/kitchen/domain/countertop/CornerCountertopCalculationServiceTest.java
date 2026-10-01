package pl.lucki.furniture_api.kitchen.domain.countertop;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.domain.component.ComponentCategoryEnum;
import pl.lucki.furniture_api.kitchen.api.dto.request.WallConnectionRequest;
import pl.lucki.furniture_api.kitchen.api.dto.response.CornerCountertopResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.CountertopResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.WallCalculationSummary;
import pl.lucki.furniture_api.kitchen.domain.project.WallConnectionType;
import pl.lucki.furniture_api.kitchen.domain.project.WallTypeEnum;

/**
 * Testy połączenia blatów w narożniku ({@link CornerCountertopCalculationService}).
 *
 * <p>Kwadrat narożny należy do blatu ściany-właściciela, więc połączenie nie ma materiału: wynik opisuje miejsce,
 * sposób łączenia i komponenty łączące. Bez właściciela (blaty się nie stykają), bez blatu na którejś ścianie albo z
 * wyspą wynik jest zerowy.</p>
 */
@DisplayName("CornerCountertopCalculationService")
class CornerCountertopCalculationServiceTest {

    private static final int OWNER_WALL_A = 0;

    private CornerCountertopCalculationService service;

    @BeforeEach
    void setUp() {
        service = new CornerCountertopCalculationService();
    }

    private static WallCalculationSummary wallWithCountertop(int depthMm, int thicknessMm) {
        return WallCalculationSummary.builder()
                .countertop(CountertopResponse.builder()
                        .enabled(true)
                        .depthMm(depthMm)
                        .thicknessMm(thicknessMm)
                        .materialType(CountertopMaterialType.LAMINATE)
                        .totalCost(BigDecimal.TEN)
                        .pricingComplete(true)
                        .missingPriceEntries(List.of())
                        .build())
                .build();
    }

    private static WallCalculationSummary wallWithoutCountertop() {
        return WallCalculationSummary.builder()
                .countertop(CountertopResponse.builder()
                        .enabled(false)
                        .pricingComplete(true)
                        .missingPriceEntries(List.of())
                        .build())
                .build();
    }

    private static WallConnectionRequest connection(CountertopJointType jointType) {
        return WallConnectionRequest.builder()
                .wallIndexA(0)
                .wallIndexB(1)
                .connectionType(WallConnectionType.L_CORNER_LEFT)
                .cornerJointType(jointType)
                .build();
    }

    private CornerCountertopResponse joint(WallCalculationSummary wallA, WallCalculationSummary wallB) {
        return service.calculateCornerCountertop(
                wallA, wallB, connection(CountertopJointType.MITER_JOINT), 0, 1, OWNER_WALL_A);
    }

    private static void assertNotJoined(CornerCountertopResponse result) {
        assertThat(result.getOwnerWallIndex()).isNull();
        assertThat(result.getCornerWidthMm()).isZero();
        assertThat(result.getCornerDepthMm()).isZero();
        assertThat(result.getThicknessMm()).isZero();
        assertThat(result.getTotalCost()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(result.getMaterialCost()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(result.getComponents()).isEmpty();
        assertThat(result.isPricingComplete()).isTrue();
    }

    @Nested
    @DisplayName("Blaty się nie łączą")
    class NotJoined {

        @Test
        @DisplayName("brak właściciela narożnika → wynik zerowy, mimo blatów na obu ścianach")
        void noOwner_returnsEmptyJoint() {
            CornerCountertopResponse result = service.calculateCornerCountertop(
                    wallWithCountertop(600, 38), wallWithCountertop(600, 38),
                    connection(CountertopJointType.MITER_JOINT), 0, 1, null);

            assertNotJoined(result);
        }

        @Test
        @DisplayName("blat wyłączony na jednej ze ścian → wynik zerowy")
        void oneCountertopDisabled_returnsEmptyJoint() {
            assertNotJoined(joint(wallWithoutCountertop(), wallWithCountertop(620, 38)));
            assertNotJoined(joint(wallWithCountertop(650, 38), wallWithoutCountertop()));
        }

        @Test
        @DisplayName("ściana bez wyniku blatu → wynik zerowy")
        void nullCountertop_returnsEmptyJoint() {
            assertNotJoined(joint(WallCalculationSummary.builder().build(), wallWithCountertop(600, 38)));
        }

        @Test
        @DisplayName("wyspa nie uczestniczy w łączeniu blatów w narożniku")
        void islandWall_returnsEmptyJoint() {
            WallCalculationSummary island = WallCalculationSummary.builder()
                    .wallType(WallTypeEnum.ISLAND)
                    .countertop(CountertopResponse.builder()
                            .enabled(true)
                            .depthMm(900)
                            .thicknessMm(38)
                            .materialType(CountertopMaterialType.LAMINATE)
                            .build())
                    .build();

            assertNotJoined(joint(island, wallWithCountertop(600, 38)));
        }
    }

    @Nested
    @DisplayName("Połączenie blatów")
    class Joined {

        @Test
        @DisplayName("kwadrat narożny należy do właściciela — połączenie bez kosztu materiału i bez wpisu cenowego")
        void joint_hasNoMaterialCost() {
            CornerCountertopResponse result = joint(wallWithCountertop(600, 38), wallWithCountertop(600, 38));

            assertThat(result.getOwnerWallIndex()).isEqualTo(OWNER_WALL_A);
            assertThat(result.getMaterialCost()).isEqualByComparingTo(BigDecimal.ZERO);
            assertThat(result.getJointCost()).isEqualByComparingTo(BigDecimal.ZERO);
            assertThat(result.getTotalCost()).isEqualByComparingTo(BigDecimal.ZERO);
            assertThat(result.isPricingComplete()).isTrue();
            assertThat(result.getMissingPriceEntries()).isEmpty();
        }

        @Test
        @DisplayName("wymiary opisują miejsce połączenia: cornerWidthMm = depthB, cornerDepthMm = depthA")
        void joint_dimensionsFollowCountertopDepths() {
            CornerCountertopResponse result = joint(wallWithCountertop(650, 38), wallWithCountertop(620, 38));

            assertThat(result.getCornerWidthMm()).isEqualTo(620);
            assertThat(result.getCornerDepthMm()).isEqualTo(650);
        }

        @Test
        @DisplayName("komponent łączący: COUNTERTOP_JOIN_BOLT, ilość 2")
        void joint_returnsJoinBolts() {
            CornerCountertopResponse result = joint(wallWithCountertop(600, 38), wallWithCountertop(600, 38));

            assertThat(result.getComponents()).singleElement().satisfies(component -> {
                assertThat(component.getCategory()).isEqualTo(ComponentCategoryEnum.COUNTERTOP_JOIN_BOLT.name());
                assertThat(component.getQuantity()).isEqualTo(2.0);
            });
        }

        @Test
        @DisplayName("grubość z blatu ściany A")
        void joint_usesWallAThickness() {
            assertThat(joint(wallWithCountertop(600, 38), wallWithCountertop(600, 40)).getThicknessMm()).isEqualTo(38);
        }

        @Test
        @DisplayName("indeksy ścian i właściciel zapisane w odpowiedzi")
        void joint_keepsWallIndices() {
            CornerCountertopResponse result = service.calculateCornerCountertop(
                    wallWithCountertop(600, 38), wallWithCountertop(600, 38),
                    connection(CountertopJointType.MITER_JOINT), 2, 4, 4);

            assertThat(result.getWallAIndex()).isEqualTo(2);
            assertThat(result.getWallBIndex()).isEqualTo(4);
            assertThat(result.getOwnerWallIndex()).isEqualTo(4);
        }
    }

    @Nested
    @DisplayName("Typ złącza")
    class JointType {

        @Test
        @DisplayName("typ złącza z połączenia ścian")
        void jointType_fromConnection() {
            CornerCountertopResponse result = service.calculateCornerCountertop(
                    wallWithCountertop(600, 38), wallWithCountertop(600, 38),
                    connection(CountertopJointType.ALUMINUM_STRIP), 0, 1, OWNER_WALL_A);

            assertThat(result.getJointType()).isEqualTo(CountertopJointType.ALUMINUM_STRIP);
        }

        @Test
        @DisplayName("brak typu złącza → MITER_JOINT, także dla wyniku zerowego")
        void jointType_defaultsToMiter() {
            WallConnectionRequest withoutJointType =
                    new WallConnectionRequest(0, 1, WallConnectionType.L_CORNER_LEFT, null);

            CornerCountertopResponse joined = service.calculateCornerCountertop(
                    wallWithCountertop(600, 38), wallWithCountertop(600, 38), withoutJointType, 0, 1, OWNER_WALL_A);
            CornerCountertopResponse notJoined = service.calculateCornerCountertop(
                    wallWithCountertop(600, 38), wallWithCountertop(600, 38), withoutJointType, 0, 1, null);

            assertThat(joined.getJointType()).isEqualTo(CountertopJointType.MITER_JOINT);
            assertThat(notJoined.getJointType()).isEqualTo(CountertopJointType.MITER_JOINT);
        }
    }
}
