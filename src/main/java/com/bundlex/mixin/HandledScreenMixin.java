package com.bundlex.mixin;

import com.bundlex.BundleScrollState;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(HandledScreen.class)
public abstract class HandledScreenMixin {
    @Shadow
    protected abstract Slot getSlotAt(double x, double y);

    @Inject(method = "render(Lnet/minecraft/client/gui/DrawContext;IIF)V", at = @At("HEAD"), require = 0)
    private void bundlex$captureHoveredBundle(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (!this.bundlex$syncHoveredBundle(mouseX, mouseY)) {
            return;
        }

        BundleScrollState.activateExpandedMode();
    }

    @Inject(method = "mouseScrolled", at = @At("HEAD"), cancellable = true, require = 0)
    private void bundlex$scrollPagesWithModifier(double mouseX, double mouseY, double horizontalAmount, double verticalAmount, CallbackInfoReturnable<Boolean> cir) {
        if (!this.bundlex$syncHoveredBundle(mouseX, mouseY)) {
            return;
        }

        BundleScrollState.activateExpandedMode();
        double delta = verticalAmount != 0.0 ? verticalAmount : -horizontalAmount;
        if (BundleScrollState.scroll(delta)) {
            cir.setReturnValue(true);
        }
    }

    @Unique
    private boolean bundlex$syncHoveredBundle(double mouseX, double mouseY) {
        Slot slot = this.getSlotAt(mouseX, mouseY);
        if (slot == null) {
            return BundleScrollState.hasBundleContext();
        }

        ItemStack stack = slot.getStack();
        if (stack.isOf(Items.BUNDLE)) {
            return BundleScrollState.captureHoveredBundle(stack, slot.id);
        }

        if (BundleScrollState.isExpanded()) {
            return BundleScrollState.hasBundleContext();
        }

        BundleScrollState.clear();
        return false;
    }
}
