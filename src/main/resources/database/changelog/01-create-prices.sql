--liquibase formatted sql
--changeset furniture:1

CREATE TABLE scraped_element
(
    category     VARCHAR(50) NOT NULL,
    key          VARCHAR(50) NOT NULL,
    url          TEXT        NOT NULL,
    url_selector TEXT        NOT NULL,
    price        DECIMAL(12, 2),
    unit         VARCHAR(10) NOT NULL,
    created      TIMESTAMP   NOT NULL DEFAULT NOW(),
    updated      TIMESTAMP   NOT NULL DEFAULT NOW(),
    PRIMARY KEY (category, key),
    CONSTRAINT scraped_element_constraint UNIQUE (category, key)
);

CREATE TABLE scraped_element_history
(
    id        BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    category      VARCHAR(50) NOT NULL,
    key           VARCHAR(50) NOT NULL,
    url           TEXT        NOT NULL,
    price         DECIMAL(12, 2),
    unit         VARCHAR(10) NOT NULL,
    created       TIMESTAMP   NOT NULL DEFAULT NOW(),
    updated       TIMESTAMP   NOT NULL DEFAULT NOW()
);

COMMIT;
END;