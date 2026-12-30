package com.mysticscrolls.registry;

import com.mysticscrolls.MysticScrolls;
import com.mysticscrolls.entity.EntityElectricBall;
import com.mysticscrolls.entity.EntityInfectedCocoon;
import com.mysticscrolls.entity.EntityVoidOrb;
import com.mysticscrolls.entity.EntityVoidSingularity;

import net.minecraft.util.ResourceLocation;

import net.minecraftforge.fml.common.registry.EntityRegistry;

/** Enregistrement des entités. Ne pas changer les numéros. */
public final class ModEntities {

    private ModEntities() {}

    public static void register() {
        EntityRegistry.registerModEntity(new ResourceLocation(MysticScrolls.MODID, "electric_ball"),
                EntityElectricBall.class, "electric_ball", 0, MysticScrolls.instance, 64, 1, true);
        EntityRegistry.registerModEntity(new ResourceLocation(MysticScrolls.MODID, "void_orb"),
                EntityVoidOrb.class, "void_orb", 1, MysticScrolls.instance, 64, 1, true);
        EntityRegistry.registerModEntity(new ResourceLocation(MysticScrolls.MODID, "void_singularity"),
                EntityVoidSingularity.class, "void_singularity", 2, MysticScrolls.instance, 64, 5, false);
        EntityRegistry.registerModEntity(new ResourceLocation(MysticScrolls.MODID, "infected_cocoon"),
                EntityInfectedCocoon.class, "infected_cocoon", 3, MysticScrolls.instance, 64, 5, false);
    }
}
