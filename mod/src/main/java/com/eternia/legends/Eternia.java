package com.eternia.legends;

import com.eternia.legends.core.ModRegistry;
import com.eternia.legends.network.Network;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(Eternia.MODID)
public class Eternia {
    public static final String MODID = "eternia";

    public Eternia() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ModRegistry.register(bus);
        Network.register();
    }
}
