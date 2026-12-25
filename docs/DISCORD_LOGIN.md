# Discord account login (Android)

Codity implements Discord account linking with OAuth2 Authorization Code + PKCE.

## Discord Developer Portal requirements

For application `1585702042154959121`:

1. In **OAuth2 → Redirects**, add this exact URI:

   `discord-1585702042154959121:/authorize/callback`

2. Enable **Public Client** for a client-side PKCE exchange (no client secret is shipped in the app).
3. Save the application settings.

Discord's mobile Social SDK guide requires a custom mobile redirect and PKCE. See the official [Account Linking on Mobile](https://discord.com/developers/docs/social-sdk/development-guides/account-linking-on-mobile) guide.

## Implemented flow

1. Generate a cryptographically random PKCE verifier and S256 challenge.
2. Generate and persist a random OAuth state value in Android Keystore-encrypted preferences.
3. Open Discord's authorization endpoint with the `identify` scope and the registered mobile redirect.
4. Receive the `discord-1585702042154959121:/authorize/callback` deep link in `MainActivity`.
5. Verify state and exchange the short-lived authorization code using the original PKCE verifier in native Kotlin.
6. Store access and refresh token material in AES-GCM encrypted Android Keystore-backed preferences. Tokens are not passed back to the WebView.
7. Fetch `/users/@me`, display the Discord username, and refresh expired access tokens when a refresh token is available.
8. Disconnect attempts OAuth token revocation and always clears the local encrypted session.

Only the `identify` scope is requested. No Discord bot token, client secret, or private key is embedded.

## Verification status

Static JavaScript syntax and Android manifest XML checks pass. This environment has no Android SDK/Gradle installation and no attached Galaxy A20s, so compilation, live OAuth approval, callback delivery, token exchange, refresh, and logout have not been device-tested. A successful live test requires the two Developer Portal settings above.

This feature links a Discord account and reads the user's profile. It does not claim Social SDK `Client::Connect`, friends/social-layer functionality, or Rich Presence publishing is integrated.
