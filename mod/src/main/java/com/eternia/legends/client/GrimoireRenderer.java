package com.eternia.legends.client;

import com.eternia.legends.Eternia;
import com.eternia.legends.item.GrimoireItem;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.DefaultedItemGeoModel;
import software.bernie.geckolib.renderer.GeoItemRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

public class GrimoireRenderer extends GeoItemRenderer<GrimoireItem> {
    public GrimoireRenderer() {
        super(new DefaultedItemGeoModel<>(new ResourceLocation(Eternia.MODID, "grimoire")));
        addRenderLayer(new AutoGlowingGeoLayer<>(this));
    }
}
