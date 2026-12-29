package com.eternia.legends.item;

import com.eternia.legends.magic.Element;
import com.eternia.legends.network.Network;
import com.eternia.legends.player.PlayerDataProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

/** Ensena un elemento nuevo al azar. */
public class TomeItem extends Item {
    public TomeItem(Properties properties) { super(properties); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.getCapability(PlayerDataProvider.CAPABILITY).ifPresent(data -> {
                List<Element> unknown = new ArrayList<>();
                for (Element e : Element.values()) {
                    if (!data.knows(e) && (e != Element.PROHIBIDA || data.level() >= Element.FORBIDDEN_LEVEL)) unknown.add(e);
                }
                if (unknown.isEmpty()) {
                    serverPlayer.displayClientMessage(Component.translatable("message.eternia.nothing_to_learn"), true);
                    return;
                }
                Element learned = unknown.get(serverPlayer.getRandom().nextInt(unknown.size()));
                data.learn(learned);
                Network.sync(serverPlayer, data);
                serverPlayer.sendSystemMessage(Component.translatable("message.eternia.learned",
                        Component.translatable("element.eternia." + learned.id())));
                if (!serverPlayer.getAbilities().instabuild) stack.shrink(1);
            });
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }
}
