package pl.lucki.furniture_api.kitchen.kitchenWall;

import lombok.Data;

@Data
public class KitchenCabinetPlacement {

  private String cabinetId;

  // pozycja
  private int x; // mm od lewej ściany
  private int y; // mm od podłogi (na razie 0)

  // gabaryty
  private int width;
  private int height;

  // wynik kalkulacji czyli cabinetResponse z cabinetCalculator
//  private CabinetCalculationResult calculationResult;
}