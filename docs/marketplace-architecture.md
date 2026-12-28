# HiPhae Marketplace — approved architecture

Approved decisions (2026-12-29)
- Business model: hybrid (HiPhae-owned inventory plus third-party marketplace).
- Vendor eligibility: organizations and individual providers, subject to category-specific eligibility and verification.
- Payments: both platform checkout and direct vendor payment, selected per listing/order and permitted transaction flow.

## Product boundaries
Marketplace is a first-class customer module. It does not replace Home, Health, Vault, Rewards, More, authentication, or family onboarding. Family/health records remain separate from commerce. Do not use private health data for advertising or vendor targeting; any sharing for a requested service requires specific, revocable consent and a minimal data payload.

## Listing classes
- Products: medical devices, eligible wellness/OTC goods, home-care equipment and other permitted goods.
- Services: diagnostics, home sample collection, consultations, nursing, physiotherapy, equipment rental and other verified services.
- Insurance: discovery, education and enquiry/quote handoff only unless the operating entity and partner have the required authorisations. No generic product checkout or commission assumption for insurance.

## Payment routing
- platform_checkout: payment is collected through a properly contracted payment aggregator / marketplace arrangement, then settlement and refunds follow provider capabilities and applicable rules.
- direct_vendor: user is redirected to a verified vendor's own payment flow; HiPhae stores only a reference/status when available.
- Merchant-of-record, settlement, refund and chargeback responsibilities must be explicit per category/vendor. Never store card numbers, CVV, UPI PINs, net-banking credentials or payment secrets.
- Insurance premium collection and regulated financial-product distribution require the authorised insurer/intermediary flow; default to lead/enquiry handoff.

## Vendor eligibility and trust
- Organization vendor: legal entity and category-specific registrations/licences.
- Individual provider: identity and professional registration/qualification where the service category requires it.
- Verification records include issuing authority, registration reference, validity dates, evidence file and reviewer decision.
- Only active vendors with current, approved category-specific evidence can publish regulated listings. Reverification/expiry suspends affected listings.

## Supabase domains
Existing profiles, families, family_memberships, family_persons and audit_logs stay intact.
Marketplace tables are isolated with the marketplace_ prefix. SQL blueprint: supabase/design/marketplace_stage1b_schema.sql. This is a design proposal, not an applied migration. Production migration must add explicit grants and per-operation RLS policies. Public catalogue reads should expose only published listings from active, verified vendors. Vendor write access must be scoped by active vendor membership. Customer carts/orders/bookings/enquiries are scoped to their owner and family membership. Payment and commission writes are server-side only; clients receive read-only status. Do not expose vendor verification documents or private reviewer notes to customers.

## Android
Navigation is Home, Health, Marketplace, Vault, Rewards, More. Marketplace currently has category discovery scaffolding; catalogue, cart, checkout, order history, bookings and family-level permissions are Stage 1B implementation work. Existing authentication and family onboarding remain unchanged.

## Admin portal
Separate responsive web admin surface under admin-portal/ (planned, not yet implemented). Roles:
- Platform super-admin: vendor approval, categories, listing moderation, compliance exceptions, disputes, commission rules, refunds and audit.
- Vendor owner/manager: business profile, team membership, verification uploads, catalogue, stock/prices, fulfilment and bookings.
- Vendor catalog editor: listings and stock/pricing only.
- Vendor order operator: assigned orders/bookings and fulfilment only.
- Finance operator: reconciliation, settlements, refunds and commission reports.
Sensitive actions require server-side authorization, audit events and least-privilege access. No admin service-role key in browser code.

## Delivery roadmap
### Stage 1A — foundation
Preserve Auth, family onboarding, current family dashboard and existing tabs. Add Marketplace navigation entry and category-discovery shell. Publish architecture and schema design. No real commerce, live payment, regulated insurance sale or vendor self-approval in this stage.
### Stage 1B — marketplace core
Vendor onboarding and verification workflow; category master; product/service catalogue; moderation and listing publication; search/filter; family-aware cart; per-vendor order creation; order status; enquiry/booking; admin portal MVP; audit trail; RLS/pgTAP coverage.
### Stage 1C — transactions
Payment adapter abstraction for platform checkout and direct vendor handoff; provider webhook verification; idempotency; refunds; settlement and commission ledger; reconciliation. Enable each payment route only after merchant/vendor agreements and legal review.
### Stage 1D — regulated verticals
Medical-device compliance evidence and expiry controls; healthcare-provider credential verification; diagnostics/home-care workflows; insurance partner quote/enquiry integration with authorised distribution and disclosures.
### Stage 1E — scale
Recommendations with explicit consent, loyalty/rewards integration, vendor analytics, fulfilment integrations, ratings moderation and operational reporting.

## Release gates
- Security: RLS/grants and negative tests for every exposed table; no cross-family order leakage; vendor A cannot access vendor B; customer cannot change prices/status/payment state.
- Payments: signed webhook validation, idempotency, reconciliation and refund tests; no payment credentials stored.
- Compliance: vendor and listing approval before publication; expired licences automatically pause regulated listings; insurance flows disabled until authorisation confirmed.
- Quality: Android build/tests, admin portal tests, migration dry-run and Supabase security advisors before production.
