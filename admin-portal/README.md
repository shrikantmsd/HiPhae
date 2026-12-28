# HiPhae Marketplace Admin Portal — Stage 1B plan

Status: planned architecture; no portal runtime has been added yet.

## Separate application
Build a responsive web application in this directory, sharing the Supabase project but using authenticated user sessions and server-side privileged operations only. Keep the public/customer Android application independent from the admin interface.

## Screens
1. Overview: vendor onboarding queue, listings awaiting moderation, orders/bookings, payment exceptions, expiring credentials.
2. Vendors: organization/individual provider profile, team, verification documents, approval history and suspension.
3. Catalogue: categories, products, services, price/stock, listing moderation and availability.
4. Orders & bookings: fulfilment, cancellations, refunds, disputes and service completion.
5. Payments & finance: platform/direct mode, provider references, commission rules, settlement and reconciliation.
6. Compliance: evidence register, issuer, reference, validity dates, review outcome and category restrictions.
7. Audit & access: role assignments, sensitive action history and access review.

## Roles
- platform_super_admin
- marketplace_compliance_reviewer
- marketplace_catalog_admin
- marketplace_finance_operator
- vendor_owner
- vendor_manager
- vendor_catalog_editor
- vendor_orders_operator

Roles are enforced server-side; hiding a UI control is not authorization. Do not rely on user-editable user_metadata for authorization. Prefer database membership records or trusted app_metadata claims with a refresh strategy.

## Initial constraints
- No direct browser access to service-role credentials.
- Vendor cannot approve its own verification.
- Individual providers are admitted only where that category permits individuals and credentials can be validated.
- Insurance listings are enquiry/quote handoffs until a licensed/authorised distribution path is documented.
- Payment state, commission and settlement records are server-controlled and append-only where practical.
