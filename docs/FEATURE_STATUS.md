# Codity v3.1.0 — feature status

Legend: **Implemented in source** means code exists; it does not imply a successful Android build or device test. **Not verified** means the current environment lacked the required runtime/device.

| Area | Status | Detail |
|---|---|---|
| Android shell / branding | Implemented in source; build not verified | Kotlin Activity, local WebView UI, teal/charcoal Codity identity, Android 11 target compatibility. |
| Local project manager | Partial | Create/list/open/read/write/rename/delete; nested file creation via editor; ZIP generation in app cache. No SAF import/export picker, move/copy UI, recycle bin, or duplicate project. |
| Code editor | Implemented in source; CodeMirror network/device test pending | CodeMirror 6, HTML/CSS/JavaScript/JSON/Python language modes, search, line numbers, active line, indentation, lightweight formatting, file selection, save/autosave. Offline textarea fallback. No LSP, debugger, semantic completion, or diagnostics. |
| Preview | Partial | Combines index.html/style.css/app.js in sandboxed iframe. Not a project build, dev server, framework runner, or full routing preview. |
| Visual designer | Implemented starter designer; device QA pending | Resizable SVG artboard, background/grid, rectangle/ellipse/text/line layers, touch drag, property editing, layer ordering, duplicate/delete, undo/redo, project persistence, SVG/HTML/CSS export. No bezier/path editor, components, multi-select, constraints, or responsive breakpoints. |
| Design-to-code | Partial | Emits a separate generated design.html; does not merge into handwritten source. |
| API tester | Partial | HTTP methods and JSON body/response; endpoint CORS/network restrictions apply. No full header/query/auth/history UI. |
| Toolbox | Partial | JSON, Base64, URL, UUID, basic color conversion. |
| Themes | Partial | Six palette choices alter accent/background/panel tokens. Not six fully audited syntax/editor theme systems. |
| Native credential storage | Implemented in source; device verification pending | AES-GCM with Android Keystore key, exposed only through narrow named-key bridge. |
| Supabase Auth | Implemented in source; live provider verification pending | Email/password sign-in, sign-up, sign-out, refresh restore, PKCE OAuth code exchange. Requires user's project URL/key and enabled providers. |
| GitHub Device Flow | Implemented in source; live provider verification pending | Device code, verification URL/code, polling, expiry/denial handling, encrypted user token, repository metadata lookup. |
| Git operations | Not implemented | GitHub Device Flow and repository metadata lookup only; local clone/fetch/commit/branch/pull/push are not implemented. |
| Discord | SDK bundled; login not implemented | SDK Java API inspected. Callback construction requires native handle not exposed by supplied package's Java API. No fake RPC/presence. |
| Termux / runtimes | Partial | Detect Termux and permission; launch explicit user commands in Termux. No in-app output, project-folder sharing, process control, or toolchain inventory. |
| AI assistant | Not implemented | No provider, code generation, or approval diff workflow. |
| Android APK / install / device QA | Not verified | No Gradle executable, Android SDK, emulator, or Galaxy A20s attached to build environment. |

## Discord account linking update (2026-12-25)

- Implemented Android OAuth2 Authorization Code + PKCE sign-in using the Discord public application ID `1585702042154959121`.
- Callback URI: `discord-1585702042154959121:/authorize/callback` (must be registered in the Discord Developer Portal OAuth2 redirect list; Public Client must be enabled for the client-side PKCE exchange).
- Requests the least-privilege `identify` scope; profile is read from `/api/v10/users/@me`.
- Authorization code exchange and refresh run in native Kotlin over HTTPS. Access/refresh token material is stored with the existing AES-GCM Android Keystore bridge; tokens are not returned to JavaScript.
- Added Android deep-link intent filter and callback dispatch, sign-in, session restoration, refresh, profile display and local token revocation on disconnect.
- Not verified on a physical device or against a live Discord application in this environment. Requires the redirect URI above to be registered and a successful Galaxy A20s sign-in test.
- This is account login/account linking, not proof that Discord Social SDK Rich Presence publishing is integrated. The supplied Java wrapper's authentication callback constructor requires a native callback handle; no fake callback is created.


## Termux Runtime Manager — initial bridge (v3.0.2)

- [x] Detect installed Termux package and version.
- [x] Detect Android `RUN_COMMAND` permission grant.
- [x] Open Termux and Codity App info settings.
- [x] Launch explicit user-entered commands in a foreground Termux shell session.
- [x] Provide a basic environment-check command preset.
- [ ] Capture stdout/stderr in Codity.
- [ ] Share/sync Codity private project files into a Termux-accessible workspace.
- [ ] Track sessions and provide stop/restart controls.
- [ ] Detect installed Node/Python/Java/C++ toolchains and versions in-app.

The bridge requires Termux `allow-external-apps = true` and the user-granted `com.termux.permission.RUN_COMMAND` permission. It has not yet been built or device-tested.


## v3.1.0 IDE and designer update
- CodeMirror 6 integration with HTML/CSS/JavaScript/JSON/Python language extensions, editor search, line wrapping, active-line and line-number support. CodeMirror loads from version-pinned esm.sh modules; offline fallback textarea remains. No LSP, debugger, or semantic completion.
- Expanded SVG visual designer: artboard dimensions/background/grid, draggable object layers, text/rectangle/ellipse/line primitives, property editor, layer ordering, duplicate/delete, undo/redo, project-persisted design.json, SVG/HTML/CSS export.
- Build/device verification remains pending in an Android SDK environment.
