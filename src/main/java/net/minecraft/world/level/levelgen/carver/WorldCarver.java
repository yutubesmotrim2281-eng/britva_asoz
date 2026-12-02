package net.minecraft.world.level.levelgen.carver;

import com.google.common.collect.ImmutableSet;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import java.util.Set;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.CarvingMask;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Aquifer;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import org.apache.commons.lang3.mutable.MutableBoolean;

public abstract class WorldCarver<C extends CarverConfiguration> {
   public static final WorldCarver<CaveCarverConfiguration> CAVE = register("cave", new CaveWorldCarver(CaveCarverConfiguration.CODEC));
   public static final WorldCarver<CaveCarverConfiguration> NETHER_CAVE = register("nether_cave", new NetherWorldCarver(CaveCarverConfiguration.CODEC));
   public static final WorldCarver<CanyonCarverConfiguration> CANYON = register("canyon", new CanyonWorldCarver(CanyonCarverConfiguration.CODEC));
   protected static final BlockState AIR = Blocks.AIR.defaultBlockState();
   protected static final BlockState CAVE_AIR = Blocks.CAVE_AIR.defaultBlockState();
   protected static final FluidState WATER = Fluids.WATER.defaultFluidState();
   protected static final FluidState LAVA = Fluids.LAVA.defaultFluidState();
   protected Set<Fluid> liquids = ImmutableSet.of(Fluids.WATER);
   private final MapCodec<ConfiguredWorldCarver<C>> configuredCodec;

   public ConfiguredWorldCarver<C> configured(C arg0_m69d91151d22e9d08) {
      return new ConfiguredWorldCarver<>(this, arg0_m69d91151d22e9d08);
   }

   @Nullable
   private BlockState getCarveState(
      CarvingContext arg0_mc65ed05eaeb978e5, C arg1_mc65ed05eaeb978e5, BlockPos arg2_mc65ed05eaeb978e5, Aquifer arg3_mc65ed05eaeb978e5
   ) {
      if (arg2_mc65ed05eaeb978e5.getY() <= arg1_mc65ed05eaeb978e5.lavaLevel.resolveY(arg0_mc65ed05eaeb978e5)) {
         return LAVA.createLegacyBlock();
      } else {
         BlockState local5_2_mc65ed05eaeb978e5 = arg3_mc65ed05eaeb978e5.computeSubstance(
            new DensityFunction.SinglePointContext(arg2_mc65ed05eaeb978e5.getX(), arg2_mc65ed05eaeb978e5.getY(), arg2_mc65ed05eaeb978e5.getZ()), 0.0
         );
         if (local5_2_mc65ed05eaeb978e5 == null) {
            return isDebugEnabled(arg1_mc65ed05eaeb978e5) ? arg1_mc65ed05eaeb978e5.debugSettings.getBarrierState() : null;
         } else {
            return isDebugEnabled(arg1_mc65ed05eaeb978e5) ? getDebugState(arg1_mc65ed05eaeb978e5, local5_2_mc65ed05eaeb978e5) : local5_2_mc65ed05eaeb978e5;
         }
      }
   }

   protected boolean canReplaceBlock(C arg0_mb92c8dc2649f02b1, BlockState arg1_mb92c8dc2649f02b1) {
      return arg1_mb92c8dc2649f02b1.is(arg0_mb92c8dc2649f02b1.replaceable);
   }

   private static boolean isDebugEnabled(CarverConfiguration arg0_mc6a0427629273b00) {
      return arg0_mc6a0427629273b00.debugSettings.isDebugMode();
   }

   private static <C extends CarverConfiguration, F extends WorldCarver<C>> F register(String arg0_me22fd1af0fe66783, F arg1_me22fd1af0fe66783) {
      return Registry.register(BuiltInRegistries.CARVER, arg0_me22fd1af0fe66783, arg1_me22fd1af0fe66783);
   }

   public abstract boolean isStartChunk(C var1, RandomSource var2);

   public WorldCarver(Codec<C> arg0_m0e7a2797a7521511) {
      this.configuredCodec = arg0_m0e7a2797a7521511.fieldOf("config").xmap(this::configured, ConfiguredWorldCarver::config);
   }

   public abstract boolean carve(
      CarvingContext var1, C var2, ChunkAccess var3, Function<BlockPos, Holder<Biome>> var4, RandomSource var5, Aquifer var6, ChunkPos var7, CarvingMask var8
   );

   public int getRange() {
      return 4;
   }

   private static BlockState getDebugState(CarverConfiguration arg0_mdb6652e0698cb4cc, BlockState arg1_mdb6652e0698cb4cc) {
      if (arg1_mdb6652e0698cb4cc.is(Blocks.AIR)) {
         return arg0_mdb6652e0698cb4cc.debugSettings.getAirState();
      } else if (arg1_mdb6652e0698cb4cc.is(Blocks.WATER)) {
         BlockState local2_2_mdb6652e0698cb4cc = arg0_mdb6652e0698cb4cc.debugSettings.getWaterState();
         return local2_2_mdb6652e0698cb4cc.hasProperty(BlockStateProperties.WATERLOGGED)
            ? local2_2_mdb6652e0698cb4cc.setValue(BlockStateProperties.WATERLOGGED, true)
            : local2_2_mdb6652e0698cb4cc;
      } else {
         return arg1_mdb6652e0698cb4cc.is(Blocks.LAVA) ? arg0_mdb6652e0698cb4cc.debugSettings.getLavaState() : arg1_mdb6652e0698cb4cc;
      }
   }

   protected boolean carveBlock(
      CarvingContext arg0_m4a8027d16e69ef85,
      C arg1_m4a8027d16e69ef85,
      ChunkAccess arg2_m4a8027d16e69ef85,
      Function<BlockPos, Holder<Biome>> arg3_m4a8027d16e69ef85,
      CarvingMask arg4_m4a8027d16e69ef85,
      BlockPos.MutableBlockPos arg5_m4a8027d16e69ef85,
      BlockPos.MutableBlockPos arg6_m4a8027d16e69ef85,
      Aquifer arg7_m4a8027d16e69ef85,
      MutableBoolean arg8_m4a8027d16e69ef85
   ) {
      BlockState local10_1_m4a8027d16e69ef85 = arg2_m4a8027d16e69ef85.getBlockState(arg5_m4a8027d16e69ef85);
      if (local10_1_m4a8027d16e69ef85.is(Blocks.GRASS_BLOCK) || local10_1_m4a8027d16e69ef85.is(Blocks.MYCELIUM)) {
         arg8_m4a8027d16e69ef85.setTrue();
      }

      if (!this.canReplaceBlock(arg1_m4a8027d16e69ef85, local10_1_m4a8027d16e69ef85) && !isDebugEnabled(arg1_m4a8027d16e69ef85)) {
         return false;
      }

      BlockState local11_5_m4a8027d16e69ef85 = this.getCarveState(
         arg0_m4a8027d16e69ef85, arg1_m4a8027d16e69ef85, arg5_m4a8027d16e69ef85, arg7_m4a8027d16e69ef85
      );
      if (local11_5_m4a8027d16e69ef85 == null) {
         return false;
      }

      arg2_m4a8027d16e69ef85.setBlockState(arg5_m4a8027d16e69ef85, local11_5_m4a8027d16e69ef85, false);
      if (arg7_m4a8027d16e69ef85.shouldScheduleFluidUpdate() && !local11_5_m4a8027d16e69ef85.getFluidState().isEmpty()) {
         arg2_m4a8027d16e69ef85.markPosForPostprocessing(arg5_m4a8027d16e69ef85);
      }

      if (arg8_m4a8027d16e69ef85.isTrue()) {
         arg6_m4a8027d16e69ef85.setWithOffset(arg5_m4a8027d16e69ef85, Direction.DOWN);
         if (arg2_m4a8027d16e69ef85.getBlockState(arg6_m4a8027d16e69ef85).is(Blocks.DIRT)) {
            arg0_m4a8027d16e69ef85.topMaterial(
                  arg3_m4a8027d16e69ef85, arg2_m4a8027d16e69ef85, arg6_m4a8027d16e69ef85, !local11_5_m4a8027d16e69ef85.getFluidState().isEmpty()
               )
               .ifPresent(arg2_me3d7939fd9cad089 -> {
                  arg2_m4a8027d16e69ef85.setBlockState(arg6_m4a8027d16e69ef85, arg2_me3d7939fd9cad089, false);
                  if (!arg2_me3d7939fd9cad089.getFluidState().isEmpty()) {
                     arg2_m4a8027d16e69ef85.markPosForPostprocessing(arg6_m4a8027d16e69ef85);
                  }
               });
         }
      }

      return true;
   }

   public MapCodec<ConfiguredWorldCarver<C>> configuredCodec() {
      return this.configuredCodec;
   }

   protected boolean carveEllipsoid(
      CarvingContext arg0_m85dbf2a304c2f827,
      C arg1_m85dbf2a304c2f827,
      ChunkAccess arg2_m85dbf2a304c2f827,
      Function<BlockPos, Holder<Biome>> arg3_m85dbf2a304c2f827,
      Aquifer arg4_m85dbf2a304c2f827,
      double arg5_m85dbf2a304c2f827,
      double arg6_m85dbf2a304c2f827,
      double arg7_m85dbf2a304c2f827,
      double arg8_m85dbf2a304c2f827,
      double arg9_m85dbf2a304c2f827,
      CarvingMask arg10_m85dbf2a304c2f827,
      WorldCarver.CarveSkipChecker arg11_m85dbf2a304c2f827
   ) {
      ChunkPos local18_1_m85dbf2a304c2f827 = arg2_m85dbf2a304c2f827.getPos();
      double local19_2_m85dbf2a304c2f827 = local18_1_m85dbf2a304c2f827.getMiddleBlockX();
      double local21_3_m85dbf2a304c2f827 = local18_1_m85dbf2a304c2f827.getMiddleBlockZ();
      double local23_4_m85dbf2a304c2f827 = 16.0 + arg8_m85dbf2a304c2f827 * 2.0;
      if (!(Math.abs(arg5_m85dbf2a304c2f827 - local19_2_m85dbf2a304c2f827) > local23_4_m85dbf2a304c2f827)
         && !(Math.abs(arg7_m85dbf2a304c2f827 - local21_3_m85dbf2a304c2f827) > local23_4_m85dbf2a304c2f827)) {
         int local25_5_m85dbf2a304c2f827 = local18_1_m85dbf2a304c2f827.getMinBlockX();
         int local26_6_m85dbf2a304c2f827 = local18_1_m85dbf2a304c2f827.getMinBlockZ();
         int local27_7_m85dbf2a304c2f827 = Math.max(Mth.floor(arg5_m85dbf2a304c2f827 - arg8_m85dbf2a304c2f827) - local25_5_m85dbf2a304c2f827 - 1, 0);
         int local28_8_m85dbf2a304c2f827 = Math.min(Mth.floor(arg5_m85dbf2a304c2f827 + arg8_m85dbf2a304c2f827) - local25_5_m85dbf2a304c2f827, 15);
         int local29_9_m85dbf2a304c2f827 = Math.max(Mth.floor(arg6_m85dbf2a304c2f827 - arg9_m85dbf2a304c2f827) - 1, arg0_m85dbf2a304c2f827.getMinGenY() + 1);
         int local30_12_m85dbf2a304c2f827 = arg2_m85dbf2a304c2f827.isUpgrading() ? 0 : 7;
         int local31_13_m85dbf2a304c2f827 = Math.min(
            Mth.floor(arg6_m85dbf2a304c2f827 + arg9_m85dbf2a304c2f827) + 1,
            arg0_m85dbf2a304c2f827.getMinGenY() + arg0_m85dbf2a304c2f827.getGenDepth() - 1 - local30_12_m85dbf2a304c2f827
         );
         int local32_14_m85dbf2a304c2f827 = Math.max(Mth.floor(arg7_m85dbf2a304c2f827 - arg8_m85dbf2a304c2f827) - local26_6_m85dbf2a304c2f827 - 1, 0);
         int local33_15_m85dbf2a304c2f827 = Math.min(Mth.floor(arg7_m85dbf2a304c2f827 + arg8_m85dbf2a304c2f827) - local26_6_m85dbf2a304c2f827, 15);
         boolean local34_16_m85dbf2a304c2f827 = false;
         BlockPos.MutableBlockPos local35_17_m85dbf2a304c2f827 = new BlockPos.MutableBlockPos();
         BlockPos.MutableBlockPos local36_18_m85dbf2a304c2f827 = new BlockPos.MutableBlockPos();

         for (int local37_19_m85dbf2a304c2f827 = local27_7_m85dbf2a304c2f827;
            local37_19_m85dbf2a304c2f827 <= local28_8_m85dbf2a304c2f827;
            local37_19_m85dbf2a304c2f827++
         ) {
            int local38_20_m85dbf2a304c2f827 = local18_1_m85dbf2a304c2f827.getBlockX(local37_19_m85dbf2a304c2f827);
            double local39_21_m85dbf2a304c2f827 = (local38_20_m85dbf2a304c2f827 + 0.5 - arg5_m85dbf2a304c2f827) / arg8_m85dbf2a304c2f827;

            for (int local41_22_m85dbf2a304c2f827 = local32_14_m85dbf2a304c2f827;
               local41_22_m85dbf2a304c2f827 <= local33_15_m85dbf2a304c2f827;
               local41_22_m85dbf2a304c2f827++
            ) {
               int local42_23_m85dbf2a304c2f827 = local18_1_m85dbf2a304c2f827.getBlockZ(local41_22_m85dbf2a304c2f827);
               double local43_24_m85dbf2a304c2f827 = (local42_23_m85dbf2a304c2f827 + 0.5 - arg7_m85dbf2a304c2f827) / arg8_m85dbf2a304c2f827;
               if (!(local39_21_m85dbf2a304c2f827 * local39_21_m85dbf2a304c2f827 + local43_24_m85dbf2a304c2f827 * local43_24_m85dbf2a304c2f827 >= 1.0)) {
                  MutableBoolean local45_25_m85dbf2a304c2f827 = new MutableBoolean(false);

                  for (int local46_26_m85dbf2a304c2f827 = local31_13_m85dbf2a304c2f827;
                     local46_26_m85dbf2a304c2f827 > local29_9_m85dbf2a304c2f827;
                     local46_26_m85dbf2a304c2f827--
                  ) {
                     double local47_27_m85dbf2a304c2f827 = (local46_26_m85dbf2a304c2f827 - 0.5 - arg6_m85dbf2a304c2f827) / arg9_m85dbf2a304c2f827;
                     if (!arg11_m85dbf2a304c2f827.shouldSkip(
                           arg0_m85dbf2a304c2f827,
                           local39_21_m85dbf2a304c2f827,
                           local47_27_m85dbf2a304c2f827,
                           local43_24_m85dbf2a304c2f827,
                           local46_26_m85dbf2a304c2f827
                        )
                        && (
                           !arg10_m85dbf2a304c2f827.get(local37_19_m85dbf2a304c2f827, local46_26_m85dbf2a304c2f827, local41_22_m85dbf2a304c2f827)
                              || isDebugEnabled(arg1_m85dbf2a304c2f827)
                        )) {
                        arg10_m85dbf2a304c2f827.set(local37_19_m85dbf2a304c2f827, local46_26_m85dbf2a304c2f827, local41_22_m85dbf2a304c2f827);
                        local35_17_m85dbf2a304c2f827.set(local38_20_m85dbf2a304c2f827, local46_26_m85dbf2a304c2f827, local42_23_m85dbf2a304c2f827);
                        local34_16_m85dbf2a304c2f827 |= this.carveBlock(
                           arg0_m85dbf2a304c2f827,
                           arg1_m85dbf2a304c2f827,
                           arg2_m85dbf2a304c2f827,
                           arg3_m85dbf2a304c2f827,
                           arg10_m85dbf2a304c2f827,
                           local35_17_m85dbf2a304c2f827,
                           local36_18_m85dbf2a304c2f827,
                           arg4_m85dbf2a304c2f827,
                           local45_25_m85dbf2a304c2f827
                        );
                     }
                  }
               }
            }
         }

         return local34_16_m85dbf2a304c2f827;
      } else {
         return false;
      }
   }

   protected static boolean canReach(
      ChunkPos arg0_m1afbdb235e4b8538,
      double arg1_m1afbdb235e4b8538,
      double arg2_m1afbdb235e4b8538,
      int arg3_m1afbdb235e4b8538,
      int arg4_m1afbdb235e4b8538,
      float arg5_m1afbdb235e4b8538
   ) {
      double local8_1_m1afbdb235e4b8538 = arg0_m1afbdb235e4b8538.getMiddleBlockX();
      double local10_2_m1afbdb235e4b8538 = arg0_m1afbdb235e4b8538.getMiddleBlockZ();
      double local12_3_m1afbdb235e4b8538 = arg1_m1afbdb235e4b8538 - local8_1_m1afbdb235e4b8538;
      double local14_4_m1afbdb235e4b8538 = arg2_m1afbdb235e4b8538 - local10_2_m1afbdb235e4b8538;
      double local16_5_m1afbdb235e4b8538 = arg4_m1afbdb235e4b8538 - arg3_m1afbdb235e4b8538;
      double local18_6_m1afbdb235e4b8538 = arg5_m1afbdb235e4b8538 + 2.0F + 16.0F;
      return local12_3_m1afbdb235e4b8538 * local12_3_m1afbdb235e4b8538
            + local14_4_m1afbdb235e4b8538 * local14_4_m1afbdb235e4b8538
            - local16_5_m1afbdb235e4b8538 * local16_5_m1afbdb235e4b8538
         <= local18_6_m1afbdb235e4b8538 * local18_6_m1afbdb235e4b8538;
   }

   public interface CarveSkipChecker {
      boolean shouldSkip(CarvingContext var1, double var2, double var4, double var6, int var8);
   }
}
