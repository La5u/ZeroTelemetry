package dev.zerotelemetry;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ZeroTelemetryConfig {
    public static final Logger LOGGER = LoggerFactory.getLogger("ZeroTelemetry");
    private static volatile ZeroTelemetryConfig instance;

    public final boolean blockTelemetry;
    public final boolean blockChatSigningKeyPair;
    public final boolean blockChatReporting;
    public final boolean stripServerChatSignatures;
    public final boolean blockRealms;
    public final boolean blockFriendsAndPresence;
    public final boolean blockMojangServerBlocklist;
    public final boolean hideBloatToasts;

    private ZeroTelemetryConfig(
        boolean blockTelemetry,
        boolean blockChatSigningKeyPair,
        boolean blockChatReporting,
        boolean stripServerChatSignatures,
        boolean blockRealms,
        boolean blockFriendsAndPresence,
        boolean blockMojangServerBlocklist,
        boolean hideBloatToasts
    ) {
        this.blockTelemetry = blockTelemetry;
        this.blockChatSigningKeyPair = blockChatSigningKeyPair;
        this.blockChatReporting = blockChatReporting;
        this.stripServerChatSignatures = stripServerChatSignatures;
        this.blockRealms = blockRealms;
        this.blockFriendsAndPresence = blockFriendsAndPresence;
        this.blockMojangServerBlocklist = blockMojangServerBlocklist;
        this.hideBloatToasts = hideBloatToasts;
    }

    public static ZeroTelemetryConfig get() {
        ZeroTelemetryConfig cfg = instance;
        if (cfg == null) {
            synchronized (ZeroTelemetryConfig.class) {
                cfg = instance;
                if (cfg == null) {
                    cfg = load();
                    instance = cfg;
                }
            }
        }
        return cfg;
    }

    private static ZeroTelemetryConfig load() {
        Path path = FabricLoader.getInstance().getConfigDir().resolve("zerotelemetry.properties");
        Properties props = new Properties();
        if (Files.exists(path)) {
            try (InputStream in = Files.newInputStream(path)) {
                props.load(in);
            } catch (IOException | IllegalArgumentException e) {
                LOGGER.warn("Failed to read {}, using defaults", path, e);
                props.clear();
            }
        }

        ZeroTelemetryConfig cfg = new ZeroTelemetryConfig(
            parseBool(props, "blockTelemetry", true),
            parseBool(props, "blockChatSigningKeyPair", true),
            parseBool(props, "blockChatReporting", true),
            parseBool(props, "stripServerChatSignatures", false),
            parseBool(props, "blockRealms", true),
            parseBool(props, "blockFriendsAndPresence", true),
            parseBool(props, "blockMojangServerBlocklist", true),
            parseBool(props, "hideBloatToasts", true)
        );

        if (!Files.exists(path)) {
            writeDefault(path, cfg);
        }
        return cfg;
    }

    private static boolean parseBool(Properties props, String key, boolean fallback) {
        String val = props.getProperty(key);
        if (val == null) {
            return fallback;
        }
        String trimmed = val.trim();
        if ("true".equalsIgnoreCase(trimmed)) {
            return true;
        }
        if ("false".equalsIgnoreCase(trimmed)) {
            return false;
        }
        LOGGER.warn("Invalid boolean '{}' for '{}'; keeping default ({})", val, key, fallback);
        return fallback;
    }

    private static void writeDefault(Path path, ZeroTelemetryConfig cfg) {
        String content = """
            # ZeroTelemetry configuration (restart required after edits)
            # Blocks Minecraft telemetry and non-essential Mojang/Microsoft traffic
            # while keeping login, multiplayer, and skins working.

            # Block Microsoft/Mojang telemetry sessions, local logs/telemetry/ directory,
            # /player/attributes, and Xbox blocklist sync.
            # NOTE: Skipping /player/attributes ignores client-side account restrictions
            # (parental controls, ban notices, profanity filter, and Xbox blocks).
            blockTelemetry=%s

            # Block fetching Microsoft chat-signing keypairs (api.minecraftservices.com/player/certificates).
            # NOTE: Dedicated servers default to enforce-secure-profile=true and reject unsigned chat.
            # Set this to false if you cannot chat on a server.
            blockChatSigningKeyPair=%s

            # Disable client chat reporting (no-op reportAbuse), hide chat verification/modified-by-server
            # markers, and hide the Player Reporting icon in the Pause menu (keeps Social Interactions / Hide).
            blockChatReporting=%s

            # Server/LAN only: convert outgoing player chat packets to unsigned system/disguised chat
            # and suppress the unverified-server toast for joining clients.
            # NOTE: Default false because disguised chat has no sender UUID, which breaks local Hide/Block
            # for other players on your LAN/dedicated server.
            stripServerChatSignatures=%s

            # Block all Realms HTTP requests (fetchFeatureFlags, ping results, execute) and hide Realms UI
            blockRealms=%s

            # Block Friends/Presence service (getFriends, updateAttributes, presence POSTs) and hide Friends UI/hotkey
            blockFriendsAndPresence=%s

            # Block fetching sessionserver.mojang.com/blockedservers
            blockMojangServerBlocklist=%s

            # Hide tutorial, recipe, unverified-chat, and social/friend notification toasts
            hideBloatToasts=%s
            """.formatted(
            cfg.blockTelemetry,
            cfg.blockChatSigningKeyPair,
            cfg.blockChatReporting,
            cfg.stripServerChatSignatures,
            cfg.blockRealms,
            cfg.blockFriendsAndPresence,
            cfg.blockMojangServerBlocklist,
            cfg.hideBloatToasts
        );
        try {
            Files.createDirectories(path.getParent());
            Files.writeString(path, content, StandardCharsets.UTF_8);
        } catch (IOException e) {
            LOGGER.warn("Failed to write default config to {}", path, e);
        }
    }
}
