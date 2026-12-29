package com.eternia.legends.entity;

import com.eternia.legends.core.ModRegistry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.AgeableMob;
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
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.nbt.CompoundTag;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

/** Ciervo pacifico de astas luminosas. */
public class MoonStag extends Animal implements GeoEntity, VariantCreature {
    private static final EntityDataAccessor<Byte> ASPECT =
            SynchedEntityData.defineId(MoonStag.class, EntityDataSerializers.BYTE);
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        GeckoAnims.register(this, "moon_stag", controllers);
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }

    public MoonStag(EntityType<? extends MoonStag> type, Level level) {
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
        return Animal.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 24)
                .add(Attributes.MOVEMENT_SPEED, 0.24);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new PanicGoal(this, 1.8));
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.9));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 10f));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide()) {
            if (tickCount % 10 == 0) {
                level().addParticle(getEterniaAspect().particles(), getX(),
                        getY() + getBbHeight() * 0.8, getZ(), 0, 0.025, 0);
            }
            return;
        }
        if (tickCount % 100 != 0) return;
        for (Player player : level().getEntitiesOfClass(Player.class, getBoundingBox().inflate(5))) {
            switch (getEterniaAspect()) {
                case EMBER -> player.addEffect(new MobEffectInstance(
                        MobEffects.FIRE_RESISTANCE, 100, 0, true, false, true));
                case FROST -> player.addEffect(new MobEffectInstance(
                        MobEffects.DAMAGE_RESISTANCE, 80, 0, true, false, true));
                case STORM -> player.addEffect(new MobEffectInstance(
                        MobEffects.MOVEMENT_SPEED, 80, 0, true, false, true));
                case RARE -> player.addEffect(new MobEffectInstance(
                        MobEffects.REGENERATION, 80, 0, true, false, true));
                case ANCESTRAL -> {
                    player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 100, 0, true, false, true));
                    player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 80, 0, true, false, true));
                }
                case COMMON -> {}
            }
        }
    }

    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob other) { return null; }

    @Override
    protected SoundEvent getAmbientSound() { return ModRegistry.SOUND_STAG_IDLE.get(); }
}
