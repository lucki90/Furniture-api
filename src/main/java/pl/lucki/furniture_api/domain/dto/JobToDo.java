package pl.lucki.furniture_api.domain.dto;

import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode
@Builder
public class JobToDo {

    private int quantity;
    private String jobName;//oklejanie//wywiercenie puszek// ciecie plyty
    private String jobPrice;

}
