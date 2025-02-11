--liquibase formatted sql
--changeset furniture:2

INSERT INTO scraped_element(category, key, price, unit, url_selector, url)
VALUES

    --plyty
    ('CHIPBOARD_16', 'black_false', '37.99', 'm2', '', ''),
    ('CHIPBOARD_16', 'red_false', '37.99', 'm2', '', ''),
    ('CHIPBOARD_16', 'white_false', '37.99', 'm2', '', ''),
    ('CHIPBOARD_18', 'black_false', '37.99', 'm2', '', ''),
    ('CHIPBOARD_18', 'red_false', '37.99', 'm2', '', ''),
    ('CHIPBOARD_18', 'white_false', '37.99', 'm2', '', ''),
    ('HDF_3', 'white_false', '10.0', 'm2', '', ''),
    ('MDF_16', 'white_false', '196.44', 'm2', '', ''),
    ('MDF_16', 'white_true', '196.44', 'm2', '', ''),
    ('MDF_18', 'white_false', '196.44', 'm2', '', ''),
    ('MDF_18', 'white_true', '196.44', 'm2', '', ''),
    --joby
    ('JobCategoryEnum.BOARD_CUTTING', 'CuttingTypeEnum.NORMAL_LESS_THAN_20', '3.5', 'm', '', ''),
    ('JobCategoryEnum.BOARD_CUTTING', 'CuttingTypeEnum.NORMAL_MORE_THAN_20', '7.0', 'm', '', ''),
    ('JobCategoryEnum.MILLING', 'MillingTypeEnum.GROOVE_FOR_HDF', '5.0', 'm', '', ''),
    ('JobCategoryEnum.MILLING', 'MillingTypeEnum.HINGE_MILLING', '3.5', 'GENERAL.unit.piece', '', ''),

    --komponenty
    ('ComponentCategoryEnum.LIFT', 'GTV_50N', '9.79', 'GENERAL.unit.piece', '.price',
     'https://bimeb.pl/pl/p/Podnosnik-gazowy-GTV-50N-ze-spowalniaczem-antracyt/10872'),
    ('ComponentCategoryEnum.LIFT', 'GTV_100N', '9.79', 'GENERAL.unit.piece', '.price',
     'https://bimeb.pl/pl/p/Podnosnik-gazowy-GTV-100N-ze-spowalniaczem-antracyt/10872'),
    ('ComponentCategoryEnum.DRAWER', 'ANTARO | 270 mm', '151.08', 'GENERAL.unit.piece', '', ''),
    ('ComponentCategoryEnum.DRAWER', 'ANTARO | 450 mm', '151.08', 'GENERAL.unit.piece', '', ''),
    ('ComponentCategoryEnum.HINGE', 'HingeTypeEnum.BLUM_STANDARD_QUIET', '8.91', 'GENERAL.unit.piece', '', ''),
    ('ComponentCategoryEnum.FEET', 'FeetModelEnum.KITCHEN_STANDARD', '0.50', 'GENERAL.unit.piece', '', ''),
    ('ComponentCategoryEnum.OPENING', 'OpeningModelEnum.HANDLE', '10', 'GENERAL.unit.piece', '', ''),
    ('ComponentCategoryEnum.OPENING', 'OpeningModelEnum.CLICK', '10', 'GENERAL.unit.piece', '', ''),
    ('ComponentCategoryEnum.OPENING', 'OpeningModelEnum.MILLED', '10', 'm', '', ''),
    ('ComponentCategoryEnum.SHELF_SUPPORT', 'ShelfSupportModelEnum.STANDARD', '8.91', 'GENERAL.unit.piece', '', ''),
    ('ComponentCategoryEnum.VENEER', 'VeneerModelEnum.BLACK_16', '2.0', 'm', '', ''),
    ('ComponentCategoryEnum.VENEER', 'VeneerModelEnum.BLACK_18', '2.0', 'm', '', ''),
    ('ComponentCategoryEnum.VENEER', 'VeneerModelEnum.RED_16', '2.0', 'm', '', ''),
    ('ComponentCategoryEnum.VENEER', 'VeneerModelEnum.RED_18', '2.0', 'm', '', ''),
    ('ComponentCategoryEnum.VENEER', 'VeneerModelEnum.WHITE_16', '2.0', 'm', '', ''),
    ('ComponentCategoryEnum.VENEER', 'VeneerModelEnum.WHITE_18', '2.0', 'm', '', ''),
    ('ComponentCategoryEnum.LIFT', 'LiftTypeEnum.GTV', '9.0', 'GENERAL.unit.piece', '', ''),
    ('ComponentCategoryEnum.HANGER', 'HangerModelEnum.BLUM_STANDARD', '11.22', 'GENERAL.unit.piece', '', '')
;

COMMIT;
END;