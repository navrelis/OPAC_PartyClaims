package xaero.common.mods.pac.highlight;

import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import xaero.pac.common.claims.player.api.IPlayerChunkClaimAPI;
import xaero.pac.teamclaims.gametest.xaeromaps.XaeroMapStandIn;

/**
 * Dev/test-only stand-in for the Minimap's class of this name, see {@link XaeroMapStandIn}. Not Xaero's code. Unlike
 * the World Map, the Minimap reads the border opacity first and has no region hash.
 */
public class ClaimsHighlighter extends XaeroMapStandIn {

    protected int[] getColors(ResourceKey<Level> dimension, int chunkX, int chunkZ) {
        IPlayerChunkClaimAPI claim = claims.get(new ChunkPos(chunkX, chunkZ));
        if (claim == null)
            return null;
        int others = countOtherNeighbours(claim, chunkX, chunkZ);
        getClaimsColor(claim, dimension.location());
        int border = borderOpacity.intValue();
        int fill = fillOpacity.intValue();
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

    private int getClaimsColor(IPlayerChunkClaimAPI claim, ResourceLocation dimension) {
        return colorOf(claim);
    }
}
