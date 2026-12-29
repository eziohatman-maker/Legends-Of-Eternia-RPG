package com.eternia.legends.item;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Armas legendarias: efecto al golpear y poder especial al usar. */
public class MagicWeaponItem extends SwordItem {
    public enum Kind { FLAME, SOUL, STORM, ASTRAL }

    private final Kind kind;

    public MagicWeaponItem(Kind kind, int damage, float speed, Properties properties) {
        super(Tiers.DIAMOND, damage, speed, properties);
        this.kind = kind;
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        switch (kind) {
            case FLAME -> target.setSecondsOnFire(5);
            case SOUL -> {
                target.addEffect(new MobEffectInstance(MobEffects.WITHER, 60, 1));
                attacker.heal(2);
            }
            case STORM -> target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 2));
            case ASTRAL -> {
                target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100, 0));
                attacker.heal(1);
            }
        }
        return super.hurtEnemy(stack, target, attacker);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel server) {
            List<LivingEntity> targets = server.getEntitiesOfClass(LivingEntity.class,
                    player.getBoundingBox().inflate(7),
                    e -> e != player && e.isAlive() && player.hasLineOfSight(e));
            if (targets.size() > 8) targets = targets.subList(0, 8);
            for (int i = 0; i < 24; i++) {
                double a = i * Math.PI / 12;
                server.sendParticles(kind == Kind.FLAME ? ParticleTypes.FLAME
                        : kind == Kind.SOUL ? ParticleTypes.SOUL_FIRE_FLAME
                        : kind == Kind.STORM ? ParticleTypes.ELECTRIC_SPARK : ParticleTypes.END_ROD,
                        player.getX(), player.getY() + 1, player.getZ(), 0, Math.cos(a), 0, Math.sin(a), 0.5);
            }
            for (LivingEntity target : targets) {
                target.hurt(player.damageSources().playerAttack(player), 8f);
                if (kind == Kind.FLAME) target.setSecondsOnFire(6);
                if (kind == Kind.SOUL) player.heal(2);
                if (kind == Kind.STORM) {
                    LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(server);
                    if (bolt != null) {
                        bolt.moveTo(target.position());
                        bolt.setVisualOnly(true);
                        server.addFreshEntity(bolt);
                    }
                }
                if (kind == Kind.ASTRAL) {
                    target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100, 0));
                    target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 0));
                    player.heal(1);
                }
            }
            player.getCooldowns().addCooldown(this, 200);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(getDescriptionId() + ".tooltip"));
    }
}
