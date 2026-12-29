package com.eternia.legends.world;

import com.eternia.legends.Eternia;
import com.eternia.legends.core.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** Santuario en ruinas: plataforma, cuatro pilares rotos, cristal central y cofre. */
public class RuinFeature extends Feature<NoneFeatureConfiguration> {
    public RuinFeature() { super(NoneFeatureConfiguration.CODEC); }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos base = context.origin().below();
        if (!level.getBlockState(base).getFluidState().isEmpty()) return false;
        RandomSource r = context.random();

        for (int x = -4; x <= 4; x++) {
            for (int z = -4; z <= 4; z++) {
                if (Math.abs(x) + Math.abs(z) > 6) continue;
                BlockState floor = r.nextInt(3) == 0 ? Blocks.MOSSY_STONE_BRICKS.defaultBlockState()
                        : r.nextInt(4) == 0 ? Blocks.CRACKED_STONE_BRICKS.defaultBlockState()
                        : Blocks.STONE_BRICKS.defaultBlockState();
                setBlock(level, base.offset(x, 0, z), floor);
                setBlock(level, base.offset(x, -1, z), Blocks.COBBLESTONE.defaultBlockState());
                for (int y = 1; y <= 5; y++) setBlock(level, base.offset(x, y, z), Blocks.AIR.defaultBlockState());
            }
        }
        for (int x = -3; x <= 3; x += 6) {
            for (int z = -3; z <= 3; z += 6) {
                int height = 2 + r.nextInt(4);
                for (int y = 1; y <= height; y++) {
                    setBlock(level, base.offset(x, y, z), Blocks.CHISELED_STONE_BRICKS.defaultBlockState());
                }
                setBlock(level, base.offset(x, height + 1, z), Blocks.SOUL_LANTERN.defaultBlockState());
            }
        }
        int missingArchStone = r.nextInt(5) - 2;
        for (int x = -2; x <= 2; x++) {
            if (Math.abs(x) == 2) {
                for (int y = 1; y <= 3 + r.nextInt(2); y++) {
                    setBlock(level, base.offset(x, y, -4),
                            y == 1 || r.nextBoolean() ? Blocks.CRACKED_STONE_BRICKS.defaultBlockState()
                                    : Blocks.MOSSY_STONE_BRICKS.defaultBlockState());
                }
            }
            if (x != missingArchStone) {
                setBlock(level, base.offset(x, 4, -4),
                        r.nextInt(3) == 0 ? Blocks.MOSSY_STONE_BRICKS.defaultBlockState()
                                : Blocks.STONE_BRICKS.defaultBlockState());
            }
        }
        setBlock(level, base.above(), Blocks.CHISELED_STONE_BRICKS.defaultBlockState());
        setBlock(level, base.above(2), ModRegistry.CRYSTAL_BLOCK.get().defaultBlockState());
        BlockPos chest = base.offset(0, 1, 2);
        setBlock(level, chest, Blocks.CHEST.defaultBlockState());
        if (level.getBlockEntity(chest) instanceof RandomizableContainerBlockEntity container) {
            container.setLootTable(new ResourceLocation(Eternia.MODID, "chests/ruin"), r.nextLong());
            container.getPersistentData().putString("eternia_landmark", "ruin");
            container.setChanged();
        }
        if (r.nextInt(3) == 0) buildVault(level, base, r);
        return true;
    }

    private void buildVault(WorldGenLevel level, BlockPos base, RandomSource random) {
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                setBlock(level, base.offset(x, -6, z),
                        random.nextInt(5) == 0 ? Blocks.CRACKED_DEEPSLATE_BRICKS.defaultBlockState()
                                : Blocks.DEEPSLATE_BRICKS.defaultBlockState());
                boolean wall = Math.abs(x) == 2 || Math.abs(z) == 2;
                for (int y = -5; y <= -1; y++) {
                    setBlock(level, base.offset(x, y, z), wall
                            ? (random.nextInt(4) == 0 ? Blocks.CRACKED_DEEPSLATE_BRICKS.defaultBlockState()
                                    : Blocks.DEEPSLATE_BRICKS.defaultBlockState())
                            : Blocks.AIR.defaultBlockState());
                }
            }
        }

        // A supported ladder joins the surface hatch to this small, optional loot room.
        for (int y = -5; y <= 0; y++) {
            setBlock(level, base.offset(2, y, 0), Blocks.DEEPSLATE_BRICKS.defaultBlockState());
            setBlock(level, base.offset(1, y, 0), Blocks.AIR.defaultBlockState());
        }
        for (int y = -5; y <= 0; y++) {
            setBlock(level, base.offset(1, y, 0),
                    Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.WEST));
        }
        setBlock(level, base.offset(0, -1, -1), Blocks.SOUL_LANTERN.defaultBlockState());
        setBlock(level, base.offset(-1, -5, -1), ModRegistry.CRYSTAL_BLOCK.get().defaultBlockState());

        BlockPos vaultChest = base.offset(-1, -5, 1);
        setBlock(level, vaultChest, Blocks.CHEST.defaultBlockState());
        if (level.getBlockEntity(vaultChest) instanceof RandomizableContainerBlockEntity container) {
            container.setLootTable(new ResourceLocation(Eternia.MODID, "chests/forgotten_vault"),
                    random.nextLong());
            container.getPersistentData().putString("eternia_landmark", "ruin");
            container.setChanged();
        }
        if (level.getBiome(base).is(TagKey.create(Registries.BIOME,
                new ResourceLocation(Eternia.MODID, "stormpeaks"))) && random.nextBoolean()) {
            buildSecretArchive(level, base, random);
        }
    }

    private void buildSecretArchive(WorldGenLevel level, BlockPos base, RandomSource random) {
        // A cracked two-block wall hides a narrow passage and a second chamber.
        setBlock(level, base.offset(0, -4, 2), Blocks.CRACKED_DEEPSLATE_BRICKS.defaultBlockState());
        setBlock(level, base.offset(0, -3, 2), Blocks.CRACKED_DEEPSLATE_BRICKS.defaultBlockState());
        setBlock(level, base.offset(0, -5, 3), Blocks.DEEPSLATE_BRICKS.defaultBlockState());
        setBlock(level, base.offset(0, -2, 3), Blocks.DEEPSLATE_BRICKS.defaultBlockState());
        for (int y = -4; y <= -3; y++) {
            setBlock(level, base.offset(-1, y, 3), Blocks.DEEPSLATE_BRICKS.defaultBlockState());
            setBlock(level, base.offset(0, y, 3), Blocks.AIR.defaultBlockState());
            setBlock(level, base.offset(1, y, 3), Blocks.DEEPSLATE_BRICKS.defaultBlockState());
        }

        for (int x = -2; x <= 2; x++) {
            for (int z = 4; z <= 8; z++) {
                setBlock(level, base.offset(x, -6, z),
                        random.nextInt(4) == 0 ? Blocks.CRACKED_DEEPSLATE_BRICKS.defaultBlockState()
                                : Blocks.DEEPSLATE_BRICKS.defaultBlockState());
                boolean wall = Math.abs(x) == 2 || z == 6 || z == 10;
                for (int y = -5; y <= -1; y++) {
                    boolean doorway = z == 4 && x == 0 && (y == -4 || y == -3);
                    setBlock(level, base.offset(x, y, z), wall && !doorway
                            ? Blocks.DEEPSLATE_BRICKS.defaultBlockState()
                            : Blocks.AIR.defaultBlockState());
                }
            }
        }
        BlockPos archiveChest = base.offset(0, -5, 6);
        setBlock(level, base.offset(-1, -5, 6), ModRegistry.CRYSTAL_BLOCK.get().defaultBlockState());
        setBlock(level, base.offset(1, -5, 6), Blocks.SOUL_LANTERN.defaultBlockState());
        setBlock(level, archiveChest, Blocks.CHEST.defaultBlockState());
        if (level.getBlockEntity(archiveChest) instanceof RandomizableContainerBlockEntity container) {
            container.setLootTable(new ResourceLocation(Eternia.MODID, "chests/forgotten_archive"),
                    random.nextLong());
            container.getPersistentData().putString("eternia_landmark", "forgotten_archive");
            container.setChanged();
        }
    }
}
