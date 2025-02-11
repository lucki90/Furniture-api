package pl.lucki.furniture_api.domain.component.opening;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum OpeningModelEnum {
    //TODO dodac opcje na froncie ze uzytkownik moze sam wpisac cene komponentu
    HANDLE("OpeningModelEnum.HANDLE"),
    CLICK("OpeningModelEnum.CLICK"),
    MILLED("OpeningModelEnum.MILLED"),
    NONE("OpeningModelEnum.NONE");

    private final String name;

}
