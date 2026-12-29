package com.eternia.legends.entity;

import com.eternia.legends.core.ModRegistry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;
import net.minecraft.nbt.CompoundTag;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

/** Cria de dragon de las montanas que lanza aliento de fuego. */
public class Dragonling extends Monster implements GeoEntity, VariantCreature {
    private static final EntityDataAccessor<Byte> ASPECT =
            SynchedEntityData.defineId(Dragonling.class, EntityDataSerializers.BYTE);
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private int breathWindup;
    private int breathTicks;
    private int breathCooldown;

    public Dragonling(EntityType<? extends Dragonling> type, Level level) {
        super(type, level);
        xpReward = 30;
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(ASPECT, (byte) 0);
    }

    @Override
    public CreatureAspect getEterniaAspect() { return CreatureAspect.values()[entityData.get(ASPECT)]; }

    @Override
    public void setEterniaAspect(CreatureAspect aspect) {
        entityData.set(ASPECT, (byte) aspect.ordinal());
        aspect.applyTo(this);
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
                                        MobSpawnType reason, @Nullable SpawnGroupData data,
                                        @Nullable CompoundTag tag) {
        SpawnGroupData result = super.finalizeSpawn(level, difficulty, reason, data, tag);
        setEterniaAspect(CreatureAspect.roll(this));
        setHealth(getMaxHealth());
        return result;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putString("EterniaAspect", getEterniaAspect().id());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setEterniaAspect(CreatureAspect.byId(tag.getString("EterniaAspect")));
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 70)
                .add(Attributes.ATTACK_DAMAGE, 7)
                .add(Attributes.ARMOR, 4)
                .add(Attributes.MOVEMENT_SPEED, 0.27);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.1, false));
        goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        LivingEntity target = getTarget();
        if (level().isClientSide() || !isAlive()) return;
        if (breathCooldown > 0) breathCooldown--;
        if (target == null || !target.isAlive() || distanceTo(target) > 10 || !hasLineOfSight(target)) {
            breathWindup = 0;
            if (breathTicks > 0) {
                breathTicks = 0;
                breathCooldown = Math.max(breathCooldown, 60);
            }
            return;
        }
        ServerLevel level = (ServerLevel) level();
        if (breathWindup > 0) {
            breathWindup--;
            if (breathWindup % 4 == 0) {
                for (int i = 0; i < 6; i++) {
                    double angle = i * Math.PI / 3.0;
                    level.sendParticles(ParticleTypes.FLAME, target.getX() + Math.cos(angle) * 0.8,
                            target.getY() + 0.1, target.getZ() + Math.sin(angle) * 0.8,
                            1, 0, 0.025, 0, 0);
                }
            }
            if (breathWindup == 0) breathTicks = 24;
            return;
        }
        if (breathTicks > 0) {
            Vec3 mouth = getEyePosition();
            Vec3 dir = target.getEyePosition().subtract(mouth).normalize();
            if (breathTicks % 4 == 0) {
                for (int i = 0; i < 3; i++) {
                    Vec3 d = dir.add((random.nextDouble() - .5) * .2, (random.nextDouble() - .5) * .12,
                            (random.nextDouble() - .5) * .2);
                    level.sendParticles(ParticleTypes.FLAME, mouth.x, mouth.y, mouth.z, 0,
                            d.x, d.y, d.z, 0.45);
                }
            }
            if (breathTicks % 8 == 0) {
                target.hurt(damageSources().mobAttack(this), 3f);
                target.setSecondsOnFire(3);
            }
            breathTicks--;
            if (breathTicks == 0) breathCooldown = 80;
            return;
        }
        if (breathCooldown > 0) return;

        breathWindup = 20;
        triggerAnim("attack", "attack");
        level.playSound(null, blockPosition(), SoundEvents.FIRECHARGE_USE,
                SoundSource.HOSTILE, 0.7f, 0.8f);
    }

    @Override
    public boolean doHurtTarget(net.minecraft.world.entity.Entity target) {
        triggerAnim("attack", "attack");
        return super.doHurtTarget(target);
    }

    @Override
    public boolean fireImmune() { return true; }

    @Override
    protected SoundEvent getAmbientSound() { return ModRegistry.SOUND_STALKER_IDLE.get(); }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) { return ModRegistry.SOUND_STALKER_HURT.get(); }

    @Override
    public float getVoicePitch() { return 1.5f; }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        GeckoAnims.register(this, "dragonling", controllers);
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }
}
