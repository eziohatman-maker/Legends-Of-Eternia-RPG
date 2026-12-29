package com.eternia.legends.item;

import com.eternia.legends.client.GrimoireRenderer;
import com.eternia.legends.magic.Magic;
import com.eternia.legends.network.Network;
import com.eternia.legends.player.PlayerDataProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.SingletonGeoAnimatable;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.function.Consumer;

import java.util.List;

/** Usar: lanza. Agachado + usar: cambia de hechizo y de elemento. */
public class GrimoireItem extends Item implements GeoItem {
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.grimoire.idle");
    private static final RawAnimation CAST = RawAnimation.begin().thenPlay("animation.grimoire.cast");
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public GrimoireItem(Properties properties) {
        super(properties);
        SingletonGeoAnimatable.registerSyncedAnimatable(this);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "book", 3, state -> state.setAndContinue(IDLE))
                .triggerableAnim("cast", CAST));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private GrimoireRenderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) renderer = new GrimoireRenderer();
                return renderer;
            }
        });
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player instanceof ServerPlayer serverPlayer) {
            if (serverPlayer.isShiftKeyDown()) {
                serverPlayer.getCapability(PlayerDataProvider.CAPABILITY).ifPresent(data -> {
                    data.cycleSpell();
                    Network.sync(serverPlayer, data);
                    if (data.element() != null) {
                        serverPlayer.displayClientMessage(Component.translatable(
                                "spell.eternia." + data.element().id() + "." + (data.spell() + 1)), true);
                    }
                });
            } else {
                triggerAnim(serverPlayer, GeoItem.getOrAssignId(stack, (ServerLevel) level), "book", "cast");
                Magic.cast(serverPlayer);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.eternia.grimoire.tooltip"));
    }
}
