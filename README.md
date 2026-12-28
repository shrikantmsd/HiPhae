# HiPhae

HiPhae is a family health, protection and commerce ecosystem. The repository preserves the existing Expo/React Native prototype and adds a native Kotlin/Jetpack Compose Android foundation under android-native/.

## Product areas
- Family health and care coordination
- Family protection and document Vault
- Rewards and wellness
- Marketplace for products and services: insurance discovery/enquiries, medical devices, diagnostics, home-care equipment/services and wellness products

## Marketplace business model
- Hybrid: HiPhae-owned inventory plus third-party vendor listings.
- Vendor eligibility: organizations and eligible individual providers, subject to category-specific verification.
- Payments: platform checkout and direct vendor payment, selected by transaction and regulatory/contractual constraints.
- Insurance is initially a compliant discovery and enquiry/quote handoff, not an unrestricted product checkout.

See docs/marketplace-architecture.md and docs/stage-1a-1b-marketplace-roadmap.md for the approved architecture and delivery plan. The Supabase schema proposal is in supabase/design/marketplace_stage1b_schema.sql and is not yet a migration.

## Existing Expo prototype
Run the existing web prototype with Node.js 22.13+:
```bash
npm install
npm run start
```

## Native Android app
Open android-native/ in Android Studio with JDK 17 and Android SDK 36. Configure Supabase URL and publishable key in user-level Gradle properties. See android-native/README.md.

Never commit Supabase credentials or place a service-role key in a mobile or browser client.
