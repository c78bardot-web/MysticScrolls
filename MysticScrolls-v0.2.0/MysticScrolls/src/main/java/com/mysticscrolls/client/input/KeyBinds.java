package com.mysticscrolls.client.input;

import org.lwjgl.input.Keyboard;

import net.minecraft.client.settings.KeyBinding;

import net.minecraftforge.fml.client.registry.ClientRegistry;

/** Touches du mod. */
public final class KeyBinds {

    private KeyBinds() {}

    private static final String CATEGORY = "key.categories.mysticscrolls";

    public static final KeyBinding KEY_SKILL_1 = new KeyBinding("key.mysticscrolls.sphere",  Keyboard.KEY_R, CATEGORY);
    public static final KeyBinding KEY_SKILL_2 = new KeyBinding("key.mysticscrolls.strike",  Keyboard.KEY_G, CATEGORY);
    public static final KeyBinding KEY_SKILL_3 = new KeyBinding("key.mysticscrolls.self",    Keyboard.KEY_V, CATEGORY);
    public static final KeyBinding KEY_SKILL_4 = new KeyBinding("key.mysticscrolls.laser",   Keyboard.KEY_B, CATEGORY);
    public static final KeyBinding KEY_SKILL_5 = new KeyBinding("key.mysticscrolls.weapons", Keyboard.KEY_N, CATEGORY);
    public static final KeyBinding KEY_EXIT    = new KeyBinding("key.mysticscrolls.exit",    Keyboard.KEY_X, CATEGORY);

    public static void registerKeys() {
        ClientRegistry.registerKeyBinding(KEY_SKILL_1);
        ClientRegistry.registerKeyBinding(KEY_SKILL_2);
        ClientRegistry.registerKeyBinding(KEY_SKILL_3);
        ClientRegistry.registerKeyBinding(KEY_SKILL_4);
        ClientRegistry.registerKeyBinding(KEY_SKILL_5);
        ClientRegistry.registerKeyBinding(KEY_EXIT);
    }

    public static void drainKeys() {
        while (KEY_SKILL_1.isPressed()) { }
        while (KEY_SKILL_2.isPressed()) { }
        while (KEY_SKILL_3.isPressed()) { }
        while (KEY_SKILL_4.isPressed()) { }
        while (KEY_SKILL_5.isPressed()) { }
        while (KEY_EXIT.isPressed())    { }
    }
}
