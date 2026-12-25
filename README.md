# ZeroTelemetry

Blocks Minecraft's telemetry and other non-essential Mojang/Microsoft traffic. Login, multiplayer, and skins still work.

**Minecraft 26.3 · Fabric · No Fabric API required**


> **Modrinth Edition (Rule 1.12 compliant):** This build leaves Mojang's server blocklist untouched to comply with Modrinth Rule 1.12. For the full build (including optional server blocklist blocking), see [GitHub Releases](https://github.com/La5u/ZeroTelemetry/releases).

## Blocks by default
- Telemetry and local telemetry logs (`logs/telemetry/`)
- Chat reporting and chat-signing key downloads
- Realms
- Friends and presence sharing
- Xbox blocklist sync
- Tutorial, recipe, and chat-warning popups

Toggle any of these in `config/zerotelemetry.properties` (generated on first launch; restart after editing).

## Know before you install
- **Can't chat on a server?** Dedicated servers default to `enforce-secure-profile=true` and reject unsigned chat. Set `blockChatSigningKeyPair=false`.
- **Account attributes aren't fetched.** With `blockTelemetry=true`, the client ignores account-level chat/multiplayer restrictions, ban notices, the profanity filter, and Xbox blocks.
- **Chat markers are hidden**, including the "modified by server" marker (`blockChatReporting=false` restores them). Disabling reporting locally does not stop other players from reporting signed messages.
- **Launcher not affected.** This mod only covers the game client/server.

## Still connects to
- `discovery.minecraftservices.com` — service URLs
- `api.minecraftservices.com` — public keys only
- `sessionserver.mojang.com` — server login, profiles, and Mojang's server blocklist
- `textures.minecraft.net` — skins and capes
- `api.mojang.com` — player name lookups

Plus whatever game servers you join.

## Servers (optional)
Client-side by default; optional on servers. Setting `stripServerChatSignatures=true` converts outgoing player chat to unsigned chat, which breaks recipient-side Hide/Block (`false` by default).

## Building
Run `./build.sh` (Linux, Python 3, JDK 25, and a Prism Launcher instance named `26.3` with Fabric).

MIT License.
