package com.eternia.legends.item;

import com.eternia.legends.Eternia;
import com.eternia.legends.core.ModRegistry;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;

public final class FrostboundArmorMaterial implements ArmorMaterial {
    public static final FrostboundArmorMaterial INSTANCE = new FrostboundArmorMaterial();

    private FrostboundArmorMaterial() {}

    @Override
    public int getDurabilityForType(ArmorItem.Type type) {
        return switch (type) {
            case CHESTPLATE -> 288;
            case HELMET -> 192;
            case LEGGINGS -> 264;
            case BOOTS -> 216;
        };
    }

    @Override
    public int getDefenseForType(ArmorItem.Type type) {
        return switch (type) {
            case CHESTPLATE -> 6;
            case LEGGINGS -> 5;
            case HELMET -> 2;
            case BOOTS -> 2;
        };
    }

    @Override
    public int getEnchantmentValue() { return 16; }

    @Override
    public SoundEvent getEquipSound() { return SoundEvents.ARMOR_EQUIP_CHAIN; }

    @Override
    public Ingredient getRepairIngredient() {
        return Ingredient.of(ModRegistry.MOONWEAVE_FIBER.get(), ModRegistry.CRYSTAL_SHARD.get());
    }

    @Override
    public String getName() { return Eternia.MODID + ":frostbound"; }

    @Override
    public float getToughness() { return 1.5f; }

    @Override
    public float getKnockbackResistance() { return 0.0f; }
}
