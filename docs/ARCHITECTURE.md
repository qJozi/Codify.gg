# Codity v3 architecture

- **Android host (`MainActivity.kt`)**: Activity lifecycle, WebView hosting of packaged assets, deep-link dispatch, private project filesystem, archive generation, explicit external browser launch, and a narrow JavaScript bridge.
- **Credential boundary**: integration tokens/sessions are passed to native `secureStore`/`secureRead`/`secureDelete`. Native code encrypts values with AES-GCM and a non-exportable Android Keystore AES key. Web UI never receives a raw keystore key.
- **Web UI (`assets/web`)**: navigation, local project UX, editor, simple HTML/CSS/JS preview, SVG designer, API tester, toolbox, settings, Supabase Auth REST/PKCE client, and GitHub Device Flow client.
- **Project model**: each local project is a private app-files directory. Files are path-confined to that root. Designer document is persisted as `design.json`; generated output is a separate `design.html` to avoid overwriting hand-authored source.
- **External services**: Supabase Auth uses the project URL and public publishable/anon key entered by the user. GitHub Device Flow uses the public GitHub App Client ID. No private app key/service-role key is embedded. Discord SDK binaries are present but auth is not wired because the supplied callback API requires an unavailable native callback handle.
- **Runtime boundary**: no unrestricted shell is bridged from WebView. The current preview is an iframe rendering static project files; it is not a build daemon or language runtime.

## Trust boundaries

The WebView loads only `file:///android_asset/web/...`. External page navigation is blocked by `WebViewClient`; OAuth URLs are opened only through a validated HTTP(S) native method. Project paths are canonicalized and confined to the selected project. Integration token persistence is native and encrypted at rest on supported Android devices.
