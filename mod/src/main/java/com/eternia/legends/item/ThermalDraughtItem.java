package com.eternia.legends.item;

import com.eternia.legends.network.Network;
import com.eternia.legends.player.PlayerDataProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** A short emergency ration that lowers accumulated cold exposure. */
public class ThermalDraughtItem extends Item {
    public ThermalDraughtItem(Properties properties) { super(properties); }

    @Override
    public int getUseDuration(ItemStack stack) { return 32; }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) { return UseAnim.DRINK; }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (level.isClientSide || !(entity instanceof ServerPlayer player)) return stack;
        player.getCapability(PlayerDataProvider.CAPABILITY).ifPresent(data -> {
            data.setColdExposure(data.coldExposure() - 70);
            Network.sync(player, data);
        });
        player.getFoodData().eat(2, 0.2f);
        player.playSound(SoundEvents.GENERIC_DRINK, 0.8f, 0.9f);
        player.displayClientMessage(Component.translatable("message.eternia.thermal_draught"), true);

        if (player.getAbilities().instabuild) return stack;
        stack.shrink(1);
        ItemStack bottle = new ItemStack(Items.GLASS_BOTTLE);
        if (stack.isEmpty()) return bottle;
        if (!player.getInventory().add(bottle)) player.drop(bottle, false);
        return stack;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.eternia.thermal_draught.tooltip"));
    }
}
