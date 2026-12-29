package com.eternia.legends.item;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class FrostboundMantleItem extends ArmorItem {
    public FrostboundMantleItem(ArmorMaterial material, Type type, Properties properties) {
        super(material, type, properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.eternia.frostbound_mantle.tooltip"));
        tooltip.add(Component.translatable("item.eternia.region_stormpeaks").withStyle(net.minecraft.ChatFormatting.AQUA));
    }
}
