# HiPhae Stage 1A / 1B — integrated delivery plan

| Workstream | Stage 1A | Stage 1B |
|---|---|---|
| Android | Preserve login, family onboarding and existing tabs; add Marketplace entry and category shell | Live catalogue, search, filters, cart, checkout route selection, orders, bookings |
| Supabase | Keep family/auth schema unchanged; add reviewed marketplace schema design | Apply migration with explicit grants, RLS, indexes, audit and pgTAP tests |
| Vendor network | Define organization and individual provider eligibility | Vendor signup, team roles, evidence upload, review, approval, suspension |
| Catalogue | Category taxonomy and product/service model | Vendor listings, pricing, stock, availability, moderation |
| Payments | Define both modes; no live payments | Payment adapter, direct vendor handoff, provider checkout, webhook and reconciliation |
| Admin | Define separate portal and RBAC | Vendor, compliance, catalogue, order, payment and audit console |
| Compliance | Define restricted insurance and medical device gates | Evidence validation, expiry handling, regulated listing controls |
| QA | Keep existing auth/family regression coverage | RLS/pgTAP, vendor isolation, family isolation, checkout and webhook tests |

## Acceptance criteria for Stage 1B
- Existing login, sign-up, family creation, Home, Health, Vault, Rewards and More still work.
- Customers can browse only published listings from active vendors.
- Both organization and eligible individual providers can apply; neither can self-approve.
- Vendor accounts can manage only their own listings and orders according to role.
- One order belongs to one vendor; multi-vendor baskets split into vendor orders.
- Customer order history is private to the purchaser and permitted family members.
- Both payment modes are supported, with explicit routing and no card/payment secrets stored.
- Insurance stays enquiry/quote handoff unless legal authorisation and insurer/intermediary integration are approved.
- Every exposed table has explicit grants, RLS policies and allow/deny tests.
- Migration dry-run, Android CI, admin tests and Supabase security advisors pass before release.
