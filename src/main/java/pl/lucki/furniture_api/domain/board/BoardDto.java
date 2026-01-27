package pl.lucki.furniture_api.domain.board;

import java.math.BigDecimal;
import java.util.Comparator;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.model.PriceEntryDto;

@Data
@EqualsAndHashCode
@Builder(toBuilder = true)
public class BoardDto implements Comparable<BoardDto> {

  private static final Comparator<BoardDto> COMPARATOR = Comparator
      .comparing(BoardDto::getMaterial, Comparator.nullsFirst(Comparator.naturalOrder()))
      .thenComparingInt(BoardDto::getBoardThickness)
      .thenComparing(BoardDto::isVarnished)
      .thenComparing(BoardDto::getColor, Comparator.nullsFirst(Comparator.naturalOrder()))
      .thenComparing(BoardDto::getVeneerColor, Comparator.nullsFirst(Comparator.naturalOrder()))
      .thenComparingInt(BoardDto::getSideX)
      .thenComparingInt(BoardDto::getSideY)
      .thenComparingInt(BoardDto::getVeneerX)
      .thenComparingInt(BoardDto::getVeneerY)
      .thenComparing(BoardDto::getBoardName, Comparator.nullsFirst(Comparator.naturalOrder()));

  @EqualsAndHashCode.Exclude
  @Builder.Default
  private int quantity = 0;
  private int sideX;
  private int sideY;
  private int boardThickness;
  private int veneerX;
  private int veneerY;
  private String boardName;
  private String color;
  private String veneerColor;
  private String material;
  private boolean varnished;
  private PriceEntryDto priceEntry;

  @EqualsAndHashCode.Exclude
  @Builder.Default
  private BigDecimal totalPrice = BigDecimal.ZERO;

  public BoardDto copy() {
    return this.toBuilder().build();
  }

  @Override
  public int compareTo(BoardDto other) {
    if (other == null) {
      return 1;
    }
    return COMPARATOR.compare(this, other);
  }
}
