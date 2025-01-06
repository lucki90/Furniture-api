--liquibase formatted sql
--changeset furniture:2

INSERT INTO scraped_element(category, key, price, unit, url_selector, url)
VALUES ('ComponentCategoryEnum.LIFT', 'GTV_50N', '9.79', 'piece', '.price',
        'https://bimeb.pl/pl/p/Podnosnik-gazowy-GTV-50N-ze-spowalniaczem-antracyt/10872'),
       ('ComponentCategoryEnum.HINGE', 'BLUM_STANDARD_QUIET', '8.91', 'piece', '', ''),
       ('JobCategoryEnum.BOARD_CUTTING', 'CuttingTypeEnum.NORMAL_LESS_THAN_20', '3.5', 'm', '', ''),
       ('JobCategoryEnum.BOARD_CUTTING', 'CuttingTypeEnum.NORMAL_MORE_THAN_20', '7.0', 'm', '', ''),
       ('ComponentCategoryEnum.DRAWER', 'ANTARO | 270 mm', '151.08', 'piece', '', ''),
       ('MDF_18', 'white_false', '7.0', 'm2', '', ''),
       ('MDF_18', 'white_true', '196.44', 'm2', '', ''),
       ('MDF_16', 'white_true', '10.0', 'm2', '', ''),
       ('MDF_16', 'white_false', '10.0', 'm2', '', ''),
       ('CHIPBOARD_18', 'white_false', '27.1', 'm2', '', ''),
       ('CHIPBOARD_18', 'white_true', '10.0', 'm2', '', ''),
       ('CHIPBOARD_16', 'white_false', '7.0', 'm2', '', ''),
       ('CHIPBOARD_16', 'white_true', '7.0', 'm2', '', ''),
       ('CHIPBOARD_18', 'red_false', '27.1', 'm2', '', ''),
       ('CHIPBOARD_18', 'red_true', '10.0', 'm2', '', ''),
       ('CHIPBOARD_16', 'red_false', '7.0', 'm2', '', ''),
       ('CHIPBOARD_16', 'red_true', '7.0', 'm2', '', ''),
       ('CHIPBOARD_18', 'black_false', '27.1', 'm2', '', ''),
       ('CHIPBOARD_18', 'black_true', '10.0', 'm2', '', ''),
       ('CHIPBOARD_16', 'black_false', '7.0', 'm2', '', ''),
       ('CHIPBOARD_16', 'black_true', '7.0', 'm2', '', ''),
       ('ComponentCategoryEnum.VENEER', 'VeneerModelEnum.WHITE_18', '7.0', 'm', '', ''),
       ('ComponentCategoryEnum.VENEER', 'VeneerModelEnum.BLACK_18', '7.0', 'm', '', ''),
       ('ComponentCategoryEnum.VENEER', 'VeneerModelEnum.RED_18', '7.0', 'm', '', ''),
       ('ComponentCategoryEnum.VENEER', 'VeneerModelEnum.WHITE_16', '7.0', 'm', '', ''),
       ('ComponentCategoryEnum.VENEER', 'VeneerModelEnum.BLACK_16', '7.0', 'm', '', ''),
       ('ComponentCategoryEnum.VENEER', 'VeneerModelEnum.RED_16', '7.0', 'm', '', ''),
       ('HDF_3', 'white_false', '10.0', 'm2', '', '')
;

COMMIT;
END;