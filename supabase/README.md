# Supabase Auth setup

The Android app uses the Supabase Auth REST endpoints with the project URL and public publishable/anon key entered in the Integrations screen. Configure `codity://auth/callback` in the Supabase Auth redirect allowlist. Enable the social providers you intend to use. The app implements email/password sign-in, email signup with PKCE confirmation callback, refresh-token restoration, sign-out, and PKCE social OAuth callback exchange.

Never place a Supabase service-role key in the Android client. Session data is stored through the Android Keystore-backed encrypted storage bridge.
