package dev.zerotelemetry;

import com.mojang.authlib.exceptions.AuthenticationException;
import com.mojang.authlib.minecraft.TelemetrySession;
import com.mojang.authlib.minecraft.UserApiService;
import com.mojang.authlib.minecraft.report.AbuseReportLimits;
import com.mojang.authlib.services.FriendsService;
import com.mojang.authlib.services.request.AbuseReportRequest;
import com.mojang.authlib.services.response.FriendData;
import com.mojang.authlib.services.response.KeyPairResponse;
import com.mojang.authlib.services.response.PresenceResponse;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.Executor;
import java.util.function.Consumer;
import net.minecraft.client.multiplayer.resolver.AddressCheck;
import net.minecraft.client.multiplayer.resolver.ResolvedServerAddress;
import net.minecraft.client.multiplayer.resolver.ServerAddress;

public final class ZeroTelemetryStubs {
    private ZeroTelemetryStubs() {}

    public static UserApiService.UserProperties localProps(ZeroTelemetryConfig cfg) {
        EnumSet<UserApiService.UserFlag> flags = EnumSet.of(
            UserApiService.UserFlag.SERVERS_ALLOWED,
            UserApiService.UserFlag.CHAT_ALLOWED
        );
        if (!cfg.blockRealms) {
            flags.add(UserApiService.UserFlag.REALMS_ALLOWED);
        }
        if (!cfg.blockFriendsAndPresence) {
            flags.add(UserApiService.UserFlag.FRIENDS_ENABLED);
            flags.add(UserApiService.UserFlag.ACCEPT_FRIEND_INVITES);
        }
        return new UserApiService.UserProperties(Set.copyOf(flags), Map.of());
    }

    public static UserApiService createSilentUserApi(ZeroTelemetryConfig cfg) {
        UserApiService.UserProperties props = localProps(cfg);
        return new UserApiService() {
            @Override
            public UserProperties fetchProperties() {
                return props;
            }

            @Override
            public boolean isBlockedPlayer(UUID uuid) {
                return false;
            }

            @Override
            public void refreshBlockList() {}

            @Override
            public TelemetrySession newTelemetrySession(Executor executor) {
                return TelemetrySession.DISABLED;
            }

            @Override
            public KeyPairResponse getKeyPair() {
                return null;
            }

            @Override
            public void reportAbuse(AbuseReportRequest request) {}

            @Override
            public boolean canSendReports() {
                return false;
            }

            @Override
            public AbuseReportLimits getAbuseReportLimits() {
                return UserApiService.OFFLINE.getAbuseReportLimits();
            }
        };
    }

    public static UserApiService wrapUserApiService(UserApiService delegate) {
        ZeroTelemetryConfig cfg = ZeroTelemetryConfig.get();
        if (cfg.blockTelemetry && cfg.blockChatReporting && cfg.blockChatSigningKeyPair) {
            return createSilentUserApi(cfg);
        }
        UserApiService.UserProperties props = localProps(cfg);
        return new UserApiService() {
            @Override
            public UserProperties fetchProperties() throws AuthenticationException {
                return cfg.blockTelemetry ? props : delegate.fetchProperties();
            }

            @Override
            public boolean isBlockedPlayer(UUID uuid) {
                return !cfg.blockTelemetry && delegate.isBlockedPlayer(uuid);
            }

            @Override
            public void refreshBlockList() {
                if (!cfg.blockTelemetry) {
                    delegate.refreshBlockList();
                }
            }

            @Override
            public TelemetrySession newTelemetrySession(Executor executor) {
                return cfg.blockTelemetry ? TelemetrySession.DISABLED : delegate.newTelemetrySession(executor);
            }

            @Override
            public KeyPairResponse getKeyPair() {
                return cfg.blockChatSigningKeyPair ? null : delegate.getKeyPair();
            }

            @Override
            public void reportAbuse(AbuseReportRequest request) {
                if (!cfg.blockChatReporting) {
                    delegate.reportAbuse(request);
                }
            }

            @Override
            public boolean canSendReports() {
                return !cfg.blockChatReporting && delegate.canSendReports();
            }

            @Override
            public AbuseReportLimits getAbuseReportLimits() {
                return cfg.blockChatReporting
                    ? UserApiService.OFFLINE.getAbuseReportLimits()
                    : delegate.getAbuseReportLimits();
            }
        };
    }

    public static final AddressCheck ALLOW_ALL = new AddressCheck() {
        @Override
        public boolean isAllowed(ResolvedServerAddress addr) {
            return true;
        }

        @Override
        public boolean isAllowed(ServerAddress addr) {
            return true;
        }
    };

    public static final FriendsService SILENT_FRIENDS_SERVICE = new FriendsService() {
        @Override
        public ResultCode getFriendData(Consumer<FriendData> consumer) {
            return ResultCode.SERVICE_NOT_AVAILABLE;
        }

        @Override
        public ResultCode removeFriend(UUID uuid) {
            return ResultCode.SERVICE_NOT_AVAILABLE;
        }

        @Override
        public ResultCode acceptIncomingFriendRequest(UUID uuid) {
            return ResultCode.SERVICE_NOT_AVAILABLE;
        }

        @Override
        public ResultCode declineIncomingFriendRequest(UUID uuid) {
            return ResultCode.SERVICE_NOT_AVAILABLE;
        }

        @Override
        public ResultCode sendFriendRequest(String name) {
            return ResultCode.SERVICE_NOT_AVAILABLE;
        }

        @Override
        public ResultCode sendFriendRequest(UUID uuid) {
            return ResultCode.SERVICE_NOT_AVAILABLE;
        }

        @Override
        public ResultCode revokeOutgoingFriendRequest(UUID uuid) {
            return ResultCode.SERVICE_NOT_AVAILABLE;
        }

        @Override
        public ResultCode updateFriendSettings(boolean allowFriends, boolean acceptInvites) {
            return ResultCode.SERVICE_NOT_AVAILABLE;
        }

        @Override
        public PresenceResponse presence(String status) {
            return PresenceResponse.empty();
        }
    };
}
