package com.eternia.legends.item;

import com.eternia.legends.core.ModRegistry;
import com.eternia.legends.magic.Element;
import com.eternia.legends.network.Network;
import com.eternia.legends.player.PlayerDataProvider;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** A narrow, mana-powered bolt for deliberate ranged encounters. */
public class RunebinderStaffItem extends Item {
    private static final int MANA_COST = 8;
    private static final int COOLDOWN_TICKS = 60;
    private static final double RANGE = 18.0;

    public RunebinderStaffItem(Properties properties) { super(properties.durability(384)); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player user, InteractionHand hand) {
        ItemStack stack = user.getItemInHand(hand);
        if (!level.isClientSide && user instanceof ServerPlayer player) cast(player);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    private void cast(ServerPlayer player) {
        if (player.getCooldowns().isOnCooldown(this)) return;
        LivingEntity target = findTarget(player);
        if (target == null) {
            player.displayClientMessage(Component.translatable("message.eternia.staff_no_target"), true);
            return;
        }
        player.getCapability(PlayerDataProvider.CAPABILITY).ifPresent(data -> {
            Element element = data.element();
            if (element == null) {
                player.displayClientMessage(Component.translatable("message.eternia.no_element"), true);
                return;
            }
            if (data.mana() < MANA_COST) {
                player.displayClientMessage(Component.translatable("message.eternia.no_mana", MANA_COST), true);
                return;
            }

            data.spendMana(MANA_COST);
            Network.sync(player, data);
            player.getCooldowns().addCooldown(this, COOLDOWN_TICKS);
            float damage = 5.0f + data.stat(com.eternia.legends.player.Stat.ESPIRITU) * 0.1f;
            target.hurt(player.damageSources().playerAttack(player), damage);
            switch (element) {
                case FUEGO -> target.setSecondsOnFire(3);
                case HIELO -> target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 0));
                case RAYO -> target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0));
                case NATURALEZA -> target.addEffect(new MobEffectInstance(MobEffects.POISON, 40, 0));
                case LUZ, CRYSTAL -> target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 60, 0));
                case VIENTO -> target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 0));
                default -> { }
            }
            showBolt(player, target, element);
        });
    }

    private LivingEntity findTarget(ServerPlayer player) {
        Vec3 origin = player.getEyePosition();
        Vec3 direction = player.getLookAngle().normalize();
        AABB search = player.getBoundingBox().expandTowards(direction.scale(RANGE)).inflate(1.25);
        LivingEntity best = null;
        double bestDistance = RANGE * RANGE;
        for (LivingEntity candidate : player.serverLevel().getEntitiesOfClass(LivingEntity.class, search,
                entity -> entity != player && entity.isAlive() && player.hasLineOfSight(entity))) {
            Vec3 offset = candidate.getBoundingBox().getCenter().subtract(origin);
            double distance = offset.lengthSqr();
            if (distance >= bestDistance || distance == 0) continue;
            if (offset.normalize().dot(direction) < 0.965) continue;
            best = candidate;
            bestDistance = distance;
        }
        return best;
    }

    private void showBolt(ServerPlayer player, LivingEntity target, Element element) {
        ServerLevel level = player.serverLevel();
        Vec3 start = player.getEyePosition();
        Vec3 end = target.getBoundingBox().getCenter();
        var particle = switch (element) {
            case FUEGO -> ParticleTypes.FLAME;
            case HIELO, AGUA -> ParticleTypes.SNOWFLAKE;
            case RAYO -> ParticleTypes.ELECTRIC_SPARK;
            case NATURALEZA -> ParticleTypes.HAPPY_VILLAGER;
            case OSCURIDAD, SANGRE, PROHIBIDA -> ParticleTypes.SOUL_FIRE_FLAME;
            default -> ParticleTypes.END_ROD;
        };
        for (int i = 1; i <= 6; i++) {
            Vec3 point = start.lerp(end, i / 7.0);
            level.sendParticles(particle, point.x, point.y, point.z, 1, 0.02, 0.02, 0.02, 0);
        }
        level.sendParticles(ParticleTypes.ENCHANT, end.x, end.y, end.z, 5, 0.12, 0.12, 0.12, 0.03);
        level.playSound(null, target.blockPosition(), ModRegistry.SOUND_SPELL_ZAP.get(),
                SoundSource.PLAYERS, 0.55f, 1.4f);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.eternia.runebinder_staff.tooltip"));
    }
}
