package com.eternia.legends.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.biome.Biome;

import java.util.UUID;

/** Elemental and rare aspects shared by every Eternia creature. */
public enum CreatureAspect {
    COMMON("common", 0xB7B7C8),
    EMBER("ember", 0xFF7040),
    FROST("frost", 0x72DFFF),
    STORM("storm", 0x9B83FF),
    RARE("rare", 0x55E9C1),
    ANCESTRAL("ancestral", 0xFFD46A);

    private static final UUID HEALTH = UUID.fromString("f4f5b760-27d0-4bb0-8000-000000000001");
    private static final UUID DAMAGE = UUID.fromString("f4f5b760-27d0-4bb0-8000-000000000002");
    private static final UUID ARMOR = UUID.fromString("f4f5b760-27d0-4bb0-8000-000000000003");
    private static final UUID SPEED = UUID.fromString("f4f5b760-27d0-4bb0-8000-000000000004");

    private final String id;
    private final int color;

    CreatureAspect(String id, int color) {
        this.id = id;
        this.color = color;
    }

    public String id() { return id; }
    public int color() { return color; }

    public SimpleParticleType particles() {
        return switch (this) {
            case EMBER -> ParticleTypes.FLAME;
            case FROST -> ParticleTypes.SNOWFLAKE;
            case STORM -> ParticleTypes.ELECTRIC_SPARK;
            case RARE -> ParticleTypes.END_ROD;
            case ANCESTRAL -> ParticleTypes.SOUL_FIRE_FLAME;
            case COMMON -> ParticleTypes.CRIT;
        };
    }

    public static CreatureAspect byId(String id) {
        for (CreatureAspect aspect : values()) if (aspect.id.equals(id)) return aspect;
        return COMMON;
    }

    /** Assigns stronger aspects rarely and elemental aspects according to the spawn region. */
    public static CreatureAspect roll(Mob mob) {
        if (mob.getRandom().nextInt(128) == 0) return ANCESTRAL;
        if (mob.getRandom().nextInt(16) == 0) return RARE;
        Biome biome = mob.level().getBiome(mob.blockPosition()).value();
        if (biome.getPrecipitationAt(mob.blockPosition()) == Biome.Precipitation.SNOW) return FROST;
        if (biome.getBaseTemperature() >= 1.2f) return EMBER;
        if (mob.level().getBiome(mob.blockPosition()).is(BiomeTags.IS_MOUNTAIN)) return STORM;
        return mob.getRandom().nextInt(24) == 0
                ? values()[1 + mob.getRandom().nextInt(3)]
                : COMMON;
    }

    /** Applies reversible attribute modifiers, leaving each entity's original attributes intact. */
    public void applyTo(Mob mob) {
        modifier(mob, Attributes.MAX_HEALTH, HEALTH, healthBonus(), AttributeModifier.Operation.MULTIPLY_BASE);
        modifier(mob, Attributes.ATTACK_DAMAGE, DAMAGE, damageBonus(), AttributeModifier.Operation.MULTIPLY_BASE);
        modifier(mob, Attributes.ARMOR, ARMOR, armorBonus(), AttributeModifier.Operation.ADDITION);
        modifier(mob, Attributes.MOVEMENT_SPEED, SPEED, speedBonus(), AttributeModifier.Operation.MULTIPLY_BASE);
        if (mob.getHealth() > mob.getMaxHealth()) mob.setHealth(mob.getMaxHealth());
    }

    private double healthBonus() {
        return switch (this) {
            case EMBER -> 0.12;
            case FROST -> 0.18;
            case RARE -> 0.28;
            case ANCESTRAL -> 0.65;
            default -> 0;
        };
    }

    private double damageBonus() {
        return switch (this) {
            case EMBER -> 0.22;
            case FROST -> 0.12;
            case STORM -> 0.18;
            case RARE -> 0.2;
            case ANCESTRAL -> 0.45;
            default -> 0;
        };
    }

    private double armorBonus() {
        return switch (this) {
            case FROST -> 2;
            case RARE -> 2;
            case ANCESTRAL -> 5;
            default -> 0;
        };
    }

    private double speedBonus() {
        return switch (this) {
            case STORM -> 0.16;
            case RARE -> 0.08;
            default -> 0;
        };
    }

    private static void modifier(Mob mob, Attribute attribute, UUID id, double amount,
                                 AttributeModifier.Operation operation) {
        AttributeInstance instance = mob.getAttribute(attribute);
        if (instance == null) return;
        instance.removeModifier(id);
        if (amount != 0) {
            instance.addPermanentModifier(new AttributeModifier(id, "eternia_aspect", amount, operation));
        }
    }
}
