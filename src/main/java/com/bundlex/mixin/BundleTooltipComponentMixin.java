package com.bundlex.mixin;

import com.bundlex.BundleScrollState;
import net.minecraft.component.type.BundleContentsComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.client.gui.tooltip.BundleTooltipComponent;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.lang.reflect.Method;

@Mixin(BundleTooltipComponent.class)
public abstract class BundleTooltipComponentMixin {
    @Shadow
    @Final
    private BundleContentsComponent bundleContents;

    @Inject(method = "getNumVisibleSlots", at = @At("HEAD"), cancellable = true, require = 0)
    private void bundlex$limitVisibleSlots(CallbackInfoReturnable<Integer> cir) {
        if (!BundleScrollState.isExpanded()) {
            return;
        }

        cir.setReturnValue(BundleScrollState.getVisibleSlots(this.bundleContents.size()));
    }

    @Inject(method = "firstStacksInContents", at = @At("HEAD"), cancellable = true, require = 0)
    private void bundlex$pageVisibleStacks(int numberOfStacksShown, CallbackInfoReturnable<List<ItemStack>> cir) {
        if (!BundleScrollState.isExpanded()) {
            return;
        }

        List<ItemStack> allStacks = this.bundleContents.stream().toList();
        if (allStacks.isEmpty()) {
            cir.setReturnValue(allStacks);
            return;
        }

        int requested = Math.max(1, BundleScrollState.getVisibleSlots(allStacks.size()));
        int start = Math.min(BundleScrollState.getRowOffset() * 4, Math.max(0, allStacks.size() - requested));
        int end = Math.min(allStacks.size(), start + requested);
        cir.setReturnValue(allStacks.subList(start, end));
    }

    @Redirect(
            method = "drawItem",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/component/type/BundleContentsComponent;getSelectedStackIndex()I"
            ),
            require = 0
    )
    private int bundlex$translateSelectedIndexForCurrentPage(BundleContentsComponent contents) {
        try {
            Method method = contents.getClass().getMethod("getSelectedStackIndex");
            Object value = method.invoke(contents);
            if (value instanceof Integer index) {
                return index;
            }
        } catch (Exception ignored) {
        }
        return -1;
    }

    @Redirect(
            method = "drawNonEmptyTooltip",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/tooltip/BundleTooltipComponent;shouldDrawExtraItemsCount(ZII)Z"
            ),
            require = 0
    )
    private boolean bundlex$disableExtraItemsCounter(boolean hasMoreThanVisibleSlots, int column, int row) {
        return false;
    }

    @Inject(method = "shouldDrawExtraItemsCount", at = @At("HEAD"), cancellable = true, require = 0)
    private static void bundlex$neverDrawExtraItemsCount(boolean hasMoreThanVisibleSlots, int column, int row, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(false);
    }

    @Inject(method = "drawExtraItemsCount", at = @At("HEAD"), cancellable = true, require = 0)
    private static void bundlex$cancelExtraItemsCounterDraw(int x, int y, int count, net.minecraft.client.font.TextRenderer textRenderer, net.minecraft.client.gui.DrawContext context, CallbackInfo ci) {
        ci.cancel();
    }
}
