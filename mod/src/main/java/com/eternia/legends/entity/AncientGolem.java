package com.eternia.legends.entity;

import com.eternia.legends.core.ModRegistry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.nbt.CompoundTag;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

/** Jefe de dos fases. Al bajar de media vida se enfurece y golpea el suelo. */
public class AncientGolem extends Monster implements GeoEntity, VariantCreature {
    private static final EntityDataAccessor<Byte> ASPECT =
            SynchedEntityData.defineId(AncientGolem.class, EntityDataSerializers.BYTE);
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private final ServerBossEvent bar;
    private int slamTimer = 100;
    private int slamWindup;
    private int slamWindupTotal;

    public AncientGolem(EntityType<? extends AncientGolem> type, Level level) {
        super(type, level);
        xpReward = 100;
        bar = new ServerBossEvent(bossBarTitle(), BossEvent.BossBarColor.BLUE, BossEvent.BossBarOverlay.NOTCHED_10);
    }

    protected Component bossBarTitle() {
        return Component.translatable("entity.eternia.ancient_golem");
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
                .add(Attributes.MAX_HEALTH, 250)
                .add(Attributes.ATTACK_DAMAGE, 12)
                .add(Attributes.ARMOR, 8)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1)
                .add(Attributes.FOLLOW_RANGE, 40)
                .add(Attributes.MOVEMENT_SPEED, 0.23);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, true));
        goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.7));
        goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 16f));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        bar.setProgress(getHealth() / getMaxHealth());
        boolean enraged = getHealth() < getMaxHealth() / 2;
        bar.setColor(enraged ? BossEvent.BossBarColor.RED : BossEvent.BossBarColor.BLUE);
        ServerLevel level = (ServerLevel) level();
        if (enraged && tickCount % 4 == 0) {
            level.sendParticles(ParticleTypes.FLAME, getX(), getY() + 2, getZ(), 4, 0.6, 0.8, 0.6, 0.01);
        }
        if (getTarget() == null) {
            slamWindup = 0;
            return;
        }
        if (slamWindup > 0) {
            slamWindup--;
            if (tickCount % 5 == 0) {
                double radius = 2.0 + (1.0 - (double) slamWindup / slamWindupTotal) * 4.0;
                for (int i = 0; i < 16; i++) {
                    double angle = i * Math.PI / 8.0;
                    level.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                            getX() + Math.cos(angle) * radius, getY() + 0.15,
                            getZ() + Math.sin(angle) * radius, 1, 0, 0.08, 0, 0);
                }
            }
            if (slamWindup == 0) releaseSlam(level, enraged);
            return;
        }
        if (--slamTimer <= 0) {
            slamTimer = enraged ? 105 : 180;
            slamWindupTotal = enraged ? 15 : 30;
            slamWindup = slamWindupTotal;
            triggerAnim("attack", "attack");
            level.playSound(null, blockPosition(), SoundEvents.IRON_GOLEM_ATTACK,
                    SoundSource.HOSTILE, 0.8f, 0.45f);
        }
    }

    private void releaseSlam(ServerLevel level, boolean enraged) {
        double radius = enraged ? 7.0 : 6.0;
        float damage = enraged ? 10.0f : 6.0f;
        level.sendParticles(ParticleTypes.EXPLOSION, getX(), getY() + 0.2, getZ(), 1, 0, 0, 0, 0);
        level.sendParticles(ParticleTypes.CLOUD, getX(), getY() + 0.2, getZ(),
                28, radius / 2.0, 0.12, radius / 2.0, 0.02);
        level.playSound(null, blockPosition(), SoundEvents.GENERIC_EXPLODE,
                SoundSource.HOSTILE, 0.65f, 0.55f);
        for (LivingEntity victim : level.getEntitiesOfClass(LivingEntity.class,
                getBoundingBox().inflate(radius, 2, radius), entity -> entity != this && entity.isAlive())) {
            if (victim.distanceToSqr(this) > radius * radius) continue;
            if (victim.hurt(damageSources().mobAttack(this), damage)) {
                double dx = victim.getX() - getX();
                double dz = victim.getZ() - getZ();
                double distance = Math.max(0.1, Math.sqrt(dx * dx + dz * dz));
                victim.push(dx / distance * 0.9, 0.55, dz / distance * 0.9);
                victim.hurtMarked = true;
            }
        }
    }

    @Override
    public boolean doHurtTarget(net.minecraft.world.entity.Entity target) {
        triggerAnim("attack", "attack");
        return super.doHurtTarget(target);
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        bar.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        bar.removePlayer(player);
    }

    @Override
    public boolean removeWhenFarAway(double distance) { return false; }

    @Override
    protected SoundEvent getAmbientSound() { return ModRegistry.SOUND_STALKER_IDLE.get(); }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) { return ModRegistry.SOUND_STALKER_HURT.get(); }

    @Override
    public float getVoicePitch() { return 0.5f; }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        GeckoAnims.register(this, "ancient_golem", controllers);
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }
}
