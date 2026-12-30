package com.mysticscrolls.registry;

import com.mysticscrolls.item.ItemScroll;
import com.mysticscrolls.power.Power;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;

public final class ModItems {
    public static final CreativeTabs TAB = new ModTab();

    public static final Item SCROLL_LIGHTNING = new ItemScroll(Power.LIGHTNING);
    public static final Item SCROLL_INFECTION = new ItemScroll(Power.INFECTION);
    public static final Item SCROLL_VOID      = new ItemScroll(Power.VOID);

    private ModItems() {}
}
