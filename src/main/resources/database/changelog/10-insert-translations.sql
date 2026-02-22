--liquibase formatted sql
--changeset furniture:10

-- ============================================
-- TŁUMACZENIA (PL, EN)
-- ============================================

-- 1. Typy materiałów
INSERT INTO translation (translation_key, lang, value)
VALUES ('MATERIAL_TYPE.BOARD', 'PL', 'Płyta'),
       ('MATERIAL_TYPE.BOARD', 'EN', 'Board'),
       ('MATERIAL_TYPE.VENEER', 'PL', 'Okleina'),
       ('MATERIAL_TYPE.VENEER', 'EN', 'Veneer');

-- 2. Materiały (płyty)
INSERT INTO translation (translation_key, lang, value)
VALUES ('MATERIAL.CHIPBOARD', 'PL', 'Płyta wiórowa'),
       ('MATERIAL.CHIPBOARD', 'EN', 'Chipboard'),
       ('MATERIAL.MDF', 'PL', 'Płyta MDF'),
       ('MATERIAL.MDF', 'EN', 'MDF Board'),
       ('MATERIAL.HDF', 'PL', 'Płyta HDF'),
       ('MATERIAL.HDF', 'EN', 'HDF Board'),
       ('MATERIAL.PLYWOOD', 'PL', 'Sklejka'),
       ('MATERIAL.PLYWOOD', 'EN', 'Plywood'),
       ('MATERIAL.CARPENTER_BOARD', 'PL', 'Płyta stolarska'),
       ('MATERIAL.CARPENTER_BOARD', 'EN', 'Carpenter board'),
       ('MATERIAL.SOFTWOOD', 'PL', 'Drewno miękkie (świerk)'),
       ('MATERIAL.SOFTWOOD', 'EN', 'Softwood (spruce)'),
       ('MATERIAL.HARDWOOD', 'PL', 'Drewno twarde (buk)'),
       ('MATERIAL.HARDWOOD', 'EN', 'Hardwood (beech)'),
       ('MATERIAL.FIBERBOARD', 'PL', 'Płyta pilśniowa twarda'),
       ('MATERIAL.FIBERBOARD', 'EN', 'Fiberboard'),
       ('MATERIAL.PLASTIC', 'PL', 'Tworzywo sztuczne'),
       ('MATERIAL.PLASTIC', 'EN', 'Plastic'),
       ('MATERIAL.GLASS', 'PL', 'Szkło'),
       ('MATERIAL.GLASS', 'EN', 'Glass'),
       ('MATERIAL.ALUMINIUM', 'PL', 'Aluminium'),
       ('MATERIAL.ALUMINIUM', 'EN', 'Aluminium');

-- 3. Materiały (okleiny)
INSERT INTO translation (translation_key, lang, value)
VALUES ('MATERIAL.ABS', 'PL', 'ABS'),
       ('MATERIAL.ABS', 'EN', 'ABS'),
       ('MATERIAL.PVC', 'PL', 'PVC'),
       ('MATERIAL.PVC', 'EN', 'PVC'),
       ('MATERIAL.MELAMINE', 'PL', 'Melaminowa'),
       ('MATERIAL.MELAMINE', 'EN', 'Melamine');

-- 4. Kategorie komponentów
INSERT INTO translation (translation_key, lang, value)
VALUES ('COMPONENT_CATEGORY.HINGE', 'PL', 'Zawias'),
       ('COMPONENT_CATEGORY.HINGE', 'EN', 'Hinge'),
       ('COMPONENT_CATEGORY.LIFT', 'PL', 'Podnośnik'),
       ('COMPONENT_CATEGORY.LIFT', 'EN', 'Gas lift'),
       ('COMPONENT_CATEGORY.FEET', 'PL', 'Nóżka'),
       ('COMPONENT_CATEGORY.FEET', 'EN', 'Foot'),
       ('COMPONENT_CATEGORY.HANGER', 'PL', 'Zawieszka'),
       ('COMPONENT_CATEGORY.HANGER', 'EN', 'Hanger'),
       ('COMPONENT_CATEGORY.VENEER', 'PL', 'Okleina'),
       ('COMPONENT_CATEGORY.VENEER', 'EN', 'Veneer'),
       ('COMPONENT_CATEGORY.SHELF_SUPPORT', 'PL', 'Podpórka pod półkę'),
       ('COMPONENT_CATEGORY.SHELF_SUPPORT', 'EN', 'Shelf support'),
       ('COMPONENT_CATEGORY.OPENING', 'PL', 'Sposób otwierania'),
       ('COMPONENT_CATEGORY.OPENING', 'EN', 'Opening type'),
       ('COMPONENT_CATEGORY.DRAWER', 'PL', 'Komplet do szuflady'),
       ('COMPONENT_CATEGORY.DRAWER', 'EN', 'Drawer set'),
       ('COMPONENT_CATEGORY.SHEET_WASTE', 'PL', 'Odpad po cięciu płyty'),
       ('COMPONENT_CATEGORY.SHEET_WASTE', 'EN', 'Sheet waste');

-- 3. Modele zawiasów
INSERT INTO translation (translation_key, lang, value)
VALUES ('HINGE_TYPE.GTV_STANDARD_QUIET', 'PL', 'GTV 90° cichy domyk'),
       ('HINGE_TYPE.GTV_STANDARD_QUIET', 'EN', 'GTV 90° soft close'),
       ('HINGE_TYPE.BLUM_STANDARD_QUIET', 'PL', 'Blum 90° cichy domyk'),
       ('HINGE_TYPE.BLUM_STANDARD_QUIET', 'EN', 'Blum 90° soft close');

-- 4. Modele podnośników
INSERT INTO translation (translation_key, lang, value)
VALUES ('LIFT_TYPE.GTV_50N', 'PL', 'GTV 50N'),
       ('LIFT_TYPE.GTV_50N', 'EN', 'GTV 50N'),
       ('LIFT_TYPE.GTV_60N', 'PL', 'GTV 60N'),
       ('LIFT_TYPE.GTV_60N', 'EN', 'GTV 60N'),
       ('LIFT_TYPE.GTV_80N', 'PL', 'GTV 80N'),
       ('LIFT_TYPE.GTV_80N', 'EN', 'GTV 80N'),
       ('LIFT_TYPE.GTV_100N', 'PL', 'GTV 100N'),
       ('LIFT_TYPE.GTV_100N', 'EN', 'GTV 100N'),
       ('LIFT_TYPE.GTV_120N', 'PL', 'GTV 120N'),
       ('LIFT_TYPE.GTV_120N', 'EN', 'GTV 120N'),
       ('LIFT_TYPE.GTV_150N', 'PL', 'GTV 150N'),
       ('LIFT_TYPE.GTV_150N', 'EN', 'GTV 150N'),
       ('LIFT_TYPE.GTV_180N', 'PL', 'GTV 180N'),
       ('LIFT_TYPE.GTV_180N', 'EN', 'GTV 180N');

-- 5. Modele nóżek
INSERT INTO translation (translation_key, lang, value)
VALUES ('FEET_MODEL.KITCHEN_STANDARD', 'PL', 'Kuchenna standardowa'),
       ('FEET_MODEL.KITCHEN_STANDARD', 'EN', 'Kitchen standard');

-- 6. Modele zawieszek
INSERT INTO translation (translation_key, lang, value)
VALUES ('HANGER_MODEL.BLUM_STANDARD', 'PL', 'Blum standard'),
       ('HANGER_MODEL.BLUM_STANDARD', 'EN', 'Blum standard');

-- 7. Modele oklein
INSERT INTO translation (translation_key, lang, value)
VALUES ('VENEER_MODEL.BLACK_18', 'PL', 'Czarna na 18 mm'),
       ('VENEER_MODEL.BLACK_18', 'EN', 'Black 18 mm'),
       ('VENEER_MODEL.WHITE_18', 'PL', 'Biała na 18 mm'),
       ('VENEER_MODEL.WHITE_18', 'EN', 'White 18 mm'),
       ('VENEER_MODEL.RED_18', 'PL', 'Czerwona na 18 mm'),
       ('VENEER_MODEL.RED_18', 'EN', 'Red 18 mm'),
       ('VENEER_MODEL.BLACK_16', 'PL', 'Czarna na 16 mm'),
       ('VENEER_MODEL.BLACK_16', 'EN', 'Black 16 mm'),
       ('VENEER_MODEL.WHITE_16', 'PL', 'Biała na 16 mm'),
       ('VENEER_MODEL.WHITE_16', 'EN', 'White 16 mm'),
       ('VENEER_MODEL.RED_16', 'PL', 'Czerwona na 16 mm'),
       ('VENEER_MODEL.RED_16', 'EN', 'Red 16 mm');

-- 8. Modele podpórek
INSERT INTO translation (translation_key, lang, value)
VALUES ('SHELF_SUPPORT_MODEL.STANDARD', 'PL', 'Standardowa'),
       ('SHELF_SUPPORT_MODEL.STANDARD', 'EN', 'Standard');

-- 9. Modele otwierania
INSERT INTO translation (translation_key, lang, value)
VALUES ('OPENING_MODEL.HANDLE', 'PL', 'Uchwyt meblowy'),
       ('OPENING_MODEL.HANDLE', 'EN', 'Furniture handle'),
       ('OPENING_MODEL.CLICK', 'PL', 'Odbojnik (Klik)'),
       ('OPENING_MODEL.CLICK', 'EN', 'Push-to-open (Click)'),
       ('OPENING_MODEL.MILLED', 'PL', 'Uchwyt frezowany'),
       ('OPENING_MODEL.MILLED', 'EN', 'Milled handle'),
       ('OPENING_MODEL.NONE', 'PL', 'Brak'),
       ('OPENING_MODEL.NONE', 'EN', 'None');

-- 10. Modele szuflad
INSERT INTO translation (translation_key, lang, value)
VALUES ('DRAWER.SEVROLL_BALL_250_mm', 'PL', 'Prowadnica kulkowa Sevroll 250mm'),
       ('DRAWER.SEVROLL_BALL_250_mm', 'EN', 'Sevroll ball slide 250mm'),
       ('DRAWER.SEVROLL_BALL_300_mm', 'PL', 'Prowadnica kulkowa Sevroll 300mm'),
       ('DRAWER.SEVROLL_BALL_300_mm', 'EN', 'Sevroll ball slide 300mm'),
       ('DRAWER.SEVROLL_BALL_350_mm', 'PL', 'Prowadnica kulkowa Sevroll 350mm'),
       ('DRAWER.SEVROLL_BALL_350_mm', 'EN', 'Sevroll ball slide 350mm'),
       ('DRAWER.SEVROLL_BALL_400_mm', 'PL', 'Prowadnica kulkowa Sevroll 400mm'),
       ('DRAWER.SEVROLL_BALL_400_mm', 'EN', 'Sevroll ball slide 400mm'),
       ('DRAWER.SEVROLL_BALL_450_mm', 'PL', 'Prowadnica kulkowa Sevroll 450mm'),
       ('DRAWER.SEVROLL_BALL_450_mm', 'EN', 'Sevroll ball slide 450mm'),
       ('DRAWER.SEVROLL_BALL_500_mm', 'PL', 'Prowadnica kulkowa Sevroll 500mm'),
       ('DRAWER.SEVROLL_BALL_500_mm', 'EN', 'Sevroll ball slide 500mm'),
       ('DRAWER.SEVROLL_BALL_550_mm', 'PL', 'Prowadnica kulkowa Sevroll 550mm'),
       ('DRAWER.SEVROLL_BALL_550_mm', 'EN', 'Sevroll ball slide 550mm'),
       ('DRAWER.SEVROLL_BALL_600_mm', 'PL', 'Prowadnica kulkowa Sevroll 600mm'),
       ('DRAWER.SEVROLL_BALL_600_mm', 'EN', 'Sevroll ball slide 600mm'),
       ('DRAWER.ANTARO_TANDEMBOX_270_mm', 'PL', 'Prowadnica Blum Antaro tandembox 270mm'),
       ('DRAWER.ANTARO_TANDEMBOX_270_mm', 'EN', 'Blum Antaro tandembox slide 270mm'),
       ('DRAWER.ANTARO_TANDEMBOX_300_mm', 'PL', 'Prowadnica Blum Antaro tandembox 300mm'),
       ('DRAWER.ANTARO_TANDEMBOX_300_mm', 'EN', 'Blum Antaro tandembox slide 300mm'),
       ('DRAWER.ANTARO_TANDEMBOX_350_mm', 'PL', 'Prowadnica Blum Antaro tandembox 350mm'),
       ('DRAWER.ANTARO_TANDEMBOX_350_mm', 'EN', 'Blum Antaro tandembox slide 350mm'),
       ('DRAWER.ANTARO_TANDEMBOX_400_mm', 'PL', 'Prowadnica Blum Antaro tandembox 400mm'),
       ('DRAWER.ANTARO_TANDEMBOX_400_mm', 'EN', 'Blum Antaro tandembox slide 400mm'),
       ('DRAWER.ANTARO_TANDEMBOX_450_mm', 'PL', 'Prowadnica Blum Antaro tandembox 450mm'),
       ('DRAWER.ANTARO_TANDEMBOX_450_mm', 'EN', 'Blum Antaro tandembox slide 450mm'),
       ('DRAWER.ANTARO_TANDEMBOX_500_mm', 'PL', 'Prowadnica Blum Antaro tandembox 500mm'),
       ('DRAWER.ANTARO_TANDEMBOX_500_mm', 'EN', 'Blum Antaro tandembox slide 500mm'),
       ('DRAWER.ANTARO_TANDEMBOX_550_mm', 'PL', 'Prowadnica Blum Antaro tandembox 550mm'),
       ('DRAWER.ANTARO_TANDEMBOX_550_mm', 'EN', 'Blum Antaro tandembox slide 550mm'),
       ('DRAWER.ANTARO_TANDEMBOX_600_mm', 'PL', 'Prowadnica Blum Antaro tandembox 600mm'),
       ('DRAWER.ANTARO_TANDEMBOX_600_mm', 'EN', 'Blum Antaro tandembox slide 600mm'),
       ('DRAWER.ANTARO', 'PL', 'Blum Antaro Tandembox'),
       ('DRAWER.ANTARO', 'EN', 'Blum Antaro Tandembox'),
       ('DRAWER.SEVROLL_BALL', 'PL', 'Sevroll prowadnica kulkowa'),
       ('DRAWER.SEVROLL_BALL', 'EN', 'Sevroll ball slide');

-- 11. Kategorie prac
INSERT INTO translation (translation_key, lang, value)
VALUES ('JOB_CATEGORY.BOARD_CUTTING', 'PL', 'Cięcie płyty'),
       ('JOB_CATEGORY.BOARD_CUTTING', 'EN', 'Board cutting'),
       ('JOB_CATEGORY.MILLING', 'PL', 'Frezowanie'),
       ('JOB_CATEGORY.MILLING', 'EN', 'Milling');

-- 12. Typy cięcia
INSERT INTO translation (translation_key, lang, value)
VALUES ('CUTTING_TYPE.NORMAL_LESS_THAN_20', 'PL', 'Cięcie do 20 mm grubości'),
       ('CUTTING_TYPE.NORMAL_LESS_THAN_20', 'EN', 'Cutting up to 20 mm thickness'),
       ('CUTTING_TYPE.NORMAL_MORE_THAN_20', 'PL', 'Cięcie powyżej 20 mm grubości'),
       ('CUTTING_TYPE.NORMAL_MORE_THAN_20', 'EN', 'Cutting over 20 mm thickness');

-- 13. Typy frezowania
INSERT INTO translation (translation_key, lang, value)
VALUES ('MILLING_TYPE.GROOVE_FOR_HDF', 'PL', 'Frez pod płytę HDF'),
       ('MILLING_TYPE.GROOVE_FOR_HDF', 'EN', 'Groove for HDF board'),
       ('MILLING_TYPE.HINGE_MILLING', 'PL', 'Otwór pod zawias'),
       ('MILLING_TYPE.HINGE_MILLING', 'EN', 'Hinge milling');

-- 14. Kolory
INSERT INTO translation (translation_key, lang, value)
VALUES ('COLOR.COLOR', 'PL', 'Kolor'),
       ('COLOR.COLOR', 'EN', 'Color'),
       ('COLOR.BLACK', 'PL', 'Czarny'),
       ('COLOR.BLACK', 'EN', 'Black'),
       ('COLOR.WHITE', 'PL', 'Biały'),
       ('COLOR.WHITE', 'EN', 'White'),
       ('COLOR.RED', 'PL', 'Czerwony'),
       ('COLOR.RED', 'EN', 'Red'),
       ('COLOR.NATURAL', 'PL', 'Naturalny'),
       ('COLOR.NATURAL', 'EN', 'Natural');

-- 15. Ogólne
INSERT INTO translation (translation_key, lang, value)
VALUES ('GENERAL.YES', 'PL', 'Tak'),
       ('GENERAL.YES', 'EN', 'Yes'),
       ('GENERAL.NO', 'PL', 'Nie'),
       ('GENERAL.NO', 'EN', 'No'),
       ('GENERAL.UNIT_PIECE', 'PL', 'sztuk'),
       ('GENERAL.UNIT_PIECE', 'EN', 'pieces'),
       ('UI.pieces', 'PL', 'sztuk'),
       ('UI.pieces', 'EN', 'pieces'),
       ('piece', 'PL', 'sztuk'),
       ('piece', 'EN', 'pieces'),
       ('GENERAL.UNIT_METER', 'PL', 'metr'),
       ('GENERAL.UNIT_METER', 'EN', 'meter'),
       ('GENERAL.UNIT_M2', 'PL', 'm²'),
       ('GENERAL.UNIT_M2', 'EN', 'm²');

-- 16. Nazwy płyt (board names)
INSERT INTO translation (translation_key, lang, value)
VALUES ('BOARD_NAME.BACK_DRAWER_NAME', 'PL', 'Tył szuflady'),
       ('BOARD_NAME.BACK_DRAWER_NAME', 'EN', 'Drawer back'),
       ('BOARD_NAME.BASE_DRAWER_NAME', 'PL', 'Podstawa szuflady'),
       ('BOARD_NAME.BASE_DRAWER_NAME', 'EN', 'Drawer base'),
       ('BOARD_NAME.FRONT_SUPPORTER_DRAWER_NAME', 'PL', 'Przedni wieniec szuflady'),
       ('BOARD_NAME.FRONT_SUPPORTER_DRAWER_NAME', 'EN', 'Front drawer wreath'),
       ('BOARD_NAME.FRONT_DRAWER_NAME', 'PL', 'Front szuflady'),
       ('BOARD_NAME.FRONT_DRAWER_NAME', 'EN', 'Drawer front'),
       ('BOARD_NAME.SIDE_DRAWER_NAME', 'PL', 'Bok szuflady'),
       ('BOARD_NAME.SIDE_DRAWER_NAME', 'EN', 'Drawer side'),
       ('BOARD_NAME.FRONT_NAME', 'PL', 'Front'),
       ('BOARD_NAME.FRONT_NAME', 'EN', 'Front panel'),
       ('BOARD_NAME.HDF_NAME', 'PL', 'Plecki HDF'),
       ('BOARD_NAME.HDF_NAME', 'EN', 'HDF back panel'),
       ('BOARD_NAME.SHELF_NAME', 'PL', 'Półka'),
       ('BOARD_NAME.SHELF_NAME', 'EN', 'Shelf'),
       ('BOARD_NAME.SIDE_NAME', 'PL', 'Płyta boczna'),
       ('BOARD_NAME.SIDE_NAME', 'EN', 'Side panel'),
       ('BOARD_NAME.WREATH_NAME', 'PL', 'Wieniec'),
       ('BOARD_NAME.WREATH_NAME', 'EN', 'Top/bottom panel'),
       ('BOARD_NAME.TOP_WREATH_NAME', 'PL', 'Wieniec górny'),
       ('BOARD_NAME.TOP_WREATH_NAME', 'EN', 'Top panel');

-- 17. Typy szafek
INSERT INTO translation (translation_key, lang, value)
VALUES ('CABINET_TYPE.INTERNAL', 'PL', 'Szafka z frontem wewnętrznym'),
       ('CABINET_TYPE.INTERNAL', 'EN', 'Cabinet with internal front'),
       ('CABINET_TYPE.STANDARD', 'PL', 'Standardowa szafka'),
       ('CABINET_TYPE.STANDARD', 'EN', 'Standard cabinet');

-- 18. Tłumaczenia UI (interfejsu)
INSERT INTO translation (translation_key, lang, value)
VALUES ('UI.frontOpen', 'PL', 'Bez frontów'),
       ('UI.frontOpen', 'EN', 'No fronts'),
       ('UI.frontOneDoor', 'PL', 'Jedne drzwi'),
       ('UI.frontOneDoor', 'EN', 'One door'),
       ('UI.frontTwoDoors', 'PL', 'Dwoje drzwi'),
       ('UI.frontTwoDoors', 'EN', 'Two doors'),
       ('UI.frontUpward', 'PL', 'Otwierana do góry'),
       ('UI.frontUpward', 'EN', 'Open upward'),
       ('UI.frontDrawer', 'PL', 'Szuflady'),
       ('UI.frontDrawer', 'EN', 'Drawer'),
       ('UI.frontBoardThickness', 'PL', 'Grubość płyty frontu (mm)'),
       ('UI.frontBoardThickness', 'EN', 'Front panel thickness (mm)'),
       ('UI.varnishedFront', 'PL', 'Fronty Lakierowane'),
       ('UI.varnishedFront', 'EN', 'Varnished fronts'),
       ('UI.frontWithVeneer', 'PL', 'Fronty z okleiną'),
       ('UI.frontWithVeneer', 'EN', 'varnished fronts'),
       ('UI.frontWithVeneerOrVarnished', 'PL', 'Fronty z okleiną czy lakierowane?'),
       ('UI.frontWithVeneerOrVarnished', 'EN', 'Veneered or varnished fronts?'),
       ('UI.isFrontNotExtended', 'PL', 'Front nie przedłużony'),
       ('UI.isFrontNotExtended', 'EN', 'Front not extended'),
       ('UI.cabinetWithFullTopWreath', 'PL', 'Szafka z pełnym wieńcem górnym'),
       ('UI.cabinetWithFullTopWreath', 'EN', 'Cabinet with a full top'),
       ('UI.isFrontExtended', 'PL', 'Front przedłużony o 2 cm'),
       ('UI.isFrontExtended', 'EN', 'Front extended by 2 cm'),
       ('UI.isHangingOnHooks', 'PL', 'Szafka zawieszona na haczykach'),
       ('UI.isHangingOnHooks', 'EN', 'Hanging on hooks'),
       ('UI.isHangingOnRail', 'PL', 'Szafka zawieszona na szynie'),
       ('UI.isHangingOnRail', 'EN', 'Hanging on rail'),
       ('UI.isStanding', 'PL', 'Szafka stojąca'),
       ('UI.isStanding', 'EN', 'Standing cabinet'),
       ('UI.shouldAddBack', 'PL', 'Czy dodać plecy z płyty HDF?'),
       ('UI.shouldAddBack', 'EN', 'should add backs from HDF?'),
       ('UI.noBacks', 'PL', 'Brak plecków'),
       ('UI.noBacks', 'EN', 'No backs'),
       ('UI.hdfBacks', 'PL', 'Plecki HDF'),
       ('UI.hdfBacks', 'EN', 'HDF backs'),
       ('UI.shouldAddDrawerBaseHdfTooltip', 'PL', 'Czy podstawa szuflady ma być z HDF'),
       ('UI.shouldAddDrawerBaseHdfTooltip', 'EN', 'Is drawer base from hdf?'),
       ('UI.isDrawerBaseHdf', 'PL', 'Czy podstawa szuflady z hdf?'),
       ('UI.isDrawerBaseHdf', 'EN', 'Is drawer base from hdf?'),
       ('UI.drawerBaseHdf', 'PL', 'Podstawa z hdf'),
       ('UI.drawerBaseHdf', 'EN', 'Base from hdf'),
       ('UI.noDrawerBaseHdf', 'PL', 'Podstawa z płyty wiórowej'),
       ('UI.noDrawerBaseHdf', 'EN', 'Base from chipboard'),
       ('UI.responseContainerTitle', 'PL', 'Wizualizacja szafki'),
       ('UI.responseContainerTitle', 'EN', 'Cabinet visualisation'),
       ('UI.additionalInfo', 'PL', 'Dodatkowe informacje'),
       ('UI.additionalInfo', 'EN', 'Additional information'),
       ('UI.backInGroove', 'PL', 'Plecki umieszczone we wpuście'),
       ('UI.backInGroove', 'EN', 'Back panel in groove'),
       ('UI.backNotInGroove', 'PL', 'Plecki przybite do tyłu szafki'),
       ('UI.backNotInGroove', 'EN', 'Back panel nailed to cabinet'),
       ('UI.boardList', 'PL', 'Lista płyt:'),
       ('UI.boardList', 'EN', 'Board list:'),
       ('UI.id', 'PL', 'Id'),
       ('UI.id', 'EN', 'Id'),
       ('UI.boardName', 'PL', 'Nazwa płyty'),
       ('UI.boardName', 'EN', 'Board name'),
       ('UI.boxBoardThickness', 'PL', 'Grubość płyty korpusu (mm)'),
       ('UI.boxBoardThickness', 'EN', 'Box board thickness (mm)'),
       ('UI.boxVeneerColor', 'PL', 'Kolor okleiny korpusu'),
       ('UI.boxVeneerColor', 'EN', 'Box veneer color'),
       ('UI.calculate', 'PL', 'Oblicz'),
       ('UI.calculate', 'EN', 'Calculate'),
       ('UI.calculateTheCabinetParameters', 'PL', 'Oblicz parametry szafki'),
       ('UI.calculateTheCabinetParameters', 'EN', 'Calculate cabinet parameters'),
       ('UI.colorBox', 'PL', 'Kolor korpusu'),
       ('UI.colorBox', 'EN', 'Box color'),
       ('UI.colorFront', 'PL', 'Kolor frontu'),
       ('UI.colorFront', 'EN', 'Front color'),
       ('UI.frontVeneerColor', 'PL', 'Kolor okleiny frontu'),
       ('UI.frontVeneerColor', 'EN', 'Front veneer color'),
       ('UI.addBoard', 'PL', 'Dodaj szafkę'),
       ('UI.addBoard', 'EN', 'Add cabinet'),
       ('UI.calculateMany', 'PL', 'Wyślij wiele'),
       ('UI.calculateMany', 'EN', 'Calculate many'),
       ('UI.preparedRequests', 'PL', 'Przygotowane requesty'),
       ('UI.preparedRequests', 'EN', 'Prepared requests'),
       ('UI.depth', 'PL', 'Głębokość (mm)'),
       ('UI.depth', 'EN', 'Depth (mm)'),
       ('UI.drawer', 'PL', 'Szuflady'),
       ('UI.drawer', 'EN', 'Drawers'),
       ('UI.drawerQuantity', 'PL', 'Liczba szuflad'),
       ('UI.drawerQuantity', 'EN', 'Number of drawers'),
       ('UI.elementModel', 'PL', 'Model'),
       ('UI.elementModel', 'EN', 'Model'),
       ('UI.elementType', 'PL', 'Typ elementu'),
       ('UI.elementType', 'EN', 'Element type'),
       ('UI.frontType', 'PL', 'Rodzaj frontu'),
       ('UI.frontType', 'EN', 'Front type'),
       ('UI.height', 'PL', 'Wysokość (mm)'),
       ('UI.height', 'EN', 'Height (mm)'),
       ('UI.width', 'PL', 'Szerokość (mm)'),
       ('UI.width', 'EN', 'Width (mm)'),
       ('UI.quantity', 'PL', 'Ilość'),
       ('UI.quantity', 'EN', 'Quantity'),
       ('UI.length', 'PL', 'Długość'),
       ('UI.length', 'EN', 'Length'),
       ('UI.veneer', 'PL', 'Okleina'),
       ('UI.veneer', 'EN', 'Veneer'),
       ('UI.unit', 'PL', 'Jednostka'),
       ('UI.unit', 'EN', 'Unit'),
       ('UI.boardThickness', 'PL', 'Grubość płyty'),
       ('UI.boardThickness', 'EN', 'Board thickness'),
       ('UI.pricePerUnit', 'PL', 'Cena za jednostkę'),
       ('UI.pricePerUnit', 'EN', 'Price per unit'),
       ('UI.totalPrice', 'PL', 'Cena całkowita'),
       ('UI.totalPrice', 'EN', 'Total price'),
       ('UI.cabinetType', 'PL', 'Typ szafki'),
       ('UI.cabinetType', 'EN', 'Cabinet type'),
       ('UI.selectLanguage', 'PL', 'Wybierz język'),
       ('UI.selectLanguage', 'EN', 'Select language'),
       ('UI.shelfQuantity', 'PL', 'Liczba półek'),
       ('UI.shelfQuantity', 'EN', 'Number of shelves'),
       ('UI.materialBox', 'PL', 'Materiał korpusu'),
       ('UI.materialBox', 'EN', 'Box material'),
       ('UI.materialFront', 'PL', 'Materiał frontu'),
       ('UI.materialFront', 'EN', 'Front material'),
       ('UI.openingType', 'PL', 'Typ otwarcia szafki'),
       ('UI.openingType', 'EN', 'Opening type'),
       ('UI.drawerModel', 'PL', 'Model szuflady'),
       ('UI.drawerModel', 'EN', 'Drawer model'),
       ('UI.drawerModelBlumAntaroTandembox', 'PL', 'Blum Antaro Tandembox'),
       ('UI.drawerModelBlumAntaroTandembox', 'EN', 'Blum Antaro Tandembox'),
       ('UI.drawerModelSevrollBall', 'PL', 'Sevroll prowadnica kulkowa'),
       ('UI.drawerModelSevrollBall', 'EN', 'Sevroll ball slide'),
       ('UI.isHanging', 'PL', 'Szafka wisząca'),
       ('UI.isHanging', 'EN', 'Wall-mounted cabinet'),
       ('UI.isOnFeet', 'PL', 'Szafka stojąca na nóżkach'),
       ('UI.isOnFeet', 'EN', 'Cabinet standing on feet'),
       ('UI.isNotOnFeet', 'PL', 'Szafka stojąca bezpośrednio na ziemi'),
       ('UI.isNotOnFeet', 'EN', 'Cabinet standing directly on the ground'),
       ('UI.isCoveredWithCounterTop', 'PL', 'Szafka przykryta blatem'),
       ('UI.isCoveredWithCounterTop', 'EN', 'Cabinet covered with countertop'),
       ('UI.requiredComponents', 'PL', 'Lista potrzebnych elementów:'),
       ('UI.requiredComponents', 'EN', 'Required components:'),
       ('UI.name', 'PL', 'Nazwa '),
       ('UI.name', 'EN', 'Name'),
       ('UI.type', 'PL', 'Typ '),
       ('UI.type', 'EN', 'Type'),
       ('UI.jobList', 'PL', 'Lista usług:'),
       ('UI.jobList', 'EN', 'Job list:');

-- 19. Komunikaty błędów
INSERT INTO translation (translation_key, lang, value)
VALUES ('ERROR.INVALID_SHELF_QUANTITY', 'PL', 'Nieprawidłowa liczba półek'),
       ('ERROR.INVALID_SHELF_QUANTITY', 'EN', 'Invalid shelf quantity'),
       ('ERROR.INVALID_DRAWER_QUANTITY', 'PL', 'Nieprawidłowa liczba szuflad'),
       ('ERROR.INVALID_DRAWER_QUANTITY', 'EN', 'Invalid drawers quantity'),
       ('ERROR.INVALID_HEIGHT', 'PL', 'Nieprawidłowa wysokość szafki'),
       ('ERROR.INVALID_HEIGHT', 'EN', 'Invalid cabinet height'),
       ('ERROR.INVALID_WIDTH', 'PL', 'Nieprawidłowa szerokość szafki'),
       ('ERROR.INVALID_WIDTH', 'EN', 'Invalid cabinet width'),
       ('ERROR.INVALID_DEPTH', 'PL', 'Nieprawidłowa głębokość szafki'),
       ('ERROR.INVALID_DEPTH', 'EN', 'Invalid cabinet depth'),
       ('ERROR.GENERIC', 'PL', 'Wystąpił nieoczekiwany błąd. Spróbuj ponownie później.'),
       ('ERROR.GENERIC', 'EN', 'An unexpected error occurred. Please try again later.'),
       ('ERROR.HEIGHT_TOO_LARGE', 'PL', 'Wysokość jest za duża. Wprowadź mniejszą wartość.'),
       ('ERROR.HEIGHT_TOO_LARGE', 'EN', 'Height is too large. Enter a smaller value.'),
       ('ERROR.WIDTH_TOO_LARGE', 'PL', 'Szerokość jest za duża. Wprowadź mniejszą wartość.'),
       ('ERROR.WIDTH_TOO_LARGE', 'EN', 'Width is too large. Enter a smaller value.');

COMMIT;
