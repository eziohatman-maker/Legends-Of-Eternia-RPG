package com.eternia.legends.entity;

import com.eternia.legends.Eternia;
import com.eternia.legends.core.ModRegistry;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Eternia.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class EntityGameplayEvents {
    private EntityGameplayEvents() {}

    @SubscribeEvent
    public static void aspectDamage(LivingHurtEvent event) {
        if (event.getSource().getEntity() instanceof VariantCreature attacker) {
            LivingEntity target = event.getEntity();
            switch (attacker.getEterniaAspect()) {
                case EMBER -> target.setSecondsOnFire(4);
                case FROST -> target.addEffect(new MobEffectInstance(
                        MobEffects.MOVEMENT_SLOWDOWN, 80, 1));
                case STORM -> {
                    target.addEffect(new MobEffectInstance(
                            MobEffects.WEAKNESS, 60, 0));
                    target.hurtMarked = true;
                }
                case RARE -> event.setAmount(event.getAmount() * 1.15f);
                case ANCESTRAL -> {
                    event.setAmount(event.getAmount() * 1.3f);
                    target.addEffect(new MobEffectInstance(
                            MobEffects.MOVEMENT_SLOWDOWN, 60, 0));
                }
                case COMMON -> {}
            }
            if (attacker instanceof Mob mob && mob.level() instanceof ServerLevel level
                    && attacker.getEterniaAspect() != CreatureAspect.COMMON) {
                CreatureAspect aspect = attacker.getEterniaAspect();
                level.sendParticles(aspect.particles(), target.getX(), target.getY() + target.getBbHeight() * 0.5,
                        target.getZ(), 8, 0.25, 0.3, 0.25, 0.02);
            }
        }
        if (event.getEntity() instanceof VariantCreature defender
                && defender.getEterniaAspect() == CreatureAspect.ANCESTRAL) {
            event.setAmount(event.getAmount() * 0.82f);
        }
    }

    @SubscribeEvent
    public static void aspectDrops(LivingDropsEvent event) {
        if (!(event.getEntity() instanceof VariantCreature variant)) return;
        CreatureAspect aspect = variant.getEterniaAspect();
        if (aspect == CreatureAspect.COMMON) return;
        int count = aspect == CreatureAspect.ANCESTRAL ? 4 : aspect == CreatureAspect.RARE ? 2 : 1;
        event.getDrops().add(new ItemEntity(event.getEntity().level(),
                event.getEntity().getX(), event.getEntity().getY(), event.getEntity().getZ(),
                new ItemStack(ModRegistry.ARCANE_ESSENCE.get(), count)));
        switch (aspect) {
            case FROST -> event.getDrops().add(new ItemEntity(event.getEntity().level(),
                    event.getEntity().getX(), event.getEntity().getY(), event.getEntity().getZ(),
                    new ItemStack(ModRegistry.MOONWEAVE_FIBER.get())));
            case STORM -> event.getDrops().add(new ItemEntity(event.getEntity().level(),
                    event.getEntity().getX(), event.getEntity().getY(), event.getEntity().getZ(),
                    new ItemStack(ModRegistry.CRYSTAL_SHARD.get(), 2)));
            case RARE -> event.getDrops().add(new ItemEntity(event.getEntity().level(),
                    event.getEntity().getX(), event.getEntity().getY(), event.getEntity().getZ(),
                    new ItemStack(ModRegistry.ETERNAL_CRYSTAL.get())));
            default -> { }
        }
        if (aspect == CreatureAspect.ANCESTRAL && !(event.getEntity() instanceof ElderGolem)) {
            event.getDrops().add(new ItemEntity(event.getEntity().level(),
                    event.getEntity().getX(), event.getEntity().getY(), event.getEntity().getZ(),
                    new ItemStack(ModRegistry.ASTRAL_RELIC.get())));
        }
    }
}
