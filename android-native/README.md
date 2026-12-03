# HiPhae Native Android — Stage 1A
This is the native Kotlin/Jetpack Compose Android app. The existing Expo prototype at repository root is preserved.
## Requirements
Android Studio, Android SDK 36, JDK 17, Gradle 8.13+.
## Supabase setup
Add to user-level ~/.gradle/gradle.properties (never commit credentials):
SUPABASE_URL=https://YOUR_PROJECT.supabase.co
SUPABASE_PUBLISHABLE_KEY=sb_publishable_...
Apply ../supabase/migrations/202612040001_hiphae_stage1a_auth_family.sql in a NEW Supabase development project.
Never use a service-role key in the Android app.
## Run
Open android-native in Android Studio, sync Gradle and run on an emulator/device.
## Included
Email/password signup/signin, verification-aware signup message, session check, family creation, family listing from Supabase, five-tab shell, basic validation unit tests.
## Not yet included
Invitations, per-person health sharing authorization, health records, vault storage/OCR, insurance workflows. Migration/build/tests have not been run here; verify against a disposable project before using real data.
