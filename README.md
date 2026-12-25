# Codity Studio 4.0.0

**Made to Create.** An Android-first pocket creative studio for code, visual design, developer tools, and service integrations.

## Build

This project uses Android Gradle Plugin 8.7.3, Kotlin 2.0.21, Java 17, and compile SDK 35. The source archive intentionally does not include a Gradle wrapper. The supplied GitHub Actions workflow can install Gradle on the hosted runner and build `:app:assembleDebug`.

```bash
gradle --no-daemon clean :app:assembleDebug
```

Output: `app/build/outputs/apk/debug/app-debug.apk`.

## Android target

- Minimum SDK: 23
- Target SDK: 32
- Package: `com.codity.studio`
- Version: 4.0.0 (versionCode 7)

## Integrations

- GitHub Device Flow account linking and repository metadata/access inspection.
- Discord OAuth2 Authorization Code + PKCE account linking and profile display.
- Experimental Android Discord Social SDK RPC Rich Presence bridge.
- Supabase authentication (requires user-provided project URL and publishable/anon key).
- Optional Termux command launch bridge.

## Important limitations

GitHub account linking is not a full local Git client. Codity does not yet implement local clone/fetch/commit/branch/pull/push. Discord RPC is experimental and must be tested against the compatible Discord Android app. The UI redesign and integrations have not been compiled or device-tested in this environment. See `docs/FEATURE_STATUS.md` before treating any feature as release-ready.

Never bundle service-role keys, Discord bot tokens, OAuth client secrets, GitHub private keys, or provider secrets in the APK.
