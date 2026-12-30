package com.mysticscrolls;

import com.mysticscrolls.network.Network;
import com.mysticscrolls.power.infection.CocoonChunkLoader;
import com.mysticscrolls.proxy.CommonProxy;
import com.mysticscrolls.registry.ModEntities;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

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
        ModEntities.register();
        CocoonChunkLoader.registerCallback();
        proxy.preInit();
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        proxy.init();
    }
}
