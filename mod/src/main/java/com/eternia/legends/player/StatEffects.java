package com.eternia.legends.player;

import com.eternia.legends.race.Bonus;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.util.UUID;

/** Convierte los atributos RPG en modificadores reales del jugador. */
public final class StatEffects {
    private static final UUID STRENGTH = UUID.fromString("6f1a2b10-3c4d-4e5f-8a90-000000000001");
    private static final UUID SPEED = UUID.fromString("6f1a2b10-3c4d-4e5f-8a90-000000000002");
    private static final UUID ATTACK_SPEED = UUID.fromString("6f1a2b10-3c4d-4e5f-8a90-000000000003");
    private static final UUID HEALTH = UUID.fromString("6f1a2b10-3c4d-4e5f-8a90-000000000004");

    private static final UUID ARMOR = UUID.fromString("6f1a2b10-3c4d-4e5f-8a90-000000000005");
    private static final UUID RACE_SPEED = UUID.fromString("6f1a2b10-3c4d-4e5f-8a90-000000000006");

    public static void apply(ServerPlayer player, PlayerData data) {
        Bonus bonus = data.bonus();
        set(player, Attributes.ARMOR, ARMOR, bonus.armor(), AttributeModifier.Operation.ADDITION);
        set(player, Attributes.MOVEMENT_SPEED, RACE_SPEED, bonus.speed(), AttributeModifier.Operation.MULTIPLY_BASE);
        set(player, Attributes.ATTACK_DAMAGE, STRENGTH,
                0.1 * data.stat(Stat.FUERZA) + bonus.damage(), AttributeModifier.Operation.ADDITION);
        set(player, Attributes.MOVEMENT_SPEED, SPEED,
                0.003 * data.stat(Stat.AGILIDAD), AttributeModifier.Operation.MULTIPLY_BASE);
        set(player, Attributes.ATTACK_SPEED, ATTACK_SPEED,
                0.01 * data.stat(Stat.AGILIDAD) + bonus.attackSpeed(), AttributeModifier.Operation.ADDITION);
        set(player, Attributes.MAX_HEALTH, HEALTH,
                0.4 * data.stat(Stat.VITALIDAD) + bonus.health(), AttributeModifier.Operation.ADDITION);
        if (player.getHealth() > player.getMaxHealth()) player.setHealth(player.getMaxHealth());
    }

    private static void set(ServerPlayer player, Attribute attribute, UUID id, double value,
                            AttributeModifier.Operation operation) {
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance == null) return;
        instance.removeModifier(id);
        if (value != 0) {
            instance.addPermanentModifier(new AttributeModifier(id, "eternia_stat", value, operation));
        }
    }

    private StatEffects() {}
}
