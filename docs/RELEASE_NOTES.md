# Codity v3.0.0 — 2026-12-25

- Added Android Keystore-backed AES-GCM storage for named integration sessions.
- Added Supabase email/password auth, sign-up, sign-out, refresh restoration, and PKCE OAuth callback exchange.
- Added GitHub App Device Flow, polling/expiry handling, encrypted token persistence, and repository metadata lookup.
- Added designer model persistence and six selectable color palettes.
- Added editor-side nested file creation.
- Clarified Discord SDK callback limitation and Termux/framework runtime limitations rather than exposing fake controls.
- Android APK build and device testing remain unverified because the preparation environment has no Gradle/Android SDK/device.

## 3.0.1 — Discord account linking

- Added Discord OAuth2 Authorization Code with PKCE for Android.
- Added `discord-1585702042154959121:/authorize/callback` deep-link handling.
- Added native token exchange, refresh, profile lookup and revoke flow.
- Stored Discord token material using the Android Keystore-backed encrypted preference bridge.
- Added Discord connect/disconnect UI and persisted-session restoration.
- Live account authorization and physical-device verification remain pending.


## 3.1.0 — Advanced IDE and Visual Designer
- Added CodeMirror 6 with HTML, CSS, JavaScript, JSON and Python modes plus search. Offline fallback is retained.
- Expanded visual designer with adjustable artboard, background/grid, editable layers, text and shapes, undo/redo, and SVG/HTML/CSS export.
- Build and physical-device verification remain outstanding.
