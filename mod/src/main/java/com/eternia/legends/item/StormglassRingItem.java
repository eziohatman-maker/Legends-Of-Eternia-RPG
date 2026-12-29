package com.eternia.legends.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Offhand trinket that prevents cold buildup in the Stormpeaks. */
public class StormglassRingItem extends Item {
    public StormglassRingItem(Properties properties) { super(properties); }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.eternia.stormglass_ring.tooltip"));
        tooltip.add(Component.translatable("item.eternia.equip_offhand").withStyle(ChatFormatting.GRAY));
    }
}
