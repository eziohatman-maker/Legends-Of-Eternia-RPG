package com.eternia.legends.item;

import com.eternia.legends.core.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;

/** Invoca al golem ancestral sobre el bloque tocado. */
public class AncientHeartItem extends Item {
    public AncientHeartItem(Properties properties) { super(properties); }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (context.getLevel() instanceof ServerLevel level) {
            BlockPos pos = context.getClickedPos().above();
            if (ModRegistry.GOLEM.get().spawn(level, pos, MobSpawnType.MOB_SUMMONED) == null) {
                return InteractionResult.FAIL;
            }
            level.sendParticles(ParticleTypes.EXPLOSION, pos.getX() + .5, pos.getY() + 1, pos.getZ() + .5,
                    8, 1, 1, 1, 0);
            if (context.getPlayer() != null) {
                context.getPlayer().displayClientMessage(Component.translatable("message.eternia.golem_wakes"), true);
                if (!context.getPlayer().getAbilities().instabuild) context.getItemInHand().shrink(1);
            }
        }
        return InteractionResult.sidedSuccess(context.getLevel().isClientSide());
    }
}
