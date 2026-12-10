package xaero.pac.teamclaims.gametest;

import com.mojang.authlib.GameProfile;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import xaero.pac.common.claims.player.api.IPlayerChunkClaimAPI;
import xaero.pac.common.server.api.OpenPACServerAPI;
import xaero.pac.common.server.parties.party.api.IServerPartyAPI;
import xaero.pac.common.server.player.config.api.v2.IPlayerConfigAPI;
import xaero.pac.common.server.player.config.api.v2.PlayerConfigOptions;
import xaero.pac.common.server.player.data.ServerPlayerData;
import xaero.pac.common.server.player.data.api.ServerPlayerDataAPI;
import xaero.pac.teamclaims.TeamClaimManager;
import xaero.pac.teamclaims.TeamClaimManager.BudgetSettings;
import xaero.pac.teamclaims.TeamClaimsCommon;

import java.util.List;
import java.util.UUID;

import static xaero.pac.teamclaims.gametest.TeamClaimsLogicTestCases.*;
import static xaero.pac.teamclaims.gametest.TeamClaimsOverviewTestCases.canRun;
import static xaero.pac.teamclaims.gametest.TeamClaimsOverviewTestCases.removePlayerQuiet;
import static xaero.pac.teamclaims.gametest.TeamClaimsOverviewTestCases.run;

/**
 * Dev/test-only, loader-neutral test bodies for the claims admin mode ({@code /oclaims admin-mode}) and acting as
 * another player ({@code /oclaims impersonate}, {@code /oclaims claim as}). A mock player is made an operator for the
 * test and de-opped again on every path. Chunk offset 90000 and up, one per test.
 */
public final class TeamClaimsAdminModeTestCases {

    private TeamClaimsAdminModeTestCases() {}

    private static ServerPlayerData data(ServerPlayer player) {
        return (ServerPlayerData) ServerPlayerDataAPI.from(player);
    }

    private static boolean access(MinecraftServer server, IPlayerConfigAPI config, ServerPlayer player) {
        return OpenPACServerAPI.get(server).getChunkProtection().hasChunkAccess(config, player);
    }

    private static IPlayerConfigAPI configAt(MinecraftServer server, int x, int z) {
        return OpenPACServerAPI.get(server).getChunkProtection().getConfig(claimsAPI(server).get(OVERWORLD, x, z));
    }

    /** Runs a command as the player with permission level 2 (the claim commands rate-limit per tick, so that is reset). */
    private static void command(MinecraftServer server, ServerPlayer player, String command) {
        data(player).getClaimActionRequestHandler().setLastRequestTickCounter(-1);
        run(server, player, 2, command);
    }

    private static String chunkArgs(int x, int z) {
        return (x * 16) + " " + (z * 16) + " " + (x * 16) + " " + (z * 16);
    }

    private static void cleanupPlayer(MinecraftServer server, ServerPlayer player) {
        try {
            data(player).setClaimsAdminMode(false);
            data(player).setClaimsNonallyMode(false);
            data(player).getClaimsImpersonationInfo().reset();
            server.getPlayerList().deop(player.getGameProfile());
        } catch (Exception ignored) {
        }
        removePlayerQuiet(server, player);
    }

    /**
     * In claims admin mode a player has access to a foreign claim and to a team claim of a team they are not in,
     * also with the nonally mode on; without it they have none.
     */
    public static void adminModeHasAccessEverywhere(GameTestHelper helper) {
        MinecraftServer server = helper.getLevel().getServer();
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        GameProfile ownerProfile = profile("T90_Owner");
        UUID ownerId = ownerProfile.getId();
        IServerPartyAPI party = null;
        int x0 = 90000;
        try {
            party = createPartyWithTeam(server, ownerProfile, List.of(profile("T90_Member")));
            String subId = TeamClaimsCommon.getTeamConfigManager().getTeamConfig(party.getId()).getSubConfigId();
            claimsAPI(server).claim(OVERWORLD, ownerId, -1, x0, 0, false);
            claimsAPI(server).claim(OVERWORLD, ownerId, teamSubIndexOf(server, subId, ownerId), x0 + 2, 0, false);
            IPlayerConfigAPI privateConfig = configAt(server, x0, 0);
            IPlayerConfigAPI teamConfig = configAt(server, x0 + 2, 0);
            helper.assertTrue(!access(server, privateConfig, player) && !access(server, teamConfig, player),
                    "test precondition: expected a stranger to have no access to the claims");

            server.getPlayerList().op(player.getGameProfile());
            data(player).setClaimsAdminMode(true);
            helper.assertTrue(access(server, privateConfig, player), "expected admin mode to have access to a foreign claim");
            helper.assertTrue(access(server, teamConfig, player), "expected admin mode to have access to a team claim");
            data(player).setClaimsNonallyMode(true);
            helper.assertTrue(access(server, privateConfig, player) && access(server, teamConfig, player),
                    "expected admin mode to win over the nonally mode");
            data(player).setClaimsAdminMode(false);
            helper.assertTrue(!access(server, privateConfig, player) && !access(server, teamConfig, player),
                    "expected no access once admin mode is off");
            helper.succeed();
        } finally {
            cleanupPlayer(server, player);
            unclaimQuiet(server, x0, 0, x0 + 2, 0);
            if (party != null) disbandPartyQuiet(server, party.getId());
        }
    }

    /**
     * A player without the permission can't run {@code /oclaims admin-mode}, and an admin mode flag they somehow
     * have is revoked the first time it is checked, so it gives no access.
     */
    public static void nonOpCannotUseAdminMode(GameTestHelper helper) {
        MinecraftServer server = helper.getLevel().getServer();
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        UUID ownerId = profile("T91_Owner").getId();
        int x0 = 91000;
        try {
            claimsAPI(server).claim(OVERWORLD, ownerId, -1, x0, 0, false);
            helper.assertTrue(!canRun(server, player, 0, "oclaims admin-mode"), "expected /oclaims admin-mode to be unavailable to a non-op");
            data(player).setClaimsAdminMode(true);
            helper.assertTrue(!access(server, configAt(server, x0, 0), player), "expected a non-op's admin mode flag to give no access");
            helper.assertTrue(!data(player).isClaimsAdminMode(), "expected the admin mode flag of a non-op to be revoked");
            helper.succeed();
        } finally {
            cleanupPlayer(server, player);
            unclaimQuiet(server, x0, 0);
        }
    }

    /**
     * An admin in admin mode, impersonating an offline player (known to the profile cache only), unclaims that
     * player's chunk and claims new ones for them past their claim limit, which they can't without admin mode;
     * {@code claim as}/{@code unclaim as} and {@code clear for} work for the offline player without impersonating.
     */
    public static void adminActsAsOfflinePlayer(GameTestHelper helper) {
        MinecraftServer server = helper.getLevel().getServer();
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        GameProfile offline = profile("T92_Offline");
        UUID oId = offline.getId();
        int x0 = 92000;
        try {
            server.getProfileCache().add(offline);
            TeamClaimsBudgetTestCases.setPrivateLimit(helper, server, oId, PlayerConfigOptions.BONUS_CHUNK_CLAIMS, 1);
            claimsAPI(server).claim(OVERWORLD, oId, -1, x0, 0, false);
            server.getPlayerList().op(player.getGameProfile());
            data(player).setClaimsAdminMode(true);

            command(server, player, "oclaims impersonate " + offline.getName());
            helper.assertTrue(oId.equals(data(player).getClaimsImpersonationInfo().getPlayerId()),
                    "expected /oclaims impersonate to work for an offline player, got " + data(player).getClaimsImpersonationInfo().getPlayerId());

            command(server, player, "oclaims unclaim " + chunkArgs(x0, 0));
            helper.assertTrue(claimsAPI(server).get(OVERWORLD, x0, 0) == null, "expected the offline player's chunk to be unclaimed");
            command(server, player, "oclaims claim " + chunkArgs(x0 + 1, 0));
            assertOwner(helper, server, x0 + 1, oId, "the first claim for the offline player");
            command(server, player, "oclaims claim " + chunkArgs(x0 + 2, 0));
            assertOwner(helper, server, x0 + 2, oId, "the claim past the claim limit of the offline player");

            data(player).setClaimsAdminMode(false);
            command(server, player, "oclaims claim " + chunkArgs(x0 + 3, 0));
            helper.assertTrue(claimsAPI(server).get(OVERWORLD, x0 + 3, 0) == null,
                    "expected the claim limit to apply to the offline player without admin mode");
            data(player).setClaimsAdminMode(true);

            command(server, player, "oclaims impersonate");
            helper.assertTrue(data(player).getClaimsImpersonationInfo().getPlayerId() == null, "expected /oclaims impersonate to stop acting as the player");
            command(server, player, "oclaims claim as " + offline.getName() + " " + chunkArgs(x0 + 4, 0));
            assertOwner(helper, server, x0 + 4, oId, "claim as the offline player");
            command(server, player, "oclaims unclaim as " + offline.getName() + " " + chunkArgs(x0 + 4, 0));
            helper.assertTrue(claimsAPI(server).get(OVERWORLD, x0 + 4, 0) == null, "expected unclaim as the offline player to work");
            command(server, player, "oclaims clear for " + offline.getName() + " confirm");
            helper.assertTrue(claimsAPI(server).getPlayerInfo(oId).getClaimCount() == 0,
                    "expected clear for the offline player to remove their claims, got " + claimsAPI(server).getPlayerInfo(oId).getClaimCount());
            helper.succeed();
        } finally {
            TeamClaimsBudgetTestCases.resetBonusQuiet(server, oId);
            cleanupPlayer(server, player);
            unclaimQuiet(server, x0, 0, x0 + 1, 0, x0 + 2, 0, x0 + 3, 0, x0 + 4, 0);
        }
    }

    /**
     * The team's claim budget stops a claim for a team member, but not one made in admin mode.
     */
    public static void adminModeIgnoresTeamBudget(GameTestHelper helper) {
        MinecraftServer server = helper.getLevel().getServer();
        TeamClaimManager cm = TeamClaimsCommon.getClaimManager();
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        GameProfile ownerProfile = profile("T93_Owner");
        UUID ownerId = ownerProfile.getId();
        IServerPartyAPI party = null;
        int x0 = 93000;
        try {
            server.getProfileCache().add(ownerProfile);
            party = createPartyWithTeam(server, ownerProfile, List.of(profile("T93_Member")));
            cm.setBudgetSettingsOverride(party.getId(), new BudgetSettings(2, 1, 0, 10, 0, 168));
            String subId = TeamClaimsCommon.getTeamConfigManager().getTeamConfig(party.getId()).getSubConfigId();
            claimsAPI(server).claim(OVERWORLD, ownerId, teamSubIndexOf(server, subId, ownerId), x0, 0, false);
            server.getPlayerList().op(player.getGameProfile());

            String claimCommand = "oclaims claim as " + ownerProfile.getName() + " with " + subId + " ";
            command(server, player, claimCommand + chunkArgs(x0 + 1, 0));
            helper.assertTrue(claimsAPI(server).get(OVERWORLD, x0 + 1, 0) == null, "expected the team budget to stop a team claim outside admin mode");
            data(player).setClaimsAdminMode(true);
            command(server, player, claimCommand + chunkArgs(x0 + 1, 0));
            IPlayerChunkClaimAPI claim = claimsAPI(server).get(OVERWORLD, x0 + 1, 0);
            helper.assertTrue(claim != null && cm.isTeamClaim(claim), "expected the team claim past the team budget in admin mode");
            helper.succeed();
        } finally {
            cleanupPlayer(server, player);
            unclaimQuiet(server, x0, 0, x0 + 1, 0);
            TeamClaimsBudgetTestCases.cleanupParty(server, party);
        }
    }

    private static void assertOwner(GameTestHelper helper, MinecraftServer server, int x, UUID ownerId, String what) {
        IPlayerChunkClaimAPI claim = claimsAPI(server).get(OVERWORLD, x, 0);
        helper.assertTrue(claim != null && ownerId.equals(claim.getPlayerId()), "expected " + what + " to be made, got " + claim);
    }
}
