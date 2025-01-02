--liquibase formatted sql
--changeset furniture:2

INSERT INTO scraped_element(category, key, price,  unit, url_selector, url)
VALUES
    ('ComponentCategoryEnum.LIFT', 'GTV_50N', '9.79','piece','.price','https://bimeb.pl/pl/p/Podnosnik-gazowy-GTV-50N-ze-spowalniaczem-antracyt/10872'),
    ('ComponentCategoryEnum.HINGE', 'BLUM_STANDARD_QUIET', '12.33','piece','',''),
    ('JobCategoryEnum.BOARD_CUTTING', 'CuttingTypeEnum.NORMAL_LESS_THAN_20', '3.5','m','',''),
    ('JobCategoryEnum.BOARD_CUTTING', 'CuttingTypeEnum.NORMAL_MORE_THAN_20', '7.0','m','',''),
    ('ComponentCategoryEnum.DRAWER', 'ANTARO | 270 mm', '70.0','piece','',''),
    ('MDF_18', 'white_false', '7.0','m2','',''),
    ('MDF_18', 'white_true', '10.0','m2','',''),
    ('MDF_16', 'white_true', '10.0','m2','',''),
    ('MDF_16', 'white_false', '10.0','m2','',''),
    ('CHIPBOARD_18', 'white_false', '7.0','m2','',''),
    ('CHIPBOARD_18', 'white_true', '10.0','m2','',''),
    ('CHIPBOARD_16', 'white_false', '7.0','m2','',''),
    ('CHIPBOARD_16', 'white_true', '7.0','m2','',''),
    ('ComponentCategoryEnum.VENEER', 'VeneerModelEnum.WHITE_18', '7.0','m','',''),
    ('ComponentCategoryEnum.VENEER', 'VeneerModelEnum.WHITE_16', '7.0','m','',''),
    ('HDF_3', 'white_false', '10.0','m2','','')
;

COMMIT;
END;