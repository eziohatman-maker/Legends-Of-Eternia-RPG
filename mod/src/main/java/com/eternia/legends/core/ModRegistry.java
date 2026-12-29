package com.eternia.legends.core;

import com.eternia.legends.Eternia;
import com.eternia.legends.entity.AncientGolem;
import com.eternia.legends.entity.ElderGolem;
import com.eternia.legends.entity.CrystalStalker;
import com.eternia.legends.entity.Dragonling;
import com.eternia.legends.entity.Wisp;
import com.eternia.legends.item.AncientHeartItem;
import com.eternia.legends.item.AstralRelicItem;
import com.eternia.legends.item.MagicWeaponItem;
import com.eternia.legends.item.NightfangDaggerItem;
import com.eternia.legends.entity.MoonStag;
import com.eternia.legends.item.DestinyOrbItem;
import com.eternia.legends.item.EternalCrystalItem;
import com.eternia.legends.item.ElderSigilItem;
import com.eternia.legends.item.EmberwalkerArmorMaterial;
import com.eternia.legends.item.FrostboundArmorMaterial;
import com.eternia.legends.item.FrostboundMantleItem;
import com.eternia.legends.item.GrimoireItem;
import com.eternia.legends.item.OasisFlaskItem;
import com.eternia.legends.item.RunebinderStaffItem;
import com.eternia.legends.item.TomeItem;
import com.eternia.legends.item.TempestBowItem;
import com.eternia.legends.item.StormglassRingItem;
import com.eternia.legends.item.ThermalDraughtItem;
import com.eternia.legends.item.WayfinderAmuletItem;
import com.eternia.legends.world.RuinFeature;
import com.eternia.legends.world.ElderShrineFeature;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.FlowerBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModRegistry {
    private static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, Eternia.MODID);
    private static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, Eternia.MODID);
    private static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Eternia.MODID);
    private static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, Eternia.MODID);
    private static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, Eternia.MODID);
    private static final DeferredRegister<Feature<?>> FEATURES =
            DeferredRegister.create(ForgeRegistries.FEATURES, Eternia.MODID);

    public static final RegistryObject<SoundEvent> SOUND_CAST = sound("cast");
    public static final RegistryObject<SoundEvent> SOUND_LEVEL_UP = sound("level_up");
    public static final RegistryObject<SoundEvent> SOUND_DISCOVERY = sound("discovery");
    public static final RegistryObject<SoundEvent> SOUND_STALKER_IDLE = sound("stalker_idle");
    public static final RegistryObject<SoundEvent> SOUND_STALKER_HURT = sound("stalker_hurt");
    public static final RegistryObject<SoundEvent> SOUND_STAG_IDLE = sound("stag_idle");

    public static final RegistryObject<SoundEvent> SOUND_SPELL_FIRE = sound("spell_fire");
    public static final RegistryObject<SoundEvent> SOUND_SPELL_FROST = sound("spell_frost");
    public static final RegistryObject<SoundEvent> SOUND_SPELL_ZAP = sound("spell_zap");
    public static final RegistryObject<SoundEvent> SOUND_SPELL_DARK = sound("spell_dark");

    public static final RegistryObject<EntityType<CrystalStalker>> STALKER = ENTITIES.register("crystal_stalker",
            () -> EntityType.Builder.<CrystalStalker>of(CrystalStalker::new, MobCategory.MONSTER)
                    .sized(0.9f, 0.9f).build("crystal_stalker"));
    public static final RegistryObject<EntityType<MoonStag>> STAG = ENTITIES.register("moon_stag",
            () -> EntityType.Builder.<MoonStag>of(MoonStag::new, MobCategory.CREATURE)
                    .sized(0.9f, 1.5f).build("moon_stag"));

    public static final RegistryObject<EntityType<AncientGolem>> GOLEM = ENTITIES.register("ancient_golem",
            () -> EntityType.Builder.<AncientGolem>of(AncientGolem::new, MobCategory.MONSTER)
                    .sized(1.6f, 3.0f).fireImmune().build("ancient_golem"));
    public static final RegistryObject<EntityType<ElderGolem>> ELDER_GOLEM = ENTITIES.register("elder_golem",
            () -> EntityType.Builder.<ElderGolem>of(ElderGolem::new, MobCategory.MONSTER)
                    .sized(1.8f, 3.2f).fireImmune().build("elder_golem"));
    public static final RegistryObject<EntityType<Dragonling>> DRAGONLING = ENTITIES.register("dragonling",
            () -> EntityType.Builder.<Dragonling>of(Dragonling::new, MobCategory.MONSTER)
                    .sized(1.2f, 1.3f).build("dragonling"));
    public static final RegistryObject<EntityType<Wisp>> WISP = ENTITIES.register("wisp",
            () -> EntityType.Builder.<Wisp>of(Wisp::new, MobCategory.AMBIENT)
                    .sized(0.5f, 0.6f).build("wisp"));

    public static final RegistryObject<Feature<NoneFeatureConfiguration>> RUIN =
            FEATURES.register("ruin", RuinFeature::new);
    public static final RegistryObject<Feature<NoneFeatureConfiguration>> ELDER_SHRINE =
            FEATURES.register("elder_shrine", ElderShrineFeature::new);

    public static final RegistryObject<Block> CRYSTAL_ORE = BLOCKS.register("crystal_ore",
            () -> new DropExperienceBlock(BlockBehaviour.Properties.copy(Blocks.IRON_ORE)
                    .lightLevel(s -> 5), UniformInt.of(2, 6)));
    public static final RegistryObject<Block> CRYSTAL_BLOCK = BLOCKS.register("crystal_block",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.AMETHYST_BLOCK).lightLevel(s -> 15)));
    public static final RegistryObject<Block> MOON_FLOWER = BLOCKS.register("moon_flower",
            () -> new FlowerBlock(() -> MobEffects.NIGHT_VISION, 5,
                    BlockBehaviour.Properties.copy(Blocks.POPPY).lightLevel(s -> 10)));

    public static final RegistryObject<Item> ETERNAL_CRYSTAL = ITEMS.register("eternal_crystal",
            () -> new EternalCrystalItem(new Item.Properties().rarity(Rarity.RARE)));
    public static final RegistryObject<Item> CRYSTAL_SHARD = ITEMS.register("crystal_shard",
            () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> DESTINY_ORB = ITEMS.register("destiny_orb",
            () -> new DestinyOrbItem(new Item.Properties().rarity(Rarity.EPIC).stacksTo(16)));
    public static final RegistryObject<Item> GRIMOIRE = ITEMS.register("grimoire",
            () -> new GrimoireItem(new Item.Properties().rarity(Rarity.RARE).stacksTo(1)));
    public static final RegistryObject<Item> TOME = ITEMS.register("arcane_tome",
            () -> new TomeItem(new Item.Properties().rarity(Rarity.EPIC).stacksTo(16)));
    public static final RegistryObject<Item> CRYSTAL_ORE_ITEM = blockItem("crystal_ore", CRYSTAL_ORE);
    public static final RegistryObject<Item> CRYSTAL_BLOCK_ITEM = blockItem("crystal_block", CRYSTAL_BLOCK);
    public static final RegistryObject<Item> MOON_FLOWER_ITEM = blockItem("moon_flower", MOON_FLOWER);
    public static final RegistryObject<Item> STALKER_EGG = ITEMS.register("crystal_stalker_spawn_egg",
            () -> new ForgeSpawnEggItem(STALKER, 0x2A2440, 0x50D0EB, new Item.Properties()));
    public static final RegistryObject<Item> STAG_EGG = ITEMS.register("moon_stag_spawn_egg",
            () -> new ForgeSpawnEggItem(STAG, 0xD8D4F0, 0x6FD6F0, new Item.Properties()));

    public static final RegistryObject<Item> GOLEM_CORE = ITEMS.register("golem_core",
            () -> new Item(new Item.Properties().rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> DRAGON_SCALE = ITEMS.register("dragon_scale",
            () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> ANCIENT_HEART = ITEMS.register("ancient_heart",
            () -> new AncientHeartItem(new Item.Properties().rarity(Rarity.EPIC).stacksTo(16)));
    public static final RegistryObject<Item> FLAME_BLADE = ITEMS.register("flame_blade",
            () -> new MagicWeaponItem(MagicWeaponItem.Kind.FLAME, 4, -2.4f, new Item.Properties().rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> SOUL_SCYTHE = ITEMS.register("soul_scythe",
            () -> new MagicWeaponItem(MagicWeaponItem.Kind.SOUL, 6, -2.9f, new Item.Properties().rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> STORM_SPEAR = ITEMS.register("storm_spear",
            () -> new MagicWeaponItem(MagicWeaponItem.Kind.STORM, 3, -2.2f, new Item.Properties().rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> DRAGONLING_EGG = ITEMS.register("dragonling_spawn_egg",
            () -> new ForgeSpawnEggItem(DRAGONLING, 0x9A2A20, 0xF0A030, new Item.Properties()));
    public static final RegistryObject<Item> WISP_EGG = ITEMS.register("wisp_spawn_egg",
            () -> new ForgeSpawnEggItem(WISP, 0x205060, 0xA0F0FF, new Item.Properties()));
    public static final RegistryObject<Item> ARCANE_ESSENCE = ITEMS.register("arcane_essence",
            () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> ASTRAL_RELIC = ITEMS.register("astral_relic",
            () -> new AstralRelicItem(new Item.Properties().rarity(Rarity.EPIC).stacksTo(1)));
    public static final RegistryObject<Item> ELDER_SIGIL = ITEMS.register("elder_sigil",
            () -> new ElderSigilItem(new Item.Properties().rarity(Rarity.EPIC).stacksTo(1)));
    public static final RegistryObject<Item> ASTRAL_GLAIVE = ITEMS.register("astral_glaive",
            () -> new MagicWeaponItem(MagicWeaponItem.Kind.ASTRAL, 7, -2.3f,
                    new Item.Properties().rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> STALKER_HIDE = ITEMS.register("stalker_hide",
            () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> MOONWEAVE_FIBER = ITEMS.register("moonweave_fiber",
            () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> WAYFINDER_AMULET = ITEMS.register("wayfinder_amulet",
            () -> new WayfinderAmuletItem(new Item.Properties().rarity(Rarity.RARE).stacksTo(1)));
    public static final RegistryObject<Item> OASIS_FLASK = ITEMS.register("oasis_flask",
            () -> new OasisFlaskItem(new Item.Properties().rarity(Rarity.UNCOMMON).stacksTo(16)));
    public static final RegistryObject<Item> EMBERWALKER_HOOD = ITEMS.register("emberwalker_hood",
            () -> new ArmorItem(EmberwalkerArmorMaterial.INSTANCE, ArmorItem.Type.HELMET,
                    new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> EMBERWALKER_TUNIC = ITEMS.register("emberwalker_tunic",
            () -> new ArmorItem(EmberwalkerArmorMaterial.INSTANCE, ArmorItem.Type.CHESTPLATE,
                    new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> EMBERWALKER_LEGGINGS = ITEMS.register("emberwalker_leggings",
            () -> new ArmorItem(EmberwalkerArmorMaterial.INSTANCE, ArmorItem.Type.LEGGINGS,
                    new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> EMBERWALKER_BOOTS = ITEMS.register("emberwalker_boots",
            () -> new ArmorItem(EmberwalkerArmorMaterial.INSTANCE, ArmorItem.Type.BOOTS,
                    new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> NIGHTFANG_DAGGER = ITEMS.register("nightfang_dagger",
            () -> new NightfangDaggerItem(new Item.Properties().rarity(Rarity.RARE)));
    public static final RegistryObject<Item> TEMPEST_BOW = ITEMS.register("tempest_bow",
            () -> new TempestBowItem(new Item.Properties().rarity(Rarity.RARE)));
    public static final RegistryObject<Item> FROSTBOUND_MANTLE = ITEMS.register("frostbound_mantle",
            () -> new FrostboundMantleItem(FrostboundArmorMaterial.INSTANCE, ArmorItem.Type.CHESTPLATE,
                    new Item.Properties().rarity(Rarity.RARE)));
    public static final RegistryObject<Item> STORMGLASS_RING = ITEMS.register("stormglass_ring",
            () -> new StormglassRingItem(new Item.Properties().rarity(Rarity.RARE).stacksTo(1)));
    public static final RegistryObject<Item> THERMAL_DRAUGHT = ITEMS.register("thermal_draught",
            () -> new ThermalDraughtItem(new Item.Properties().rarity(Rarity.UNCOMMON).stacksTo(16)));
    public static final RegistryObject<Item> RUNEBINDER_STAFF = ITEMS.register("runebinder_staff",
            () -> new RunebinderStaffItem(new Item.Properties().rarity(Rarity.RARE)));

    public static final RegistryObject<CreativeModeTab> TAB = TABS.register("main",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.eternia"))
                    .icon(() -> new ItemStack(ETERNAL_CRYSTAL.get()))
                    .displayItems((params, output) ->
                            ITEMS.getEntries().forEach(item -> output.accept(item.get())))
                    .build());

    private static RegistryObject<SoundEvent> sound(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(
                new ResourceLocation(Eternia.MODID, name)));
    }

    private static RegistryObject<Item> blockItem(String name, RegistryObject<Block> block) {
        return ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
    }

    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
        SOUNDS.register(bus);
        ENTITIES.register(bus);
        FEATURES.register(bus);
        ITEMS.register(bus);
        TABS.register(bus);
    }

    private ModRegistry() {}
}
