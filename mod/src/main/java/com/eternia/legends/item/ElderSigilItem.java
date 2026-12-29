package com.eternia.legends.item;

import com.eternia.legends.core.ModRegistry;
import com.eternia.legends.quest.Quest;
import com.eternia.legends.quest.GuidedMissions;
import com.eternia.legends.quest.Quests;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Activates an Elder Shrine's central crystal to summon its guardian. */
public class ElderSigilItem extends Item {
    public ElderSigilItem(Properties properties) { super(properties); }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        BlockPos clicked = context.getClickedPos();
        if (!isShrineAltar(context, clicked)) {
            if (context.getPlayer() != null) {
                context.getPlayer().displayClientMessage(Component.translatable("message.eternia.shrine_required"), true);
            }
            return InteractionResult.FAIL;
        }
        if (context.getLevel() instanceof ServerLevel level) {
            var guardian = ModRegistry.ELDER_GOLEM.get().spawn(level, clicked.above(), MobSpawnType.MOB_SUMMONED);
            if (guardian == null) return InteractionResult.FAIL;
            level.sendParticles(ParticleTypes.END_ROD, clicked.getX() + 0.5, clicked.getY() + 1.2,
                    clicked.getZ() + 0.5, 48, 1.2, 1, 1.2, 0.03);
            if (context.getPlayer() instanceof ServerPlayer player) {
                player.displayClientMessage(Component.translatable("message.eternia.elder_awakes"), true);
                Quests.progress(player, Quest.Type.AWAKEN);
                GuidedMissions.onShrineActivated(player, clicked);
                if (!player.getAbilities().instabuild) context.getItemInHand().shrink(1);
            }
        }
        return InteractionResult.sidedSuccess(context.getLevel().isClientSide());
    }

    private static boolean isShrineAltar(UseOnContext context, BlockPos clicked) {
        var level = context.getLevel();
        if (level.getBlockState(clicked).getBlock() != ModRegistry.CRYSTAL_BLOCK.get()
                || !level.getBlockState(clicked.below()).is(Blocks.CHISELED_DEEPSLATE)) return false;
        for (int x : new int[]{-3, 3}) {
            for (int z : new int[]{-3, 3}) {
                if (!level.getBlockState(clicked.offset(x, 0, z)).is(Blocks.CHISELED_DEEPSLATE)) return false;
            }
        }
        return true;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.eternia.elder_sigil.tooltip"));
    }
}
