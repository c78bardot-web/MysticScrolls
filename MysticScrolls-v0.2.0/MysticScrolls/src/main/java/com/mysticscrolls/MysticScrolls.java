// MysticScrolls.java
package com.mysticscrolls;

import com.mysticscrolls.entity.EntityElectricBall;
import com.mysticscrolls.entity.EntityInfectedCocoon;
import com.mysticscrolls.entity.EntityVoidOrb;
import com.mysticscrolls.entity.EntityVoidSingularity;
import com.mysticscrolls.network.Network;
import com.mysticscrolls.proxy.CommonProxy;
import java.util.List;
import net.minecraft.world.World;
import net.minecraftforge.common.ForgeChunkManager;

import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.registry.EntityRegistry;

@Mod(modid = MysticScrolls.MODID, name = MysticScrolls.NAME, version = MysticScrolls.VERSION, acceptedMinecraftVersions = "[1.12.2]")
public class MysticScrolls {

    public static final String MODID = "mysticscrolls";
    public static final String NAME = "Mystic Scrolls";
    public static final String VERSION = "0.2.7";

    @Mod.Instance(MODID)
    public static MysticScrolls instance;

    @SidedProxy(clientSide = "com.mysticscrolls.proxy.ClientProxy", serverSide = "com.mysticscrolls.proxy.CommonProxy")
    public static CommonProxy proxy;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        Network.init();
        EntityRegistry.registerModEntity(new ResourceLocation(MODID, "electric_ball"),
                EntityElectricBall.class, "electric_ball", 0, instance, 64, 1, true);
        EntityRegistry.registerModEntity(new ResourceLocation(MODID, "void_orb"),
                EntityVoidOrb.class, "void_orb", 1, instance, 64, 1, true);
        EntityRegistry.registerModEntity(new ResourceLocation(MODID, "void_singularity"),
                EntityVoidSingularity.class, "void_singularity", 2, instance, 64, 5, false);
        EntityRegistry.registerModEntity(new ResourceLocation(MODID, "infected_cocoon"),
                EntityInfectedCocoon.class, "infected_cocoon", 3, instance, 64, 5, false);
        // Libere tout ticket de chunk orphelin apres redemarrage ou crash du serveur
        ForgeChunkManager.setForcedChunkLoadingCallback(instance, new ForgeChunkManager.LoadingCallback() {
            @Override
            public void ticketsLoaded(List<ForgeChunkManager.Ticket> tickets, World world) {
                for (ForgeChunkManager.Ticket ticket : tickets) {
                    ForgeChunkManager.releaseTicket(ticket);
                }
            }
        });
        proxy.preInit();
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        proxy.init();
    }
}
