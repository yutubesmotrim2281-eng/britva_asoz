package net.minecraft.world.level.levelgen;

import com.google.common.collect.Lists;
import it.unimi.dsi.fastutil.longs.Long2IntMap;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.core.QuartPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ColumnPos;
import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.world.level.levelgen.material.MaterialRuleList;

public class NoiseChunk implements DensityFunction.FunctionContext, DensityFunction.ContextProvider {
   private final NoiseSettings noiseSettings;
   final int cellCountXZ;
   final int cellCountY;
   final int cellNoiseMinY;
   private final int firstCellX;
   private final int firstCellZ;
   final int firstNoiseX;
   final int firstNoiseZ;
   final List<NoiseChunk.NoiseInterpolator> interpolators;
   final List<NoiseChunk.CacheAllInCell> cellCaches;
   private final Map<DensityFunction, DensityFunction> wrapped = new HashMap<>();
   private final Long2IntMap preliminarySurfaceLevel = new Long2IntOpenHashMap();
   private final Aquifer aquifer;
   private final DensityFunction initialDensityNoJaggedness;
   private final NoiseChunk.BlockStateFiller blockStateRule;
   private final Blender blender;
   private final NoiseChunk.FlatCache blendAlpha;
   private final NoiseChunk.FlatCache blendOffset;
   private final DensityFunctions.BeardifierOrMarker beardifier;
   private long lastBlendingDataPos = ChunkPos.INVALID_CHUNK_POS;
   private Blender.BlendingOutput lastBlendingOutput = new Blender.BlendingOutput(1.0, 0.0);
   final int noiseSizeXZ;
   final int cellWidth;
   final int cellHeight;
   boolean interpolating;
   boolean fillingCell;
   private int cellStartBlockX;
   int cellStartBlockY;
   private int cellStartBlockZ;
   int inCellX;
   int inCellY;
   int inCellZ;
   long interpolationCounter;
   long arrayInterpolationCounter;
   int arrayIndex;
   private final DensityFunction.ContextProvider sliceFillingContextProvider = new DensityFunction.ContextProvider() {
      @Override
      public void fillAllDirectly(double[] arg0_m55081775735a9866, DensityFunction arg1_m55081775735a9866) {
         for (int local3_1_m55081775735a9866 = 0; local3_1_m55081775735a9866 < NoiseChunk.this.cellCountY + 1; local3_1_m55081775735a9866++) {
            NoiseChunk.this.cellStartBlockY = (local3_1_m55081775735a9866 + NoiseChunk.this.cellNoiseMinY) * NoiseChunk.this.cellHeight;
            NoiseChunk.this.interpolationCounter++;
            NoiseChunk.this.inCellY = 0;
            NoiseChunk.this.arrayIndex = local3_1_m55081775735a9866;
            arg0_m55081775735a9866[local3_1_m55081775735a9866] = arg1_m55081775735a9866.compute(NoiseChunk.this);
         }
      }

      @Override
      public DensityFunction.FunctionContext forIndex(int arg0_m8e3078aa6def9dd7) {
         NoiseChunk.this.cellStartBlockY = (arg0_m8e3078aa6def9dd7 + NoiseChunk.this.cellNoiseMinY) * NoiseChunk.this.cellHeight;
         NoiseChunk.this.interpolationCounter++;
         NoiseChunk.this.inCellY = 0;
         NoiseChunk.this.arrayIndex = arg0_m8e3078aa6def9dd7;
         return NoiseChunk.this;
      }
   };

   @Override
   public int blockZ() {
      return this.cellStartBlockZ + this.inCellZ;
   }

   public void initializeForFirstCellX() {
      if (this.interpolating) {
         throw new IllegalStateException("Staring interpolation twice");
      }

      this.interpolating = true;
      this.interpolationCounter = 0L;
      this.fillSlice(true, this.firstCellX);
   }

   public void selectCellYZ(int arg0_m79ca9b1babca61b1, int arg1_m79ca9b1babca61b1) {
      for (NoiseChunk.NoiseInterpolator local4_2_m79ca9b1babca61b1 : this.interpolators) {
         local4_2_m79ca9b1babca61b1.selectCellYZ(arg0_m79ca9b1babca61b1, arg1_m79ca9b1babca61b1);
      }

      this.fillingCell = true;
      this.cellStartBlockY = (arg0_m79ca9b1babca61b1 + this.cellNoiseMinY) * this.cellHeight;
      this.cellStartBlockZ = (this.firstCellZ + arg1_m79ca9b1babca61b1) * this.cellWidth;
      this.arrayInterpolationCounter++;

      for (NoiseChunk.CacheAllInCell local4_6_m79ca9b1babca61b1 : this.cellCaches) {
         local4_6_m79ca9b1babca61b1.noiseFiller.fillArray(local4_6_m79ca9b1babca61b1.values, this);
      }

      this.arrayInterpolationCounter++;
      this.fillingCell = false;
   }

   public NoiseChunk forIndex(int arg0_m9a252cbd6b5b4128) {
      int local2_1_m9a252cbd6b5b4128 = Math.floorMod(arg0_m9a252cbd6b5b4128, this.cellWidth);
      int local3_2_m9a252cbd6b5b4128 = Math.floorDiv(arg0_m9a252cbd6b5b4128, this.cellWidth);
      int local4_3_m9a252cbd6b5b4128 = Math.floorMod(local3_2_m9a252cbd6b5b4128, this.cellWidth);
      int local5_4_m9a252cbd6b5b4128 = this.cellHeight - 1 - Math.floorDiv(local3_2_m9a252cbd6b5b4128, this.cellWidth);
      this.inCellX = local4_3_m9a252cbd6b5b4128;
      this.inCellY = local5_4_m9a252cbd6b5b4128;
      this.inCellZ = local2_1_m9a252cbd6b5b4128;
      this.arrayIndex = arg0_m9a252cbd6b5b4128;
      return this;
   }

   public void stopInterpolation() {
      if (!this.interpolating) {
         throw new IllegalStateException("Staring interpolation twice");
      }

      this.interpolating = false;
   }

   private void fillSlice(boolean arg0_maf0dccb58e16797d, int arg1_maf0dccb58e16797d) {
      this.cellStartBlockX = arg1_maf0dccb58e16797d * this.cellWidth;
      this.inCellX = 0;

      for (int local3_1_maf0dccb58e16797d = 0; local3_1_maf0dccb58e16797d < this.cellCountXZ + 1; local3_1_maf0dccb58e16797d++) {
         int local4_2_maf0dccb58e16797d = this.firstCellZ + local3_1_maf0dccb58e16797d;
         this.cellStartBlockZ = local4_2_maf0dccb58e16797d * this.cellWidth;
         this.inCellZ = 0;
         this.arrayInterpolationCounter++;

         for (NoiseChunk.NoiseInterpolator local6_4_maf0dccb58e16797d : this.interpolators) {
            double[] local7_7_maf0dccb58e16797d = (arg0_maf0dccb58e16797d ? local6_4_maf0dccb58e16797d.slice0 : local6_4_maf0dccb58e16797d.slice1)[local3_1_maf0dccb58e16797d];
            local6_4_maf0dccb58e16797d.fillArray(local7_7_maf0dccb58e16797d, this.sliceFillingContextProvider);
         }
      }

      this.arrayInterpolationCounter++;
   }

   @Override
   public void fillAllDirectly(double[] arg0_m53587cd35739040b, DensityFunction arg1_m53587cd35739040b) {
      this.arrayIndex = 0;

      for (int local3_1_m53587cd35739040b = this.cellHeight - 1; local3_1_m53587cd35739040b >= 0; local3_1_m53587cd35739040b--) {
         this.inCellY = local3_1_m53587cd35739040b;

         for (int local4_2_m53587cd35739040b = 0; local4_2_m53587cd35739040b < this.cellWidth; local4_2_m53587cd35739040b++) {
            this.inCellX = local4_2_m53587cd35739040b;

            for (int local5_3_m53587cd35739040b = 0; local5_3_m53587cd35739040b < this.cellWidth; local5_3_m53587cd35739040b++) {
               this.inCellZ = local5_3_m53587cd35739040b;
               arg0_m53587cd35739040b[this.arrayIndex++] = arg1_m53587cd35739040b.compute(this);
            }
         }
      }
   }

   public NoiseChunk(
      int arg0_mb00c965ad1b12f88,
      RandomState arg1_mb00c965ad1b12f88,
      int arg2_mb00c965ad1b12f88,
      int arg3_mb00c965ad1b12f88,
      NoiseSettings arg4_mb00c965ad1b12f88,
      DensityFunctions.BeardifierOrMarker arg5_mb00c965ad1b12f88,
      NoiseGeneratorSettings arg6_mb00c965ad1b12f88,
      Aquifer.FluidPicker arg7_mb00c965ad1b12f88,
      Blender arg8_mb00c965ad1b12f88
   ) {
      this.noiseSettings = arg4_mb00c965ad1b12f88;
      this.cellWidth = arg4_mb00c965ad1b12f88.getCellWidth();
      this.cellHeight = arg4_mb00c965ad1b12f88.getCellHeight();
      this.cellCountXZ = arg0_mb00c965ad1b12f88;
      this.cellCountY = Mth.floorDiv(arg4_mb00c965ad1b12f88.height(), this.cellHeight);
      this.cellNoiseMinY = Mth.floorDiv(arg4_mb00c965ad1b12f88.minY(), this.cellHeight);
      this.firstCellX = Math.floorDiv(arg2_mb00c965ad1b12f88, this.cellWidth);
      this.firstCellZ = Math.floorDiv(arg3_mb00c965ad1b12f88, this.cellWidth);
      this.interpolators = Lists.newArrayList();
      this.cellCaches = Lists.newArrayList();
      this.firstNoiseX = QuartPos.fromBlock(arg2_mb00c965ad1b12f88);
      this.firstNoiseZ = QuartPos.fromBlock(arg3_mb00c965ad1b12f88);
      this.noiseSizeXZ = QuartPos.fromBlock(arg0_mb00c965ad1b12f88 * this.cellWidth);
      this.blender = arg8_mb00c965ad1b12f88;
      this.beardifier = arg5_mb00c965ad1b12f88;
      this.blendAlpha = new NoiseChunk.FlatCache(new NoiseChunk.BlendAlpha(), false);
      this.blendOffset = new NoiseChunk.FlatCache(new NoiseChunk.BlendOffset(), false);

      for (int local10_1_mb00c965ad1b12f88 = 0; local10_1_mb00c965ad1b12f88 <= this.noiseSizeXZ; local10_1_mb00c965ad1b12f88++) {
         int local11_2_mb00c965ad1b12f88 = this.firstNoiseX + local10_1_mb00c965ad1b12f88;
         int local12_3_mb00c965ad1b12f88 = QuartPos.toBlock(local11_2_mb00c965ad1b12f88);

         for (int local13_4_mb00c965ad1b12f88 = 0; local13_4_mb00c965ad1b12f88 <= this.noiseSizeXZ; local13_4_mb00c965ad1b12f88++) {
            int local14_5_mb00c965ad1b12f88 = this.firstNoiseZ + local13_4_mb00c965ad1b12f88;
            int local15_6_mb00c965ad1b12f88 = QuartPos.toBlock(local14_5_mb00c965ad1b12f88);
            Blender.BlendingOutput local16_7_mb00c965ad1b12f88 = arg8_mb00c965ad1b12f88.blendOffsetAndFactor(
               local12_3_mb00c965ad1b12f88, local15_6_mb00c965ad1b12f88
            );
            this.blendAlpha.values[local10_1_mb00c965ad1b12f88][local13_4_mb00c965ad1b12f88] = local16_7_mb00c965ad1b12f88.alpha();
            this.blendOffset.values[local10_1_mb00c965ad1b12f88][local13_4_mb00c965ad1b12f88] = local16_7_mb00c965ad1b12f88.blendingOffset();
         }
      }

      NoiseRouter local10_11_mb00c965ad1b12f88 = arg1_mb00c965ad1b12f88.router();
      NoiseRouter local11_12_mb00c965ad1b12f88 = local10_11_mb00c965ad1b12f88.mapAll(this::wrap);
      if (!arg6_mb00c965ad1b12f88.isAquifersEnabled()) {
         this.aquifer = Aquifer.createDisabled(arg7_mb00c965ad1b12f88);
      } else {
         int local12_14_mb00c965ad1b12f88 = SectionPos.blockToSectionCoord(arg2_mb00c965ad1b12f88);
         int local13_15_mb00c965ad1b12f88 = SectionPos.blockToSectionCoord(arg3_mb00c965ad1b12f88);
         this.aquifer = Aquifer.create(
            this,
            new ChunkPos(local12_14_mb00c965ad1b12f88, local13_15_mb00c965ad1b12f88),
            local11_12_mb00c965ad1b12f88,
            arg1_mb00c965ad1b12f88.aquiferRandom(),
            arg4_mb00c965ad1b12f88.minY(),
            arg4_mb00c965ad1b12f88.height(),
            arg7_mb00c965ad1b12f88
         );
      }

      List<NoiseChunk.BlockStateFiller> local12_17_mb00c965ad1b12f88 = new ArrayList<>();
      DensityFunction local13_18_mb00c965ad1b12f88 = DensityFunctions.cacheAllInCell(
            DensityFunctions.add(local11_12_mb00c965ad1b12f88.finalDensity(), DensityFunctions.BeardifierMarker.INSTANCE)
         )
         .mapAll(this::wrap);
      local12_17_mb00c965ad1b12f88.add(
         arg1_md4096452c4f57f4a -> this.aquifer.computeSubstance(arg1_md4096452c4f57f4a, local13_18_mb00c965ad1b12f88.compute(arg1_md4096452c4f57f4a))
      );
      if (arg6_mb00c965ad1b12f88.oreVeinsEnabled()) {
         local12_17_mb00c965ad1b12f88.add(
            OreVeinifier.create(
               local11_12_mb00c965ad1b12f88.veinToggle(),
               local11_12_mb00c965ad1b12f88.veinRidged(),
               local11_12_mb00c965ad1b12f88.veinGap(),
               arg1_mb00c965ad1b12f88.oreRandom()
            )
         );
      }

      this.blockStateRule = new MaterialRuleList(local12_17_mb00c965ad1b12f88.toArray(new NoiseChunk.BlockStateFiller[0]));
      this.initialDensityNoJaggedness = local11_12_mb00c965ad1b12f88.initialDensityWithoutJaggedness();
   }

   protected int cellWidth() {
      return this.cellWidth;
   }

   public void advanceCellX(int arg0_mae444876923deab2) {
      this.fillSlice(false, this.firstCellX + arg0_mae444876923deab2 + 1);
      this.cellStartBlockX = (this.firstCellX + arg0_mae444876923deab2) * this.cellWidth;
   }

   protected int cellHeight() {
      return this.cellHeight;
   }

   public void updateForZ(int arg0_m05e1712195b55d9a, double arg1_m05e1712195b55d9a) {
      this.inCellZ = arg0_m05e1712195b55d9a - this.cellStartBlockZ;
      this.interpolationCounter++;

      for (NoiseChunk.NoiseInterpolator local5_2_m05e1712195b55d9a : this.interpolators) {
         local5_2_m05e1712195b55d9a.updateForZ(arg1_m05e1712195b55d9a);
      }
   }

   public Aquifer aquifer() {
      return this.aquifer;
   }

   @Override
   public Blender getBlender() {
      return this.blender;
   }

   public static NoiseChunk forChunk(
      ChunkAccess arg0_m9f0ee10d24e21a54,
      RandomState arg1_m9f0ee10d24e21a54,
      DensityFunctions.BeardifierOrMarker arg2_m9f0ee10d24e21a54,
      NoiseGeneratorSettings arg3_m9f0ee10d24e21a54,
      Aquifer.FluidPicker arg4_m9f0ee10d24e21a54,
      Blender arg5_m9f0ee10d24e21a54
   ) {
      NoiseSettings local6_1_m9f0ee10d24e21a54 = arg3_m9f0ee10d24e21a54.noiseSettings().clampToHeightAccessor(arg0_m9f0ee10d24e21a54);
      ChunkPos local7_2_m9f0ee10d24e21a54 = arg0_m9f0ee10d24e21a54.getPos();
      int local8_3_m9f0ee10d24e21a54 = 16 / local6_1_m9f0ee10d24e21a54.getCellWidth();
      return new NoiseChunk(
         local8_3_m9f0ee10d24e21a54,
         arg1_m9f0ee10d24e21a54,
         local7_2_m9f0ee10d24e21a54.getMinBlockX(),
         local7_2_m9f0ee10d24e21a54.getMinBlockZ(),
         local6_1_m9f0ee10d24e21a54,
         arg2_m9f0ee10d24e21a54,
         arg3_m9f0ee10d24e21a54,
         arg4_m9f0ee10d24e21a54,
         arg5_m9f0ee10d24e21a54
      );
   }

   private DensityFunction wrapNew(DensityFunction arg0_meae60b4759cd2671) {
      if (arg0_meae60b4759cd2671 instanceof DensityFunctions.Marker local2_1_meae60b4759cd2671) {
         return switch (local2_1_meae60b4759cd2671.type()) {
            case Interpolated -> new NoiseChunk.NoiseInterpolator(local2_1_meae60b4759cd2671.wrapped());
            case FlatCache -> new NoiseChunk.FlatCache(local2_1_meae60b4759cd2671.wrapped(), true);
            case Cache2D -> new NoiseChunk.Cache2D(local2_1_meae60b4759cd2671.wrapped());
            case CacheOnce -> new NoiseChunk.CacheOnce(local2_1_meae60b4759cd2671.wrapped());
            case CacheAllInCell -> new NoiseChunk.CacheAllInCell(local2_1_meae60b4759cd2671.wrapped());
         };
      } else {
         if (this.blender != Blender.empty()) {
            if (arg0_meae60b4759cd2671 == DensityFunctions.BlendAlpha.INSTANCE) {
               return this.blendAlpha;
            }

            if (arg0_meae60b4759cd2671 == DensityFunctions.BlendOffset.INSTANCE) {
               return this.blendOffset;
            }
         }

         if (arg0_meae60b4759cd2671 == DensityFunctions.BeardifierMarker.INSTANCE) {
            return this.beardifier;
         } else {
            return arg0_meae60b4759cd2671 instanceof DensityFunctions.HolderHolder local3_13_meae60b4759cd2671
               ? local3_13_meae60b4759cd2671.function().value()
               : arg0_meae60b4759cd2671;
         }
      }
   }

   private int computePreliminarySurfaceLevel(long arg0_m312071393e85ec37) {
      int local3_1_m312071393e85ec37 = ColumnPos.getX(arg0_m312071393e85ec37);
      int local4_2_m312071393e85ec37 = ColumnPos.getZ(arg0_m312071393e85ec37);
      int local5_3_m312071393e85ec37 = this.noiseSettings.minY();

      for (int local6_4_m312071393e85ec37 = local5_3_m312071393e85ec37 + this.noiseSettings.height();
         local6_4_m312071393e85ec37 >= local5_3_m312071393e85ec37;
         local6_4_m312071393e85ec37 -= this.cellHeight
      ) {
         if (this.initialDensityNoJaggedness
               .compute(new DensityFunction.SinglePointContext(local3_1_m312071393e85ec37, local6_4_m312071393e85ec37, local4_2_m312071393e85ec37))
            > 0.390625) {
            return local6_4_m312071393e85ec37;
         }
      }

      return Integer.MAX_VALUE;
   }

   public void updateForY(int arg0_mecbb1821d1553984, double arg1_mecbb1821d1553984) {
      this.inCellY = arg0_mecbb1821d1553984 - this.cellStartBlockY;

      for (NoiseChunk.NoiseInterpolator local5_2_mecbb1821d1553984 : this.interpolators) {
         local5_2_mecbb1821d1553984.updateForY(arg1_mecbb1821d1553984);
      }
   }

   protected DensityFunction wrap(DensityFunction arg0_m21e392dbe46e0048) {
      return this.wrapped.computeIfAbsent(arg0_m21e392dbe46e0048, this::wrapNew);
   }

   @Override
   public int blockY() {
      return this.cellStartBlockY + this.inCellY;
   }

   public void swapSlices() {
      this.interpolators.forEach(NoiseChunk.NoiseInterpolator::swapSlices);
   }

   Blender.BlendingOutput getOrComputeBlendingOutput(int arg0_m7594fd4bebaa8c33, int arg1_m7594fd4bebaa8c33) {
      long local3_1_m7594fd4bebaa8c33 = ChunkPos.asLong(arg0_m7594fd4bebaa8c33, arg1_m7594fd4bebaa8c33);
      if (this.lastBlendingDataPos == local3_1_m7594fd4bebaa8c33) {
         return this.lastBlendingOutput;
      }

      this.lastBlendingDataPos = local3_1_m7594fd4bebaa8c33;
      Blender.BlendingOutput local5_3_m7594fd4bebaa8c33 = this.blender.blendOffsetAndFactor(arg0_m7594fd4bebaa8c33, arg1_m7594fd4bebaa8c33);
      this.lastBlendingOutput = local5_3_m7594fd4bebaa8c33;
      return local5_3_m7594fd4bebaa8c33;
   }

   @Override
   public int blockX() {
      return this.cellStartBlockX + this.inCellX;
   }

   @Nullable
   protected BlockState getInterpolatedState() {
      return this.blockStateRule.calculate(this);
   }

   protected Climate.Sampler cachedClimateSampler(NoiseRouter arg0_m9fad1b8dfca64a58, List<Climate.ParameterPoint> arg1_m9fad1b8dfca64a58) {
      return new Climate.Sampler(
         arg0_m9fad1b8dfca64a58.temperature().mapAll(this::wrap),
         arg0_m9fad1b8dfca64a58.vegetation().mapAll(this::wrap),
         arg0_m9fad1b8dfca64a58.continents().mapAll(this::wrap),
         arg0_m9fad1b8dfca64a58.erosion().mapAll(this::wrap),
         arg0_m9fad1b8dfca64a58.depth().mapAll(this::wrap),
         arg0_m9fad1b8dfca64a58.ridges().mapAll(this::wrap),
         arg1_m9fad1b8dfca64a58
      );
   }

   public void updateForX(int arg0_mf52e8da769671f55, double arg1_mf52e8da769671f55) {
      this.inCellX = arg0_mf52e8da769671f55 - this.cellStartBlockX;

      for (NoiseChunk.NoiseInterpolator local5_2_mf52e8da769671f55 : this.interpolators) {
         local5_2_mf52e8da769671f55.updateForX(arg1_mf52e8da769671f55);
      }
   }

   public int preliminarySurfaceLevel(int arg0_m08ccdb8bac2bc2d7, int arg1_m08ccdb8bac2bc2d7) {
      int local3_1_m08ccdb8bac2bc2d7 = QuartPos.toBlock(QuartPos.fromBlock(arg0_m08ccdb8bac2bc2d7));
      int local4_2_m08ccdb8bac2bc2d7 = QuartPos.toBlock(QuartPos.fromBlock(arg1_m08ccdb8bac2bc2d7));
      return this.preliminarySurfaceLevel
         .computeIfAbsent(ColumnPos.asLong(local3_1_m08ccdb8bac2bc2d7, local4_2_m08ccdb8bac2bc2d7), this::computePreliminarySurfaceLevel);
   }

   class BlendAlpha implements NoiseChunk.NoiseChunkDensityFunction {
      @Override
      public DensityFunction wrapped() {
         return DensityFunctions.BlendAlpha.INSTANCE;
      }

      @Override
      public double minValue() {
         return 0.0;
      }

      @Override
      public KeyDispatchDataCodec<? extends DensityFunction> codec() {
         return DensityFunctions.BlendAlpha.CODEC;
      }

      @Override
      public double compute(DensityFunction.FunctionContext var1) {
         return NoiseChunk.this.getOrComputeBlendingOutput(var1.blockX(), var1.blockZ()).alpha();
      }

      @Override
      public double maxValue() {
         return 1.0;
      }

      @Override
      public void fillArray(double[] var1, DensityFunction.ContextProvider var2) {
         var2.fillAllDirectly(var1, this);
      }

      @Override
      public DensityFunction mapAll(DensityFunction.Visitor var1) {
         return this.wrapped().mapAll(var1);
      }
   }

   class BlendOffset implements NoiseChunk.NoiseChunkDensityFunction {
      @Override
      public double minValue() {
         return Double.NEGATIVE_INFINITY;
      }

      @Override
      public KeyDispatchDataCodec<? extends DensityFunction> codec() {
         return DensityFunctions.BlendOffset.CODEC;
      }

      @Override
      public double maxValue() {
         return Double.POSITIVE_INFINITY;
      }

      @Override
      public DensityFunction mapAll(DensityFunction.Visitor var1) {
         return this.wrapped().mapAll(var1);
      }

      @Override
      public void fillArray(double[] var1, DensityFunction.ContextProvider var2) {
         var2.fillAllDirectly(var1, this);
      }

      @Override
      public DensityFunction wrapped() {
         return DensityFunctions.BlendOffset.INSTANCE;
      }

      @Override
      public double compute(DensityFunction.FunctionContext var1) {
         return NoiseChunk.this.getOrComputeBlendingOutput(var1.blockX(), var1.blockZ()).blendingOffset();
      }
   }

   @FunctionalInterface
   public interface BlockStateFiller {
      @Nullable
      BlockState calculate(DensityFunction.FunctionContext var1);
   }

   static class Cache2D implements NoiseChunk.NoiseChunkDensityFunction, DensityFunctions.MarkerOrMarked {
      private final DensityFunction function;
      private long lastPos2D = ChunkPos.INVALID_CHUNK_POS;
      private double lastValue;

      Cache2D(DensityFunction arg0_m608cde6447550e10) {
         this.function = arg0_m608cde6447550e10;
      }

      @Override
      public DensityFunction wrapped() {
         return this.function;
      }

      @Override
      public void fillArray(double[] arg0_m523e92e12d870437, DensityFunction.ContextProvider arg1_m523e92e12d870437) {
         this.function.fillArray(arg0_m523e92e12d870437, arg1_m523e92e12d870437);
      }

      @Override
      public DensityFunctions.Marker.Type type() {
         return DensityFunctions.Marker.Type.Cache2D;
      }

      @Override
      public double compute(DensityFunction.FunctionContext arg0_mb3fcea66961fc1e2) {
         int local2_1_mb3fcea66961fc1e2 = arg0_mb3fcea66961fc1e2.blockX();
         int local3_2_mb3fcea66961fc1e2 = arg0_mb3fcea66961fc1e2.blockZ();
         long local4_3_mb3fcea66961fc1e2 = ChunkPos.asLong(local2_1_mb3fcea66961fc1e2, local3_2_mb3fcea66961fc1e2);
         if (this.lastPos2D == local4_3_mb3fcea66961fc1e2) {
            return this.lastValue;
         }

         this.lastPos2D = local4_3_mb3fcea66961fc1e2;
         double local6_5_mb3fcea66961fc1e2 = this.function.compute(arg0_mb3fcea66961fc1e2);
         this.lastValue = local6_5_mb3fcea66961fc1e2;
         return local6_5_mb3fcea66961fc1e2;
      }
   }

   class CacheAllInCell implements NoiseChunk.NoiseChunkDensityFunction, DensityFunctions.MarkerOrMarked {
      final DensityFunction noiseFiller;
      final double[] values;

      @Override
      public DensityFunction wrapped() {
         return this.noiseFiller;
      }

      @Override
      public void fillArray(double[] arg0_mc2d740f3d2f32b78, DensityFunction.ContextProvider arg1_mc2d740f3d2f32b78) {
         arg1_mc2d740f3d2f32b78.fillAllDirectly(arg0_mc2d740f3d2f32b78, this);
      }

      CacheAllInCell(DensityFunction arg1_m5e1df1d3624d66cf) {
         this.noiseFiller = arg1_m5e1df1d3624d66cf;
         this.values = new double[NoiseChunk.this.cellWidth * NoiseChunk.this.cellWidth * NoiseChunk.this.cellHeight];
         NoiseChunk.this.cellCaches.add(this);
      }

      @Override
      public double compute(DensityFunction.FunctionContext arg0_m8a3236a5504cf464) {
         if (arg0_m8a3236a5504cf464 != NoiseChunk.this) {
            return this.noiseFiller.compute(arg0_m8a3236a5504cf464);
         }

         if (!NoiseChunk.this.interpolating) {
            throw new IllegalStateException("Trying to sample interpolator outside the interpolation loop");
         }

         int local2_3_m8a3236a5504cf464 = NoiseChunk.this.inCellX;
         int local3_4_m8a3236a5504cf464 = NoiseChunk.this.inCellY;
         int local4_5_m8a3236a5504cf464 = NoiseChunk.this.inCellZ;
         return local2_3_m8a3236a5504cf464 >= 0
               && local3_4_m8a3236a5504cf464 >= 0
               && local4_5_m8a3236a5504cf464 >= 0
               && local2_3_m8a3236a5504cf464 < NoiseChunk.this.cellWidth
               && local3_4_m8a3236a5504cf464 < NoiseChunk.this.cellHeight
               && local4_5_m8a3236a5504cf464 < NoiseChunk.this.cellWidth
            ? this.values[((NoiseChunk.this.cellHeight - 1 - local3_4_m8a3236a5504cf464) * NoiseChunk.this.cellWidth + local2_3_m8a3236a5504cf464)
                  * NoiseChunk.this.cellWidth
               + local4_5_m8a3236a5504cf464]
            : this.noiseFiller.compute(arg0_m8a3236a5504cf464);
      }

      @Override
      public DensityFunctions.Marker.Type type() {
         return DensityFunctions.Marker.Type.CacheAllInCell;
      }
   }

   class CacheOnce implements NoiseChunk.NoiseChunkDensityFunction, DensityFunctions.MarkerOrMarked {
      private final DensityFunction function;
      private long lastCounter;
      private long lastArrayCounter;
      private double lastValue;
      @Nullable
      private double[] lastArray;

      @Override
      public void fillArray(double[] arg0_m3c807d5403f4456c, DensityFunction.ContextProvider arg1_m3c807d5403f4456c) {
         if (this.lastArray != null && this.lastArrayCounter == NoiseChunk.this.arrayInterpolationCounter) {
            System.arraycopy(this.lastArray, 0, arg0_m3c807d5403f4456c, 0, arg0_m3c807d5403f4456c.length);
         } else {
            this.wrapped().fillArray(arg0_m3c807d5403f4456c, arg1_m3c807d5403f4456c);
            if (this.lastArray != null && this.lastArray.length == arg0_m3c807d5403f4456c.length) {
               System.arraycopy(arg0_m3c807d5403f4456c, 0, this.lastArray, 0, arg0_m3c807d5403f4456c.length);
            } else {
               this.lastArray = (double[])arg0_m3c807d5403f4456c.clone();
            }

            this.lastArrayCounter = NoiseChunk.this.arrayInterpolationCounter;
         }
      }

      @Override
      public DensityFunctions.Marker.Type type() {
         return DensityFunctions.Marker.Type.CacheOnce;
      }

      @Override
      public DensityFunction wrapped() {
         return this.function;
      }

      @Override
      public double compute(DensityFunction.FunctionContext arg0_m3f490e271e3fa549) {
         if (arg0_m3f490e271e3fa549 != NoiseChunk.this) {
            return this.function.compute(arg0_m3f490e271e3fa549);
         }

         if (this.lastArray != null && this.lastArrayCounter == NoiseChunk.this.arrayInterpolationCounter) {
            return this.lastArray[NoiseChunk.this.arrayIndex];
         }

         if (this.lastCounter == NoiseChunk.this.interpolationCounter) {
            return this.lastValue;
         }

         this.lastCounter = NoiseChunk.this.interpolationCounter;
         double local2_4_m3f490e271e3fa549 = this.function.compute(arg0_m3f490e271e3fa549);
         this.lastValue = local2_4_m3f490e271e3fa549;
         return local2_4_m3f490e271e3fa549;
      }

      CacheOnce(DensityFunction arg1_m7947cf74a7022b44) {
         this.function = arg1_m7947cf74a7022b44;
      }
   }

   class FlatCache implements DensityFunctions.MarkerOrMarked, NoiseChunk.NoiseChunkDensityFunction {
      private final DensityFunction noiseFiller;
      final double[][] values;

      @Override
      public DensityFunction wrapped() {
         return this.noiseFiller;
      }

      @Override
      public void fillArray(double[] arg0_m90f2c82b299dc2a3, DensityFunction.ContextProvider arg1_m90f2c82b299dc2a3) {
         arg1_m90f2c82b299dc2a3.fillAllDirectly(arg0_m90f2c82b299dc2a3, this);
      }

      @Override
      public double compute(DensityFunction.FunctionContext arg0_m92704b3e0acb7798) {
         int local2_1_m92704b3e0acb7798 = QuartPos.fromBlock(arg0_m92704b3e0acb7798.blockX());
         int local3_2_m92704b3e0acb7798 = QuartPos.fromBlock(arg0_m92704b3e0acb7798.blockZ());
         int local4_3_m92704b3e0acb7798 = local2_1_m92704b3e0acb7798 - NoiseChunk.this.firstNoiseX;
         int local5_4_m92704b3e0acb7798 = local3_2_m92704b3e0acb7798 - NoiseChunk.this.firstNoiseZ;
         int local6_5_m92704b3e0acb7798 = this.values.length;
         return local4_3_m92704b3e0acb7798 >= 0
               && local5_4_m92704b3e0acb7798 >= 0
               && local4_3_m92704b3e0acb7798 < local6_5_m92704b3e0acb7798
               && local5_4_m92704b3e0acb7798 < local6_5_m92704b3e0acb7798
            ? this.values[local4_3_m92704b3e0acb7798][local5_4_m92704b3e0acb7798]
            : this.noiseFiller.compute(arg0_m92704b3e0acb7798);
      }

      @Override
      public DensityFunctions.Marker.Type type() {
         return DensityFunctions.Marker.Type.FlatCache;
      }

      FlatCache(DensityFunction arg1_m52386a21a6998aa1, boolean arg2_m52386a21a6998aa1) {
         this.noiseFiller = arg1_m52386a21a6998aa1;
         this.values = new double[NoiseChunk.this.noiseSizeXZ + 1][NoiseChunk.this.noiseSizeXZ + 1];
         if (arg2_m52386a21a6998aa1) {
            for (int local4_1_m52386a21a6998aa1 = 0; local4_1_m52386a21a6998aa1 <= NoiseChunk.this.noiseSizeXZ; local4_1_m52386a21a6998aa1++) {
               int local5_2_m52386a21a6998aa1 = NoiseChunk.this.firstNoiseX + local4_1_m52386a21a6998aa1;
               int local6_3_m52386a21a6998aa1 = QuartPos.toBlock(local5_2_m52386a21a6998aa1);

               for (int local7_4_m52386a21a6998aa1 = 0; local7_4_m52386a21a6998aa1 <= NoiseChunk.this.noiseSizeXZ; local7_4_m52386a21a6998aa1++) {
                  int local8_5_m52386a21a6998aa1 = NoiseChunk.this.firstNoiseZ + local7_4_m52386a21a6998aa1;
                  int local9_6_m52386a21a6998aa1 = QuartPos.toBlock(local8_5_m52386a21a6998aa1);
                  this.values[local4_1_m52386a21a6998aa1][local7_4_m52386a21a6998aa1] = arg1_m52386a21a6998aa1.compute(
                     new DensityFunction.SinglePointContext(local6_3_m52386a21a6998aa1, 0, local9_6_m52386a21a6998aa1)
                  );
               }
            }
         }
      }
   }

   interface NoiseChunkDensityFunction extends DensityFunction {
      @Override
      default double maxValue() {
         return this.wrapped().maxValue();
      }

      DensityFunction wrapped();

      @Override
      default double minValue() {
         return this.wrapped().minValue();
      }
   }

   public class NoiseInterpolator implements NoiseChunk.NoiseChunkDensityFunction, DensityFunctions.MarkerOrMarked {
      double[][] slice0;
      double[][] slice1;
      private final DensityFunction noiseFiller;
      private double noise000;
      private double noise001;
      private double noise100;
      private double noise101;
      private double noise010;
      private double noise011;
      private double noise110;
      private double noise111;
      private double valueXZ00;
      private double valueXZ10;
      private double valueXZ01;
      private double valueXZ11;
      private double valueZ0;
      private double valueZ1;
      private double value;

      @Override
      public DensityFunction wrapped() {
         return this.noiseFiller;
      }

      @Override
      public double compute(DensityFunction.FunctionContext arg0_mf1eea6fc4bfce0fb) {
         if (arg0_mf1eea6fc4bfce0fb != NoiseChunk.this) {
            return this.noiseFiller.compute(arg0_mf1eea6fc4bfce0fb);
         } else if (!NoiseChunk.this.interpolating) {
            throw new IllegalStateException("Trying to sample interpolator outside the interpolation loop");
         } else {
            return NoiseChunk.this.fillingCell
               ? Mth.lerp3(
                  (double)NoiseChunk.this.inCellX / NoiseChunk.this.cellWidth,
                  (double)NoiseChunk.this.inCellY / NoiseChunk.this.cellHeight,
                  (double)NoiseChunk.this.inCellZ / NoiseChunk.this.cellWidth,
                  this.noise000,
                  this.noise100,
                  this.noise010,
                  this.noise110,
                  this.noise001,
                  this.noise101,
                  this.noise011,
                  this.noise111
               )
               : this.value;
         }
      }

      @Override
      public void fillArray(double[] arg0_m8a95062171e3eb34, DensityFunction.ContextProvider arg1_m8a95062171e3eb34) {
         if (NoiseChunk.this.fillingCell) {
            arg1_m8a95062171e3eb34.fillAllDirectly(arg0_m8a95062171e3eb34, this);
         } else {
            this.wrapped().fillArray(arg0_m8a95062171e3eb34, arg1_m8a95062171e3eb34);
         }
      }

      void updateForY(double arg0_m1b51a7c255a790a7) {
         this.valueXZ00 = Mth.lerp(arg0_m1b51a7c255a790a7, this.noise000, this.noise010);
         this.valueXZ10 = Mth.lerp(arg0_m1b51a7c255a790a7, this.noise100, this.noise110);
         this.valueXZ01 = Mth.lerp(arg0_m1b51a7c255a790a7, this.noise001, this.noise011);
         this.valueXZ11 = Mth.lerp(arg0_m1b51a7c255a790a7, this.noise101, this.noise111);
      }

      NoiseInterpolator(DensityFunction arg1_ma919f8a7d08228fd) {
         this.noiseFiller = arg1_ma919f8a7d08228fd;
         this.slice0 = this.allocateSlice(NoiseChunk.this.cellCountY, NoiseChunk.this.cellCountXZ);
         this.slice1 = this.allocateSlice(NoiseChunk.this.cellCountY, NoiseChunk.this.cellCountXZ);
         NoiseChunk.this.interpolators.add(this);
      }

      private void swapSlices() {
         double[][] local1_1_m3859b1344be4be24 = this.slice0;
         this.slice0 = this.slice1;
         this.slice1 = local1_1_m3859b1344be4be24;
      }

      void updateForZ(double arg0_m687c836f53203b91) {
         this.value = Mth.lerp(arg0_m687c836f53203b91, this.valueZ0, this.valueZ1);
      }

      void updateForX(double arg0_m3e117255257a738d) {
         this.valueZ0 = Mth.lerp(arg0_m3e117255257a738d, this.valueXZ00, this.valueXZ10);
         this.valueZ1 = Mth.lerp(arg0_m3e117255257a738d, this.valueXZ01, this.valueXZ11);
      }

      void selectCellYZ(int arg0_mc6184ad7e7a56b85, int arg1_mc6184ad7e7a56b85) {
         this.noise000 = this.slice0[arg1_mc6184ad7e7a56b85][arg0_mc6184ad7e7a56b85];
         this.noise001 = this.slice0[arg1_mc6184ad7e7a56b85 + 1][arg0_mc6184ad7e7a56b85];
         this.noise100 = this.slice1[arg1_mc6184ad7e7a56b85][arg0_mc6184ad7e7a56b85];
         this.noise101 = this.slice1[arg1_mc6184ad7e7a56b85 + 1][arg0_mc6184ad7e7a56b85];
         this.noise010 = this.slice0[arg1_mc6184ad7e7a56b85][arg0_mc6184ad7e7a56b85 + 1];
         this.noise011 = this.slice0[arg1_mc6184ad7e7a56b85 + 1][arg0_mc6184ad7e7a56b85 + 1];
         this.noise110 = this.slice1[arg1_mc6184ad7e7a56b85][arg0_mc6184ad7e7a56b85 + 1];
         this.noise111 = this.slice1[arg1_mc6184ad7e7a56b85 + 1][arg0_mc6184ad7e7a56b85 + 1];
      }

      @Override
      public DensityFunctions.Marker.Type type() {
         return DensityFunctions.Marker.Type.Interpolated;
      }

      private double[][] allocateSlice(int arg0_mf2dbccab9e33023a, int arg1_mf2dbccab9e33023a) {
         int local3_1_mf2dbccab9e33023a = arg1_mf2dbccab9e33023a + 1;
         int local4_2_mf2dbccab9e33023a = arg0_mf2dbccab9e33023a + 1;
         double[][] local5_3_mf2dbccab9e33023a = new double[local3_1_mf2dbccab9e33023a][local4_2_mf2dbccab9e33023a];

         for (int local6_4_mf2dbccab9e33023a = 0; local6_4_mf2dbccab9e33023a < local3_1_mf2dbccab9e33023a; local6_4_mf2dbccab9e33023a++) {
            local5_3_mf2dbccab9e33023a[local6_4_mf2dbccab9e33023a] = new double[local4_2_mf2dbccab9e33023a];
         }

         return local5_3_mf2dbccab9e33023a;
      }
   }
}
