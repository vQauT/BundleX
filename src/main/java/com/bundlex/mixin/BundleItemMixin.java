package com.bundlex.mixin;

import net.minecraft.item.BundleItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(BundleItem.class)
public abstract class BundleItemMixin {
    @ModifyVariable(method = "setSelectedStackIndex", at = @At("HEAD"), argsOnly = true, ordinal = 0, require = 0)
    private static int bundlex$offsetSelectedIndexForPagedView(int selectedIndex) {
        return selectedIndex;
    }
}
