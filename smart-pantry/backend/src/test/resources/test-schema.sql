DROP TABLE IF EXISTS food_items;
DROP TABLE IF EXISTS shopping_items;

CREATE TABLE food_items (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name TEXT NOT NULL,
    category TEXT NOT NULL,
    quantity NUMERIC(10, 2) NOT NULL,
    unit TEXT NOT NULL,
    purchase_date DATE NOT NULL,
    expiry_date DATE NOT NULL
);

CREATE TABLE shopping_items (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name TEXT NOT NULL,
    quantity NUMERIC(10, 2) NOT NULL,
    unit TEXT NOT NULL DEFAULT 'pieces',
    purchased BOOLEAN NOT NULL DEFAULT FALSE
);
