package com.mysticscrolls.util;

import net.minecraft.item.ItemHoe;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.item.ItemTool;

/** Utilitaires sur les objets (client et serveur). */
public final class ItemUtils {

    private ItemUtils() {}

    public static boolean isToolOrWeapon(ItemStack stack) {
        if (stack.isEmpty()) return false;
        return stack.getItem() instanceof ItemSword || stack.getItem() instanceof ItemTool || stack.getItem() instanceof ItemHoe;
    }
}
