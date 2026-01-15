package pl.lucki.furniture_api.domain.board.util;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum BoardNameEnum {
  SIDE_NAME("BoardNameEnum.SIDE_NAME"),
  WREATH_NAME("BoardNameEnum.WREATH_NAME"),
  TOP_WREATH_NAME("BoardNameEnum.TOP_WREATH_NAME"),
  FRONT_NAME("BoardNameEnum.FRONT_NAME"),
  FRONT_DRAWER_NAME("BoardNameEnum.FRONT_DRAWER_NAME"),
  BASE_DRAWER_NAME("BoardNameEnum.BASE_DRAWER_NAME"),
  BACK_DRAWER_NAME("BoardNameEnum.BACK_DRAWER_NAME"),
  SIDE_DRAWER_NAME("BoardNameEnum.SIDE_DRAWER_NAME"),
  SHELF_NAME("BoardNameEnum.SHELF_NAME"),
  HDF_NAME("BoardNameEnum.HDF");

  private final String key;

}
