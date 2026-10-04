package pl.lucki.furniture_api.kitchen.api.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.kitchen.domain.project.history.ProjectEventSummary;
import pl.lucki.furniture_api.kitchen.domain.project.history.ProjectEventType;

/**
 * Zdarzenie na osi czasu projektu.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjectEventResponse {

    private Long id;
    private ProjectEventType type;
    /** Wersja projektu w chwili zdarzenia (dla zapisów — wersja utworzona zapisem). */
    private Integer version;
    /** Imię i nazwisko autora albo e-mail, gdy brak imienia. */
    private String actorName;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
    private ProjectEventSummary summary;
    /** Czy wersję z tego zdarzenia można otworzyć albo sklonować. */
    private boolean restorable;
}
