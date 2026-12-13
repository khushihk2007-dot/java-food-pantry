-- Smart Pantry PostgreSQL Schema for Supabase
-- Run this script once in Supabase Dashboard -> SQL Editor -> New query

-- 1. Pantry Food Items Table
create table if not exists public.food_items (
    id bigint generated always as identity primary key,
    name text not null check (length(trim(name)) > 0),
    category text not null check (
        category in ('Dairy', 'Vegetable', 'Fruit', 'Grain', 'Packaged Food', 'Other')
    ),
    quantity numeric(10, 2) not null check (quantity > 0),
    unit text not null check (length(trim(unit)) > 0),
    purchase_date date not null,
    expiry_date date not null,
    created_at timestamptz not null default now(),
    constraint check_expiry_after_purchase check (expiry_date >= purchase_date)
);

-- Indexes for faster expiry sorting and category filtering
create index if not exists idx_food_items_expiry_date on public.food_items (expiry_date);
create index if not exists idx_food_items_category on public.food_items (category);

-- 2. Shopping List Items Table
create table if not exists public.shopping_items (
    id bigint generated always as identity primary key,
    name text not null check (length(trim(name)) > 0),
    quantity numeric(10, 2) not null check (quantity > 0),
    unit text not null default 'pieces' check (length(trim(unit)) > 0),
    purchased boolean not null default false,
    created_at timestamptz not null default now()
);

-- Enable Row Level Security (protects tables from public REST/Data API access;
-- the Spring Boot JDBC connection using the Postgres DB role works normally)
alter table public.food_items enable row level security;
alter table public.shopping_items enable row level security;
