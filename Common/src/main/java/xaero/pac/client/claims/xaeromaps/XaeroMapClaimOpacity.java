/*
 * Open Parties and Claims - adds chunk claims and player parties to Minecraft
 * Copyright (C) 2026, Xaero <xaero1996@gmail.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of version 3 of the GNU Lesser General Public License
 * (LGPL-3.0-only) as published by the Free Software Foundation.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received copies of the GNU Lesser General Public License
 * and the GNU General Public License along with this program.
 * If not, see <https://www.gnu.org/licenses/>.
 */


package xaero.pac.client.claims.xaeromaps;

import net.minecraft.resources.ResourceLocation;
import xaero.pac.OpenPartiesAndClaims;
import xaero.pac.common.claims.player.api.IPlayerChunkClaimAPI;
import xaero.pac.common.claims.util.ClaimColors;

import javax.annotation.Nullable;
import java.util.function.ToIntBiFunction;

/**
 * [Team Claims] What the mixins for Xaero's maps call. A map gets the colour of the claim it is about to draw and then
 * reads its own opacity settings, all in one method. So the opacity of that claim is remembered for the current thread
 * (the maps may draw on several), and every read is scaled with it. Nothing changes for a map whose mixin isn't
 * completely applied.
 */
public final class XaeroMapClaimOpacity {

	/** The opacity (0 - 100) of a claim in a dimension. Only the tests, which have no client, replace it. */
	public static volatile ToIntBiFunction<IPlayerChunkClaimAPI, ResourceLocation> opacityGetter = (claim, dimension) ->
			OpenPartiesAndClaims.INSTANCE.getClientDataInternal().getClaimsManager().getOpacity(claim, dimension);

	private static final ThreadLocal<Integer> REMEMBERED_OPACITY = ThreadLocal.withInitial(() -> ClaimColors.FULL_OPACITY);

	private XaeroMapClaimOpacity() {}

	/** Remembers the opacity of the claim the map gets the colour of. */
	public static void remember(XaeroMap map, IPlayerChunkClaimAPI claim, ResourceLocation dimension) {
		//nothing is left over from the previous claim if getting the opacity fails
		REMEMBERED_OPACITY.set(ClaimColors.FULL_OPACITY);
		if(map.isOpacityApplied())
			REMEMBERED_OPACITY.set(opacityGetter.applyAsInt(claim, dimension));
	}

	/** An opacity setting of the map, scaled with the remembered opacity. */
	public static int scale(XaeroMap map, int mapOpacity) {
		return map.isOpacityApplied() ? ClaimColors.scaleOpacity(mapOpacity, REMEMBERED_OPACITY.get()) : mapOpacity;
	}

	/**
	 * Adds the opacity of a claim to the hash the World Map has for a region: it only redraws the claims of a region
	 * when this hash changes. At 100 % the hash stays the same, so nothing is redrawn without a reason.
	 */
	public static long addToHash(XaeroMap map, long hash, @Nullable IPlayerChunkClaimAPI claim, ResourceLocation dimension) {
		if(claim == null || !map.isOpacityApplied())
			return hash;
		int opacity = opacityGetter.applyAsInt(claim, dimension);
		return opacity == ClaimColors.FULL_OPACITY ? hash : hash * 37 + opacity;
	}

}
