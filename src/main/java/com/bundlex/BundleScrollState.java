package com.bundlex;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.BundleContentsComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

public final class BundleScrollState {
    private static int bundleFingerprint = Integer.MIN_VALUE;
    private static boolean expanded = false;

    private BundleScrollState() {
    }

    public static void clear() {
        bundleFingerprint = Integer.MIN_VALUE;
        expanded = false;
    }

    public static boolean captureHoveredBundle(ItemStack stack, int slotId) {
        if (!stack.isOf(Items.BUNDLE)) {
            clear();
            return false;
        }

        BundleContentsComponent contents = stack.getOrDefault(DataComponentTypes.BUNDLE_CONTENTS, BundleContentsComponent.DEFAULT);
        int size = contents.size();
        if (size <= 0) {
            clear();
            return false;
        }

        int newFingerprint = slotId * 31 + size;

        if (newFingerprint != bundleFingerprint) {
            bundleFingerprint = newFingerprint;
            expanded = false;
        }
        return true;
    }

    public static boolean scroll(double verticalAmount) {
        return false;
    }

    public static int getVisibleSlots(int totalStacks) {
        return totalStacks;
    }

    public static int getRowOffset() {
        return 0;
    }

    public static boolean isExpanded() {
        return expanded;
    }

    public static void activateExpandedMode() {
        expanded = true;
    }

    public static boolean hasBundleContext() {
        return bundleFingerprint != Integer.MIN_VALUE;
    }

}
