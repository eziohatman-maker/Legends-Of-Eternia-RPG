package com.eternia.legends.item;

import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** A crafted bow whose arrows briefly slow whatever living target they hit. */
public class TempestBowItem extends BowItem {
    public TempestBowItem(Properties properties) { super(properties.durability(448)); }

    @Override
    public AbstractArrow customArrow(AbstractArrow arrow) {
        if (arrow instanceof Arrow normalArrow) {
            normalArrow.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 0));
        }
        return arrow;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.eternia.tempest_bow.tooltip"));
    }
}
