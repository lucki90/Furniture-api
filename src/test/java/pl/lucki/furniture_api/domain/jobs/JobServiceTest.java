package pl.lucki.furniture_api.domain.jobs;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.lucki.furniture_api.domain.dto.CabinetRequest;
import pl.lucki.furniture_api.domain.jobs.milling.MillingDto;
import pl.lucki.furniture_api.domain.jobs.milling.MillingTypeEnum;
import pl.lucki.furniture_api.infrastructure.data.dto.JobDto;
import pl.lucki.furniture_api.infrastructure.service.scrapedElement.ScrapedElementFacade;
import pl.lucki.furniture_api.infrastructure.service.scrapedElement.model.ScrapedElementDto;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JobServiceTest {

    @InjectMocks
    private JobService jobService;

    @Mock
    private ScrapedElementFacade scrapedElementFacade;

    // Stałe kategorii i typów
    private static final String MILLING_CATEGORY = JobCategoryEnum.MILLING.getCategory();
    private static final String HINGE_MILLING_TYPE = MillingTypeEnum.HINGE_MILLING.getType();

    @Test
    void shouldCalculateJobPricesUsingMockedJobs() {
        // Przygotowanie danych wejściowych
        ScrapedElementDto mockedScrapedElement = prepareMockedScrapedElement(BigDecimal.valueOf(10));
        List<JobDto> initialJobs = prepareJobList();

        when(scrapedElementFacade.getScrapedElementById(any(), any())).thenReturn(mockedScrapedElement);

        // Wywołanie testowanej metody
        Set<JobDto> result = jobService.getAllJobs(
                CabinetRequest.builder().build(),
                initialJobs,
                Set.of(),
                Set.of(),
                scrapedElementFacade
        );

        // Weryfikacja rezultatów
        assertThat(result).hasSize(1);
        JobDto jobDto = result.iterator().next();
        assertJobMatchesExpected(jobDto, mockedScrapedElement);
    }

    private ScrapedElementDto prepareMockedScrapedElement(BigDecimal price) {
        return new ScrapedElementDto("category", "key", "site.com", ".class", "m", price);
    }

    private List<JobDto> prepareJobList() {
        return new ArrayList<>(
                List.of(
                        MillingDto.builder()
                                .category(MILLING_CATEGORY)
                                .type(HINGE_MILLING_TYPE)
                                .quantity(2)
                                .build()
                )
        );
    }

    private void assertJobMatchesExpected(JobDto jobDto, ScrapedElementDto mockedScrapedElement) {
        assertThat(jobDto).isInstanceOf(MillingDto.class);
        assertThat(jobDto.getCategory()).isEqualTo(MILLING_CATEGORY);
        assertThat(jobDto.getType()).isEqualTo(HINGE_MILLING_TYPE);
        assertThat(jobDto.getQuantity()).isEqualTo(2.0);
        assertThat(jobDto.getTotalPrice()).isEqualByComparingTo(BigDecimal.valueOf(20.00));
        assertScrapedElementMatchesExpected(jobDto.getScrapedElement(), mockedScrapedElement);
    }

    private void assertScrapedElementMatchesExpected(ScrapedElementDto actual, ScrapedElementDto expected) {
        assertThat(actual).isNotNull();
        assertThat(actual.getPrice()).isEqualByComparingTo(expected.getPrice());
        assertThat(actual.getCategory()).isEqualTo(expected.getCategory());
        assertThat(actual.getKey()).isEqualTo(expected.getKey());
        assertThat(actual.getUrl()).isEqualTo(expected.getUrl());
        assertThat(actual.getUrlSelector()).isEqualTo(expected.getUrlSelector());
        assertThat(actual.getUnit()).isEqualTo(expected.getUnit());
    }
}