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

import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import xaero.pac.OpenPartiesAndClaims;
import xaero.pac.common.platform.MixinServices;
import xaero.pac.common.platform.services.IPlatformMixinHelper;

import java.util.Map;

/**
 * [Team Claims] Xaero's maps draw claims with their own code, which knows no claim opacity. A mixin adds it to exactly
 * one version of each map, see the version in its package name. This is whether it works on each map.
 * <p>
 * The mixin plugin uses this class while other classes load, so it must not load any Minecraft class with it.
 */
public enum XaeroMap {

	WORLD_MAP("Xaero's World Map", "xaeroworldmap", "1.47.0", "xaero.map.mods.pac.highlight.ClaimsHighlighter",
			Map.of("getClaimsColor", 1, "getColors", 2, "getChunkHighlitColor", 1, "accountClaim", 1)),
	MINIMAP("Xaero's Minimap", "xaerominimap", "26.6.0", "xaero.common.mods.pac.highlight.ClaimsHighlighter",
			Map.of("getClaimsColor", 1, "getColors", 2, "getChunkHighlitColor", 1));

	/** Part of the name of every method the mixins add to a map. */
	private static final String HANDLER_PREFIX = "opacTeamClaims$";

	private final String displayName;
	private final String modId;
	private final String supportedVersion;
	private final String highlighterClass;
	/** How often each changed method calls the methods of the mixin. */
	private final Map<String, Integer> expectedHandlerCalls;
	private volatile boolean opacityApplied;

	XaeroMap(String displayName, String modId, String supportedVersion, String highlighterClass, Map<String, Integer> expectedHandlerCalls) {
		this.displayName = displayName;
		this.modId = modId;
		this.supportedVersion = supportedVersion;
		this.highlighterClass = highlighterClass;
		this.expectedHandlerCalls = expectedHandlerCalls;
	}

	public enum OpacitySupport {
		/** The map shows the claim opacity. */
		ACTIVE,
		/** The map is installed but draws every claim as if its opacity was 100 %. */
		INACTIVE,
		/** The map isn't installed. */
		NOT_NEEDED
	}

	/** Whether this map shows the claim opacity. Doesn't change while the game runs. */
	public OpacitySupport getOpacitySupport() {
		return getOpacitySupport(MixinServices.PLATFORM);
	}

	public OpacitySupport getOpacitySupport(IPlatformMixinHelper<?, ?> platform) {
		if(platform.getLoadingModInfo(modId) == null)
			return OpacitySupport.NOT_NEEDED;
		if(!opacityApplied) {
			//the mixin is only applied when the class is loaded, and the map may not have used it yet
			try {
				Class.forName(highlighterClass, false, XaeroMap.class.getClassLoader());
			} catch(Throwable t) {
				OpenPartiesAndClaims.LOGGER.debug("Couldn't load {}", highlighterClass, t);
			}
		}
		return opacityApplied ? OpacitySupport.ACTIVE : OpacitySupport.INACTIVE;
	}

	/** Logs one warning for each installed map that doesn't show the claim opacity. */
	public static void warnAboutInactiveMaps() {
		for(XaeroMap map : values())
			if(map.getOpacitySupport() == OpacitySupport.INACTIVE)
				OpenPartiesAndClaims.LOGGER.warn("{} {} doesn't show the opacity of claims, everything else works as usual. This needs version {} without other changes to its claim drawing.",
						map.displayName, getVersion(MixinServices.PLATFORM, map.modId), map.supportedVersion);
	}

	private static <M, V extends Comparable<V>> V getVersion(IPlatformMixinHelper<M, V> platform, String modId) {
		return platform.getModVersion(platform.getLoadingModInfo(modId));
	}

	/**
	 * Called by the mixin plugin with the changed class of the map. The mixin only starts to have an effect when all of
	 * its parts are in place: a missing part isn't an error for Mixin, because that would stop the map from loading.
	 */
	public void onMixinApplied(ClassNode targetClass) {
		opacityApplied = expectedHandlerCalls.entrySet().stream()
				.allMatch(entry -> countHandlerCalls(targetClass, entry.getKey()) == entry.getValue());
	}

	private static int countHandlerCalls(ClassNode targetClass, String methodName) {
		int count = 0;
		for(MethodNode method : targetClass.methods) {
			if(!method.name.equals(methodName))
				continue;
			for(AbstractInsnNode instruction : method.instructions)
				if(instruction instanceof MethodInsnNode call && call.owner.equals(targetClass.name) && call.name.contains(HANDLER_PREFIX))
					count++;
		}
		return count;
	}

	/** Whether the mixin for this map is completely applied. Without that, its methods must not change anything. */
	public boolean isOpacityApplied() {
		return opacityApplied;
	}

}
