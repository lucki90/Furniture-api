package pl.lucki.furniture_api.domain.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class FurnitureBoard {

    private BigDecimal sideX;
    private BigDecimal sideY;
    private BigDecimal boardThickness;
    private int veneerX = 0; //okleina
    private int veneerY = 0;//okleina
    private String boardName;
    private boolean painted;

}
