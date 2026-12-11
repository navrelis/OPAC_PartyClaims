package xaero.pac.teamclaims.pvp;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.TraceableEntity;
import net.minecraft.world.entity.projectile.Projectile;
import xaero.pac.teamclaims.TeamClaimsCommon;
import xaero.pac.teamclaims.config.TeamClaimsServerConfig;

import javax.annotation.Nullable;

/**
 * Who can hurt whom between players: the shared decision behind the damage and potion hooks of both loaders
 * ({@link xaero.pac.common.event.CommonEvents#onLivingHurt} and
 * {@link xaero.pac.common.server.core.ServerCore#canAddLivingEntityEffect}).
 * <p>
 * Player A can hurt player B only when both have PvP on and, unless {@code partyMemberDamage} is true, they are not in
 * the same party; a duel between the two overrides both rules for that pair. Damage counts as A's when A dealt it
 * directly, or A owns the projectile (arrow, trident, thrown potion, ...), the area effect cloud (lingering potion) or
 * the tamed animal that dealt it. Damage of a player to themselves, explosions (TNT) and lightning are never blocked.
 * Only players are protected, never their pets. Harmful potion effects are kept off a protected player the same way;
 * beneficial ones always apply.
 */
public final class PvpRules {

    /** How many owners deep an attacker is looked for (a pet's arrow, ...). */
    private static final int MAX_OWNER_DEPTH = 4;

    private PvpRules() {}

    /** Whether {@code attacker} may not hurt {@code victim} right now. */
    public static boolean isBlocked(ServerPlayer attacker, ServerPlayer victim) {
        PvpManager manager = TeamClaimsCommon.getPvpManager();
        if (manager == null || attacker == victim || attacker.getUUID().equals(victim.getUUID())) return false;
        if (manager.isInDuel(attacker.getUUID(), victim.getUUID())) return false;
        if (!manager.isPvpEnabled(attacker.getUUID()) || !manager.isPvpEnabled(victim.getUUID())) return true;
        return !TeamClaimsServerConfig.CONFIG.partyMemberDamage.get()
                && manager.areInSameParty(attacker.getUUID(), victim.getUUID());
    }

    /**
     * Whether {@code source} acts for a player (directly, or as their projectile, cloud or pet) who is in a duel with
     * the player {@code target}. Such a pair can hurt each other past OPAC's claim protection and vanilla team friendly
     * fire ({@code [Team Claims]} hooks in {@code ChunkProtection.onEntityInteraction} and {@code MixinPlayer}).
     */
    public static boolean isDuel(@Nullable Entity source, Entity target) {
        PvpManager manager = TeamClaimsCommon.getPvpManager();
        if (manager == null || !(target instanceof ServerPlayer victim)) return false;
        ServerPlayer attacker = resolvePlayer(source);
        return attacker != null && manager.isInDuel(attacker.getUUID(), victim.getUUID());
    }

    /**
     * [Team Claims] hook of the server PvP check in {@code ServerPlayer.canHarmPlayer} on both loaders: with
     * {@code pvpOverridesServerProperty} on, pvp=false in server.properties is ignored and only these rules decide.
     */
    public static boolean isServerPvpAllowed(boolean serverProperty) {
        return serverProperty || TeamClaimsCommon.getPvpManager() != null
                && TeamClaimsServerConfig.CONFIG.pvpOverridesServerProperty.get();
    }

    /** The player an entity acts for: the player itself, the owner of a projectile, cloud or tamed animal, or null. */
    @Nullable
    public static ServerPlayer resolvePlayer(@Nullable Entity entity) {
        for (int depth = 0; entity != null && depth <= MAX_OWNER_DEPTH; depth++) {
            if (entity instanceof ServerPlayer player) return player;
            if (entity instanceof OwnableEntity ownable) entity = ownable.getOwner();
            else if (entity instanceof TraceableEntity traceable) entity = traceable.getOwner();
            else return null;
        }
        return null;
    }

    /** The player a damage source counts for, null when it is none (or explosions and lightning). */
    @Nullable
    public static ServerPlayer attackerOf(DamageSource source) {
        if (source.is(DamageTypes.LIGHTNING_BOLT)) return null;
        if (source.is(DamageTypeTags.IS_EXPLOSION) && !(source.getDirectEntity() instanceof Projectile)) return null;
        ServerPlayer attacker = resolvePlayer(source.getEntity());
        return attacker != null ? attacker : resolvePlayer(source.getDirectEntity());
    }

    /** [Team Claims] hook at the start of the damage checks of both loaders: whether the damage must be cancelled. */
    public static boolean onLivingHurt(DamageSource source, Entity target) {
        if (!(target instanceof ServerPlayer victim) || TeamClaimsCommon.getPvpManager() == null) return false;
        ServerPlayer attacker = attackerOf(source);
        return attacker != null && isBlocked(attacker, victim);
    }

    /**
     * [Team Claims] hook at the end of the damage checks of both loaders, when nothing (neither PvP nor OPAC's claim
     * protection) cancelled the damage: damage between two players puts both in combat ({@link PvpManager#recordCombat}).
     */
    public static void onDamageAllowed(DamageSource source, Entity target) {
        PvpManager manager = TeamClaimsCommon.getPvpManager();
        if (!(target instanceof ServerPlayer victim) || manager == null) return;
        ServerPlayer attacker = attackerOf(source);
        if (attacker != null && !attacker.getUUID().equals(victim.getUUID()))
            manager.recordCombat(attacker.getUUID(), victim.getUUID());
    }

    /** [Team Claims] hook of {@code ServerPlayer.die} on both loaders: a duelist's death ends the duel at once. */
    public static void onPlayerDeath(ServerPlayer player) {
        PvpManager manager = TeamClaimsCommon.getPvpManager();
        if (manager != null) manager.endDuel(player.getUUID(), PvpManager.EndReason.DEATH, player.getUUID());
    }

    /** [Team Claims] hook of the effect check of both loaders: whether a potion effect may be put on the target. */
    public static boolean canAddEffect(Entity target, MobEffectInstance effect, @Nullable Entity source) {
        if (!(target instanceof ServerPlayer victim) || effect.getEffect().value().getCategory() != MobEffectCategory.HARMFUL)
            return true;
        ServerPlayer attacker = resolvePlayer(source);
        return attacker == null || !isBlocked(attacker, victim);
    }
}
