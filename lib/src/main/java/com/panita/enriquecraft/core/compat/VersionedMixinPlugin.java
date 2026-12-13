package com.panita.enriquecraft.core.compat;

import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Applies a mixin only on the Minecraft versions it was written for, so one jar can carry a mixin for each. The name of the class says
 * it: one that ends with {@code Since264} is for 26.4 and later, one that ends with {@code Until264} is for the versions before 26.4.
 * A mixin with neither is for every version. Name this class as the {@code plugin} of a mixin config.
 */
public final class VersionedMixinPlugin implements IMixinConfigPlugin {

    private static final Pattern RULE = Pattern.compile("(Since|Until)(\\d\\d)(\\d)$");

    @Override
    public void onLoad(String mixinPackage) {
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        return appliesTo(mixinClassName);
    }

    /** Whether a mixin class with this name is for the running game. */
    static boolean appliesTo(String mixinClassName) {
        Matcher rule = RULE.matcher(mixinClassName);
        if (!rule.find()) {
            return true;
        }
        // 264 is 26.4
        boolean atLeast = GameVersions.isAtLeast(rule.group(2) + "." + rule.group(3));
        return rule.group(1).equals("Since") == atLeast;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, org.objectweb.asm.tree.ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, org.objectweb.asm.tree.ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }
}
