package xaero.map.mods.pac.highlight;

import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import xaero.pac.common.claims.player.api.IPlayerChunkClaimAPI;
import xaero.pac.teamclaims.gametest.xaeromaps.XaeroMapStandIn;

import java.util.List;

/** Dev/test-only stand-in for the World Map's class of this name, see {@link XaeroMapStandIn}. Not Xaero's code. */
public class ClaimsHighlighter extends XaeroMapStandIn {

    protected int[] getColors(ResourceKey<Level> dimension, int chunkX, int chunkZ) {
        IPlayerChunkClaimAPI claim = claims.get(new ChunkPos(chunkX, chunkZ));
        if (claim == null)
            return null;
        int others = countOtherNeighbours(claim, chunkX, chunkZ);
        getClaimsColor(claim, dimension.location());
        int fill = fillOpacity.intValue();
        int border = borderOpacity.intValue();
        return new int[]{fill, border, others, -1};
    }

    @Override
    public int[] getChunkHighlitColor(ResourceKey<Level> dimension, int chunkX, int chunkZ) {
        int[] result = getColors(dimension, chunkX, chunkZ);
        ChunkPos pos = new ChunkPos(chunkX, chunkZ);
        if (result == null || !anchors.contains(pos))
            return result;
        getClaimsColor(claims.get(pos), dimension.location());
        result[3] = borderOpacity.intValue();
        return result;
    }

    /** The region hash of these claims, with null for an unclaimed chunk. */
    public long hash(ResourceKey<Level> dimension, List<IPlayerChunkClaimAPI> chunks) {
        long hash = fillOpacity.intValue() * 37L + borderOpacity.intValue();
        for (IPlayerChunkClaimAPI claim : chunks)
            hash = accountClaim(dimension.location(), hash, claim);
        return hash;
    }

    private long accountClaim(ResourceLocation dimension, long hash, IPlayerChunkClaimAPI claim) {
        if (claim != null)
            hash = hash * 31 + getClaimsColor(claim, dimension);
        return hash;
    }

    private int getClaimsColor(IPlayerChunkClaimAPI claim, ResourceLocation dimension) {
        return colorOf(claim);
    }
}
