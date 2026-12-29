package com.eternia.legends.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.nbt.CompoundTag;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

/** Espiritu volador que regala regeneracion a quien se le acerca. */
public class Wisp extends PathfinderMob implements GeoEntity, VariantCreature {
    private static final EntityDataAccessor<Byte> ASPECT =
            SynchedEntityData.defineId(Wisp.class, EntityDataSerializers.BYTE);
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public Wisp(EntityType<? extends Wisp> type, Level level) {
        super(type, level);
        moveControl = new FlyingMoveControl(this, 20, true);
        setNoGravity(true);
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
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 8)
                .add(Attributes.FLYING_SPEED, 0.4)
                .add(Attributes.MOVEMENT_SPEED, 0.2);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new FlyingPathNavigation(this, level);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new WaterAvoidingRandomFlyingGoal(this, 1.0));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide()) {
            if (tickCount % 6 == 0) {
                level().addParticle(getEterniaAspect().particles(), getX(), getY() + 0.3, getZ(),
                        0, -0.01, 0);
            }
        } else if (tickCount % 60 == 0) {
            for (Player p : level().getEntitiesOfClass(Player.class, getBoundingBox().inflate(3))) {
                switch (getEterniaAspect()) {
                    case EMBER -> p.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 100, 0, true, false, true));
                    case FROST -> p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 80, 0, true, false, true));
                    case STORM -> p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 80, 0, true, false, true));
                    case RARE -> p.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 80, 0, true, false, true));
                    case ANCESTRAL -> p.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 80, 1, true, false, true));
                    case COMMON -> p.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 80, 0, true, false, true));
                }
            }
        }
    }

    @Override
    protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {}

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        GeckoAnims.register(this, "wisp", controllers);
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }
}
