--liquibase formatted sql
--changeset furniture:4

-- Create new price_entry table with cleaner structure
CREATE TABLE price_entry
(
    category     VARCHAR(50)  NOT NULL,
    variant_key  VARCHAR(100) NOT NULL,
    price        DECIMAL(12, 2),
    unit         VARCHAR(20)  NOT NULL,
    source_url   TEXT,
    url_selector TEXT,
    is_active    BOOLEAN      NOT NULL DEFAULT TRUE,
    created      TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated      TIMESTAMP    NOT NULL DEFAULT NOW(),
    PRIMARY KEY (category, variant_key)
);

CREATE INDEX idx_price_entry_category ON price_entry (category);
CREATE INDEX idx_price_entry_active ON price_entry (is_active);

-- Migrate data from scraped_element with key normalization
-- Boards: keep as-is (already clean format: CHIPBOARD_16, black_false)
INSERT INTO price_entry (category, variant_key, price, unit, source_url, url_selector, created, updated)
SELECT category, key, price, CASE
    WHEN unit LIKE 'GENERAL.unit.%' THEN SUBSTRING (unit FROM 14)
    ELSE unit
END
,
       url,
       url_selector,
       created,
       updated
FROM scraped_element
WHERE category NOT LIKE '%Enum%';

-- Jobs: normalize JobCategoryEnum.X -> X, CuttingTypeEnum.X -> X, etc.
INSERT INTO price_entry (category, variant_key, price, unit, source_url, url_selector, created, updated)
SELECT CASE
           WHEN category LIKE 'JobCategoryEnum.%' THEN SUBSTRING(category FROM 17)
           ELSE category
           END,
       CASE
           WHEN key LIKE 'CuttingTypeEnum.%' THEN SUBSTRING (key FROM 16)
    WHEN key LIKE 'MillingTypeEnum.%' THEN SUBSTRING (key FROM 16)
    ELSE key
END
,
       price,
       CASE
           WHEN unit LIKE 'GENERAL.unit.%' THEN SUBSTRING(unit FROM 14)
           ELSE unit
END
,
       url,
       url_selector,
       created,
       updated
FROM scraped_element
WHERE category LIKE 'JobCategoryEnum.%';

-- Components: normalize ComponentCategoryEnum.X -> X, HingeTypeEnum.X -> X, etc.
INSERT INTO price_entry (category, variant_key, price, unit, source_url, url_selector, created, updated)
SELECT CASE
           WHEN category LIKE 'ComponentCategoryEnum.%' THEN SUBSTRING(category FROM 22)
           ELSE category
           END,
       CASE
           WHEN key LIKE 'HingeTypeEnum.%' THEN SUBSTRING (key FROM 14)
    WHEN key LIKE 'FeetModelEnum.%' THEN SUBSTRING (key FROM 14)
    WHEN key LIKE 'OpeningModelEnum.%' THEN SUBSTRING (key FROM 17)
    WHEN key LIKE 'ShelfSupportModelEnum.%' THEN SUBSTRING (key FROM 21)
    WHEN key LIKE 'VeneerModelEnum.%' THEN SUBSTRING (key FROM 16)
    WHEN key LIKE 'LiftTypeEnum.%' THEN SUBSTRING (key FROM 14)
    WHEN key LIKE 'HangerModelEnum.%' THEN SUBSTRING (key FROM 16)
    ELSE key
END
,
       price,
       CASE
           WHEN unit LIKE 'GENERAL.unit.%' THEN SUBSTRING(unit FROM 14)
           ELSE unit
END
,
       url,
       url_selector,
       created,
       updated
FROM scraped_element
WHERE category LIKE 'ComponentCategoryEnum.%';

-- Create new price_history table with foreign key reference
CREATE TABLE price_history
(
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    category    VARCHAR(50)    NOT NULL,
    variant_key VARCHAR(100)   NOT NULL,
    price       DECIMAL(12, 2) NOT NULL,
    source      VARCHAR(50)             DEFAULT 'MANUAL',
    recorded_at TIMESTAMP      NOT NULL DEFAULT NOW(),
    CONSTRAINT fk_price_history_entry FOREIGN KEY (category, variant_key) REFERENCES price_entry (category, variant_key)
);

CREATE INDEX idx_price_history_entry ON price_history (category, variant_key);
CREATE INDEX idx_price_history_date ON price_history (recorded_at);

-- Migrate history data
INSERT INTO price_history (category, variant_key, price, source, recorded_at)
SELECT CASE
           WHEN seh.category LIKE 'JobCategoryEnum.%' THEN SUBSTRING(seh.category FROM 17)
           WHEN seh.category LIKE 'ComponentCategoryEnum.%' THEN SUBSTRING(seh.category FROM 22)
           ELSE seh.category
           END,
       CASE
           WHEN seh.key LIKE 'CuttingTypeEnum.%' THEN SUBSTRING(seh.key FROM 16)
           WHEN seh.key LIKE 'MillingTypeEnum.%' THEN SUBSTRING(seh.key FROM 16)
           WHEN seh.key LIKE 'HingeTypeEnum.%' THEN SUBSTRING(seh.key FROM 14)
           WHEN seh.key LIKE 'FeetModelEnum.%' THEN SUBSTRING(seh.key FROM 14)
           WHEN seh.key LIKE 'OpeningModelEnum.%' THEN SUBSTRING(seh.key FROM 17)
           WHEN seh.key LIKE 'ShelfSupportModelEnum.%' THEN SUBSTRING(seh.key FROM 21)
           WHEN seh.key LIKE 'VeneerModelEnum.%' THEN SUBSTRING(seh.key FROM 16)
           WHEN seh.key LIKE 'LiftTypeEnum.%' THEN SUBSTRING(seh.key FROM 14)
           WHEN seh.key LIKE 'HangerModelEnum.%' THEN SUBSTRING(seh.key FROM 16)
           ELSE seh.key
           END,
       seh.price,
       'MIGRATION',
       seh.created
FROM scraped_element_history seh
WHERE seh.price IS NOT NULL;

-- Drop old tables
DROP TABLE scraped_element_history;
DROP TABLE scraped_element;

COMMIT;
END;
