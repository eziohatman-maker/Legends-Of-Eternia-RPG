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
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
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

/** Depredador nocturno cubierto de cristales que salta sobre su presa. */
public class CrystalStalker extends Monster implements GeoEntity, VariantCreature {
    private static final EntityDataAccessor<Byte> ASPECT =
            SynchedEntityData.defineId(CrystalStalker.class, EntityDataSerializers.BYTE);
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private int pounceWindup;
    private int pounceCooldown;

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        GeckoAnims.register(this, "crystal_stalker", controllers);
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }

    public CrystalStalker(EntityType<? extends CrystalStalker> type, Level level) {
        super(type, level);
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
                .add(Attributes.MAX_HEALTH, 30)
                .add(Attributes.ATTACK_DAMAGE, 5)
                .add(Attributes.MOVEMENT_SPEED, 0.3);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.2, false));
        goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8));
        goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8f));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        ServerLevel level = (ServerLevel) level();
        var target = getTarget();
        if (target == null || !target.isAlive()) {
            pounceWindup = 0;
            return;
        }

        if (pounceWindup > 0) {
            getNavigation().stop();
            pounceWindup--;
            if (pounceWindup == 0) {
                if (onGround() && distanceToSqr(target) <= 100 && hasLineOfSight(target)) {
                    Vec3 direction = target.position().subtract(position()).normalize();
                    setDeltaMovement(direction.x * 1.12, 0.46, direction.z * 1.12);
                    hasImpulse = true;
                }
                pounceCooldown = 100;
            } else if (pounceWindup % 4 == 0) {
                sendPounceTelegraph(level);
            }
            return;
        }
        if (pounceCooldown > 0) {
            pounceCooldown--;
            return;
        }

        double distance = distanceToSqr(target);
        if (onGround() && distance > 12.25 && distance < 64 && hasLineOfSight(target)) {
            pounceWindup = 12;
            getNavigation().stop();
            triggerAnim("attack", "attack");
            level.playSound(null, blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME,
                    SoundSource.HOSTILE, 0.8f, 0.65f);
            sendPounceTelegraph(level);
        }
    }

    private void sendPounceTelegraph(ServerLevel level) {
        for (int i = 0; i < 8; i++) {
            double angle = i * Math.PI / 4.0;
            level.sendParticles(ParticleTypes.END_ROD, getX() + Math.cos(angle) * 1.1,
                    getY() + 0.12, getZ() + Math.sin(angle) * 1.1, 1, 0, 0.03, 0, 0);
        }
    }

    @Override
    public boolean doHurtTarget(net.minecraft.world.entity.Entity target) {
        triggerAnim("attack", "attack");
        return super.doHurtTarget(target);
    }

    @Override
    protected SoundEvent getAmbientSound() { return ModRegistry.SOUND_STALKER_IDLE.get(); }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) { return ModRegistry.SOUND_STALKER_HURT.get(); }

    @Override
    protected SoundEvent getDeathSound() { return ModRegistry.SOUND_STALKER_HURT.get(); }
}
