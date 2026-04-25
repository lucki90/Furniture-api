package pl.lucki.furniture_api.kitchen.domain.countertop;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import pl.lucki.furniture_api.domain.component.ComponentCategoryEnum;
import pl.lucki.furniture_api.domain.pricing.dto.PriceEntryDto;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogFacade;
import pl.lucki.furniture_api.kitchen.api.dto.request.WallConnectionRequest;
import pl.lucki.furniture_api.kitchen.api.dto.response.CornerCountertopResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.CountertopResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.WallCalculationSummary;
import pl.lucki.furniture_api.kitchen.domain.project.WallConnectionType;
import pl.lucki.furniture_api.kitchen.domain.project.WallTypeEnum;

/**
 * Testy kalkulacji narożnego segmentu blatu ({@link CornerCountertopCalculationService}).
 *
 * <p>Scenariusze:
 * <ul>
 *   <li>Oba blaty wyłączone → zerowy wynik (narożnik pominięty)</li>
 *   <li>Tylko ściana A ma blat / tylko ściana B ma blat → fallback 600mm po drugiej stronie</li>
 *   <li>Oba blaty włączone → wymiary = depthA × depthB</li>
 *   <li>Koszt materiału = areaM2 × price (precyzja 2 miejsca dziesiętne)</li>
 *   <li>Brak katalogu cen → pricingComplete=false, koszt=0</li>
 *   <li>cornerWidthMm = depthB, cornerDepthMm = depthA (semantyka pól)</li>
 *   <li>Typ złącza: domyślny MITER_JOINT, nadpisywalny przez connection.cornerJointType</li>
 *   <li>Komponenty: śruby łączeniowe (COUNTERTOP_JOIN_BOLT, qty=2)</li>
 *   <li>Grubość: z ściany A, fallback ściana B, ostateczny default 38mm</li>
 *   <li>wallAIndex/wallBIndex: poprawnie zapisane w odpowiedzi</li>
 * </ul>
 * </p>
 */
@DisplayName("CornerCountertopCalculationService")
class CornerCountertopCalculationServiceTest {

    private CornerCountertopCalculationService service;

    @BeforeEach
    void setUp() {
        service = new CornerCountertopCalculationService();
    }

    // ── helpers ──────────────────────────────────────────────────────────────────

    /**
     * Tworzy WallCalculationSummary z włączonym blatem o podanej głębokości, grubości i materiale.
     */
    private WallCalculationSummary wallWithCountertop(int depthMm, int thicknessMm,
            CountertopMaterialType material) {
        CountertopResponse countertop = CountertopResponse.builder()
                .enabled(true)
                .depthMm(depthMm)
                .thicknessMm(thicknessMm)
                .materialType(material)
                .totalCost(BigDecimal.TEN)
                .pricingComplete(true)
                .missingPriceEntries(List.of())
                .build();
        return WallCalculationSummary.builder()
                .countertop(countertop)
                .build();
    }

    /**
     * Tworzy WallCalculationSummary z wyłączonym blatem.
     */
    private WallCalculationSummary wallWithoutCountertop() {
        CountertopResponse countertop = CountertopResponse.builder()
                .enabled(false)
                .pricingComplete(true)
                .missingPriceEntries(List.of())
                .build();
        return WallCalculationSummary.builder()
                .countertop(countertop)
                .build();
    }

    /**
     * Tworzy WallCalculationSummary bez obiektu CountertopResponse (null).
     */
    private WallCalculationSummary wallWithNullCountertop() {
        return WallCalculationSummary.builder().build();
    }

    /**
     * Tworzy standardowy request połączenia L_CORNER_LEFT z domyślnym MITER_JOINT.
     */
    private WallConnectionRequest connectionLeft(int aIdx, int bIdx) {
        return WallConnectionRequest.builder()
                .wallIndexA(aIdx)
                .wallIndexB(bIdx)
                .connectionType(WallConnectionType.L_CORNER_LEFT)
                .cornerJointType(CountertopJointType.MITER_JOINT)
                .build();
    }

    /**
     * Konfiguruje cenę materiału blatu na poziomie facade (LAMINATE = 100 zł/m²).
     */
    private void withLaminateMaterialPrice(double pricePerM2) {
        PriceCatalogFacade facade = mock(PriceCatalogFacade.class);
        ReflectionTestUtils.setField(service, "priceCatalogFacade", facade);
        when(facade.getPriceByName("countertop.material.laminate.m2"))
                .thenReturn(Optional.of(PriceEntryDto.builder()
                        .price(BigDecimal.valueOf(pricePerM2))
                        .build()));
        // inne klucze → empty (brak ceny)
        when(facade.getPriceByName(anyString())).thenReturn(Optional.empty());
        when(facade.getPriceByName("countertop.material.laminate.m2"))
                .thenReturn(Optional.of(PriceEntryDto.builder()
                        .price(BigDecimal.valueOf(pricePerM2))
                        .build()));
    }

    // ── gdy oba blaty wyłączone ──────────────────────────────────────────────────

    @Nested
    @DisplayName("Oba blaty wyłączone")
    class BothDisabled {

        @Test
        @DisplayName("Oba blaty disabled → koszt 0, pricingComplete=true, brak komponentów")
        void bothCountertopsDisabled_returnsZeroCostResponse() {
            WallCalculationSummary wallA = wallWithoutCountertop();
            WallCalculationSummary wallB = wallWithoutCountertop();

            CornerCountertopResponse result = service.calculateCornerCountertop(
                    wallA, wallB, connectionLeft(0, 1), 0, 1);

            assertThat(result.getTotalCost()).isEqualByComparingTo(BigDecimal.ZERO);
            assertThat(result.getMaterialCost()).isEqualByComparingTo(BigDecimal.ZERO);
            assertThat(result.getJointCost()).isEqualByComparingTo(BigDecimal.ZERO);
            assertThat(result.isPricingComplete()).isTrue();
            assertThat(result.getComponents()).isEmpty();
        }

        @Test
        @DisplayName("Oba blaty null → koszt 0, wymiary 0×0")
        void bothCountertopsNull_returnsZeroResponse() {
            WallCalculationSummary wallA = wallWithNullCountertop();
            WallCalculationSummary wallB = wallWithNullCountertop();

            CornerCountertopResponse result = service.calculateCornerCountertop(
                    wallA, wallB, connectionLeft(0, 1), 0, 1);

            assertThat(result.getTotalCost()).isEqualByComparingTo(BigDecimal.ZERO);
            assertThat(result.getCornerWidthMm()).isZero();
            assertThat(result.getCornerDepthMm()).isZero();
        }

        @Test
        @DisplayName("ISLAND wall in connection always disables corner countertop")
        void islandWall_disablesCornerCountertop() {
            WallCalculationSummary islandWall = WallCalculationSummary.builder()
                    .wallType(WallTypeEnum.ISLAND)
                    .countertop(CountertopResponse.builder()
                            .enabled(true)
                            .depthMm(900)
                            .thicknessMm(38)
                            .materialType(CountertopMaterialType.LAMINATE)
                            .build())
                    .build();
            WallCalculationSummary mainWall = wallWithCountertop(600, 38, CountertopMaterialType.LAMINATE);

            CornerCountertopResponse result = service.calculateCornerCountertop(
                    islandWall, mainWall, connectionLeft(0, 1), 0, 1);

            assertThat(result.getTotalCost()).isEqualByComparingTo(BigDecimal.ZERO);
            assertThat(result.getCornerWidthMm()).isZero();
            assertThat(result.getCornerDepthMm()).isZero();
        }
    }

    // ── wymiary narożnika ────────────────────────────────────────────────────────

    @Nested
    @DisplayName("Wymiary narożnika (depthA × depthB)")
    class Dimensions {

        @Test
        @DisplayName("cornerWidthMm = depthB, cornerDepthMm = depthA")
        void semantics_cornerWidthIsDepthB_cornerDepthIsDepthA() {
            WallCalculationSummary wallA = wallWithCountertop(650, 38, CountertopMaterialType.LAMINATE);
            WallCalculationSummary wallB = wallWithCountertop(620, 38, CountertopMaterialType.LAMINATE);

            CornerCountertopResponse result = service.calculateCornerCountertop(
                    wallA, wallB, connectionLeft(0, 1), 0, 1);

            // cornerWidthMm = głębokość ściany B = 620
            assertThat(result.getCornerWidthMm()).isEqualTo(620);
            // cornerDepthMm = głębokość ściany A = 650
            assertThat(result.getCornerDepthMm()).isEqualTo(650);
        }

        @Test
        @DisplayName("Standardowe szafki 600mm — narożnik 600×600mm")
        void standardDepth600_corner600x600() {
            WallCalculationSummary wallA = wallWithCountertop(600, 38, CountertopMaterialType.LAMINATE);
            WallCalculationSummary wallB = wallWithCountertop(600, 38, CountertopMaterialType.LAMINATE);

            CornerCountertopResponse result = service.calculateCornerCountertop(
                    wallA, wallB, connectionLeft(0, 1), 0, 1);

            assertThat(result.getCornerWidthMm()).isEqualTo(600);
            assertThat(result.getCornerDepthMm()).isEqualTo(600);
        }

        @Test
        @DisplayName("Obie ściany mają blat → wymiary narożnika = depthA × depthB (640×620)")
        void bothEnabled_cornerUsesActualDepths() {
            WallCalculationSummary wallA = wallWithCountertop(640, 38, CountertopMaterialType.LAMINATE);
            WallCalculationSummary wallB = wallWithCountertop(620, 38, CountertopMaterialType.LAMINATE);

            CornerCountertopResponse result = service.calculateCornerCountertop(
                    wallA, wallB, connectionLeft(0, 1), 0, 1);

            assertThat(result.getCornerDepthMm()).isEqualTo(640); // depthA
            assertThat(result.getCornerWidthMm()).isEqualTo(620); // depthB
        }
    }

    // ── jeden blat wyłączony ─────────────────────────────────────────────────────

    @Nested
    @DisplayName("Jeden blat wyłączony → narożnik pominięty")
    class OneWallDisabled {

        @Test
        @DisplayName("Ściana A wyłączona (B włączona) → narożnik pominięty, koszt = 0")
        void wallADisabled_wallBEnabled_cornerSkipped() {
            WallCalculationSummary wallA = wallWithoutCountertop();
            WallCalculationSummary wallB = wallWithCountertop(620, 38, CountertopMaterialType.LAMINATE);

            CornerCountertopResponse result = service.calculateCornerCountertop(
                    wallA, wallB, connectionLeft(0, 1), 0, 1);

            assertThat(result.getTotalCost()).isEqualByComparingTo(BigDecimal.ZERO);
            assertThat(result.getMaterialCost()).isEqualByComparingTo(BigDecimal.ZERO);
            assertThat(result.getCornerWidthMm()).isZero();
            assertThat(result.getCornerDepthMm()).isZero();
            assertThat(result.isPricingComplete()).isTrue();
            assertThat(result.getComponents()).isEmpty();
        }

        @Test
        @DisplayName("Ściana B wyłączona (A włączona) → narożnik pominięty, koszt = 0")
        void wallBDisabled_wallAEnabled_cornerSkipped() {
            WallCalculationSummary wallA = wallWithCountertop(650, 38, CountertopMaterialType.LAMINATE);
            WallCalculationSummary wallB = wallWithoutCountertop();

            CornerCountertopResponse result = service.calculateCornerCountertop(
                    wallA, wallB, connectionLeft(0, 1), 0, 1);

            assertThat(result.getTotalCost()).isEqualByComparingTo(BigDecimal.ZERO);
            assertThat(result.getMaterialCost()).isEqualByComparingTo(BigDecimal.ZERO);
            assertThat(result.getCornerWidthMm()).isZero();
            assertThat(result.getCornerDepthMm()).isZero();
        }

        @Test
        @DisplayName("Ściana A null (B włączona) → narożnik pominięty")
        void wallANull_wallBEnabled_cornerSkipped() {
            WallCalculationSummary wallA = wallWithNullCountertop();
            WallCalculationSummary wallB = wallWithCountertop(600, 38, CountertopMaterialType.LAMINATE);

            CornerCountertopResponse result = service.calculateCornerCountertop(
                    wallA, wallB, connectionLeft(0, 1), 0, 1);

            assertThat(result.getTotalCost()).isEqualByComparingTo(BigDecimal.ZERO);
            assertThat(result.getCornerWidthMm()).isZero();
        }
    }

    // ── koszty materiału ─────────────────────────────────────────────────────────

    @Nested
    @DisplayName("Koszt materiału")
    class MaterialCost {

        @Test
        @DisplayName("600×600mm @ 100 zł/m² → materialCost = 36.00 zł")
        void cost_600x600_at100PerM2_returns36() {
            withLaminateMaterialPrice(100.0);

            WallCalculationSummary wallA = wallWithCountertop(600, 38, CountertopMaterialType.LAMINATE);
            WallCalculationSummary wallB = wallWithCountertop(600, 38, CountertopMaterialType.LAMINATE);

            CornerCountertopResponse result = service.calculateCornerCountertop(
                    wallA, wallB, connectionLeft(0, 1), 0, 1);

            // 0.36 m² × 100 zł = 36.00 zł
            assertThat(result.getMaterialCost()).isEqualByComparingTo(new BigDecimal("36.00"));
            assertThat(result.getTotalCost()).isEqualByComparingTo(new BigDecimal("36.00"));
        }

        @Test
        @DisplayName("600×650mm @ 200 zł/m² → materialCost = 78.00 zł")
        void cost_600x650_at200PerM2_returns78() {
            withLaminateMaterialPrice(200.0);

            WallCalculationSummary wallA = wallWithCountertop(650, 38, CountertopMaterialType.LAMINATE); // depthA=650
            WallCalculationSummary wallB = wallWithCountertop(600, 38, CountertopMaterialType.LAMINATE); // depthB=600

            CornerCountertopResponse result = service.calculateCornerCountertop(
                    wallA, wallB, connectionLeft(0, 1), 0, 1);

            // 650×600 = 390 000 mm² = 0.39 m², × 200 = 78.00
            assertThat(result.getMaterialCost()).isEqualByComparingTo(new BigDecimal("78.00"));
        }

        @Test
        @DisplayName("jointCost zawsze = 0 (śruby bez osobnej ceny katalogowej)")
        void jointCostIsAlwaysZero() {
            withLaminateMaterialPrice(100.0);

            WallCalculationSummary wallA = wallWithCountertop(600, 38, CountertopMaterialType.LAMINATE);
            WallCalculationSummary wallB = wallWithCountertop(600, 38, CountertopMaterialType.LAMINATE);

            CornerCountertopResponse result = service.calculateCornerCountertop(
                    wallA, wallB, connectionLeft(0, 1), 0, 1);

            assertThat(result.getJointCost()).isEqualByComparingTo(BigDecimal.ZERO);
        }

        @Test
        @DisplayName("totalCost = materialCost (gdy jointCost=0)")
        void totalCostEqualsMaterialCostWhenNoJointCost() {
            withLaminateMaterialPrice(150.0);

            WallCalculationSummary wallA = wallWithCountertop(600, 38, CountertopMaterialType.LAMINATE);
            WallCalculationSummary wallB = wallWithCountertop(600, 38, CountertopMaterialType.LAMINATE);

            CornerCountertopResponse result = service.calculateCornerCountertop(
                    wallA, wallB, connectionLeft(0, 1), 0, 1);

            assertThat(result.getTotalCost())
                    .isEqualByComparingTo(result.getMaterialCost());
        }
    }

    // ── brak katalogu cen ────────────────────────────────────────────────────────

    @Nested
    @DisplayName("Brak katalogu cen")
    class NoPriceCatalog {

        @Test
        @DisplayName("PriceCatalogFacade = null → pricingComplete=false, materialCost=0")
        void nullFacade_pricingIncomplete_zeroCost() {
            // facade jest null (nie ustawiamy przez ReflectionTestUtils)
            WallCalculationSummary wallA = wallWithCountertop(600, 38, CountertopMaterialType.LAMINATE);
            WallCalculationSummary wallB = wallWithCountertop(600, 38, CountertopMaterialType.LAMINATE);

            CornerCountertopResponse result = service.calculateCornerCountertop(
                    wallA, wallB, connectionLeft(0, 1), 0, 1);

            assertThat(result.isPricingComplete()).isFalse();
            assertThat(result.getMissingPriceEntries()).isNotEmpty();
            assertThat(result.getMaterialCost()).isEqualByComparingTo(BigDecimal.ZERO);
            assertThat(result.getTotalCost()).isEqualByComparingTo(BigDecimal.ZERO);
        }

        @Test
        @DisplayName("Facade istnieje, brak wpisu dla LAMINATE → pricingComplete=false")
        void facade_missingEntry_pricingIncomplete() {
            PriceCatalogFacade facade = mock(PriceCatalogFacade.class);
            ReflectionTestUtils.setField(service, "priceCatalogFacade", facade);
            when(facade.getPriceByName(anyString())).thenReturn(Optional.empty());

            WallCalculationSummary wallA = wallWithCountertop(600, 38, CountertopMaterialType.LAMINATE);
            WallCalculationSummary wallB = wallWithCountertop(600, 38, CountertopMaterialType.LAMINATE);

            CornerCountertopResponse result = service.calculateCornerCountertop(
                    wallA, wallB, connectionLeft(0, 1), 0, 1);

            assertThat(result.isPricingComplete()).isFalse();
            assertThat(result.getMissingPriceEntries())
                    .containsExactly("countertop.material.laminate.m2");
        }
    }

    // ── typ złącza ────────────────────────────────────────────────────────────────

    @Nested
    @DisplayName("Typ złącza (jointType)")
    class JointType {

        @Test
        @DisplayName("Domyślny cornerJointType=MITER_JOINT → jointType=MITER_JOINT w odpowiedzi")
        void defaultJointType_isMiterJoint() {
            WallCalculationSummary wallA = wallWithCountertop(600, 38, CountertopMaterialType.LAMINATE);
            WallCalculationSummary wallB = wallWithCountertop(600, 38, CountertopMaterialType.LAMINATE);
            WallConnectionRequest conn = WallConnectionRequest.builder()
                    .wallIndexA(0)
                    .wallIndexB(1)
                    .connectionType(WallConnectionType.L_CORNER_LEFT)
                    .cornerJointType(CountertopJointType.MITER_JOINT)
                    .build();

            CornerCountertopResponse result = service.calculateCornerCountertop(wallA, wallB, conn, 0, 1);

            assertThat(result.getJointType()).isEqualTo(CountertopJointType.MITER_JOINT);
        }

        @Test
        @DisplayName("cornerJointType=ALUMINUM_STRIP → jointType=ALUMINUM_STRIP w odpowiedzi")
        void customJointType_aluminumStrip_propagated() {
            WallCalculationSummary wallA = wallWithCountertop(600, 38, CountertopMaterialType.LAMINATE);
            WallCalculationSummary wallB = wallWithCountertop(600, 38, CountertopMaterialType.LAMINATE);
            WallConnectionRequest conn = WallConnectionRequest.builder()
                    .wallIndexA(0)
                    .wallIndexB(1)
                    .connectionType(WallConnectionType.L_CORNER_RIGHT)
                    .cornerJointType(CountertopJointType.ALUMINUM_STRIP)
                    .build();

            CornerCountertopResponse result = service.calculateCornerCountertop(wallA, wallB, conn, 0, 1);

            assertThat(result.getJointType()).isEqualTo(CountertopJointType.ALUMINUM_STRIP);
        }

        @Test
        @DisplayName("cornerJointType=null → fallback MITER_JOINT")
        void nullJointType_fallbackToMiterJoint() {
            WallCalculationSummary wallA = wallWithCountertop(600, 38, CountertopMaterialType.LAMINATE);
            WallCalculationSummary wallB = wallWithCountertop(600, 38, CountertopMaterialType.LAMINATE);
            // Używamy raw buildera pomijając @Builder.Default
            WallConnectionRequest conn = new WallConnectionRequest(0, 1, WallConnectionType.L_CORNER_LEFT, null);

            CornerCountertopResponse result = service.calculateCornerCountertop(wallA, wallB, conn, 0, 1);

            assertThat(result.getJointType()).isEqualTo(CountertopJointType.MITER_JOINT);
        }
    }

    // ── komponenty łączące ────────────────────────────────────────────────────────

    @Nested
    @DisplayName("Komponenty łączące (śruby)")
    class Components {

        @Test
        @DisplayName("Blat włączony → 1 komponent COUNTERTOP_JOIN_BOLT, qty=2")
        void enabledCountertop_returnsJoinBoltsComponent() {
            WallCalculationSummary wallA = wallWithCountertop(600, 38, CountertopMaterialType.LAMINATE);
            WallCalculationSummary wallB = wallWithCountertop(600, 38, CountertopMaterialType.LAMINATE);

            CornerCountertopResponse result = service.calculateCornerCountertop(
                    wallA, wallB, connectionLeft(0, 1), 0, 1);

            assertThat(result.getComponents()).hasSize(1);
            assertThat(result.getComponents().get(0))
                    .satisfies(component -> {
                        assertThat(component.getCategory())
                                .isEqualTo(ComponentCategoryEnum.COUNTERTOP_JOIN_BOLT.name());
                        assertThat(component.getQuantity()).isEqualTo(2.0);
                    });
        }

        @Test
        @DisplayName("Oba blaty wyłączone → pusta lista komponentów")
        void bothDisabled_noComponents() {
            WallCalculationSummary wallA = wallWithoutCountertop();
            WallCalculationSummary wallB = wallWithoutCountertop();

            CornerCountertopResponse result = service.calculateCornerCountertop(
                    wallA, wallB, connectionLeft(0, 1), 0, 1);

            assertThat(result.getComponents()).isEmpty();
        }
    }

    // ── grubość blatu ─────────────────────────────────────────────────────────────

    @Nested
    @DisplayName("Grubość blatu (thicknessMm)")
    class Thickness {

        @Test
        @DisplayName("Ściana A enabled z grubością 38mm → thicknessMm=38 w narożniku")
        void wallAEnabled_38mm_usesWallAThickness() {
            WallCalculationSummary wallA = wallWithCountertop(600, 38, CountertopMaterialType.LAMINATE);
            WallCalculationSummary wallB = wallWithCountertop(600, 40, CountertopMaterialType.LAMINATE);

            CornerCountertopResponse result = service.calculateCornerCountertop(
                    wallA, wallB, connectionLeft(0, 1), 0, 1);

            assertThat(result.getThicknessMm()).isEqualTo(38); // priorytet: ściana A
        }

        @Test
        @DisplayName("Ściana A disabled → narożnik pominięty, thicknessMm=0")
        void wallADisabled_cornerSkipped_zeroThickness() {
            WallCalculationSummary wallA = wallWithoutCountertop();
            WallCalculationSummary wallB = wallWithCountertop(600, 40, CountertopMaterialType.LAMINATE);

            CornerCountertopResponse result = service.calculateCornerCountertop(
                    wallA, wallB, connectionLeft(0, 1), 0, 1);

            // narożnik wymaga blatu na OBIE ściany → pominięty
            assertThat(result.getThicknessMm()).isZero();
            assertThat(result.getTotalCost()).isEqualByComparingTo(BigDecimal.ZERO);
        }

        @Test
        @DisplayName("Oba wyłączone → thicknessMm=0 (odpowiedź 'disabled')")
        void bothDisabled_zeroThickness() {
            WallCalculationSummary wallA = wallWithoutCountertop();
            WallCalculationSummary wallB = wallWithoutCountertop();

            CornerCountertopResponse result = service.calculateCornerCountertop(
                    wallA, wallB, connectionLeft(0, 1), 0, 1);

            assertThat(result.getThicknessMm()).isZero();
        }
    }

    // ── indeksy ścian ─────────────────────────────────────────────────────────────

    @Nested
    @DisplayName("Indeksy ścian (wallAIndex / wallBIndex)")
    class WallIndices {

        @Test
        @DisplayName("wallAIndex=0, wallBIndex=1 → poprawnie zapisane w odpowiedzi")
        void indices_0and1_savedCorrectly() {
            WallCalculationSummary wallA = wallWithCountertop(600, 38, CountertopMaterialType.LAMINATE);
            WallCalculationSummary wallB = wallWithCountertop(600, 38, CountertopMaterialType.LAMINATE);

            CornerCountertopResponse result = service.calculateCornerCountertop(
                    wallA, wallB, connectionLeft(0, 1), 0, 1);

            assertThat(result.getWallAIndex()).isZero();
            assertThat(result.getWallBIndex()).isEqualTo(1);
        }

        @Test
        @DisplayName("wallAIndex=2, wallBIndex=4 → poprawnie zapisane w odpowiedzi")
        void indices_2and4_savedCorrectly() {
            WallCalculationSummary wallA = wallWithCountertop(600, 38, CountertopMaterialType.LAMINATE);
            WallCalculationSummary wallB = wallWithCountertop(600, 38, CountertopMaterialType.LAMINATE);
            WallConnectionRequest conn = WallConnectionRequest.builder()
                    .wallIndexA(2)
                    .wallIndexB(4)
                    .connectionType(WallConnectionType.L_CORNER_RIGHT)
                    .cornerJointType(CountertopJointType.MITER_JOINT)
                    .build();

            CornerCountertopResponse result = service.calculateCornerCountertop(
                    wallA, wallB, conn, 2, 4);

            assertThat(result.getWallAIndex()).isEqualTo(2);
            assertThat(result.getWallBIndex()).isEqualTo(4);
        }
    }

    // ── typ materiału ─────────────────────────────────────────────────────────────

    @Nested
    @DisplayName("Typ materiału blatu")
    class MaterialType {

        @Test
        @DisplayName("STONE material → używa klucza cenowego stone, nie laminate")
        void stoneMaterial_usesStonePriceKey() {
            PriceCatalogFacade facade = mock(PriceCatalogFacade.class);
            ReflectionTestUtils.setField(service, "priceCatalogFacade", facade);
            when(facade.getPriceByName(anyString())).thenReturn(Optional.empty());
            when(facade.getPriceByName("countertop.material.stone.m2"))
                    .thenReturn(Optional.of(PriceEntryDto.builder()
                            .price(BigDecimal.valueOf(500.0))
                            .build()));

            WallCalculationSummary wallA = wallWithCountertop(600, 20, CountertopMaterialType.STONE);
            WallCalculationSummary wallB = wallWithCountertop(600, 20, CountertopMaterialType.STONE);

            CornerCountertopResponse result = service.calculateCornerCountertop(
                    wallA, wallB, connectionLeft(0, 1), 0, 1);

            // 0.36 m² × 500 = 180.00 zł
            assertThat(result.getMaterialCost()).isEqualByComparingTo(new BigDecimal("180.00"));
            assertThat(result.isPricingComplete()).isTrue();
        }

        @Test
        @DisplayName("Ściana A disabled (B STONE) → narożnik pominięty, koszt = 0")
        void wallADisabledWallBStone_cornerSkipped() {
            // narożnik wymaga blatu na OBIE ściany — jeśli A wyłączona, skip
            WallCalculationSummary wallA = wallWithoutCountertop();
            WallCalculationSummary wallB = wallWithCountertop(600, 20, CountertopMaterialType.STONE);

            CornerCountertopResponse result = service.calculateCornerCountertop(
                    wallA, wallB, connectionLeft(0, 1), 0, 1);

            assertThat(result.isPricingComplete()).isTrue();
            assertThat(result.getMaterialCost()).isEqualByComparingTo(BigDecimal.ZERO);
            assertThat(result.getTotalCost()).isEqualByComparingTo(BigDecimal.ZERO);
        }
    }
}
