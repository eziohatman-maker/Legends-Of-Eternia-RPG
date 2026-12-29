package com.eternia.legends.client;

import com.eternia.legends.Eternia;
import com.eternia.legends.core.ModRegistry;
import com.eternia.legends.entity.CreatureAspect;
import com.eternia.legends.entity.VariantCreature;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

@Mod.EventBusSubscriber(modid = Eternia.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class CreatureRenderers {

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModRegistry.STALKER.get(), c -> new Glowing<>(c, "crystal_stalker", true));
        event.registerEntityRenderer(ModRegistry.STAG.get(), c -> new Glowing<>(c, "moon_stag", true));
        event.registerEntityRenderer(ModRegistry.GOLEM.get(), c -> new Glowing<>(c, "ancient_golem", true));
        event.registerEntityRenderer(ModRegistry.ELDER_GOLEM.get(), c -> new Glowing<>(c, "ancient_golem", true));
        event.registerEntityRenderer(ModRegistry.DRAGONLING.get(), c -> new Glowing<>(c, "dragonling", true));
        event.registerEntityRenderer(ModRegistry.WISP.get(), c -> new Glowing<>(c, "wisp", false));
    }

    /** Renderizador GeckoLib con partes brillantes (textura _glowmask). */
    private static final class Glowing<T extends LivingEntity & GeoAnimatable> extends GeoEntityRenderer<T> {
        Glowing(EntityRendererProvider.Context context, String name, boolean turnsHead) {
            super(context, new VariantModel<>(name, turnsHead));
            addRenderLayer(new AutoGlowingGeoLayer<>(this));
            shadowRadius = 0.6f;
        }

        @Override
        protected float getDeathMaxRotation(T entity) { return 0f; }
    }

    /** Keeps the existing voxel geometry and selects palette-shifted skins by synchronized aspect. */
    private static final class VariantModel<T extends LivingEntity & GeoAnimatable> extends DefaultedEntityGeoModel<T> {
        private final String name;

        VariantModel(String name, boolean turnsHead) {
            super(new ResourceLocation(Eternia.MODID, name), turnsHead);
            this.name = name;
        }

        @Override
        public ResourceLocation getTextureResource(T animatable) {
            if (animatable instanceof VariantCreature variant
                    && variant.getEterniaAspect() != CreatureAspect.COMMON) {
                return new ResourceLocation(Eternia.MODID, "textures/entity/" + name + "_"
                        + variant.getEterniaAspect().id() + ".png");
            }
            return super.getTextureResource(animatable);
        }
    }

    private CreatureRenderers() {}
}
