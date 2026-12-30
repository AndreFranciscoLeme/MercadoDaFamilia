-- ============================================================
-- Mercado da Família — Supabase Schema + RLS + Seed
-- ============================================================

create extension if not exists "pgcrypto";

-- 1. Families
create table if not exists public.families (
    id uuid primary key default gen_random_uuid(),
    invite_code text unique not null,
    created_at timestamptz not null default now()
);

-- 2. Profiles (linked to auth.users)
create table if not exists public.profiles (
    id uuid primary key references auth.users(id) on delete cascade,
    family_id uuid not null references public.families(id) on delete cascade,
    display_name text not null,
    initial text not null,
    color text not null,
    created_at timestamptz not null default now()
);

-- 3. Markets
create table if not exists public.markets (
    id uuid primary key default gen_random_uuid(),
    family_id uuid not null references public.families(id) on delete cascade,
    name text not null,
    created_at timestamptz not null default now()
);

-- 4. Shopping List Items
create table if not exists public.items (
    id uuid primary key default gen_random_uuid(),
    family_id uuid not null references public.families(id) on delete cascade,
    name text not null,
    name_key text not null,
    brand text,
    size_text text,
    size_value double precision,
    size_unit text,
    quantity double precision not null default 1,
    unit text not null default 'un',
    priority text not null default 'comprar' check (priority in ('acabou', 'acabando', 'comprar')),
    category text not null default 'Outros',
    to_weigh boolean not null default false,
    status text not null default 'pending' check (status in ('pending', 'picked', 'not_found')),
    unit_price_cents integer,
    weight_kg double precision,
    added_by text not null,
    not_found_date timestamptz,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now(),
    deleted_at timestamptz
);

-- 5. Favorites
create table if not exists public.favorites (
    id uuid primary key default gen_random_uuid(),
    family_id uuid not null references public.families(id) on delete cascade,
    name_key text not null,
    name text not null,
    brand text,
    size_text text,
    category text not null default 'Outros',
    default_quantity double precision not null default 1,
    unit text not null default 'un',
    to_weigh boolean not null default false,
    unique(family_id, name_key)
);

-- 6. Shopping Sessions
create table if not exists public.shopping_sessions (
    id uuid primary key default gen_random_uuid(),
    family_id uuid not null references public.families(id) on delete cascade,
    started_by text not null,
    market_id uuid references public.markets(id),
    started_at timestamptz not null default now(),
    finished_at timestamptz
);

-- 7. Purchases
create table if not exists public.purchases (
    id uuid primary key default gen_random_uuid(),
    family_id uuid not null references public.families(id) on delete cascade,
    market_id uuid references public.markets(id),
    market_name_free text,
    purchased_at timestamptz not null default now(),
    receipt_total_cents integer not null default 0,
    cart_total_cents integer not null default 0,
    receipt_photo_url text,
    receipt_status text not null default 'none' check (receipt_status in ('none', 'pending_reading', 'confirmed'))
);

-- 8. Purchase Items (Price History)
create table if not exists public.purchase_items (
    id uuid primary key default gen_random_uuid(),
    purchase_id uuid not null references public.purchases(id) on delete cascade,
    name text not null,
    name_key text not null,
    brand text,
    size_text text,
    size_value double precision,
    size_unit text,
    quantity double precision not null default 1,
    unit text not null default 'un',
    unit_price_cents integer not null,
    weight_kg double precision,
    total_cents integer not null,
    normalized_price_cents integer not null,
    normalized_unit text not null check (normalized_unit in ('kg', 'L', 'un'))
);

-- Helper: current user's family_id
create or replace function public.current_family_id()
returns uuid
language sql
stable
security definer
as $$
  select family_id from public.profiles where id = auth.uid() limit 1;
$$;

-- Enable RLS on all tables
alter table public.families enable row level security;
alter table public.profiles enable row level security;
alter table public.markets enable row level security;
alter table public.items enable row level security;
alter table public.favorites enable row level security;
alter table public.shopping_sessions enable row level security;
alter table public.purchases enable row level security;
alter table public.purchase_items enable row level security;

-- RLS Policies (each user only accesses their own family)
create policy "family_select" on public.families for select using (id = public.current_family_id());
create policy "profiles_family" on public.profiles for all using (family_id = public.current_family_id());
create policy "markets_family" on public.markets for all using (family_id = public.current_family_id());
create policy "items_family" on public.items for all using (family_id = public.current_family_id());
create policy "favorites_family" on public.favorites for all using (family_id = public.current_family_id());
create policy "sessions_family" on public.shopping_sessions for all using (family_id = public.current_family_id());
create policy "purchases_family" on public.purchases for all using (family_id = public.current_family_id());
create policy "purchase_items_family" on public.purchase_items for all using (
    exists (
        select 1 from public.purchases p
        where p.id = purchase_items.purchase_id
          and p.family_id = public.current_family_id()
    )
);

-- Realtime publications
alter publication supabase_realtime add table public.items;
alter publication supabase_realtime add table public.shopping_sessions;

-- Storage bucket for receipt photos (private)
insert into storage.buckets (id, name, public)
values ('receipts', 'receipts', false)
on conflict (id) do nothing;
