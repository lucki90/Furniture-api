package pl.lucki.furniture_api.domain.cabinet;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.domain.board.exception.BoardServiceException;
import pl.lucki.furniture_api.domain.board.front.FrontTypeEnum;

class CabinetCalculationProfileResolverTest {

    private final CabinetCalculationProfileResolver resolver = new CabinetCalculationProfileResolver();

    @Test
    void shouldDefaultMissingFrontMountingTypeToOverlay() {
        CabinetRequest request = request(CabinetTypeEnum.STANDARD, null);

        ResolvedCabinetProfile result = resolver.resolve(request);

        assertThat(result.carcassType()).isEqualTo(CabinetTypeEnum.STANDARD);
        assertThat(result.frontMountingType()).isEqualTo(FrontMountingTypeEnum.OVERLAY);
        assertThat(result.legacyAliasUsed()).isFalse();
    }

    @Test
    void shouldResolveStandardInsetProfile() {
        CabinetRequest request = request(CabinetTypeEnum.STANDARD, FrontMountingTypeEnum.INSET);

        ResolvedCabinetProfile result = resolver.resolve(request);

        assertThat(result.carcassType()).isEqualTo(CabinetTypeEnum.STANDARD);
        assertThat(result.frontMountingType()).isEqualTo(FrontMountingTypeEnum.INSET);
        assertThat(result.legacyAliasUsed()).isFalse();
    }

    @Test
    void shouldMapLegacyInternalToStandardInset() {
        CabinetRequest request = request(CabinetTypeEnum.INTERNAL, null);

        ResolvedCabinetProfile result = resolver.resolve(request);

        assertThat(result.carcassType()).isEqualTo(CabinetTypeEnum.STANDARD);
        assertThat(result.frontMountingType()).isEqualTo(FrontMountingTypeEnum.INSET);
        assertThat(result.legacyAliasUsed()).isTrue();
    }

    @Test
    void shouldAcceptLegacyInternalWithExplicitInset() {
        CabinetRequest request = request(CabinetTypeEnum.INTERNAL, FrontMountingTypeEnum.INSET);

        assertThat(resolver.resolve(request).frontMountingType()).isEqualTo(FrontMountingTypeEnum.INSET);
    }

    @Test
    void shouldRejectLegacyInternalWithExplicitOverlay() {
        CabinetRequest request = request(CabinetTypeEnum.INTERNAL, FrontMountingTypeEnum.OVERLAY);

        assertThatThrownBy(() -> resolver.resolve(request))
                .isInstanceOf(BoardServiceException.class)
                .extracting("code")
                .isEqualTo("ex.cabinet.front.mounting.legacy.conflict");
    }

    @Test
    void shouldNormalizeOpenCabinetToOverlay() {
        CabinetRequest request = request(CabinetTypeEnum.STANDARD, FrontMountingTypeEnum.INSET);
        request.setFrontType(FrontTypeEnum.OPEN);

        assertThat(resolver.resolve(request).frontMountingType()).isEqualTo(FrontMountingTypeEnum.OVERLAY);
    }

    private CabinetRequest request(CabinetTypeEnum cabinetType, FrontMountingTypeEnum mountingType) {
        return CabinetRequest.builder()
                .cabinetType(cabinetType)
                .frontMountingType(mountingType)
                .frontType(FrontTypeEnum.ONE_DOOR)
                .build();
    }
}
