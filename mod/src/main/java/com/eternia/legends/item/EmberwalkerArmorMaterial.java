package com.eternia.legends.item;

import com.eternia.legends.Eternia;
import com.eternia.legends.core.ModRegistry;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.function.Supplier;

/** Light armor made for long crossings through the Ember Wastes. */
public final class EmberwalkerArmorMaterial implements ArmorMaterial {
    public static final EmberwalkerArmorMaterial INSTANCE = new EmberwalkerArmorMaterial();

    private EmberwalkerArmorMaterial() {}

    @Override
    public int getDurabilityForType(ArmorItem.Type type) {
        return switch (type) {
            case BOOTS -> 208;
            case LEGGINGS -> 240;
            case CHESTPLATE -> 256;
            case HELMET -> 176;
            default -> 0;
        };
    }

    @Override
    public int getDefenseForType(ArmorItem.Type type) {
        return switch (type) {
            case BOOTS -> 2;
            case LEGGINGS -> 4;
            case CHESTPLATE -> 5;
            case HELMET -> 2;
            default -> 0;
        };
    }

    @Override
    public int getEnchantmentValue() { return 14; }

    @Override
    public SoundEvent getEquipSound() { return SoundEvents.ARMOR_EQUIP_LEATHER; }

    @Override
    public Ingredient getRepairIngredient() {
        return Ingredient.of(ModRegistry.DRAGON_SCALE.get(), ModRegistry.STALKER_HIDE.get());
    }

    @Override
    public String getName() { return Eternia.MODID + ":emberwalker"; }

    @Override
    public float getToughness() { return 1.0f; }

    @Override
    public float getKnockbackResistance() { return 0.0f; }
}
