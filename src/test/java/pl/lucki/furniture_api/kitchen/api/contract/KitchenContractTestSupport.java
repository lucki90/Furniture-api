package pl.lucki.furniture_api.kitchen.api.contract;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.List;
import java.util.NavigableMap;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.BoardService;
import pl.lucki.furniture_api.domain.board.drawer.calculator.DrawerCalcFactory;
import pl.lucki.furniture_api.domain.board.merge.BoardMergeService;
import pl.lucki.furniture_api.domain.board.pricing.BoardPricingService;
import pl.lucki.furniture_api.domain.board.structure.BackPanelCalculator;
import pl.lucki.furniture_api.domain.board.structure.BlindCornerFillerCalculator;
import pl.lucki.furniture_api.domain.board.structure.CabinetStructureCalculator;
import pl.lucki.furniture_api.domain.board.structure.CargoStripCalculator;
import pl.lucki.furniture_api.domain.board.structure.CornerPanelCalculator;
import pl.lucki.furniture_api.domain.board.structure.HoodScreenCalculator;
import pl.lucki.furniture_api.domain.board.structure.OvenApronCalculator;
import pl.lucki.furniture_api.domain.board.structure.OvenTrayCalculator;
import pl.lucki.furniture_api.domain.board.structure.PantryPassagePlinthCalculator;
import pl.lucki.furniture_api.domain.board.structure.SegmentCalculator;
import pl.lucki.furniture_api.domain.board.structure.ShelfCalculator;
import pl.lucki.furniture_api.domain.board.structure.SideCalculator;
import pl.lucki.furniture_api.domain.board.structure.WreathCalculator;
import pl.lucki.furniture_api.domain.board.validation.CabinetRequestValidator;
import pl.lucki.furniture_api.domain.cabinet.CabinetCalculationProfileResolver;
import pl.lucki.furniture_api.domain.component.hinge.HingeModelResolver;
import pl.lucki.furniture_api.domain.board.veneer.VeneerEdgeResolver;
import pl.lucki.furniture_api.domain.cabinet.AloneCabinetFacade;
import pl.lucki.furniture_api.domain.cabinet.AloneStandingCabinetService;
import pl.lucki.furniture_api.domain.component.ComponentService;
import pl.lucki.furniture_api.domain.component.hinge.HingeCalculator;
import pl.lucki.furniture_api.domain.component.lift.LiftMechanismResolver;
import pl.lucki.furniture_api.domain.component.lift.LiftMechanismStrategy;
import pl.lucki.furniture_api.domain.job.JobService;
import pl.lucki.furniture_api.domain.job.cutting.CuttingCalculationResult;
import pl.lucki.furniture_api.domain.job.cutting.CuttingSettings;
import pl.lucki.furniture_api.domain.job.cutting.OptimalCuttingCalculator;
import pl.lucki.furniture_api.domain.pricing.dto.PriceEntryDto;
import pl.lucki.furniture_api.domain.pricing.key.BoardPriceKey;
import pl.lucki.furniture_api.domain.pricing.key.ComponentPriceKey;
import pl.lucki.furniture_api.domain.pricing.key.JobPriceKey;
import pl.lucki.furniture_api.domain.validation.DimensionValidator;
import pl.lucki.furniture_api.infrastructure.exception.GeneralRestExceptionHandler;
import pl.lucki.furniture_api.infrastructure.security.CurrentUserProvider;
import pl.lucki.furniture_api.infrastructure.service.component.ComponentCatalogService;
import pl.lucki.furniture_api.infrastructure.service.config.DomainConfigService;
import pl.lucki.furniture_api.infrastructure.service.config.SheetConfigProvider;
import pl.lucki.furniture_api.infrastructure.service.job.JobCatalogService;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogFacade;
import pl.lucki.furniture_api.infrastructure.service.translation.TranslationService;
import pl.lucki.furniture_api.kitchen.api.KitchenController;
import pl.lucki.furniture_api.kitchen.api.dto.response.UserSettingsResponse;
import pl.lucki.furniture_api.kitchen.domain.KitchenService;
import pl.lucki.furniture_api.kitchen.domain.project.ProjectCabinetCalculator;
import pl.lucki.furniture_api.kitchen.domain.countertop.CornerCountertopCalculationService;
import pl.lucki.furniture_api.kitchen.domain.countertop.CountertopCalculationService;
import pl.lucki.furniture_api.kitchen.domain.filler.EnclosureCalculationService;
import pl.lucki.furniture_api.kitchen.domain.filler.FillerPanelCalculationService;
import pl.lucki.furniture_api.kitchen.domain.filler.UpperFillerCalculationService;
import pl.lucki.furniture_api.kitchen.domain.layout.CabinetPositionCalculator;
import pl.lucki.furniture_api.kitchen.domain.layout.KitchenLayoutCalculator;
import pl.lucki.furniture_api.kitchen.domain.plinth.PlinthCalculationService;
import pl.lucki.furniture_api.kitchen.domain.project.IslandApplianceWarningService;
import pl.lucki.furniture_api.kitchen.domain.project.IslandClearanceValidator;
import pl.lucki.furniture_api.kitchen.domain.project.KitchenProjectManagementService;
import pl.lucki.furniture_api.kitchen.domain.project.KitchenProjectService;
import pl.lucki.furniture_api.kitchen.domain.project.PlacementValidator;
import pl.lucki.furniture_api.kitchen.domain.project.ProjectOfferPdfArchiveService;
import pl.lucki.furniture_api.kitchen.domain.project.ProjectPricingService;
import pl.lucki.furniture_api.kitchen.domain.project.WallConnectionValidator;
import pl.lucki.furniture_api.kitchen.domain.project.corner.CornerFootprintFactory;
import pl.lucki.furniture_api.kitchen.domain.project.corner.CornerIssueDetector;
import pl.lucki.furniture_api.kitchen.domain.project.corner.CornerOwnershipResolver;
import pl.lucki.furniture_api.kitchen.domain.project.corner.CornerRunTrimResolver;
import pl.lucki.furniture_api.kitchen.domain.project.corner.CrossWallPlacementValidator;
import pl.lucki.furniture_api.kitchen.domain.project.corner.WallTopologyResolver;
import pl.lucki.furniture_api.kitchen.domain.user.UserDimensionSettings;
import pl.lucki.furniture_api.kitchen.domain.user.UserSettingsService;
import java.util.Map;
import pl.lucki.furniture_api.domain.board.util.BoardWeightCalculator;
import pl.lucki.furniture_api.domain.material.MaterialService;

final class KitchenContractTestSupport {

    private static final boolean UPDATE_FIXTURES = Boolean.getBoolean("contract.updateFixtures");

    private final ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();
    private final MockMvc mockMvc;
    private final KitchenProjectService kitchenProjectService;
    private final ProjectCabinetCalculator projectCabinetCalculator;

    KitchenContractTestSupport() {
        LocaleContextHolder.resetLocaleContext();

        PriceCatalogFacade priceCatalogFacade = mock(PriceCatalogFacade.class);
        stubPrices(priceCatalogFacade);

        ComponentCatalogService componentCatalogService = mock(ComponentCatalogService.class);
        when(componentCatalogService.getVariant(anyString(), anyString())).thenReturn(Optional.empty());

        JobCatalogService jobCatalogService = mock(JobCatalogService.class);
        when(jobCatalogService.getVariant(anyString(), anyString())).thenReturn(Optional.empty());

        UserSettingsService userSettingsService = mock(UserSettingsService.class);
        when(userSettingsService.getSettings()).thenReturn(defaultUserSettings());
        when(userSettingsService.getDimensionSettings()).thenReturn(UserDimensionSettings.defaults());

        SheetConfigProvider sheetConfigProvider = mock(SheetConfigProvider.class);
        when(sheetConfigProvider.getMmInMeter()).thenReturn(1000);
        when(sheetConfigProvider.getCuttingThicknessThreshold()).thenReturn(20);
        when(sheetConfigProvider.getMaxSheetLength()).thenReturn(2800);
        when(sheetConfigProvider.getMaxSheetWidth()).thenReturn(2070);

        OptimalCuttingCalculator optimalCuttingCalculator = mock(OptimalCuttingCalculator.class);
        when(optimalCuttingCalculator.calculate(anySetOfBoards())).thenReturn(CuttingCalculationResult.empty());
        when(optimalCuttingCalculator.calculate(anySetOfBoards(), any(CuttingSettings.class)))
                .thenReturn(CuttingCalculationResult.empty());

        DrawerCalcFactory drawerCalcFactory = drawerCalcFactory();
        TranslationService translationService = mock(TranslationService.class);
        when(translationService.translate(anyString(), anyString()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        HingeCalculator hingeCalculator = seedHingeCalculator();

        LiftMechanismResolver liftMechanismResolver = mock(LiftMechanismResolver.class);
        LiftMechanismStrategy liftMechanismStrategy = mock(LiftMechanismStrategy.class);
        when(liftMechanismStrategy.requiresClassicHinges()).thenReturn(false);
        when(liftMechanismStrategy.calculateLift(any())).thenReturn(List.of());
        when(liftMechanismResolver.resolve(any())).thenReturn(liftMechanismStrategy);

        BoardMergeService boardMergeService = new BoardMergeService();
        BoardPricingService boardPricingService = new BoardPricingService();
        CabinetCalculationProfileResolver profileResolver = new CabinetCalculationProfileResolver();
        CabinetRequestValidator cabinetRequestValidator = new CabinetRequestValidator(profileResolver);
        BoardService boardService = new BoardService(
                structureCalculator(componentCatalogService, drawerCalcFactory),
                boardPricingService,
                boardMergeService,
                cabinetRequestValidator,
                drawerCalcFactory,
                componentCatalogService,
                new VeneerEdgeResolver(),
                translationService,
                profileResolver);

        ComponentService componentService =
                new ComponentService(
                        hingeCalculator,
                        liftMechanismResolver,
                        componentCatalogService,
                        profileResolver,
                        new HingeModelResolver());
        JobService jobService = new JobService(
                optimalCuttingCalculator,
                sheetConfigProvider,
                jobCatalogService,
                profileResolver);
        AloneStandingCabinetService aloneStandingCabinetService = new AloneStandingCabinetService(
                priceCatalogFacade,
                boardService,
                boardMergeService,
                boardPricingService,
                componentService,
                jobService,
                optimalCuttingCalculator,
                cabinetRequestValidator,
                userSettingsService);

        KitchenService kitchenService = new KitchenService(
                new AloneCabinetFacade(aloneStandingCabinetService),
                new KitchenLayoutCalculator(),
                new DimensionValidator(sheetConfigProvider));

        this.projectCabinetCalculator = new ProjectCabinetCalculator(kitchenService, userSettingsService);
        this.kitchenProjectService = new KitchenProjectService(
                new PlacementValidator(),
                kitchenService,
                new CountertopCalculationService(priceCatalogFacade, new CabinetPositionCalculator()),
                new PlinthCalculationService(priceCatalogFacade),
                new FillerPanelCalculationService(priceCatalogFacade),
                new EnclosureCalculationService(priceCatalogFacade),
                new UpperFillerCalculationService(priceCatalogFacade),
                userSettingsService,
                boardMergeService,
                optimalCuttingCalculator,
                jobService,
                priceCatalogFacade,
                new WallConnectionValidator(),
                new CornerCountertopCalculationService(priceCatalogFacade),
                new IslandApplianceWarningService(),
                new IslandClearanceValidator(),
                new CrossWallPlacementValidator(
                        new WallTopologyResolver(),
                        new CornerIssueDetector(new CornerFootprintFactory(), new CornerOwnershipResolver())),
                new CornerRunTrimResolver(new CornerFootprintFactory(), new CornerOwnershipResolver()));

        KitchenController controller = new KitchenController(
                kitchenService,
                kitchenProjectService,
                mock(KitchenProjectManagementService.class),
                mock(ProjectPricingService.class),
                mock(ProjectOfferPdfArchiveService.class),
                mock(CurrentUserProvider.class));

        this.mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GeneralRestExceptionHandler())
                .build();
    }

    MockMvc mockMvc() {
        return mockMvc;
    }

    /** Kalkulacja szafki z kontraktu projektu złożona jak w kontraktach (presety, przeliczenie listy). */
    ProjectCabinetCalculator projectCabinetCalculator() {
        return projectCabinetCalculator;
    }

    /** Serwis kalkulacji projektu złożony jak w kontraktach — do testów domeny na danych kontraktowych. */
    KitchenProjectService projectService() {
        return kitchenProjectService;
    }

    String readFixture(String fixturePath) {
        try (InputStream input = getClass().getClassLoader().getResourceAsStream(fixturePath)) {
            if (input == null) {
                throw new IllegalArgumentException("Fixture not found: " + fixturePath);
            }
            return new String(input.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    void assertResponseMatchesFixture(String expectedFixturePath, String actualJson) throws IOException {
        assertDecodedAsUtf8(actualJson);
        JsonNode actual = objectMapper.readTree(actualJson);
        if (UPDATE_FIXTURES) {
            writeFixture(expectedFixturePath, pretty(actual) + System.lineSeparator());
        }

        JsonNode expected = objectMapper.readTree(readExpectedFixture(expectedFixturePath));

        assertThat(actual)
                .withFailMessage(() -> "Response does not match fixture: " + expectedFixturePath
                        + System.lineSeparator()
                        + "Actual response:"
                        + System.lineSeparator()
                        + pretty(actual))
                .isEqualTo(expected);
    }

    void assertErrorResponseMatchesFixture(String expectedFixturePath, String actualJson) throws IOException {
        assertDecodedAsUtf8(actualJson);
        JsonNode actual = withoutVolatileErrorFields(objectMapper.readTree(actualJson));
        if (UPDATE_FIXTURES) {
            writeFixture(expectedFixturePath, pretty(actual) + System.lineSeparator());
        }

        JsonNode expected = objectMapper.readTree(readExpectedFixture(expectedFixturePath));

        assertThat(actual)
                .withFailMessage(() -> "Error response does not match fixture: " + expectedFixturePath
                        + System.lineSeparator()
                        + "Actual response:"
                        + System.lineSeparator()
                        + pretty(actual))
                .isEqualTo(expected);
    }

    /**
     * Odpowiedź JSON jest w UTF-8, ale bez {@code charset} w nagłówku, więc {@code getContentAsString()} bez
     * argumentu dekoduje ją jako ISO-8859-1 („ł” → „Å” + znak C1). Strażnik nie pozwala porównać ani zapisać
     * w fixture tak zdekodowanej odpowiedzi.
     */
    private static void assertDecodedAsUtf8(String actualJson) {
        assertThat(actualJson)
                .withFailMessage("Response contains C1 control characters; decode it with "
                        + "getContentAsString(StandardCharsets.UTF_8)")
                .doesNotContainPattern("[\\u0080-\\u009F]");
    }

    private static void writeFixture(String fixturePath, String content) throws IOException {
        Path path = sourceFixturePath(fixturePath);
        Files.createDirectories(path.getParent());
        Files.writeString(path, content, StandardCharsets.UTF_8);
    }

    private String readExpectedFixture(String fixturePath) throws IOException {
        if (UPDATE_FIXTURES) {
            return Files.readString(sourceFixturePath(fixturePath), StandardCharsets.UTF_8);
        }
        return readFixture(fixturePath);
    }

    private static Path sourceFixturePath(String fixturePath) {
        return Path.of("src", "test", "resources").resolve(fixturePath);
    }

    private JsonNode withoutVolatileErrorFields(JsonNode node) {
        if (!node.isObject()) {
            return node;
        }

        ObjectNode copy = ((ObjectNode) node).deepCopy();
        copy.remove("errorId");
        copy.remove("timestamp");
        return copy;
    }

    private static CabinetStructureCalculator structureCalculator(
            ComponentCatalogService componentCatalogService,
            DrawerCalcFactory drawerCalcFactory) {
        return new CabinetStructureCalculator(
                new SideCalculator(),
                new WreathCalculator(),
                new ShelfCalculator(componentCatalogService),
                new SegmentCalculator(componentCatalogService),
                new BackPanelCalculator(),
                new CornerPanelCalculator(),
                new HoodScreenCalculator(),
                new CargoStripCalculator(),
                new PantryPassagePlinthCalculator(),
                new OvenTrayCalculator(drawerCalcFactory),
                new OvenApronCalculator(),
                new BlindCornerFillerCalculator());
    }

    private static UserSettingsResponse defaultUserSettings() {
        return UserSettingsResponse.builder()
                .defaultPlinthHeightMm(100)
                .defaultCountertopThicknessMm(38)
                .defaultUpperFillerHeightMm(0)
                .defaultDistanceFromWallMm(560)
                .defaultPlinthSetbackMm(40)
                .defaultFillerWidthMm(50)
                .defaultFrontGapMm(3)
                .defaultSupportHeightReductionMm(50)
                .wasteChipboardEnabled(false)
                .wasteHdfEnabled(false)
                .wasteMdfEnabled(false)
                .grainContinuityEnabled(false)
                .defaultSheetSizeMode("FULL")
                .build();
    }

    private static void stubPrices(PriceCatalogFacade priceCatalogFacade) {
        when(priceCatalogFacade.getPrice(any(BoardPriceKey.class)))
                .thenReturn(Optional.of(price("100.00", "m2")));
        when(priceCatalogFacade.getPrice(any(ComponentPriceKey.class)))
                .thenReturn(Optional.of(price("10.00", "pcs")));
        when(priceCatalogFacade.getPrice(any(JobPriceKey.class)))
                .thenReturn(Optional.of(price("5.00", "m")));
        when(priceCatalogFacade.getPriceByName(anyString()))
                .thenReturn(Optional.of(price("25.00", "contract")));
    }

    private static PriceEntryDto price(String value, String unit) {
        return PriceEntryDto.builder()
                .price(new BigDecimal(value))
                .unit(unit)
                .currency("PLN")
                .build();
    }

    /**
     * Liczba zawiasów z progów i gęstości materiałów takich jak w seedzie bazy ({@code 09-insert-data.sql},
     * changeset 57): kontrakty wysokich drzwi (słupki, lodówki) sprawdzają wtedy prawdziwą liczbę zawiasów, a nie
     * stałą.
     */
    private static HingeCalculator seedHingeCalculator() {
        DomainConfigService domainConfigService = mock(DomainConfigService.class);
        when(domainConfigService.getHingeThresholds()).thenReturn(List.of(
                new DomainConfigService.HingeThresholdDto(900, new BigDecimal("6.00"), 2),
                new DomainConfigService.HingeThresholdDto(1500, new BigDecimal("12.00"), 3),
                new DomainConfigService.HingeThresholdDto(2000, new BigDecimal("17.00"), 4),
                new DomainConfigService.HingeThresholdDto(2500, new BigDecimal("22.00"), 5),
                new DomainConfigService.HingeThresholdDto(2600, new BigDecimal("30.00"), 6)));
        Map<String, BigDecimal> densities = Map.of(
                "CHIPBOARD", new BigDecimal("0.7000"),
                "MDF", new BigDecimal("0.9000"),
                "HDF", new BigDecimal("0.8000"),
                "PLYWOOD", new BigDecimal("0.4500"));
        MaterialService materialService = mock(MaterialService.class);
        when(materialService.getBoardVariantDensity(anyString()))
                .thenAnswer(invocation -> densities.get(invocation.<String>getArgument(0)));
        return new HingeCalculator(domainConfigService, new BoardWeightCalculator(materialService));
    }

    private static DrawerCalcFactory drawerCalcFactory() {
        DomainConfigService domainConfigService = mock(DomainConfigService.class);

        NavigableMap<Integer, Integer> slideLengthMap = slideLengthMap();
        when(domainConfigService.getSlideLengthMap("ANTARO")).thenReturn(slideLengthMap);
        when(domainConfigService.getDrawerSystem("ANTARO"))
                .thenReturn(Optional.of(
                        new DomainConfigService.DrawerSystemDto("ANTARO", 16, 270, slideLengthMap)));

        when(domainConfigService.getSlideLengthMap("SEVROLL_BALL")).thenReturn(slideLengthMap);
        when(domainConfigService.getDrawerSystem("SEVROLL_BALL"))
                .thenReturn(Optional.of(
                        new DomainConfigService.DrawerSystemDto("SEVROLL_BALL", 18, 270, slideLengthMap)));

        return new DrawerCalcFactory(domainConfigService);
    }

    private static NavigableMap<Integer, Integer> slideLengthMap() {
        TreeMap<Integer, Integer> slide = new TreeMap<>();
        slide.put(300, 270);
        slide.put(350, 300);
        slide.put(400, 350);
        slide.put(450, 400);
        slide.put(500, 450);
        slide.put(550, 500);
        slide.put(600, 550);
        slide.put(650, 600);
        slide.put(Integer.MAX_VALUE, 650);
        return Collections.unmodifiableNavigableMap(slide);
    }

    @SuppressWarnings("unchecked")
    private static Set<BoardDto> anySetOfBoards() {
        return any(Set.class);
    }

    private String pretty(JsonNode node) {
        try {
            return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(node);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
