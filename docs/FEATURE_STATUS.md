# Codity 4.0.0 — feature status

**Implemented in source** does not mean tested on a physical device. The current source has not been compiled by an Android SDK in this environment.

| Area | Status | Detail |
|---|---|---|
| Android shell | Implemented in source; build pending | Kotlin Activity, local WebView UI, Android 11 target compatibility. |
| UI / branding | Implemented in source; device QA pending | Monochrome black-and-white redesign, larger touch targets, glass cards, welcome/login first impression, floating bottom dock. |
| Local project manager | Partial | Create/list/open/read/write/rename/delete; nested file creation and ZIP archive generation. |
| Code editor | Implemented in source; device QA pending | CodeMirror 6 with HTML/CSS/JavaScript/JSON/Python modes, search, line numbers, formatting helpers, save/autosave; textarea fallback. No LSP/debugger. |
| Preview | Partial | Sandboxed HTML/CSS/JS preview; not a framework/build runner. |
| Visual designer | Starter implementation | SVG artboard, basic shapes, drag, properties, layers, undo/redo, export. Not a full Figma replacement. |
| API tester / toolbox | Partial | HTTP tester and JSON/Base64/URL/UUID/color utilities. |
| Secure storage | Implemented in source; device verification pending | AES-GCM with Android Keystore. |
| Supabase Auth | Implemented in source; live provider verification pending | Email/password, refresh restore, PKCE OAuth. Requires user's Supabase project configuration. |
| GitHub account linking | Implemented in source; live provider verification pending | GitHub Device Flow, encrypted token storage, profile name/avatar, repository metadata/access check. Requires the configured GitHub App client ID and Device Flow enabled. |
| Git operations | Not implemented | No local clone/fetch/commit/branch/pull/push engine in Codity. GitHub account linking is not the same as a full Git client. |
| Discord account linking | Implemented in source; live verification pending | OAuth2 Authorization Code + PKCE with `identify`; fetches `/users/@me`; refreshes token; encrypted storage; profile name/username/avatar display. Requires exact redirect URI and Public Client configuration in Discord Developer Portal. |
| Discord Rich Presence RPC | Experimental source implementation; not verified | Binds to Discord Android Social SDK RPC service and sends a basic activity payload. Requires a compatible Discord Android app signed in and the registered application ID. Confirm behavior on-device before claiming production support. |
| Termux runtime | Partial | Detects Termux/permission and launches user-entered commands. No output capture or Codity project-folder sync. |
| AI assistant | Not implemented | No provider or code-generation workflow. |
| APK build / device QA | Not verified here | Use the existing GitHub Actions workflow to build the debug APK; test on the target phone. |

## Discord configuration

OAuth redirect URI:

`discord-1585702042154959121:/authorize/callback`

Enable Public Client and register the redirect URI in the Discord Developer Portal. Account linking uses the `identify` scope. Rich Presence RPC is separate and should be tested with Discord installed and signed in.

## GitHub configuration

The GitHub App's OAuth Client ID is configured in the app source. Device Flow must be enabled. The current connection requests `offline_access` for expiring tokens. GitHub App permissions (not OAuth scopes) determine repository access, subject to the app installation. No push or repository mutation is performed by the GitHub linking screen.

## Icon licensing

The floating dock currently uses original inline vector glyphs. No Flaticon assets are embedded. Before adding downloaded Flaticon assets to a source archive or APK distributed to others, confirm that the selected license explicitly permits that distribution and add the required attribution where applicable.
