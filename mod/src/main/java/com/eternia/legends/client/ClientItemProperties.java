package com.eternia.legends.client;

import com.eternia.legends.Eternia;
import com.eternia.legends.core.ModRegistry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = Eternia.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientItemProperties {
    @SubscribeEvent
    public static void register(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ItemProperties.register(ModRegistry.TEMPEST_BOW.get(), new ResourceLocation("minecraft", "pulling"),
                    (stack, level, entity, seed) ->
                            entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0f : 0.0f);
            ItemProperties.register(ModRegistry.TEMPEST_BOW.get(), new ResourceLocation("minecraft", "pull"),
                    (stack, level, entity, seed) -> {
                        if (entity == null || !entity.isUsingItem() || entity.getUseItem() != stack) return 0.0f;
                        return (stack.getUseDuration() - entity.getUseItemRemainingTicks()) / 20.0f;
                    });
        });
    }

    private ClientItemProperties() {}
}
