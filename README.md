# codity. — Made to Create · v3.0.0

Codity v3 is an Android Studio project for a mobile-first local web-development workspace. It targets Android 11 / Samsung Galaxy A20s (min SDK 23, target SDK 32) and uses a native Kotlin shell with a local WebView UI.

## Included and implemented in this source

- Native Android application shell and local asset origin; external navigation is blocked except explicit HTTPS/HTTP launch through the bridge.
- Local private project storage: create/list/open/read/write, nested file creation through the editor, rename, delete with confirmation, and ZIP archive generation in app cache.
- Advanced IDE using CodeMirror 6 (HTML, CSS, JavaScript, JSON and Python language modes), search panel, line numbers, active-line highlighting, indentation, formatting helpers, file selection, save and debounced autosave. CodeMirror packages are loaded from version-pinned esm.sh URLs; when offline or blocked, the built-in textarea editor remains available. No language server, LSP autocomplete or debugger is included.
- HTML/CSS/JS preview assembled from the project's `index.html`, `style.css`, and `app.js`; it is not a framework or multi-process build runner.
- Visual SVG designer with adjustable canvas size/background/grid, rectangles, ellipses, text and lines, touch dragging, layer selection/reordering, duplicate/delete, precise position/size/fill/radius/text properties, undo/redo, persisted `design.json`, and SVG/HTML/CSS export.
- HTTP API tester and small JSON/Base64/URL/UUID/color toolbox (network access is subject to endpoint CORS and Android WebView behavior).
- Six selectable color palettes (Midnight, Nebula, Matrix, Snow, Amber, Cyber).
- Native AES-GCM secret storage backed by a non-exportable Android Keystore AES key. Supabase and GitHub session data are written through this bridge on Android.
- Supabase email/password sign-in, sign-up, sign-out, refresh-token restoration, and PKCE OAuth authorization-code callback exchange for Google/GitHub providers. The user must enter the project URL and publishable/anon key in Integrations. Never enter a service-role key.
- GitHub App Device Flow using the configured public client ID, verification code, polling interval/expiry handling, token storage through Android Keystore, and authenticated repository metadata lookup. No push or repository mutation is performed.
- Supplied Discord SDK Java/JAR/native artifacts are packaged for inspection; no successful Discord login/presence is claimed (see below).

## Build the APK (manual step)

1. Extract this ZIP on a computer and open the `Codity` folder in Android Studio (not the ZIP itself).
2. Install JDK 17, Android SDK Platform 35, and Android SDK Build-Tools 35.x using SDK Manager.
3. Ensure Gradle 8.9 is available to Android Studio and allow Android Gradle Plugin 8.7.3 / Kotlin plugin 2.0.21 to download from Google Maven Central.
4. Sync the project, then select **Build → Build Bundle(s) / APK(s) → Build APK(s)** or run `:app:assembleDebug`.
5. Install `app/build/outputs/apk/debug/app-debug.apk` on the Android phone.

This environment has no Gradle executable or Android SDK, so **an APK was not built and the project was not installed or device-tested here**. The ZIP is the Android Studio source project, not a prebuilt APK.

## Manual setup you must do after building

- **Android build:** install Android Studio, JDK 17, SDK Platform 35 and Build-Tools 35.x; sync/download the Gradle plugins; build and install the debug APK.
- **CodeMirror:** connect the phone to the internet the first time the editor opens so it can fetch its pinned CodeMirror 6 modules from esm.sh. If unavailable, the offline textarea fallback remains usable.
- **Supabase:** enter your project URL and publishable/anon key in Integrations; enable the OAuth providers you intend to use and configure their provider credentials/callbacks in Supabase. Do not use a service-role key.
- **GitHub:** approve the GitHub Device Flow on GitHub when prompted. Repository metadata lookup is available; local Git operations are not in this release.
- **Discord:** the current native Discord PKCE flow uses `discord-1585702042154959121:/authorize/callback`. Registering that custom URI in Discord's OAuth2 redirect list and completing a real device login still need verification. The Supabase callback URL is separate and does not replace this custom URI for the direct native flow. If Discord's portal rejects the custom URI, leave Discord login unconfigured for now rather than changing the existing Supabase callback.
- **Termux:** install Termux from a trusted source, open it once, enable `allow-external-apps = true` in `~/.termux/termux.properties`, restart Termux, then grant Codity **Run commands in Termux environment** in Android App info. Codity project files are not yet shared with Termux.
- **Backup:** export project ZIPs before uninstalling Codity; app-private project files are removed when the app is uninstalled.

## Configure Supabase

In the app's Integrations screen, enter the Supabase project URL and public publishable/anon key. The callback is `codity://auth/callback`; it is registered in the Android manifest. Password sign-in/sign-up and PKCE OAuth flows use Supabase Auth HTTP endpoints. Access/refresh session data is encrypted using the Android Keystore bridge on device. Supabase provider configuration (Google/GitHub) must be enabled in the Supabase project. The current build does not include a service-role key.

## GitHub

The GitHub App Device Flow uses the supplied public Client ID. The user must approve the device code at GitHub. The returned user access token is encrypted using Android Keystore on device. The repository lookup checks metadata/permissions. **Local Git clone/fetch/commit/merge/rebase and remote push/pull are not implemented.** The app never pushes automatically.

## Discord

The supplied archive's JAR exposes `AuthenticationActivity.authorize(Activity, String, AuthenticationClientCallback)`, but the callback constructor accepts a native callback handle. The archive supplied here does not provide a public Java factory or sample showing how a valid native callback handle is created. Codity does not invent one, invoke an unsafe placeholder, or claim login works. The packaged SDK also does not make an Android app automatically appear as desktop Discord Rich Presence. The SDK redistribution/partner license must be reviewed before distribution.

## Runtime / Termux

The Runtime screen detects the Termux package and whether Android has granted Codity `com.termux.permission.RUN_COMMAND`. It can open Termux and launch a user-entered command in a foreground Termux shell session through the documented `com.termux.app.RunCommandService` API. Termux must have `allow-external-apps = true` configured in `~/.termux/termux.properties`, and the Android permission must be granted manually in Codity's App info. Command output is shown in Termux; Codity does not yet capture it in-app.

The current Codity projects directory is private to Codity, so Termux commands currently run from the Termux home (or a user-entered Termux working directory) and cannot directly access an open Codity project. Project-folder sharing, process/session tracking, in-app stdout/stderr, package/toolchain inventory, and stop/restart controls remain future work. The editor preview is not a Node/React/Vue/Svelte/Python/Java/C++ runtime.

## Security notes

- GitHub user tokens and Supabase sessions use AES-GCM with a non-exportable Android Keystore key on device.
- Supabase URL and publishable key are public client configuration and are stored as app UI configuration; do not enter secrets there.
- Never bundle GitHub private keys, service-role keys, Discord bot tokens, AI provider keys, or OAuth client secrets.
- No arbitrary shell API is exposed to JavaScript.
- The WebView only loads packaged local assets. External OAuth links are opened explicitly through Android.
- Android backup is disabled. Export backups before uninstalling if local projects matter.

## IDE and visual designer (v3.1.0)

The editor uses CodeMirror 6 when the device can reach the pinned esm.sh package URLs. The fallback editor remains available offline. CodeMirror search is available through the Find button / editor search panel. Language modes: HTML, CSS, JavaScript, JSON and Python. Formatting helpers are intentionally lightweight; they are not full parser-based formatters. No language server, semantic completion, debugger, or build pipeline is included.

The visual designer supports a scalable SVG artboard, background/grid controls, draggable primitive/text layers, editable geometry and fill, layer ordering, duplicate/delete, undo/redo, persistent project design JSON, and SVG/HTML/CSS export. It is a practical starter visual designer, not a Figma-equivalent editor: no bezier pen, component library, constraints, multi-select, or responsive breakpoint system.

## Exact release scope

This is a v3 integrated local IDE foundation with working Supabase Auth and GitHub Device Flow source implementations. It is **not** the full feature-complete product in the long handoff: no language servers, framework build runtimes, local Git engine, advanced bezier/path vector tools, AI assistant, or verified Discord authenticated session. See `docs/FEATURE_STATUS.md` and `docs/QA_CHECKLIST.md`.

### Discord account login

Discord account linking uses mobile OAuth2 Authorization Code + PKCE. See [`docs/DISCORD_LOGIN.md`](docs/DISCORD_LOGIN.md) for the exact redirect URI, Public Client requirement, security design, and verification status.
