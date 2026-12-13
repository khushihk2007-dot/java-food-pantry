-- ============================================================================
-- Smart Pantry - PostgreSQL Schema for Supabase
-- Compatible with FoodItem (and its subclasses) and ShoppingItem Java models
-- ============================================================================

-- 1. Food Items Table (maps to FoodItem, DairyItem, VegetableItem, FruitItem, GrainItem, PackagedFoodItem)
CREATE TABLE IF NOT EXISTS public.food_items (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name TEXT NOT NULL CHECK (length(trim(name)) > 0),
    category TEXT NOT NULL CHECK (
        category IN ('Dairy', 'Vegetable', 'Fruit', 'Grain', 'Packaged Food', 'Other')
    ),
    quantity NUMERIC(10, 2) NOT NULL CHECK (quantity > 0),
    unit TEXT NOT NULL CHECK (length(trim(unit)) > 0),
    purchase_date DATE NOT NULL,
    expiry_date DATE NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_food_items_valid_dates CHECK (expiry_date >= purchase_date)
);

-- Indexes to speed up expiry sorting and category filtering
CREATE INDEX IF NOT EXISTS idx_food_items_expiry_date ON public.food_items (expiry_date);
CREATE INDEX IF NOT EXISTS idx_food_items_category ON public.food_items (category);

-- 2. Shopping Items Table (maps to ShoppingItem)
CREATE TABLE IF NOT EXISTS public.shopping_items (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name TEXT NOT NULL CHECK (length(trim(name)) > 0),
    quantity NUMERIC(10, 2) NOT NULL CHECK (quantity > 0),
    unit TEXT NOT NULL DEFAULT 'pieces' CHECK (length(trim(unit)) > 0),
    purchased BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Enable Row Level Security (protects tables from public REST/Data API access)
ALTER TABLE public.food_items ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.shopping_items ENABLE ROW LEVEL SECURITY;
