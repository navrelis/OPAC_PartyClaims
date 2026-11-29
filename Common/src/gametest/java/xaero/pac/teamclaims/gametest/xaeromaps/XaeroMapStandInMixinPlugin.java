package xaero.pac.teamclaims.gametest.xaeromaps;

import xaero.pac.common.mixin.plugin.MixinPlugin;

/**
 * Dev/test-only: applies the real mixins for Xaero's maps to the stand-ins (see {@link XaeroMapStandIn}) although the
 * maps aren't installed. Everything else, like the check after applying, is the real plugin.
 */
public class XaeroMapStandInMixinPlugin extends MixinPlugin {

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        return true;
    }
}
