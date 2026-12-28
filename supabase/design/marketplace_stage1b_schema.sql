-- HiPhae Marketplace Stage 1B schema proposal.
-- DESIGN REVIEW ONLY: not a migration and not applied to any Supabase project.
-- Convert to a CLI-generated migration after architecture/security review.
begin;
create type public.marketplace_vendor_kind as enum ('organization','individual_provider');
create type public.marketplace_vendor_status as enum ('draft','pending_review','active','suspended','rejected');
create type public.marketplace_member_role as enum ('owner','manager','catalog_editor','orders_operator');
create type public.marketplace_verification_status as enum ('pending','verified','rejected','expired');
create type public.marketplace_listing_status as enum ('draft','pending_review','published','paused','rejected','archived');
create type public.marketplace_vertical as enum ('general','medical_device','diagnostics','home_care','wellness','insurance');
create type public.marketplace_payment_mode as enum ('platform_checkout','direct_vendor');
create type public.marketplace_order_status as enum ('pending','accepted','processing','fulfilled','cancelled','refunded','payment_failed');
create type public.marketplace_payment_status as enum ('initiated','authorized','captured','failed','refunded','cancelled');

create table public.marketplace_vendors (
 id uuid primary key default gen_random_uuid(),
 vendor_kind public.marketplace_vendor_kind not null,
 legal_name text not null,
 display_name text not null,
 owner_user_id uuid references auth.users(id),
 status public.marketplace_vendor_status not null default 'draft',
 support_email text,
 support_phone text,
 business_address jsonb not null default '{}'::jsonb,
 created_by uuid not null references auth.users(id),
 created_at timestamptz not null default now(),
 updated_at timestamptz not null default now()
);
create table public.marketplace_vendor_memberships (
 id uuid primary key default gen_random_uuid(),
 vendor_id uuid not null references public.marketplace_vendors(id) on delete cascade,
 user_id uuid not null references auth.users(id) on delete cascade,
 role public.marketplace_member_role not null,
 active boolean not null default true,
 created_at timestamptz not null default now(),
 unique(vendor_id,user_id)
);
create table public.marketplace_vendor_verifications (
 id uuid primary key default gen_random_uuid(),
 vendor_id uuid not null references public.marketplace_vendors(id) on delete cascade,
 verification_type text not null,
 registration_number text,
 issuing_authority text,
 document_path text,
 valid_from date,
 valid_until date,
 status public.marketplace_verification_status not null default 'pending',
 reviewed_by uuid references auth.users(id),
 reviewed_at timestamptz,
 review_notes text,
 created_at timestamptz not null default now()
);
create table public.marketplace_categories (
 id uuid primary key default gen_random_uuid(),
 parent_id uuid references public.marketplace_categories(id),
 slug text not null unique,
 name text not null,
 vertical public.marketplace_vertical not null default 'general',
 active boolean not null default true,
 sort_order integer not null default 0
);
create table public.marketplace_products (
 id uuid primary key default gen_random_uuid(),
 vendor_id uuid not null references public.marketplace_vendors(id),
 category_id uuid references public.marketplace_categories(id),
 sku text,
 name text not null,
 description text,
 vertical public.marketplace_vertical not null default 'general',
 listing_status public.marketplace_listing_status not null default 'draft',
 payment_mode public.marketplace_payment_mode not null,
 currency char(3) not null default 'INR',
 price numeric(12,2) check(price is null or price >= 0),
 stock_quantity integer check(stock_quantity is null or stock_quantity >= 0),
 fulfilment_details jsonb not null default '{}'::jsonb,
 compliance_required boolean not null default false,
 created_at timestamptz not null default now(),
 updated_at timestamptz not null default now(),
 unique(vendor_id,sku)
);
create table public.marketplace_services (
 id uuid primary key default gen_random_uuid(),
 vendor_id uuid not null references public.marketplace_vendors(id),
 category_id uuid references public.marketplace_categories(id),
 name text not null,
 description text,
 vertical public.marketplace_vertical not null default 'general',
 listing_status public.marketplace_listing_status not null default 'draft',
 payment_mode public.marketplace_payment_mode not null,
 currency char(3) not null default 'INR',
 starting_price numeric(12,2) check(starting_price is null or starting_price >= 0),
 service_area jsonb not null default '{}'::jsonb,
 booking_details jsonb not null default '{}'::jsonb,
 compliance_required boolean not null default false,
 created_at timestamptz not null default now(),
 updated_at timestamptz not null default now()
);
create table public.marketplace_listing_compliance (
 id uuid primary key default gen_random_uuid(),
 product_id uuid references public.marketplace_products(id) on delete cascade,
 service_id uuid references public.marketplace_services(id) on delete cascade,
 requirement_code text not null,
 evidence_verification_id uuid references public.marketplace_vendor_verifications(id),
 status public.marketplace_verification_status not null default 'pending',
 notes text,
 checked_at timestamptz,
 check (num_nonnulls(product_id,service_id)=1)
);
create table public.marketplace_carts (
 id uuid primary key default gen_random_uuid(),
 user_id uuid not null references auth.users(id) on delete cascade,
 family_id uuid references public.families(id) on delete set null,
 created_at timestamptz not null default now(),
 updated_at timestamptz not null default now()
);
create table public.marketplace_cart_items (
 id uuid primary key default gen_random_uuid(),
 cart_id uuid not null references public.marketplace_carts(id) on delete cascade,
 product_id uuid references public.marketplace_products(id),
 service_id uuid references public.marketplace_services(id),
 quantity integer not null default 1 check(quantity > 0),
 created_at timestamptz not null default now(),
 check (num_nonnulls(product_id,service_id)=1)
);
-- One vendor per order keeps fulfilment, settlement and refunds unambiguous.
create table public.marketplace_orders (
 id uuid primary key default gen_random_uuid(),
 order_number text not null unique,
 user_id uuid not null references auth.users(id),
 family_id uuid references public.families(id),
 vendor_id uuid not null references public.marketplace_vendors(id),
 status public.marketplace_order_status not null default 'pending',
 payment_mode public.marketplace_payment_mode not null,
 currency char(3) not null default 'INR',
 subtotal numeric(12,2) not null check(subtotal >= 0),
 tax_total numeric(12,2) not null default 0 check(tax_total >= 0),
 delivery_total numeric(12,2) not null default 0 check(delivery_total >= 0),
 grand_total numeric(12,2) not null check(grand_total >= 0),
 created_at timestamptz not null default now(),
 updated_at timestamptz not null default now()
);
create table public.marketplace_order_items (
 id uuid primary key default gen_random_uuid(),
 order_id uuid not null references public.marketplace_orders(id) on delete cascade,
 product_id uuid references public.marketplace_products(id),
 service_id uuid references public.marketplace_services(id),
 item_name_snapshot text not null,
 unit_price numeric(12,2) not null check(unit_price >= 0),
 quantity integer not null check(quantity > 0),
 line_total numeric(12,2) not null check(line_total >= 0),
 check(num_nonnulls(product_id,service_id)=1)
);
create table public.marketplace_payment_transactions (
 id uuid primary key default gen_random_uuid(),
 order_id uuid not null references public.marketplace_orders(id),
 mode public.marketplace_payment_mode not null,
 provider text not null,
 provider_reference text,
 status public.marketplace_payment_status not null default 'initiated',
 amount numeric(12,2) not null check(amount >= 0),
 currency char(3) not null default 'INR',
 created_at timestamptz not null default now(),
 updated_at timestamptz not null default now()
 -- Never store card PAN, CVV, UPI PIN, netbanking credentials or payment secrets.
);
create table public.marketplace_commissions (
 id uuid primary key default gen_random_uuid(),
 order_id uuid not null references public.marketplace_orders(id),
 vendor_id uuid not null references public.marketplace_vendors(id),
 commission_basis numeric(12,2) not null check(commission_basis >= 0),
 commission_rate numeric(7,4) not null check(commission_rate between 0 and 100),
 commission_amount numeric(12,2) not null check(commission_amount >= 0),
 currency char(3) not null default 'INR',
 settlement_status text not null default 'pending',
 created_at timestamptz not null default now()
);
create table public.marketplace_service_bookings (
 id uuid primary key default gen_random_uuid(),
 order_item_id uuid not null unique references public.marketplace_order_items(id),
 scheduled_start timestamptz,
 scheduled_end timestamptz,
 service_address jsonb not null default '{}'::jsonb,
 booking_status text not null default 'requested',
 provider_reference text,
 created_at timestamptz not null default now()
);
create table public.marketplace_enquiries (
 id uuid primary key default gen_random_uuid(),
 user_id uuid not null references auth.users(id),
 family_id uuid references public.families(id),
 vendor_id uuid not null references public.marketplace_vendors(id),
 product_id uuid references public.marketplace_products(id),
 service_id uuid references public.marketplace_services(id),
 enquiry_type text not null,
 status text not null default 'new',
 consent_to_share_contact boolean not null default false,
 created_at timestamptz not null default now(),
 check(num_nonnulls(product_id,service_id)=1)
);
create table public.marketplace_reviews (
 id uuid primary key default gen_random_uuid(),
 order_item_id uuid not null unique references public.marketplace_order_items(id),
 user_id uuid not null references auth.users(id),
 rating integer not null check(rating between 1 and 5),
 review_text text,
 moderation_status text not null default 'pending',
 created_at timestamptz not null default now()
);
create index marketplace_products_public_idx on public.marketplace_products(listing_status,category_id) where listing_status='published';
create index marketplace_services_public_idx on public.marketplace_services(listing_status,category_id) where listing_status='published';
create index marketplace_orders_user_created_idx on public.marketplace_orders(user_id,created_at desc);
create index marketplace_vendor_memberships_user_idx on public.marketplace_vendor_memberships(user_id,vendor_id) where active;

-- RLS is mandatory. No client grants/policies are provided in this blueprint.
-- Keep these tables inaccessible through the Data API until reviewed grants,
-- operation-specific RLS policies and negative pgTAP tests are ready.
alter table public.marketplace_vendors enable row level security;
alter table public.marketplace_vendor_memberships enable row level security;
alter table public.marketplace_vendor_verifications enable row level security;
alter table public.marketplace_categories enable row level security;
alter table public.marketplace_products enable row level security;
alter table public.marketplace_services enable row level security;
alter table public.marketplace_listing_compliance enable row level security;
alter table public.marketplace_carts enable row level security;
alter table public.marketplace_cart_items enable row level security;
alter table public.marketplace_orders enable row level security;
alter table public.marketplace_order_items enable row level security;
alter table public.marketplace_payment_transactions enable row level security;
alter table public.marketplace_commissions enable row level security;
alter table public.marketplace_service_bookings enable row level security;
alter table public.marketplace_enquiries enable row level security;
alter table public.marketplace_reviews enable row level security;
commit;
