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

## Codity 4.0.0 — Monochrome Glass / Android-first refresh

- Replaced the teal/charcoal presentation with a black-and-white visual system, larger touch targets, glass-effect cards, improved spacing, and a floating bottom navigation dock.
- Added a first-run welcome screen with Discord sign-in and offline/guest entry.
- Surfaced Discord profile name, username, and avatar in the app header after OAuth linking; GitHub profile name, username, and avatar are shown when Discord is not linked.
- Improved GitHub Device Flow with a dedicated verification action and authenticated profile display. Requests `offline_access` only for expiring user tokens; repository access comes from the GitHub App permissions and installation.
- Added an Android Discord RPC service binding and a basic Rich Presence editor for activity details/state and session start time. This uses the Discord Social SDK RPC Binder contract shipped in the bundled SDK; it is experimental until verified with the target Discord Android app and a real registered application.
- Version bumped to 4.0.0 (versionCode 7).
- The UI uses original inline vector glyphs rather than bundling Flaticon downloads. Confirm an appropriate Flaticon distribution license before including downloaded assets in a redistributed APK/source archive.

## Verification notes

- JavaScript syntax check passes with Node.js.
- Android manifest XML parses successfully.
- Android Gradle compilation, Discord OAuth callback, GitHub Device Flow, and Android RPC were not run in this environment. The RPC protocol payload and device compatibility must be tested on the target Android phone with Discord installed and signed in.
