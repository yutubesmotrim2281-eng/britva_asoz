package net.minecraft.world.level.levelgen.blending;

import com.google.common.primitives.Doubles;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.doubles.DoubleArrays;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction8;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.Heightmap;

public class BlendingData {
   private static final double BLENDING_DENSITY_FACTOR = 0.1;
   protected static final int CELL_WIDTH = 4;
   protected static final int CELL_HEIGHT = 8;
   protected static final int CELL_RATIO = 2;
   private static final double SOLID_DENSITY = 1.0;
   private static final double AIR_DENSITY = -1.0;
   private static final int CELLS_PER_SECTION_Y = 2;
   private static final int QUARTS_PER_SECTION = QuartPos.fromBlock(16);
   private static final int CELL_HORIZONTAL_MAX_INDEX_INSIDE = QUARTS_PER_SECTION - 1;
   private static final int CELL_HORIZONTAL_MAX_INDEX_OUTSIDE = QUARTS_PER_SECTION;
   private static final int CELL_COLUMN_INSIDE_COUNT = 2 * CELL_HORIZONTAL_MAX_INDEX_INSIDE + 1;
   private static final int CELL_COLUMN_OUTSIDE_COUNT = 2 * CELL_HORIZONTAL_MAX_INDEX_OUTSIDE + 1;
   static final int CELL_COLUMN_COUNT = CELL_COLUMN_INSIDE_COUNT + CELL_COLUMN_OUTSIDE_COUNT;
   private final LevelHeightAccessor areaWithOldGeneration;
   private static final List<Block> SURFACE_BLOCKS = List.of(
      Blocks.PODZOL,
      Blocks.GRAVEL,
      Blocks.GRASS_BLOCK,
      Blocks.STONE,
      Blocks.COARSE_DIRT,
      Blocks.SAND,
      Blocks.RED_SAND,
      Blocks.MYCELIUM,
      Blocks.SNOW_BLOCK,
      Blocks.TERRACOTTA,
      Blocks.DIRT
   );
   protected static final double NO_VALUE = Double.MAX_VALUE;
   private boolean hasCalculatedData;
   private final double[] heights;
   private final List<List<Holder<Biome>>> biomes;
   private final transient double[][] densities;

   private void addValuesForColumn(int arg0_mf8193ff7b3f9987b, ChunkAccess arg1_mf8193ff7b3f9987b, int arg2_mf8193ff7b3f9987b, int arg3_mf8193ff7b3f9987b) {
      if (this.heights[arg0_mf8193ff7b3f9987b] == Double.MAX_VALUE) {
         this.heights[arg0_mf8193ff7b3f9987b] = this.getHeightAtXZ(arg1_mf8193ff7b3f9987b, arg2_mf8193ff7b3f9987b, arg3_mf8193ff7b3f9987b);
      }

      this.densities[arg0_mf8193ff7b3f9987b] = this.getDensityColumn(
         arg1_mf8193ff7b3f9987b, arg2_mf8193ff7b3f9987b, arg3_mf8193ff7b3f9987b, Mth.floor(this.heights[arg0_mf8193ff7b3f9987b])
      );
      this.biomes.set(arg0_mf8193ff7b3f9987b, this.getBiomeColumn(arg1_mf8193ff7b3f9987b, arg2_mf8193ff7b3f9987b, arg3_mf8193ff7b3f9987b));
   }

   private BlendingData(int arg0_mfd380d89249894bd, int arg1_mfd380d89249894bd, Optional<double[]> arg2_mfd380d89249894bd) {
      this.heights = arg2_mfd380d89249894bd.orElseGet(
         () -> Util.make(new double[CELL_COLUMN_COUNT], arg0_m4a96764feeed1e1c -> Arrays.fill(arg0_m4a96764feeed1e1c, Double.MAX_VALUE))
      );
      this.densities = new double[CELL_COLUMN_COUNT][];
      ObjectArrayList<List<Holder<Biome>>> local4_1_mfd380d89249894bd = new ObjectArrayList<>(CELL_COLUMN_COUNT);
      local4_1_mfd380d89249894bd.size(CELL_COLUMN_COUNT);
      this.biomes = local4_1_mfd380d89249894bd;
      int local5_2_mfd380d89249894bd = SectionPos.sectionToBlockCoord(arg0_mfd380d89249894bd);
      int local6_3_mfd380d89249894bd = SectionPos.sectionToBlockCoord(arg1_mfd380d89249894bd) - local5_2_mfd380d89249894bd;
      this.areaWithOldGeneration = LevelHeightAccessor.create(local5_2_mfd380d89249894bd, local6_3_mfd380d89249894bd);
   }

   private int quartCountPerColumn() {
      return QuartPos.fromSection(this.areaWithOldGeneration.getSectionsCount());
   }

   private static int getInsideIndex(int arg0_mc22e044e8db3a1da, int arg1_mc22e044e8db3a1da) {
      return CELL_HORIZONTAL_MAX_INDEX_INSIDE - arg0_mc22e044e8db3a1da + arg1_mc22e044e8db3a1da;
   }

   private static int getZ(int arg0_m08c37d5b8c900443) {
      if (arg0_m08c37d5b8c900443 < CELL_COLUMN_INSIDE_COUNT) {
         return zeroIfNegative(arg0_m08c37d5b8c900443 - CELL_HORIZONTAL_MAX_INDEX_INSIDE);
      }

      int local1_2_m08c37d5b8c900443 = arg0_m08c37d5b8c900443 - CELL_COLUMN_INSIDE_COUNT;
      return CELL_HORIZONTAL_MAX_INDEX_OUTSIDE - zeroIfNegative(local1_2_m08c37d5b8c900443 - CELL_HORIZONTAL_MAX_INDEX_OUTSIDE);
   }

   private static boolean isGround(ChunkAccess arg0_m9a81deea0a7e3d5d, BlockPos arg1_m9a81deea0a7e3d5d) {
      BlockState local2_1_m9a81deea0a7e3d5d = arg0_m9a81deea0a7e3d5d.getBlockState(arg1_m9a81deea0a7e3d5d);
      if (local2_1_m9a81deea0a7e3d5d.isAir()) {
         return false;
      } else if (local2_1_m9a81deea0a7e3d5d.is(BlockTags.LEAVES)) {
         return false;
      } else if (local2_1_m9a81deea0a7e3d5d.is(BlockTags.LOGS)) {
         return false;
      } else {
         return !local2_1_m9a81deea0a7e3d5d.is(Blocks.BROWN_MUSHROOM_BLOCK) && !local2_1_m9a81deea0a7e3d5d.is(Blocks.RED_MUSHROOM_BLOCK)
            ? !local2_1_m9a81deea0a7e3d5d.getCollisionShape(arg0_m9a81deea0a7e3d5d, arg1_m9a81deea0a7e3d5d).isEmpty()
            : false;
      }
   }

   private int getCellYIndex(int arg0_meb445f185374ccb8) {
      return arg0_meb445f185374ccb8 - this.getColumnMinY();
   }

   protected double getDensity(int arg0_me05472735b621919, int arg1_me05472735b621919, int arg2_me05472735b621919) {
      if (arg1_me05472735b621919 == this.getMinY()) {
         return 0.1;
      } else if (arg0_me05472735b621919 != CELL_HORIZONTAL_MAX_INDEX_OUTSIDE && arg2_me05472735b621919 != CELL_HORIZONTAL_MAX_INDEX_OUTSIDE) {
         return arg0_me05472735b621919 != 0 && arg2_me05472735b621919 != 0
            ? Double.MAX_VALUE
            : this.getDensity(this.densities[getInsideIndex(arg0_me05472735b621919, arg2_me05472735b621919)], arg1_me05472735b621919);
      } else {
         return this.getDensity(this.densities[getOutsideIndex(arg0_me05472735b621919, arg2_me05472735b621919)], arg1_me05472735b621919);
      }
   }

   @Nullable
   public static BlendingData unpack(@Nullable BlendingData.Packed arg0_m474264206f37b7f0) {
      return arg0_m474264206f37b7f0 == null
         ? null
         : new BlendingData(arg0_m474264206f37b7f0.minSection(), arg0_m474264206f37b7f0.maxSection(), arg0_m474264206f37b7f0.heights());
   }

   private static double read1(ChunkAccess arg0_m5a9527db8f027a01, BlockPos.MutableBlockPos arg1_m5a9527db8f027a01) {
      return isGround(arg0_m5a9527db8f027a01, arg1_m5a9527db8f027a01.move(Direction.DOWN)) ? 1.0 : -1.0;
   }

   private int getMinY() {
      return this.areaWithOldGeneration.getMinSectionY() * 2;
   }

   private static double read7(ChunkAccess arg0_ma3460e70029cd61e, BlockPos.MutableBlockPos arg1_ma3460e70029cd61e) {
      double local2_1_ma3460e70029cd61e = 0.0;

      for (int local4_2_ma3460e70029cd61e = 0; local4_2_ma3460e70029cd61e < 7; local4_2_ma3460e70029cd61e++) {
         local2_1_ma3460e70029cd61e += read1(arg0_ma3460e70029cd61e, arg1_ma3460e70029cd61e);
      }

      return local2_1_ma3460e70029cd61e;
   }

   private int cellCountPerColumn() {
      return this.areaWithOldGeneration.getSectionsCount() * 2;
   }

   public static Set<Direction8> sideByGenerationAge(
      WorldGenLevel arg0_md2300defb0431636, int arg1_md2300defb0431636, int arg2_md2300defb0431636, boolean arg3_md2300defb0431636
   ) {
      Set<Direction8> local4_1_md2300defb0431636 = EnumSet.noneOf(Direction8.class);

      for (Direction8 local8_3_md2300defb0431636 : Direction8.values()) {
         int local9_4_md2300defb0431636 = arg1_md2300defb0431636 + local8_3_md2300defb0431636.getStepX();
         int local10_5_md2300defb0431636 = arg2_md2300defb0431636 + local8_3_md2300defb0431636.getStepZ();
         if (arg0_md2300defb0431636.getChunk(local9_4_md2300defb0431636, local10_5_md2300defb0431636).isOldNoiseGeneration() == arg3_md2300defb0431636) {
            local4_1_md2300defb0431636.add(local8_3_md2300defb0431636);
         }
      }

      return local4_1_md2300defb0431636;
   }

   private void calculateData(ChunkAccess arg0_m56db069049fd72be, Set<Direction8> arg1_m56db069049fd72be) {
      if (!this.hasCalculatedData) {
         if (arg1_m56db069049fd72be.contains(Direction8.NORTH)
            || arg1_m56db069049fd72be.contains(Direction8.WEST)
            || arg1_m56db069049fd72be.contains(Direction8.NORTH_WEST)) {
            this.addValuesForColumn(getInsideIndex(0, 0), arg0_m56db069049fd72be, 0, 0);
         }

         if (arg1_m56db069049fd72be.contains(Direction8.NORTH)) {
            for (int local3_3_m56db069049fd72be = 1; local3_3_m56db069049fd72be < QUARTS_PER_SECTION; local3_3_m56db069049fd72be++) {
               this.addValuesForColumn(getInsideIndex(local3_3_m56db069049fd72be, 0), arg0_m56db069049fd72be, 4 * local3_3_m56db069049fd72be, 0);
            }
         }

         if (arg1_m56db069049fd72be.contains(Direction8.WEST)) {
            for (int local3_5_m56db069049fd72be = 1; local3_5_m56db069049fd72be < QUARTS_PER_SECTION; local3_5_m56db069049fd72be++) {
               this.addValuesForColumn(getInsideIndex(0, local3_5_m56db069049fd72be), arg0_m56db069049fd72be, 0, 4 * local3_5_m56db069049fd72be);
            }
         }

         if (arg1_m56db069049fd72be.contains(Direction8.EAST)) {
            for (int local3_7_m56db069049fd72be = 1; local3_7_m56db069049fd72be < QUARTS_PER_SECTION; local3_7_m56db069049fd72be++) {
               this.addValuesForColumn(
                  getOutsideIndex(CELL_HORIZONTAL_MAX_INDEX_OUTSIDE, local3_7_m56db069049fd72be), arg0_m56db069049fd72be, 15, 4 * local3_7_m56db069049fd72be
               );
            }
         }

         if (arg1_m56db069049fd72be.contains(Direction8.SOUTH)) {
            for (int local3_9_m56db069049fd72be = 0; local3_9_m56db069049fd72be < QUARTS_PER_SECTION; local3_9_m56db069049fd72be++) {
               this.addValuesForColumn(
                  getOutsideIndex(local3_9_m56db069049fd72be, CELL_HORIZONTAL_MAX_INDEX_OUTSIDE), arg0_m56db069049fd72be, 4 * local3_9_m56db069049fd72be, 15
               );
            }
         }

         if (arg1_m56db069049fd72be.contains(Direction8.EAST) && arg1_m56db069049fd72be.contains(Direction8.NORTH_EAST)) {
            this.addValuesForColumn(getOutsideIndex(CELL_HORIZONTAL_MAX_INDEX_OUTSIDE, 0), arg0_m56db069049fd72be, 15, 0);
         }

         if (arg1_m56db069049fd72be.contains(Direction8.EAST)
            && arg1_m56db069049fd72be.contains(Direction8.SOUTH)
            && arg1_m56db069049fd72be.contains(Direction8.SOUTH_EAST)) {
            this.addValuesForColumn(getOutsideIndex(CELL_HORIZONTAL_MAX_INDEX_OUTSIDE, CELL_HORIZONTAL_MAX_INDEX_OUTSIDE), arg0_m56db069049fd72be, 15, 15);
         }

         this.hasCalculatedData = true;
      }
   }

   protected void iterateDensities(
      int arg0_me14c629c99ede075,
      int arg1_me14c629c99ede075,
      int arg2_me14c629c99ede075,
      int arg3_me14c629c99ede075,
      BlendingData.DensityConsumer arg4_me14c629c99ede075
   ) {
      int local6_1_me14c629c99ede075 = this.getColumnMinY();
      int local7_2_me14c629c99ede075 = Math.max(0, arg2_me14c629c99ede075 - local6_1_me14c629c99ede075);
      int local8_3_me14c629c99ede075 = Math.min(this.cellCountPerColumn(), arg3_me14c629c99ede075 - local6_1_me14c629c99ede075);

      for (int local9_4_me14c629c99ede075 = 0; local9_4_me14c629c99ede075 < this.densities.length; local9_4_me14c629c99ede075++) {
         double[] local10_5_me14c629c99ede075 = this.densities[local9_4_me14c629c99ede075];
         if (local10_5_me14c629c99ede075 != null) {
            int local11_6_me14c629c99ede075 = arg0_me14c629c99ede075 + getX(local9_4_me14c629c99ede075);
            int local12_7_me14c629c99ede075 = arg1_me14c629c99ede075 + getZ(local9_4_me14c629c99ede075);

            for (int local13_8_me14c629c99ede075 = local7_2_me14c629c99ede075;
               local13_8_me14c629c99ede075 < local8_3_me14c629c99ede075;
               local13_8_me14c629c99ede075++
            ) {
               arg4_me14c629c99ede075.consume(
                  local11_6_me14c629c99ede075,
                  local13_8_me14c629c99ede075 + local6_1_me14c629c99ede075,
                  local12_7_me14c629c99ede075,
                  local10_5_me14c629c99ede075[local13_8_me14c629c99ede075] * 0.1
               );
            }
         }
      }
   }

   private int getColumnMinY() {
      return this.getMinY() + 1;
   }

   private double getDensity(@Nullable double[] arg0_m22835cd5adfe077d, int arg1_m22835cd5adfe077d) {
      if (arg0_m22835cd5adfe077d == null) {
         return Double.MAX_VALUE;
      }

      int local3_2_m22835cd5adfe077d = this.getCellYIndex(arg1_m22835cd5adfe077d);
      return local3_2_m22835cd5adfe077d >= 0 && local3_2_m22835cd5adfe077d < arg0_m22835cd5adfe077d.length
         ? arg0_m22835cd5adfe077d[local3_2_m22835cd5adfe077d] * 0.1
         : Double.MAX_VALUE;
   }

   private static int getX(int arg0_m4b85c97f04d64daf) {
      if (arg0_m4b85c97f04d64daf < CELL_COLUMN_INSIDE_COUNT) {
         return zeroIfNegative(CELL_HORIZONTAL_MAX_INDEX_INSIDE - arg0_m4b85c97f04d64daf);
      }

      int local1_2_m4b85c97f04d64daf = arg0_m4b85c97f04d64daf - CELL_COLUMN_INSIDE_COUNT;
      return CELL_HORIZONTAL_MAX_INDEX_OUTSIDE - zeroIfNegative(CELL_HORIZONTAL_MAX_INDEX_OUTSIDE - local1_2_m4b85c97f04d64daf);
   }

   private List<Holder<Biome>> getBiomeColumn(ChunkAccess arg0_mede820fa9c572dee, int arg1_mede820fa9c572dee, int arg2_mede820fa9c572dee) {
      ObjectArrayList<Holder<Biome>> local4_1_mede820fa9c572dee = new ObjectArrayList<>(this.quartCountPerColumn());
      local4_1_mede820fa9c572dee.size(this.quartCountPerColumn());

      for (int local5_2_mede820fa9c572dee = 0; local5_2_mede820fa9c572dee < local4_1_mede820fa9c572dee.size(); local5_2_mede820fa9c572dee++) {
         int local6_3_mede820fa9c572dee = local5_2_mede820fa9c572dee + QuartPos.fromBlock(this.areaWithOldGeneration.getMinY());
         local4_1_mede820fa9c572dee.set(
            local5_2_mede820fa9c572dee,
            arg0_mede820fa9c572dee.getNoiseBiome(
               QuartPos.fromBlock(arg1_mede820fa9c572dee), local6_3_mede820fa9c572dee, QuartPos.fromBlock(arg2_mede820fa9c572dee)
            )
         );
      }

      return local4_1_mede820fa9c572dee;
   }

   public BlendingData.Packed pack() {
      boolean local1_1_m7b1890c4c5b87fae = false;

      for (double local5_3_m7b1890c4c5b87fae : this.heights) {
         if (local5_3_m7b1890c4c5b87fae != Double.MAX_VALUE) {
            local1_1_m7b1890c4c5b87fae = true;
            break;
         }
      }

      return new BlendingData.Packed(
         this.areaWithOldGeneration.getMinSectionY(),
         this.areaWithOldGeneration.getMaxSectionY() + 1,
         local1_1_m7b1890c4c5b87fae ? Optional.of(DoubleArrays.copy(this.heights)) : Optional.empty()
      );
   }

   private double[] getDensityColumn(ChunkAccess arg0_ma09968dbdffcc8af, int arg1_ma09968dbdffcc8af, int arg2_ma09968dbdffcc8af, int arg3_ma09968dbdffcc8af) {
      double[] local5_1_ma09968dbdffcc8af = new double[this.cellCountPerColumn()];
      Arrays.fill(local5_1_ma09968dbdffcc8af, -1.0);
      BlockPos.MutableBlockPos local6_2_ma09968dbdffcc8af = new BlockPos.MutableBlockPos(
         arg1_ma09968dbdffcc8af, this.areaWithOldGeneration.getMaxY() + 1, arg2_ma09968dbdffcc8af
      );
      double local7_3_ma09968dbdffcc8af = read7(arg0_ma09968dbdffcc8af, local6_2_ma09968dbdffcc8af);

      for (int local9_4_ma09968dbdffcc8af = local5_1_ma09968dbdffcc8af.length - 2; local9_4_ma09968dbdffcc8af >= 0; local9_4_ma09968dbdffcc8af--) {
         double local10_5_ma09968dbdffcc8af = read1(arg0_ma09968dbdffcc8af, local6_2_ma09968dbdffcc8af);
         double local12_6_ma09968dbdffcc8af = read7(arg0_ma09968dbdffcc8af, local6_2_ma09968dbdffcc8af);
         local5_1_ma09968dbdffcc8af[local9_4_ma09968dbdffcc8af] = (local7_3_ma09968dbdffcc8af + local10_5_ma09968dbdffcc8af + local12_6_ma09968dbdffcc8af)
            / 15.0;
         local7_3_ma09968dbdffcc8af = local12_6_ma09968dbdffcc8af;
      }

      int local9_9_ma09968dbdffcc8af = this.getCellYIndex(Mth.floorDiv(arg3_ma09968dbdffcc8af, 8));
      if (local9_9_ma09968dbdffcc8af >= 0 && local9_9_ma09968dbdffcc8af < local5_1_ma09968dbdffcc8af.length - 1) {
         double local10_10_ma09968dbdffcc8af = (arg3_ma09968dbdffcc8af + 0.5) % 8.0 / 8.0;
         double local12_11_ma09968dbdffcc8af = (1.0 - local10_10_ma09968dbdffcc8af) / local10_10_ma09968dbdffcc8af;
         double local14_12_ma09968dbdffcc8af = Math.max(local12_11_ma09968dbdffcc8af, 1.0) * 0.25;
         local5_1_ma09968dbdffcc8af[local9_9_ma09968dbdffcc8af + 1] = -local12_11_ma09968dbdffcc8af / local14_12_ma09968dbdffcc8af;
         local5_1_ma09968dbdffcc8af[local9_9_ma09968dbdffcc8af] = 1.0 / local14_12_ma09968dbdffcc8af;
      }

      return local5_1_ma09968dbdffcc8af;
   }

   protected double getHeight(int arg0_mb96ce8f69b2edb82, int arg1_mb96ce8f69b2edb82, int arg2_mb96ce8f69b2edb82) {
      if (arg0_mb96ce8f69b2edb82 != CELL_HORIZONTAL_MAX_INDEX_OUTSIDE && arg2_mb96ce8f69b2edb82 != CELL_HORIZONTAL_MAX_INDEX_OUTSIDE) {
         return arg0_mb96ce8f69b2edb82 != 0 && arg2_mb96ce8f69b2edb82 != 0
            ? Double.MAX_VALUE
            : this.heights[getInsideIndex(arg0_mb96ce8f69b2edb82, arg2_mb96ce8f69b2edb82)];
      } else {
         return this.heights[getOutsideIndex(arg0_mb96ce8f69b2edb82, arg2_mb96ce8f69b2edb82)];
      }
   }

   protected void iterateBiomes(
      int arg0_m494de090989d40a3, int arg1_m494de090989d40a3, int arg2_m494de090989d40a3, BlendingData.BiomeConsumer arg3_m494de090989d40a3
   ) {
      if (arg1_m494de090989d40a3 >= QuartPos.fromBlock(this.areaWithOldGeneration.getMinY())
         && arg1_m494de090989d40a3 <= QuartPos.fromBlock(this.areaWithOldGeneration.getMaxY())) {
         int local5_1_m494de090989d40a3 = arg1_m494de090989d40a3 - QuartPos.fromBlock(this.areaWithOldGeneration.getMinY());

         for (int local6_2_m494de090989d40a3 = 0; local6_2_m494de090989d40a3 < this.biomes.size(); local6_2_m494de090989d40a3++) {
            if (this.biomes.get(local6_2_m494de090989d40a3) != null) {
               Holder<Biome> local7_3_m494de090989d40a3 = this.biomes.get(local6_2_m494de090989d40a3).get(local5_1_m494de090989d40a3);
               if (local7_3_m494de090989d40a3 != null) {
                  arg3_m494de090989d40a3.consume(
                     arg0_m494de090989d40a3 + getX(local6_2_m494de090989d40a3),
                     arg2_m494de090989d40a3 + getZ(local6_2_m494de090989d40a3),
                     local7_3_m494de090989d40a3
                  );
               }
            }
         }
      }
   }

   private int getHeightAtXZ(ChunkAccess arg0_mf2fea0fb9b89510c, int arg1_mf2fea0fb9b89510c, int arg2_mf2fea0fb9b89510c) {
      int local4_1_mf2fea0fb9b89510c;
      if (arg0_mf2fea0fb9b89510c.hasPrimedHeightmap(Heightmap.Types.WORLD_SURFACE_WG)) {
         local4_1_mf2fea0fb9b89510c = Math.min(
            arg0_mf2fea0fb9b89510c.getHeight(Heightmap.Types.WORLD_SURFACE_WG, arg1_mf2fea0fb9b89510c, arg2_mf2fea0fb9b89510c),
            this.areaWithOldGeneration.getMaxY()
         );
      } else {
         local4_1_mf2fea0fb9b89510c = this.areaWithOldGeneration.getMaxY();
      }

      int local5_4_mf2fea0fb9b89510c = this.areaWithOldGeneration.getMinY();
      BlockPos.MutableBlockPos local6_5_mf2fea0fb9b89510c = new BlockPos.MutableBlockPos(
         arg1_mf2fea0fb9b89510c, local4_1_mf2fea0fb9b89510c, arg2_mf2fea0fb9b89510c
      );

      while (local6_5_mf2fea0fb9b89510c.getY() > local5_4_mf2fea0fb9b89510c) {
         if (SURFACE_BLOCKS.contains(arg0_mf2fea0fb9b89510c.getBlockState(local6_5_mf2fea0fb9b89510c).getBlock())) {
            return local6_5_mf2fea0fb9b89510c.getY();
         }

         local6_5_mf2fea0fb9b89510c.move(Direction.DOWN);
      }

      return local5_4_mf2fea0fb9b89510c;
   }

   protected void iterateHeights(int arg0_me2460cfa7cd0d7a2, int arg1_me2460cfa7cd0d7a2, BlendingData.HeightConsumer arg2_me2460cfa7cd0d7a2) {
      for (int local4_1_me2460cfa7cd0d7a2 = 0; local4_1_me2460cfa7cd0d7a2 < this.heights.length; local4_1_me2460cfa7cd0d7a2++) {
         double local5_2_me2460cfa7cd0d7a2 = this.heights[local4_1_me2460cfa7cd0d7a2];
         if (local5_2_me2460cfa7cd0d7a2 != Double.MAX_VALUE) {
            arg2_me2460cfa7cd0d7a2.consume(
               arg0_me2460cfa7cd0d7a2 + getX(local4_1_me2460cfa7cd0d7a2), arg1_me2460cfa7cd0d7a2 + getZ(local4_1_me2460cfa7cd0d7a2), local5_2_me2460cfa7cd0d7a2
            );
         }
      }
   }

   private static int zeroIfNegative(int arg0_mda26550cdbcc5411) {
      return arg0_mda26550cdbcc5411 & ~(arg0_mda26550cdbcc5411 >> 31);
   }

   public LevelHeightAccessor getAreaWithOldGeneration() {
      return this.areaWithOldGeneration;
   }

   private static int getOutsideIndex(int arg0_mbe8f999795e2c9bb, int arg1_mbe8f999795e2c9bb) {
      return CELL_COLUMN_INSIDE_COUNT + arg0_mbe8f999795e2c9bb + CELL_HORIZONTAL_MAX_INDEX_OUTSIDE - arg1_mbe8f999795e2c9bb;
   }

   @Nullable
   public static BlendingData getOrUpdateBlendingData(WorldGenRegion arg0_mf8da5f46a68e66da, int arg1_mf8da5f46a68e66da, int arg2_mf8da5f46a68e66da) {
      ChunkAccess local3_1_mf8da5f46a68e66da = arg0_mf8da5f46a68e66da.getChunk(arg1_mf8da5f46a68e66da, arg2_mf8da5f46a68e66da);
      BlendingData local4_2_mf8da5f46a68e66da = local3_1_mf8da5f46a68e66da.getBlendingData();
      if (local4_2_mf8da5f46a68e66da != null && !local3_1_mf8da5f46a68e66da.getHighestGeneratedStatus().isBefore(ChunkStatus.BIOMES)) {
         local4_2_mf8da5f46a68e66da.calculateData(
            local3_1_mf8da5f46a68e66da, sideByGenerationAge(arg0_mf8da5f46a68e66da, arg1_mf8da5f46a68e66da, arg2_mf8da5f46a68e66da, false)
         );
         return local4_2_mf8da5f46a68e66da;
      } else {
         return null;
      }
   }

   protected interface BiomeConsumer {
      void consume(int var1, int var2, Holder<Biome> var3);
   }

   protected interface DensityConsumer {
      void consume(int var1, int var2, int var3, double var4);
   }

   protected interface HeightConsumer {
      void consume(int var1, int var2, double var3);
   }

   public record Packed(int minSection, int maxSection, Optional<double[]> heights) {
      private static final Codec<double[]> DOUBLE_ARRAY_CODEC = Codec.DOUBLE.listOf().xmap(Doubles::toArray, Doubles::asList);
      public static final Codec<BlendingData.Packed> CODEC = RecordCodecBuilder.<BlendingData.Packed>create(
            arg0_m7fca8917b471afaa -> arg0_m7fca8917b471afaa.group(
                  Codec.INT.fieldOf("min_section").forGetter(BlendingData.Packed::minSection),
                  Codec.INT.fieldOf("max_section").forGetter(BlendingData.Packed::maxSection),
                  DOUBLE_ARRAY_CODEC.lenientOptionalFieldOf("heights").forGetter(BlendingData.Packed::heights)
               )
               .apply(arg0_m7fca8917b471afaa, BlendingData.Packed::new)
         )
         .validate(BlendingData.Packed::validateArraySize);

      private static DataResult<BlendingData.Packed> validateArraySize(BlendingData.Packed arg0_m92260442a447ed3e) {
         return arg0_m92260442a447ed3e.heights.isPresent() && ((double[])arg0_m92260442a447ed3e.heights.get()).length != BlendingData.CELL_COLUMN_COUNT
            ? DataResult.error(() -> "heights has to be of length " + BlendingData.CELL_COLUMN_COUNT)
            : DataResult.success(arg0_m92260442a447ed3e);
      }
   }
}
