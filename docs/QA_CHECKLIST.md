# Codity v3 QA checklist

## Static checks performed in preparation environment
- [x] JavaScript parser check (`node --check`)
- [x] Android manifest XML parse
- [x] Gradle Kotlin DSL basic text inspection
- [x] SDK JAR archive listing and API signature inspection
- [ ] Kotlin/Android compilation (Gradle + Android SDK unavailable)
- [ ] Unit/instrumentation tests (not configured / no Android runner)
- [ ] Install/launch on Android 11 Galaxy A20s (device unavailable)

## Manual test plan for Android Studio/device
- [ ] Build `:app:assembleDebug`; resolve any SDK/Gradle issues
- [ ] Install and launch; verify bottom navigation and keyboard behavior
- [ ] Create project, edit/save files, background/reopen app, verify autosave
- [ ] Create nested file and preview HTML/CSS/JS project
- [ ] Verify CodeMirror loads over network and fallback editor works offline
- [ ] Test HTML/CSS/JavaScript/JSON/Python modes, Find, save/autosave, and file switching
- [ ] Add/move/select/duplicate/reorder/delete designer objects; test undo/redo and canvas settings
- [ ] Export SVG and generate design.html/design.css; close/reopen project and verify design.json
- [ ] Verify ZIP archive contents and export path workflow
- [ ] Configure Supabase URL + publishable key; test sign-up/sign-in/sign-out/session refresh
- [ ] Enable Supabase Google/GitHub providers; test PKCE callback on device
- [ ] GitHub Device Flow: approve code, verify encrypted token restoration and repository metadata access
- [ ] Verify invalid/expired/denied OAuth states
- [ ] Confirm no repository mutation/push occurs
- [ ] Confirm Discord remains explicitly marked unavailable until callback bridge is supplied and tested

## Security checks
- [ ] Confirm no private key, service-role key, bot token, or AI secret in package
- [ ] Inspect Android Keystore storage behavior on API 30
- [ ] Verify callback URI only accepts expected Supabase callback scheme/host
- [ ] Test malicious path traversal inputs against native project file bridge
- [ ] Review Discord SDK redistribution terms before distributing SDK binaries
