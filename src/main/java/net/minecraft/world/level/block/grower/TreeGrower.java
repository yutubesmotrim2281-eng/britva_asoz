package net.minecraft.world.level.block.grower;

import com.mojang.serialization.Codec;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import java.util.Map;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.features.TreeFeatures;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;

public final class TreeGrower {
   private static final Map<String, TreeGrower> GROWERS = new Object2ObjectArrayMap<>();
   public static final Codec<TreeGrower> CODEC = Codec.stringResolver(arg0_m1a7e274a61075b0e -> arg0_m1a7e274a61075b0e.name, GROWERS::get);
   public static final TreeGrower OAK = new TreeGrower(
      "oak",
      0.1F,
      Optional.empty(),
      Optional.empty(),
      Optional.of(TreeFeatures.OAK),
      Optional.of(TreeFeatures.FANCY_OAK),
      Optional.of(TreeFeatures.OAK_BEES_005),
      Optional.of(TreeFeatures.FANCY_OAK_BEES_005)
   );
   public static final TreeGrower SPRUCE = new TreeGrower(
      "spruce",
      0.5F,
      Optional.of(TreeFeatures.MEGA_SPRUCE),
      Optional.of(TreeFeatures.MEGA_PINE),
      Optional.of(TreeFeatures.SPRUCE),
      Optional.empty(),
      Optional.empty(),
      Optional.empty()
   );
   public static final TreeGrower MANGROVE = new TreeGrower(
      "mangrove",
      0.85F,
      Optional.empty(),
      Optional.empty(),
      Optional.of(TreeFeatures.MANGROVE),
      Optional.of(TreeFeatures.TALL_MANGROVE),
      Optional.empty(),
      Optional.empty()
   );
   public static final TreeGrower AZALEA = new TreeGrower("azalea", Optional.empty(), Optional.of(TreeFeatures.AZALEA_TREE), Optional.empty());
   public static final TreeGrower BIRCH = new TreeGrower("birch", Optional.empty(), Optional.of(TreeFeatures.BIRCH), Optional.of(TreeFeatures.BIRCH_BEES_005));
   public static final TreeGrower JUNGLE = new TreeGrower(
      "jungle", Optional.of(TreeFeatures.MEGA_JUNGLE_TREE), Optional.of(TreeFeatures.JUNGLE_TREE_NO_VINE), Optional.empty()
   );
   public static final TreeGrower ACACIA = new TreeGrower("acacia", Optional.empty(), Optional.of(TreeFeatures.ACACIA), Optional.empty());
   public static final TreeGrower CHERRY = new TreeGrower(
      "cherry", Optional.empty(), Optional.of(TreeFeatures.CHERRY), Optional.of(TreeFeatures.CHERRY_BEES_005)
   );
   public static final TreeGrower DARK_OAK = new TreeGrower("dark_oak", Optional.of(TreeFeatures.DARK_OAK), Optional.empty(), Optional.empty());
   public static final TreeGrower PALE_OAK = new TreeGrower("pale_oak", Optional.of(TreeFeatures.PALE_OAK_BONEMEAL), Optional.empty(), Optional.empty());
   private final String name;
   private final float secondaryChance;
   private final Optional<ResourceKey<ConfiguredFeature<?, ?>>> megaTree;
   private final Optional<ResourceKey<ConfiguredFeature<?, ?>>> secondaryMegaTree;
   private final Optional<ResourceKey<ConfiguredFeature<?, ?>>> tree;
   private final Optional<ResourceKey<ConfiguredFeature<?, ?>>> secondaryTree;
   private final Optional<ResourceKey<ConfiguredFeature<?, ?>>> flowers;
   private final Optional<ResourceKey<ConfiguredFeature<?, ?>>> secondaryFlowers;

   @Nullable
   private ResourceKey<ConfiguredFeature<?, ?>> getConfiguredFeature(RandomSource arg0_m3c4d778dc33e24de, boolean arg1_m3c4d778dc33e24de) {
      if (arg0_m3c4d778dc33e24de.nextFloat() < this.secondaryChance) {
         if (arg1_m3c4d778dc33e24de && this.secondaryFlowers.isPresent()) {
            return this.secondaryFlowers.get();
         }

         if (this.secondaryTree.isPresent()) {
            return this.secondaryTree.get();
         }
      }

      return arg1_m3c4d778dc33e24de && this.flowers.isPresent() ? this.flowers.get() : this.tree.orElse(null);
   }

   public boolean growTree(
      ServerLevel arg0_md52151b63eaadb5f,
      ChunkGenerator arg1_md52151b63eaadb5f,
      BlockPos arg2_md52151b63eaadb5f,
      BlockState arg3_md52151b63eaadb5f,
      RandomSource arg4_md52151b63eaadb5f
   ) {
      ResourceKey<ConfiguredFeature<?, ?>> local6_1_md52151b63eaadb5f = this.getConfiguredMegaFeature(arg4_md52151b63eaadb5f);
      if (local6_1_md52151b63eaadb5f != null) {
         Holder<ConfiguredFeature<?, ?>> local7_2_md52151b63eaadb5f = arg0_md52151b63eaadb5f.registryAccess()
            .lookupOrThrow(Registries.CONFIGURED_FEATURE)
            .get(local6_1_md52151b63eaadb5f)
            .orElse(null);
         if (local7_2_md52151b63eaadb5f != null) {
            for (int local8_3_md52151b63eaadb5f = 0; local8_3_md52151b63eaadb5f >= -1; local8_3_md52151b63eaadb5f--) {
               for (int local9_4_md52151b63eaadb5f = 0; local9_4_md52151b63eaadb5f >= -1; local9_4_md52151b63eaadb5f--) {
                  if (isTwoByTwoSapling(
                     arg3_md52151b63eaadb5f, arg0_md52151b63eaadb5f, arg2_md52151b63eaadb5f, local8_3_md52151b63eaadb5f, local9_4_md52151b63eaadb5f
                  )) {
                     ConfiguredFeature<?, ?> local10_5_md52151b63eaadb5f = local7_2_md52151b63eaadb5f.value();
                     BlockState local11_6_md52151b63eaadb5f = Blocks.AIR.defaultBlockState();
                     arg0_md52151b63eaadb5f.setBlock(
                        arg2_md52151b63eaadb5f.offset(local8_3_md52151b63eaadb5f, 0, local9_4_md52151b63eaadb5f), local11_6_md52151b63eaadb5f, 4
                     );
                     arg0_md52151b63eaadb5f.setBlock(
                        arg2_md52151b63eaadb5f.offset(local8_3_md52151b63eaadb5f + 1, 0, local9_4_md52151b63eaadb5f), local11_6_md52151b63eaadb5f, 4
                     );
                     arg0_md52151b63eaadb5f.setBlock(
                        arg2_md52151b63eaadb5f.offset(local8_3_md52151b63eaadb5f, 0, local9_4_md52151b63eaadb5f + 1), local11_6_md52151b63eaadb5f, 4
                     );
                     arg0_md52151b63eaadb5f.setBlock(
                        arg2_md52151b63eaadb5f.offset(local8_3_md52151b63eaadb5f + 1, 0, local9_4_md52151b63eaadb5f + 1), local11_6_md52151b63eaadb5f, 4
                     );
                     if (local10_5_md52151b63eaadb5f.place(
                        arg0_md52151b63eaadb5f,
                        arg1_md52151b63eaadb5f,
                        arg4_md52151b63eaadb5f,
                        arg2_md52151b63eaadb5f.offset(local8_3_md52151b63eaadb5f, 0, local9_4_md52151b63eaadb5f)
                     )) {
                        return true;
                     }

                     arg0_md52151b63eaadb5f.setBlock(
                        arg2_md52151b63eaadb5f.offset(local8_3_md52151b63eaadb5f, 0, local9_4_md52151b63eaadb5f), arg3_md52151b63eaadb5f, 4
                     );
                     arg0_md52151b63eaadb5f.setBlock(
                        arg2_md52151b63eaadb5f.offset(local8_3_md52151b63eaadb5f + 1, 0, local9_4_md52151b63eaadb5f), arg3_md52151b63eaadb5f, 4
                     );
                     arg0_md52151b63eaadb5f.setBlock(
                        arg2_md52151b63eaadb5f.offset(local8_3_md52151b63eaadb5f, 0, local9_4_md52151b63eaadb5f + 1), arg3_md52151b63eaadb5f, 4
                     );
                     arg0_md52151b63eaadb5f.setBlock(
                        arg2_md52151b63eaadb5f.offset(local8_3_md52151b63eaadb5f + 1, 0, local9_4_md52151b63eaadb5f + 1), arg3_md52151b63eaadb5f, 4
                     );
                     return false;
                  }
               }
            }
         }
      }

      ResourceKey<ConfiguredFeature<?, ?>> local7_11_md52151b63eaadb5f = this.getConfiguredFeature(
         arg4_md52151b63eaadb5f, this.hasFlowers(arg0_md52151b63eaadb5f, arg2_md52151b63eaadb5f)
      );
      if (local7_11_md52151b63eaadb5f == null) {
         return false;
      }

      Holder<ConfiguredFeature<?, ?>> local8_13_md52151b63eaadb5f = arg0_md52151b63eaadb5f.registryAccess()
         .lookupOrThrow(Registries.CONFIGURED_FEATURE)
         .get(local7_11_md52151b63eaadb5f)
         .orElse(null);
      if (local8_13_md52151b63eaadb5f == null) {
         return false;
      }

      ConfiguredFeature<?, ?> local9_15_md52151b63eaadb5f = local8_13_md52151b63eaadb5f.value();
      BlockState local10_16_md52151b63eaadb5f = arg0_md52151b63eaadb5f.getFluidState(arg2_md52151b63eaadb5f).createLegacyBlock();
      arg0_md52151b63eaadb5f.setBlock(arg2_md52151b63eaadb5f, local10_16_md52151b63eaadb5f, 4);
      if (local9_15_md52151b63eaadb5f.place(arg0_md52151b63eaadb5f, arg1_md52151b63eaadb5f, arg4_md52151b63eaadb5f, arg2_md52151b63eaadb5f)) {
         if (arg0_md52151b63eaadb5f.getBlockState(arg2_md52151b63eaadb5f) == local10_16_md52151b63eaadb5f) {
            arg0_md52151b63eaadb5f.sendBlockUpdated(arg2_md52151b63eaadb5f, arg3_md52151b63eaadb5f, local10_16_md52151b63eaadb5f, 2);
         }

         return true;
      } else {
         arg0_md52151b63eaadb5f.setBlock(arg2_md52151b63eaadb5f, arg3_md52151b63eaadb5f, 4);
         return false;
      }
   }

   public TreeGrower(
      String arg0_m61f0ea0c66e8429c,
      Optional<ResourceKey<ConfiguredFeature<?, ?>>> arg1_m61f0ea0c66e8429c,
      Optional<ResourceKey<ConfiguredFeature<?, ?>>> arg2_m61f0ea0c66e8429c,
      Optional<ResourceKey<ConfiguredFeature<?, ?>>> arg3_m61f0ea0c66e8429c
   ) {
      this(
         arg0_m61f0ea0c66e8429c,
         0.0F,
         arg1_m61f0ea0c66e8429c,
         Optional.empty(),
         arg2_m61f0ea0c66e8429c,
         Optional.empty(),
         arg3_m61f0ea0c66e8429c,
         Optional.empty()
      );
   }

   @Nullable
   private ResourceKey<ConfiguredFeature<?, ?>> getConfiguredMegaFeature(RandomSource arg0_m64d0538622aebab6) {
      return this.secondaryMegaTree.isPresent() && arg0_m64d0538622aebab6.nextFloat() < this.secondaryChance
         ? this.secondaryMegaTree.get()
         : this.megaTree.orElse(null);
   }

   public TreeGrower(
      String arg0_m06406eabac755812,
      float arg1_m06406eabac755812,
      Optional<ResourceKey<ConfiguredFeature<?, ?>>> arg2_m06406eabac755812,
      Optional<ResourceKey<ConfiguredFeature<?, ?>>> arg3_m06406eabac755812,
      Optional<ResourceKey<ConfiguredFeature<?, ?>>> arg4_m06406eabac755812,
      Optional<ResourceKey<ConfiguredFeature<?, ?>>> arg5_m06406eabac755812,
      Optional<ResourceKey<ConfiguredFeature<?, ?>>> arg6_m06406eabac755812,
      Optional<ResourceKey<ConfiguredFeature<?, ?>>> arg7_m06406eabac755812
   ) {
      this.name = arg0_m06406eabac755812;
      this.secondaryChance = arg1_m06406eabac755812;
      this.megaTree = arg2_m06406eabac755812;
      this.secondaryMegaTree = arg3_m06406eabac755812;
      this.tree = arg4_m06406eabac755812;
      this.secondaryTree = arg5_m06406eabac755812;
      this.flowers = arg6_m06406eabac755812;
      this.secondaryFlowers = arg7_m06406eabac755812;
      GROWERS.put(arg0_m06406eabac755812, this);
   }

   private static boolean isTwoByTwoSapling(
      BlockState arg0_m7865f3aec797d47f,
      BlockGetter arg1_m7865f3aec797d47f,
      BlockPos arg2_m7865f3aec797d47f,
      int arg3_m7865f3aec797d47f,
      int arg4_m7865f3aec797d47f
   ) {
      Block local5_1_m7865f3aec797d47f = arg0_m7865f3aec797d47f.getBlock();
      return arg1_m7865f3aec797d47f.getBlockState(arg2_m7865f3aec797d47f.offset(arg3_m7865f3aec797d47f, 0, arg4_m7865f3aec797d47f))
            .is(local5_1_m7865f3aec797d47f)
         && arg1_m7865f3aec797d47f.getBlockState(arg2_m7865f3aec797d47f.offset(arg3_m7865f3aec797d47f + 1, 0, arg4_m7865f3aec797d47f))
            .is(local5_1_m7865f3aec797d47f)
         && arg1_m7865f3aec797d47f.getBlockState(arg2_m7865f3aec797d47f.offset(arg3_m7865f3aec797d47f, 0, arg4_m7865f3aec797d47f + 1))
            .is(local5_1_m7865f3aec797d47f)
         && arg1_m7865f3aec797d47f.getBlockState(arg2_m7865f3aec797d47f.offset(arg3_m7865f3aec797d47f + 1, 0, arg4_m7865f3aec797d47f + 1))
            .is(local5_1_m7865f3aec797d47f);
   }

   private boolean hasFlowers(LevelAccessor arg0_m7f2f29bcf9707f76, BlockPos arg1_m7f2f29bcf9707f76) {
      for (BlockPos local4_2_m7f2f29bcf9707f76 : BlockPos.MutableBlockPos.betweenClosed(
         arg1_m7f2f29bcf9707f76.below().north(2).west(2), arg1_m7f2f29bcf9707f76.above().south(2).east(2)
      )) {
         if (arg0_m7f2f29bcf9707f76.getBlockState(local4_2_m7f2f29bcf9707f76).is(BlockTags.FLOWERS)) {
            return true;
         }
      }

      return false;
   }
}
