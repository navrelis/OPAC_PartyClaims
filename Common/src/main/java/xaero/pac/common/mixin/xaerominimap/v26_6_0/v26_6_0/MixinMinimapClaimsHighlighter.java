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


package xaero.pac.common.mixin.xaerominimap.v26_6_0.v26_6_0;

import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import xaero.pac.client.claims.xaeromaps.XaeroMap;
import xaero.pac.client.claims.xaeromaps.XaeroMapClaimOpacity;
import xaero.pac.common.claims.player.api.IPlayerChunkClaimAPI;

/**
 * [Team Claims] Claim opacity on Xaero's Minimap, only for the version in the package name. No injection is required
 * (see the config): {@link XaeroMap} checks that all of them are in place, with the number of calls it expects. Unlike
 * the World Map, the Minimap has no region hash: it redraws whenever the claims tell it that something changed.
 */
@Pseudo
@Mixin(targets = "xaero.common.mods.pac.highlight.ClaimsHighlighter", remap = false)
public class MixinMinimapClaimsHighlighter {

	@Inject(method = "getClaimsColor", at = @At("HEAD"), remap = false)
	private void opacTeamClaims$rememberOpacity(IPlayerChunkClaimAPI claim, ResourceLocation dimension, CallbackInfoReturnable<Integer> info) {
		XaeroMapClaimOpacity.remember(XaeroMap.MINIMAP, claim, dimension);
	}

	//both methods get the colour of the drawn claim right before they read the fill and border opacity settings
	@Redirect(method = {"getColors", "getChunkHighlitColor"}, at = @At(value = "INVOKE", target = "Ljava/lang/Integer;intValue()I", remap = false), remap = false)
	private int opacTeamClaims$scaleOpacity(Integer mapOpacity) {
		return XaeroMapClaimOpacity.scale(XaeroMap.MINIMAP, mapOpacity);
	}

}
