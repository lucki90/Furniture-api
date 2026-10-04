package pl.lucki.furniture_api.infrastructure.database.migration;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import org.junit.jupiter.api.Test;

public class LiquibaseSeedSanityTest {

    @Test
    public void shouldSeedAventosCatalogVariantsTranslationsAndPrices() throws Exception {
        LiquibaseMigrationTestSupport.withMigratedDatabase("liquibase_seed_sanity", connection -> {
            assertThat(queryForLong(
                    connection,
                    "SELECT COUNT(*) FROM component_variant WHERE model_code IN ("
                            + "'22K2300','22K2500','22K2700','22K2900',"
                            + "'20K2B00.06','20K2B00T06','20K2C00.06','20K2C00T06','20K2E00.06','20K2E00T06',"
                            + "'20K2B00.06_SINGLE','20K2B00T06_SINGLE','20K2C00.06_SINGLE',"
                            + "'20K2C00T06_SINGLE','20K2E00.06_SINGLE','20K2E00T06_SINGLE',"
                            + "'22F2201','22F2501','22F2801','22F3201','22F3501','22F3901',"
                            + "'22F2201_SINGLE','22F2501_SINGLE','22F2801_SINGLE',"
                            + "'BLUM_CLIP_TOP_120','BLUM_CENTER_FINGER_SAFETY')"))
                    .isEqualTo(27L);

            assertThat(queryForLong(
                    connection,
                    "SELECT COUNT(*) FROM component_variant cv "
                            + "JOIN component c ON c.id = cv.component_id "
                            + "WHERE c.code = 'LIFT' AND cv.model_code IN ("
                            + "'22K2300','22K2500','22K2700','22K2900',"
                            + "'20K2B00.06','20K2B00T06','20K2C00.06','20K2C00T06','20K2E00.06','20K2E00T06',"
                            + "'20K2B00.06_SINGLE','20K2B00T06_SINGLE','20K2C00.06_SINGLE',"
                            + "'20K2C00T06_SINGLE','20K2E00.06_SINGLE','20K2E00T06_SINGLE',"
                            + "'22F2201','22F2501','22F2801','22F3201','22F3501','22F3901',"
                            + "'22F2201_SINGLE','22F2501_SINGLE','22F2801_SINGLE')"))
                    .isEqualTo(25L);

            assertThat(queryForLong(
                    connection,
                    "SELECT COUNT(*) FROM component_variant cv "
                            + "JOIN component c ON c.id = cv.component_id "
                            + "WHERE c.code = 'HINGE' AND cv.model_code IN ("
                            + "'BLUM_CLIP_TOP_120','BLUM_CENTER_FINGER_SAFETY')"))
                    .isEqualTo(2L);

            assertThat(queryForLong(
                    connection,
                    "SELECT COUNT(*) FROM translation WHERE translation_key IN ("
                            + "'LIFT_TYPE.AVENTOS_HK_TOP_22K2300',"
                            + "'LIFT_TYPE.AVENTOS_HK_TOP_22K2500',"
                            + "'LIFT_TYPE.AVENTOS_HK_TOP_22K2700',"
                            + "'LIFT_TYPE.AVENTOS_HK_TOP_22K2900',"
                            + "'LIFT_TYPE.AVENTOS_HK_S_20K2B00_06',"
                            + "'LIFT_TYPE.AVENTOS_HK_S_20K2B00T06',"
                            + "'LIFT_TYPE.AVENTOS_HK_S_20K2C00_06',"
                            + "'LIFT_TYPE.AVENTOS_HK_S_20K2C00T06',"
                            + "'LIFT_TYPE.AVENTOS_HK_S_20K2E00_06',"
                            + "'LIFT_TYPE.AVENTOS_HK_S_20K2E00T06',"
                            + "'LIFT_TYPE.AVENTOS_HK_S_20K2B00_06_SINGLE',"
                            + "'LIFT_TYPE.AVENTOS_HK_S_20K2B00T06_SINGLE',"
                            + "'LIFT_TYPE.AVENTOS_HK_S_20K2C00_06_SINGLE',"
                            + "'LIFT_TYPE.AVENTOS_HK_S_20K2C00T06_SINGLE',"
                            + "'LIFT_TYPE.AVENTOS_HK_S_20K2E00_06_SINGLE',"
                            + "'LIFT_TYPE.AVENTOS_HK_S_20K2E00T06_SINGLE',"
                            + "'LIFT_TYPE.AVENTOS_HF_TOP_22F2201',"
                            + "'LIFT_TYPE.AVENTOS_HF_TOP_22F2501',"
                            + "'LIFT_TYPE.AVENTOS_HF_TOP_22F2801',"
                            + "'LIFT_TYPE.AVENTOS_HF_TOP_22F2201_SINGLE',"
                            + "'LIFT_TYPE.AVENTOS_HF_TOP_22F2501_SINGLE',"
                            + "'LIFT_TYPE.AVENTOS_HF_TOP_22F2801_SINGLE',"
                            + "'LIFT_TYPE.AVENTOS_HF_TOP_ARM_22F3201',"
                            + "'LIFT_TYPE.AVENTOS_HF_TOP_ARM_22F3501',"
                            + "'LIFT_TYPE.AVENTOS_HF_TOP_ARM_22F3901',"
                            + "'HINGE_TYPE.BLUM_CLIP_TOP_120',"
                            + "'HINGE_TYPE.BLUM_CENTER_FINGER_SAFETY')"))
                    .isEqualTo(54L);

            // Słownik wyboru rodziny mechanizmu podnośnika klapy (LIFT_MECHANISM_TYPE): 4 kody x PL/EN = 8.
            assertThat(queryForLong(
                    connection,
                    "SELECT COUNT(*) FROM translation WHERE translation_key IN ("
                            + "'LIFT_MECHANISM_TYPE.GAS_GTV',"
                            + "'LIFT_MECHANISM_TYPE.AVENTOS_HK_TOP',"
                            + "'LIFT_MECHANISM_TYPE.AVENTOS_HK_S',"
                            + "'LIFT_MECHANISM_TYPE.AVENTOS_HF_TOP')"))
                    .isEqualTo(8L);

            // Ceny katalogu Aventos są już realne (orientacyjne, 2026-06-12): żaden wpis nie może zostać na 0.00.
            assertThat(queryForLong(
                    connection,
                    "SELECT COUNT(*) FROM price_entry WHERE id BETWEEN 300 AND 326 AND current_price > 0.00"))
                    .isEqualTo(27L);

            assertThat(queryForLong(
                    connection,
                    "SELECT COUNT(*) FROM material_preset WHERE code IN ("
                            + "'WHITE_STANDARD','BLACK_CONTRAST','WHITE_LACQUER_PREMIUM')"))
                    .isEqualTo(3L);

            assertThat(queryForLong(
                    connection,
                    "SELECT COUNT(*) FROM material_preset WHERE code = 'WHITE_STANDARD' AND is_default = true"))
                    .isEqualTo(1L);

            assertThat(queryForLong(
                    connection,
                    "SELECT COUNT(*) FROM translation WHERE translation_key IN ("
                            + "'MATERIAL_PRESET.WHITE_STANDARD',"
                            + "'MATERIAL_PRESET.BLACK_CONTRAST',"
                            + "'MATERIAL_PRESET.WHITE_LACQUER_PREMIUM')"))
                    .isEqualTo(6L);

            assertThat(queryForLong(
                    connection,
                    "SELECT COUNT(*) FROM board_variant bv "
                            + "JOIN material m ON m.id = bv.material_id "
                            + "WHERE m.code = 'MDF' AND bv.thickness_mm = 18 "
                            + "AND bv.color_code IN ('WHITE','BLACK','RED') AND bv.is_varnished = true"))
                    .isGreaterThanOrEqualTo(3L);

            assertThat(queryForDecimal(
                    connection,
                    "SELECT value_decimal FROM sheet_config WHERE config_key = 'CUTTING_LENGTH_FACTOR'"))
                    .isEqualByComparingTo("1.0");

            assertThat(queryForLong(
                    connection,
                    "SELECT COUNT(*) FROM component_variant cv "
                            + "JOIN component c ON c.id = cv.component_id "
                            + "WHERE c.code = 'HINGE' "
                            + "AND cv.model_code = 'BLUM_CLIP_TOP_BLUMOTION_110_INSET_SET' "
                            + "AND cv.price_entry_id = 330"))
                    .isEqualTo(1L);

            // Cena jest sprawdzana przez klucz obcy wariantu, a nie po stałym identyfikatorze wpisu cenowego.
            // Dzięki temu wskazanie zestawu zawiasu na cudzy wpis (np. preset płyty MDF za 120,00 PLN/m²)
            // wywróci test zamiast po cichu zawyżyć wycenę.
            assertThat(queryForDecimal(
                    connection,
                    "SELECT pe.current_price FROM price_entry pe "
                            + "JOIN component_variant cv ON cv.price_entry_id = pe.id "
                            + "WHERE cv.model_code = 'BLUM_CLIP_TOP_BLUMOTION_110_INSET_SET'"))
                    .isEqualByComparingTo("15.05");

            assertThat(queryForString(
                    connection,
                    "SELECT pe.unit FROM price_entry pe "
                            + "JOIN component_variant cv ON cv.price_entry_id = pe.id "
                            + "WHERE cv.model_code = 'BLUM_CLIP_TOP_BLUMOTION_110_INSET_SET'"))
                    .isEqualTo("GENERAL.UNIT_PIECE");

            assertThat(queryForLong(
                    connection,
                    "SELECT COUNT(*) FROM job_variant inset_variant "
                            + "JOIN job_variant overlay_variant ON overlay_variant.variant_code = 'HINGE_MILLING' "
                            + "WHERE inset_variant.variant_code = 'HINGE_MILLING_INSET' "
                            + "AND inset_variant.price_entry_id = overlay_variant.price_entry_id"))
                    .isEqualTo(1L);

            assertThat(queryForLong(
                    connection,
                    "SELECT COUNT(*) FROM translation WHERE translation_key IN ("
                            + "'HINGE_TYPE.BLUM_CLIP_TOP_BLUMOTION_110_INSET_SET',"
                            + "'MILLING_TYPE.HINGE_MILLING_INSET',"
                            + "'FRONT_MOUNTING_TYPE.OVERLAY',"
                            + "'FRONT_MOUNTING_TYPE.INSET')"))
                    .isEqualTo(8L);

            assertThat(queryForString(
                    connection,
                    "SELECT value FROM translation "
                            + "WHERE translation_key = 'ex.cabinet.front.mounting.carcass.unsupported' "
                            + "AND lang = 'EN'"))
                    .isEqualTo("Inset mounting is not supported for this carcass profile.");

            assertThat(queryForString(
                    connection,
                    "SELECT value FROM translation "
                            + "WHERE translation_key = 'ex.cabinet.front.mounting.lift.unsupported' "
                            + "AND lang = 'EN'"))
                    .isEqualTo("This lift mechanism requires dedicated inset mounting blocks that are not part of the BOM.");

            assertThat(queryForLong(
                    connection,
                    "SELECT COUNT(*) FROM translation WHERE translation_key IN ("
                            + "'ex.cabinets.overlap.cross.wall',"
                            + "'ex.corner.cabinet.duplicate',"
                            + "'warning.corner.cabinet.not.at.corner',"
                            + "'warning.corner.blind.part.too.short',"
                            + "'warning.corner.blind.uncovered',"
                            + "'warning.corner.front.blocked',"
                            + "'warning.corner.clearance.too.small',"
                            + "'warning.corner.handedness.mismatch',"
                            + "'ex.wall.connection.index.negative',"
                            + "'ex.wall.connection.type.required',"
                            + "'ex.wall.connection.index.out.of.range',"
                            + "'ex.wall.connection.self.loop',"
                            + "'ex.wall.connection.duplicate',"
                            + "'ex.wall.connection.incompatible.types',"
                            + "'ex.wall.connection.too.many',"
                            + "'ex.wall.connection.wall.reused')"))
                    .isEqualTo(32L);

            assertThat(queryForString(
                    connection,
                    "SELECT value FROM translation "
                            + "WHERE translation_key = 'ex.cabinets.overlap.cross.wall' AND lang = 'PL'"))
                    .isEqualTo("Szafka {{cabinetId1}} ({{wallType1}}) koliduje w narożniku z szafką "
                            + "{{cabinetId2}} ({{wallType2}}).");

            // Ceny połączeń blatów (changeset 51): po jednym aktywnym wpisie z ceną > 0 na nazwę.
            assertThat(queryForLong(
                    connection,
                    "SELECT COUNT(*) FROM price_entry WHERE current_price > 0.00 AND name IN ("
                            + "'countertop.joint.lyzwa.per_joint',"
                            + "'countertop.joint.miter_45.per_joint',"
                            + "'countertop.strip.corner.pcs',"
                            + "'countertop.strip.straight.pcs',"
                            + "'countertop.join_bolt.pcs')"))
                    .isEqualTo(5L);

            // Ostrzeżenia połączeń blatów (changeset 52): 2 kody x PL/EN.
            assertThat(queryForLong(
                    connection,
                    "SELECT COUNT(*) FROM translation WHERE translation_key IN ("
                            + "'warning.countertop.joint.material.mismatch',"
                            + "'warning.countertop.joint.depth.mismatch')"))
                    .isEqualTo(4L);

            // Ciężkie wysokie drzwi (changeset 57): drzwi 2394 mm / 24,4 kg mieszczą się w progu 6 zawiasów.
            assertThat(queryForLong(
                    connection,
                    "SELECT hinge_count FROM hinge_threshold WHERE is_active AND max_height_mm >= 2394 "
                            + "AND max_weight_kg >= 24.4 ORDER BY sort_order LIMIT 1"))
                    .isEqualTo(6L);

            // Wnęki AGD w słupku (changeset 58): 3 kody x PL/EN.
            assertThat(queryForLong(
                    connection,
                    "SELECT COUNT(*) FROM translation WHERE translation_key IN ("
                            + "'ex.segment.appliance.niche.too.low',"
                            + "'ex.segment.appliance.niche.too.narrow',"
                            + "'ex.segment.door.too.wide')"))
                    .isEqualTo(6L);

            // Zmywarka w słupku (changeset 59): 2 kody i nazwa płyty x PL/EN.
            assertThat(queryForLong(
                    connection,
                    "SELECT COUNT(*) FROM translation WHERE translation_key IN ("
                            + "'ex.segment.appliance.niche.too.high',"
                            + "'ex.segment.appliance.niche.too.wide',"
                            + "'BOARD_NAME.DISHWASHER_FRONT')"))
                    .isEqualTo(6L);

            // Klapa w słupku (changeset 60): 2 kody x PL/EN.
            assertThat(queryForLong(
                    connection,
                    "SELECT COUNT(*) FROM translation WHERE translation_key IN ("
                            + "'ex.segment.lift.not.top',"
                            + "'ex.segment.lift.mechanism.unsupported')"))
                    .isEqualTo(4L);

            // Historia projektu (changeset 63): tabele zdarzeń i wersji, 6 typów zdarzeń i 16 pól x PL/EN.
            assertThat(queryForLong(connection,
                    "SELECT COUNT(*) FROM information_schema.tables WHERE table_name IN "
                            + "('kitchen_project_event', 'kitchen_project_snapshot')"))
                    .isEqualTo(2L);
            assertThat(queryForLong(connection,
                    "SELECT COUNT(*) FROM translation WHERE translation_key LIKE 'PROJECT_EVENT.%' "
                            + "OR translation_key LIKE 'PROJECT_FIELD.%'"))
                    .isEqualTo(44L);

            // Presety szafek (changeset 64): 3 wbudowane użytkownika systemowego z tłumaczeniami PL/EN.
            assertThat(queryForLong(connection,
                    "SELECT COUNT(*) FROM cabinet_preset WHERE owner_id = 1 AND translation_key IS NOT NULL"))
                    .isEqualTo(3L);
            assertThat(queryForLong(connection,
                    "SELECT COUNT(*) FROM translation t JOIN cabinet_preset p ON p.translation_key = t.translation_key"))
                    .isEqualTo(6L);

            // Klapa opadająca (changeset 62): macierz GTV_DOWN jak GTV, 7 siłowników odwróconych z ceną,
            // tłumaczenia modeli i kodu błędu.
            assertThat(queryForLong(connection, "SELECT COUNT(*) FROM gas_lift_matrix WHERE lift_type = 'GTV_DOWN'"))
                    .isEqualTo(queryForLong(connection,
                            "SELECT COUNT(*) FROM gas_lift_matrix WHERE lift_type = 'GTV'"))
                    .isPositive();
            assertThat(queryForLong(
                    connection,
                    "SELECT COUNT(*) FROM component_variant cv JOIN price_entry pe ON pe.id = cv.price_entry_id "
                            + "WHERE cv.model_code LIKE 'GTV_DOWN_%' AND pe.current_price > 0"))
                    .isEqualTo(7L);
            assertThat(queryForLong(
                    connection,
                    "SELECT COUNT(*) FROM translation WHERE translation_key LIKE 'LIFT_TYPE.GTV_DOWN_%' "
                            + "OR translation_key = 'ex.front.type.downwards.segment.only'"))
                    .isEqualTo(16L);

            // Komunikaty wnęk AGD bez surowych kodów (changeset 61): żaden z 4 kodów x PL/EN nie pokazuje typu.
            assertThat(queryForLong(
                    connection,
                    "SELECT COUNT(*) FROM translation WHERE translation_key LIKE 'ex.segment.appliance.niche.%' "
                            + "AND value NOT LIKE '%{{segmentType}}%' AND value NOT LIKE '%{{applianceType}}%'"))
                    .isEqualTo(8L);
        });
    }

    @Test
    public void shouldAdvanceExplicitIdSequencesBeyondSeededCatalogRecords() throws Exception {
        LiquibaseMigrationTestSupport.withMigratedDatabase("liquibase_sequence_sanity", connection -> {
            long nextPriceEntryId = queryForLong(connection, "SELECT nextval('price_entry_id_seq')");
            long maxPriceEntryId = queryForLong(connection, "SELECT MAX(id) FROM price_entry");
            assertThat(nextPriceEntryId).isGreaterThan(maxPriceEntryId);

            long nextComponentVariantId =
                    queryForLong(connection, "SELECT nextval('component_variant_id_seq')");
            long maxComponentVariantId = queryForLong(connection, "SELECT MAX(id) FROM component_variant");
            assertThat(nextComponentVariantId).isGreaterThan(maxComponentVariantId);
        });
    }

    private long queryForLong(Connection connection, String sql) throws SQLException {
        try (Statement statement = connection.createStatement();
                ResultSet resultSet = statement.executeQuery(sql)) {
            resultSet.next();
            return resultSet.getLong(1);
        }
    }

    private BigDecimal queryForDecimal(Connection connection, String sql) throws SQLException {
        try (Statement statement = connection.createStatement();
                ResultSet resultSet = statement.executeQuery(sql)) {
            resultSet.next();
            return resultSet.getBigDecimal(1);
        }
    }

    private String queryForString(Connection connection, String sql) throws SQLException {
        try (Statement statement = connection.createStatement();
                ResultSet resultSet = statement.executeQuery(sql)) {
            resultSet.next();
            return resultSet.getString(1);
        }
    }
}
