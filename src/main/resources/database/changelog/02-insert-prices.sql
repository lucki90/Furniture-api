--liquibase formatted sql
--changeset furniture:2

INSERT INTO scraped_element(category, key, url_selector, unit, url)
VALUES ('LIFT', 'GTV_50N', '.price','PLN','https://bimeb.pl/pl/p/Podnosnik-gazowy-GTV-50N-ze-spowalniaczem-antracyt/10872')
;

COMMIT;
END;