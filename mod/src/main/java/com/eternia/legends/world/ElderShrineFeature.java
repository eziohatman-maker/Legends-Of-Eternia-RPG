package com.eternia.legends.world;

import com.eternia.legends.Eternia;
import com.eternia.legends.core.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** An overgrown octagonal sanctuary with a sealed central crystal and a sigil cache. */
public class ElderShrineFeature extends Feature<NoneFeatureConfiguration> {
    public ElderShrineFeature() { super(NoneFeatureConfiguration.CODEC); }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos base = context.origin().below();
        if (!level.getBlockState(base).getFluidState().isEmpty()) return false;
        RandomSource random = context.random();

        for (int x = -5; x <= 5; x++) {
            for (int z = -5; z <= 5; z++) {
                int distance = Math.abs(x) + Math.abs(z);
                if (distance > 8) continue;
                BlockState floor = distance >= 7 || random.nextInt(5) == 0
                        ? Blocks.MOSSY_STONE_BRICKS.defaultBlockState()
                        : random.nextInt(4) == 0
                        ? Blocks.CRACKED_DEEPSLATE_BRICKS.defaultBlockState()
                        : Blocks.DEEPSLATE_BRICKS.defaultBlockState();
                setBlock(level, base.offset(x, 0, z), floor);
                if (distance <= 6) setBlock(level, base.offset(x, -1, z), Blocks.COBBLED_DEEPSLATE.defaultBlockState());
                for (int y = 1; y <= 8; y++) setBlock(level, base.offset(x, y, z), Blocks.AIR.defaultBlockState());
            }
        }

        for (int x = -3; x <= 3; x += 6) {
            for (int z = -3; z <= 3; z += 6) {
                for (int y = 1; y <= 4; y++) {
                    BlockState pillar = y == 4 ? Blocks.CRYING_OBSIDIAN.defaultBlockState()
                            : Blocks.CHISELED_DEEPSLATE.defaultBlockState();
                    setBlock(level, base.offset(x, y, z), pillar);
                }
                setBlock(level, base.offset(x, 5, z), Blocks.SOUL_LANTERN.defaultBlockState());
            }
        }

        for (BlockPos pylon : new BlockPos[]{
                base.offset(4, 0, 0), base.offset(-4, 0, 0),
                base.offset(0, 0, 4), base.offset(0, 0, -4)}) {
            setBlock(level, pylon.above(), Blocks.POLISHED_DEEPSLATE.defaultBlockState());
            setBlock(level, pylon.above(2), ModRegistry.CRYSTAL_BLOCK.get().defaultBlockState());
        }
        setBlock(level, base.above(), Blocks.CHISELED_DEEPSLATE.defaultBlockState());
        setBlock(level, base.above(2), ModRegistry.CRYSTAL_BLOCK.get().defaultBlockState());
        BlockPos chest = base.offset(0, 1, 5);
        setBlock(level, chest, Blocks.CHEST.defaultBlockState());
        if (level.getBlockEntity(chest) instanceof RandomizableContainerBlockEntity container) {
            container.setLootTable(new ResourceLocation(Eternia.MODID, "chests/elder_shrine"), random.nextLong());
            container.getPersistentData().putString("eternia_landmark", "elder_shrine");
            container.setChanged();
        }
        return true;
    }
}
