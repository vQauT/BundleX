package com.bundlex.mixin;

import net.minecraft.component.type.BundleContentsComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BundleContentsComponent.class)
public abstract class BundleContentsComponentMixin {
    @Inject(method = "getNumberOfStacksShown", at = @At("HEAD"), cancellable = true, require = 0)
    private void bundlex$showAllStacks(CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(((BundleContentsComponent) (Object) this).size());
    }
}
