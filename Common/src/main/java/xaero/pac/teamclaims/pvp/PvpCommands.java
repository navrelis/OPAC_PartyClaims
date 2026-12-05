package xaero.pac.teamclaims.pvp;

import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.GameProfileArgument;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import xaero.pac.teamclaims.TeamClaimsCommon;

import java.util.Collection;
import java.util.UUID;

/**
 * {@code /pvp}: the PvP switch ({@code on}, {@code off}, status), the join reminder ({@code dismiss}), party duels
 * ({@code duel <player>}, {@code duel accept|decline <player>}, {@code duel cancel}) and, for permission level 2,
 * {@code set <player> on|off}. Like {@code /teamclaims}, registered always but only usable while Team Claims is active.
 */
public final class PvpCommands {

    private PvpCommands() {}

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("pvp")
                .requires(c -> TeamClaimsCommon.isActive())
                .executes(PvpCommands::status)
                .then(Commands.literal("on").executes(c -> toggle(c, true)))
                .then(Commands.literal("off").executes(c -> toggle(c, false)))
                .then(Commands.literal("dismiss").executes(PvpCommands::dismiss))
                .then(Commands.literal("set")
                        .requires(c -> c.hasPermission(2))
                        .then(Commands.argument("player", GameProfileArgument.gameProfile())
                                .then(Commands.literal("on").executes(c -> set(c, true)))
                                .then(Commands.literal("off").executes(c -> set(c, false)))))
                .then(Commands.literal("duel")
                        .then(Commands.literal("accept")
                                .then(Commands.argument("player", EntityArgument.player()).executes(c -> answer(c, true))))
                        .then(Commands.literal("decline")
                                .then(Commands.argument("player", EntityArgument.player()).executes(c -> answer(c, false))))
                        .then(Commands.literal("cancel").executes(PvpCommands::cancel))
                        .then(Commands.argument("player", EntityArgument.player()).executes(PvpCommands::challenge))));
    }

    private static String name(ServerPlayer player) {
        return player.getGameProfile().getName();
    }

    private static int status(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        PvpManager pvp = TeamClaimsCommon.getPvpManager();
        if (pvp == null) return 0;
        boolean on = pvp.isPvpEnabled(player.getUUID());
        pvp.message(player, on ? "status_on" : "status_off", on ? ChatFormatting.RED : ChatFormatting.GREEN);
        UUID opponent = pvp.getDuelOpponent(player.getUUID());
        if (opponent != null) {
            ServerPlayer opponentPlayer = player.server.getPlayerList().getPlayer(opponent);
            pvp.message(player, "status_duel", ChatFormatting.GOLD, opponentPlayer == null ? "?" : name(opponentPlayer));
        }
        return 1;
    }

    private static int toggle(CommandContext<CommandSourceStack> context, boolean enable) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        PvpManager pvp = TeamClaimsCommon.getPvpManager();
        if (pvp == null) return 0;
        if (!pvp.isToggleAllowed()) {
            pvp.message(player, "toggle_not_allowed", ChatFormatting.RED);
            return 0;
        }
        int left = pvp.getCooldownSecondsLeft(player.getUUID());
        if (left > 0 && enable != pvp.isPvpEnabled(player.getUUID())) {
            pvp.message(player, "cooldown", ChatFormatting.RED, left);
            return 0;
        }
        pvp.setPvp(player.getUUID(), enable);
        pvp.message(player, enable ? "now_on" : "now_off", enable ? ChatFormatting.RED : ChatFormatting.GREEN);
        return 1;
    }

    private static int dismiss(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        PvpManager pvp = TeamClaimsCommon.getPvpManager();
        if (pvp == null) return 0;
        pvp.dismissReminder(player.getUUID());
        pvp.message(player, "dismissed", ChatFormatting.GRAY);
        return 1;
    }

    private static int set(CommandContext<CommandSourceStack> context, boolean enable) throws CommandSyntaxException {
        Collection<GameProfile> profiles = GameProfileArgument.getGameProfiles(context, "player");
        PvpManager pvp = TeamClaimsCommon.getPvpManager();
        if (pvp == null) return 0;
        CommandSourceStack source = context.getSource();
        for (GameProfile profile : profiles) {
            pvp.setPvp(profile.getId(), enable);
            source.sendSuccess(() -> pvp.localize(source.getPlayer(), enable ? "set_on" : "set_off", profile.getName()), true);
            ServerPlayer target = source.getServer().getPlayerList().getPlayer(profile.getId());
            if (target != null && target != source.getPlayer())
                pvp.message(target, enable ? "set_by_admin_on" : "set_by_admin_off", ChatFormatting.YELLOW);
        }
        return profiles.size();
    }

    private static int challenge(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        ServerPlayer target = EntityArgument.getPlayer(context, "player");
        PvpManager pvp = TeamClaimsCommon.getPvpManager();
        if (pvp == null) return 0;
        if (target == player) {
            pvp.message(player, "duel_self", ChatFormatting.RED);
            return 0;
        }
        if (!pvp.areInSameParty(player.getUUID(), target.getUUID())) {
            pvp.message(player, "duel_not_in_party", ChatFormatting.RED, name(target));
            return 0;
        }
        if (pvp.getDuelOpponent(player.getUUID()) != null) {
            pvp.message(player, "duel_you_in_duel", ChatFormatting.RED);
            return 0;
        }
        if (pvp.getDuelOpponent(target.getUUID()) != null) {
            pvp.message(player, "duel_target_in_duel", ChatFormatting.RED, name(target));
            return 0;
        }
        PvpManager.Request own = pvp.getOutgoingRequest(player.getUUID());
        if (own != null) {
            pvp.message(player, "duel_already_requested", ChatFormatting.RED, own.targetName());
            return 0;
        }
        pvp.challenge(player, target);
        pvp.message(player, "duel_request_sent", ChatFormatting.GOLD, name(target),
                xaero.pac.teamclaims.config.TeamClaimsServerConfig.CONFIG.duelRequestTimeoutSeconds.get());
        MutableComponent line = pvp.localize(target, "duel_request_received", name(player)).withStyle(ChatFormatting.GOLD);
        line.append(" ").append(pvp.button(target, "button_accept", "/pvp duel accept " + name(player), ChatFormatting.GREEN));
        line.append(" ").append(pvp.button(target, "button_decline", "/pvp duel decline " + name(player), ChatFormatting.RED));
        target.sendSystemMessage(line);
        return 1;
    }

    private static int answer(CommandContext<CommandSourceStack> context, boolean accept) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        ServerPlayer challenger = EntityArgument.getPlayer(context, "player");
        PvpManager pvp = TeamClaimsCommon.getPvpManager();
        if (pvp == null) return 0;
        PvpManager.Request request = pvp.getOutgoingRequest(challenger.getUUID());
        if (request == null || !request.target().equals(player.getUUID())) {
            pvp.message(player, "duel_no_request", ChatFormatting.RED, name(challenger));
            return 0;
        }
        if (accept) {
            if (pvp.getDuelOpponent(player.getUUID()) != null) {
                pvp.message(player, "duel_you_in_duel", ChatFormatting.RED);
                return 0;
            }
            if (pvp.getDuelOpponent(challenger.getUUID()) != null) {
                pvp.message(player, "duel_target_in_duel", ChatFormatting.RED, name(challenger));
                return 0;
            }
        }
        pvp.takeRequest(challenger.getUUID(), player.getUUID());
        if (accept) {
            pvp.startDuel(challenger, player);
        } else {
            pvp.message(player, "duel_declined_self", ChatFormatting.YELLOW, name(challenger));
            pvp.message(challenger, "duel_declined_other", ChatFormatting.YELLOW, name(player));
        }
        return 1;
    }

    private static int cancel(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        PvpManager pvp = TeamClaimsCommon.getPvpManager();
        if (pvp == null) return 0;
        if (pvp.getDuelOpponent(player.getUUID()) != null) {
            pvp.endDuel(player.getUUID(), PvpManager.EndReason.CANCEL, player.getUUID());
            return 1;
        }
        PvpManager.Request own = pvp.getOutgoingRequest(player.getUUID());
        if (own == null) {
            pvp.message(player, "duel_nothing_to_cancel", ChatFormatting.RED);
            return 0;
        }
        pvp.takeRequest(player.getUUID(), own.target());
        pvp.message(player, "duel_request_cancelled_self", ChatFormatting.YELLOW, own.targetName());
        ServerPlayer target = player.server.getPlayerList().getPlayer(own.target());
        if (target != null) pvp.message(target, "duel_request_cancelled_other", ChatFormatting.YELLOW, name(player));
        return 1;
    }
}
