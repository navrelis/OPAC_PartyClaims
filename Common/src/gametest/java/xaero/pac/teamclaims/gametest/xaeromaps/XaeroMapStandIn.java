package xaero.pac.teamclaims.gametest.xaeromaps;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import xaero.pac.common.claims.player.api.IPlayerChunkClaimAPI;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Dev/test-only: what the stand-ins for the claim highlighters of Xaero's maps have in common. They have the class
 * names and the method signatures the real mixins target, so the real mixins are applied to them (see
 * opac_teamclaims_gametest_xaeromaps.mixins.json). None of it is Xaero's code.
 */
public abstract class XaeroMapStandIn {

    public final Map<ChunkPos, IPlayerChunkClaimAPI> claims = new HashMap<>();
    public final Set<ChunkPos> anchors = new HashSet<>();
    /** The map's own opacity settings, boxed like in the maps' configs. */
    public Integer fillOpacity = 46;
    public Integer borderOpacity = 80;
    /** Getting the colour of this claim fails. */
    public IPlayerChunkClaimAPI brokenClaim;

    /** {fill opacity, border opacity, number of neighbours with another claim, anchor opacity or -1}, null without a claim. */
    public abstract int[] getChunkHighlitColor(ResourceKey<Level> dimension, int chunkX, int chunkZ);

    /** Reads the neighbours between the claim and its colour, like the maps do for the borders. */
    protected int countOtherNeighbours(IPlayerChunkClaimAPI claim, int chunkX, int chunkZ) {
        int count = 0;
        for (ChunkPos neighbour : new ChunkPos[]{new ChunkPos(chunkX, chunkZ - 1), new ChunkPos(chunkX + 1, chunkZ),
                new ChunkPos(chunkX, chunkZ + 1), new ChunkPos(chunkX - 1, chunkZ)})
            if (claims.get(neighbour) != claim)
                count++;
        return count;
    }

    protected int colorOf(IPlayerChunkClaimAPI claim) {
        if (claim == brokenClaim)
            throw new IllegalStateException("broken claim");
        return 0xFF0390;
    }
}
