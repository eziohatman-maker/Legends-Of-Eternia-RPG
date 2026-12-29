package com.eternia.legends.event;

import com.eternia.legends.Eternia;
import com.eternia.legends.player.PlayerData;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Eternia.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class CapabilityRegistration {
    @SubscribeEvent
    public static void onRegister(RegisterCapabilitiesEvent event) {
        event.register(PlayerData.class);
    }
}
