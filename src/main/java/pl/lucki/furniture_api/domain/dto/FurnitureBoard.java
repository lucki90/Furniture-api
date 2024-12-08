package pl.lucki.furniture_api.domain.dto;

import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode
@Builder
public class FurnitureBoard {

    @EqualsAndHashCode.Exclude
    private int quantity;
    private int sideX;
    private int sideY;
    private int boardThickness;
    private int veneerX = 0; //okleina
    private int veneerY = 0;//okleina
    private String boardName;
    private String color;
    private boolean varnished;

}
