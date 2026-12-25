# ZeroTelemetry

**Auth-only networking for Minecraft 26.3 (Fabric).** Zero dependencies (does not require Fabric API).

ZeroTelemetry cuts off every non-essential outbound request to Microsoft/Mojang at the Java chokepoints — telemetry, local telemetry log directories, chat reporting, chat-signing keypairs, Realms, Friends/Presence, Xbox blocklist sync, and Mojang's server blocklist — while keeping normal online-mode server authentication, skins, and server transfers/redirects working untouched.

## What It Blocks (Default)

| Feature | Blocked Endpoints / Code Paths |
|---|---|
| **Telemetry & User Attributes** | `Minecraft.allowsTelemetry/extraTelemetryAvailable/telemetryOptInExtra`, `UserApiService.newTelemetrySession` (`TelemetrySession.DISABLED`), `TelemetryLogManager.open` (no `logs/telemetry/` dir), `fetchProperties` (`/player/attributes`), `refreshBlockList` (Xbox blocklist) |
| **Chat Reporting** | `UserApiService.reportAbuse` (no-op, `canSendReports=false`), unverified chat badges, Pause menu Player Reporting icon (preserves Social Interactions / Hide) |
| **Chat-Signing Keypairs** | `AccountProfileKeyPairManager.prepareKeyPair` / `shouldRefreshKeyPair` (`api.minecraftservices.com/player/certificates`) — **configurable** |
| **Realms** | `RealmsAvailability.get`, `RealmsClient.fetchFeatureFlags`, `sendPingResults`, `execute(Request<?>)` (`pc.realms.minecraft.net`), TitleScreen Realms button & notifications |
| **Friends & Presence** | `MinecraftServicesDiscoveryService.createFriendsService` (`getFriends`, `updateAttributes`, `presence`), `PlayerSocialManager` (including blocking `setFriendListEnabled(true)`), `PresenceHandler`, TitleScreen & PauseScreen Friends buttons and hotkey |
| **Mojang Server Blocklist** | `AddressCheck.createFromService` (`sessionserver.mojang.com/blockedservers`) |
| **Bloat Toasts** | Tutorial, recipe, unverified-server, friend-system, and social-interactions toasts |

## What Still Connects (Required for Online-Mode, Skins, and Name Lookups)

With defaults enabled, **only** these Mojang/Microsoft hosts remain reachable:

| Host | Trigger |
|---|---|
| `discovery.minecraftservices.com` | Unauthenticated `GET /minecraft/client` at launch (and every 24h) to discover service URLs |
| `api.minecraftservices.com` | Unauthenticated `GET /publickeys` at launch (and every 24h) to verify skin/cape and profile key signatures |
| `sessionserver.mojang.com` | `GET /session/minecraft/profile/<uuid>` (unauthenticated skins/capes), `POST /session/minecraft/join` (when joining online-mode servers), and `GET /session/minecraft/hasJoined` (when hosting an online-mode LAN/dedicated server) |
| `textures.minecraft.net` | Downloading player skins, capes, and player head textures (`SkinTextureDownloader`) |
| `api.mojang.com` | Username→UUID lookups on cache misses (named player heads, profile command arguments, `PlayerList`) |

Plus whatever game servers, DNS resolvers, or LAN broadcasts you connect to.

## Configuration (`config/zerotelemetry.properties`)

Generated automatically on first launch. Restart after editing. Invalid boolean values log a warning and fall back to defaults.

- **`blockChatSigningKeyPair=true`**: Prevents fetching a Microsoft chat-signing keypair. Public networks and modded/Paper/Velocity servers work normally, but strict vanilla servers with `enforce-secure-profile=true` will kick you with *"Missing profile public key"*. Set to `false` if you need to join those servers (telemetry, reporting, Realms, Friends/Presence, and blocklists stay blocked).
- **`blockTelemetry=true`**: Because `/player/attributes` is not fetched, Microsoft's account-level profanity filter flag is also disabled.
- **`stripServerChatSignatures=false`** (server/LAN opt-in): Converts outgoing player chat packets into unsigned disguised chat (respecting `FilterMask`). Off by default because disguised chat packets omit sender UUIDs, which breaks local Hide/Block for recipients on your LAN/dedicated server.

## Building

```bash
chmod +x build.sh
./build.sh
```

Requires Java 25 and Minecraft 26.3 + Fabric Loader libraries in Prism Launcher (override `JDK` and `PRISM` env vars if needed).

## License

MIT
