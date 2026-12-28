# HiPhae Native Android — Stage 1A

This is the native Kotlin/Jetpack Compose Android application. The existing Expo prototype at repository root is preserved.

## Requirements
- Android Studio
- Android SDK 36
- JDK 17
- Gradle 8.13+

## Supabase setup
Add these properties to your user-level ~/.gradle/gradle.properties (never commit credentials):
- SUPABASE_URL=https://YOUR_PROJECT.supabase.co
- SUPABASE_PUBLISHABLE_KEY=sb_publishable_...

Apply the existing family foundation migration in a NEW development Supabase project. The Marketplace SQL under ../supabase/design/ is a design proposal only; do not apply it as a migration.

Never use a service-role key in the Android application.

## Run
Open android-native in Android Studio, sync Gradle and run on an emulator/device.

## Stage 1A included
- Email/password signup and sign-in
- Verification-aware sign-up message and session check
- Family creation using the atomic database RPC
- Live family list on the dashboard
- Existing Home, Health, Vault, Rewards and More navigation preserved
- Marketplace navigation destination with category discovery shell
- Basic authentication validation unit tests

## Marketplace status
The Marketplace screen is a UI foundation only. It does not yet load a live catalogue, create carts/orders, process payments, or complete insurance sales. See:
- ../docs/marketplace-architecture.md
- ../docs/stage-1a-1b-marketplace-roadmap.md
- ../supabase/design/marketplace_stage1b_schema.sql
- ../admin-portal/README.md

## Not yet included
Vendor registration/verification, invitations, individual health-data sharing authorization, live marketplace catalogue, cart/checkout, payment integrations, admin portal runtime, medical records, vault storage/OCR and insurance partner workflows.

## Verification status
The Marketplace navigation and architecture files have been committed to the Stage 1A development branch. Android build, unit tests and SQL execution must pass in CI/development environments before release. The marketplace SQL is not an applied migration and intentionally has no client grants or RLS policies yet; these must be designed and tested before exposing any marketplace tables through the Data API.
