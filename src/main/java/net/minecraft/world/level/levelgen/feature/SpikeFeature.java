package net.minecraft.world.level.levelgen.feature;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.common.collect.Lists;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.IntStream;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.feature.configurations.SpikeConfiguration;
import net.minecraft.world.phys.AABB;

public class SpikeFeature extends Feature<SpikeConfiguration> {
   public static final int NUMBER_OF_SPIKES = 10;
   private static final int SPIKE_DISTANCE = 42;
   private static final LoadingCache<Long, List<SpikeFeature.EndSpike>> SPIKE_CACHE = CacheBuilder.newBuilder()
      .expireAfterWrite(5L, TimeUnit.MINUTES)
      .build(new SpikeFeature.SpikeCacheLoader());

   public SpikeFeature(Codec<SpikeConfiguration> arg0_m2aea6feaf20feea2) {
      super(arg0_m2aea6feaf20feea2);
   }

   @Override
   public boolean place(FeaturePlaceContext<SpikeConfiguration> arg0_m204dca0bca5becc1) {
      SpikeConfiguration local2_1_m204dca0bca5becc1 = arg0_m204dca0bca5becc1.config();
      WorldGenLevel local3_2_m204dca0bca5becc1 = arg0_m204dca0bca5becc1.level();
      RandomSource local4_3_m204dca0bca5becc1 = arg0_m204dca0bca5becc1.random();
      BlockPos local5_4_m204dca0bca5becc1 = arg0_m204dca0bca5becc1.origin();
      List<SpikeFeature.EndSpike> local6_5_m204dca0bca5becc1 = local2_1_m204dca0bca5becc1.getSpikes();
      if (local6_5_m204dca0bca5becc1.isEmpty()) {
         local6_5_m204dca0bca5becc1 = getSpikesForLevel(local3_2_m204dca0bca5becc1);
      }

      for (SpikeFeature.EndSpike local8_8_m204dca0bca5becc1 : local6_5_m204dca0bca5becc1) {
         if (local8_8_m204dca0bca5becc1.isCenterWithinChunk(local5_4_m204dca0bca5becc1)) {
            this.placeSpike(local3_2_m204dca0bca5becc1, local4_3_m204dca0bca5becc1, local2_1_m204dca0bca5becc1, local8_8_m204dca0bca5becc1);
         }
      }

      return true;
   }

   private void placeSpike(
      ServerLevelAccessor arg0_mde43be39b6451fe0,
      RandomSource arg1_mde43be39b6451fe0,
      SpikeConfiguration arg2_mde43be39b6451fe0,
      SpikeFeature.EndSpike arg3_mde43be39b6451fe0
   ) {
      int local5_1_mde43be39b6451fe0 = arg3_mde43be39b6451fe0.getRadius();

      for (BlockPos local7_3_mde43be39b6451fe0 : BlockPos.betweenClosed(
         new BlockPos(
            arg3_mde43be39b6451fe0.getCenterX() - local5_1_mde43be39b6451fe0,
            arg0_mde43be39b6451fe0.getMinY(),
            arg3_mde43be39b6451fe0.getCenterZ() - local5_1_mde43be39b6451fe0
         ),
         new BlockPos(
            arg3_mde43be39b6451fe0.getCenterX() + local5_1_mde43be39b6451fe0,
            arg3_mde43be39b6451fe0.getHeight() + 10,
            arg3_mde43be39b6451fe0.getCenterZ() + local5_1_mde43be39b6451fe0
         )
      )) {
         if (local7_3_mde43be39b6451fe0.distToLowCornerSqr(
                  arg3_mde43be39b6451fe0.getCenterX(), local7_3_mde43be39b6451fe0.getY(), arg3_mde43be39b6451fe0.getCenterZ()
               )
               <= local5_1_mde43be39b6451fe0 * local5_1_mde43be39b6451fe0 + 1
            && local7_3_mde43be39b6451fe0.getY() < arg3_mde43be39b6451fe0.getHeight()) {
            this.setBlock(arg0_mde43be39b6451fe0, local7_3_mde43be39b6451fe0, Blocks.OBSIDIAN.defaultBlockState());
         } else if (local7_3_mde43be39b6451fe0.getY() > 65) {
            this.setBlock(arg0_mde43be39b6451fe0, local7_3_mde43be39b6451fe0, Blocks.AIR.defaultBlockState());
         }
      }

      if (arg3_mde43be39b6451fe0.isGuarded()) {
         int local6_7_mde43be39b6451fe0 = -2;
         int local7_8_mde43be39b6451fe0 = 2;
         int local8_9_mde43be39b6451fe0 = 3;
         BlockPos.MutableBlockPos local9_10_mde43be39b6451fe0 = new BlockPos.MutableBlockPos();

         for (int local10_11_mde43be39b6451fe0 = -2; local10_11_mde43be39b6451fe0 <= 2; local10_11_mde43be39b6451fe0++) {
            for (int local11_12_mde43be39b6451fe0 = -2; local11_12_mde43be39b6451fe0 <= 2; local11_12_mde43be39b6451fe0++) {
               for (int local12_13_mde43be39b6451fe0 = 0; local12_13_mde43be39b6451fe0 <= 3; local12_13_mde43be39b6451fe0++) {
                  boolean local13_16_mde43be39b6451fe0 = Mth.abs(local10_11_mde43be39b6451fe0) == 2;
                  boolean local14_19_mde43be39b6451fe0 = Mth.abs(local11_12_mde43be39b6451fe0) == 2;
                  boolean local15_22_mde43be39b6451fe0 = local12_13_mde43be39b6451fe0 == 3;
                  if (local13_16_mde43be39b6451fe0 || local14_19_mde43be39b6451fe0 || local15_22_mde43be39b6451fe0) {
                     boolean local16_27_mde43be39b6451fe0 = local10_11_mde43be39b6451fe0 == -2
                        || local10_11_mde43be39b6451fe0 == 2
                        || local15_22_mde43be39b6451fe0;
                     boolean local17_31_mde43be39b6451fe0 = local11_12_mde43be39b6451fe0 == -2
                        || local11_12_mde43be39b6451fe0 == 2
                        || local15_22_mde43be39b6451fe0;
                     BlockState local18_40_mde43be39b6451fe0 = Blocks.IRON_BARS
                        .defaultBlockState()
                        .setValue(IronBarsBlock.NORTH, local16_27_mde43be39b6451fe0 && local11_12_mde43be39b6451fe0 != -2)
                        .setValue(IronBarsBlock.SOUTH, local16_27_mde43be39b6451fe0 && local11_12_mde43be39b6451fe0 != 2)
                        .setValue(IronBarsBlock.WEST, local17_31_mde43be39b6451fe0 && local10_11_mde43be39b6451fe0 != -2)
                        .setValue(IronBarsBlock.EAST, local17_31_mde43be39b6451fe0 && local10_11_mde43be39b6451fe0 != 2);
                     this.setBlock(
                        arg0_mde43be39b6451fe0,
                        local9_10_mde43be39b6451fe0.set(
                           arg3_mde43be39b6451fe0.getCenterX() + local10_11_mde43be39b6451fe0,
                           arg3_mde43be39b6451fe0.getHeight() + local12_13_mde43be39b6451fe0,
                           arg3_mde43be39b6451fe0.getCenterZ() + local11_12_mde43be39b6451fe0
                        ),
                        local18_40_mde43be39b6451fe0
                     );
                  }
               }
            }
         }
      }

      EndCrystal local6_45_mde43be39b6451fe0 = EntityType.END_CRYSTAL.create(arg0_mde43be39b6451fe0.getLevel(), EntitySpawnReason.STRUCTURE);
      if (local6_45_mde43be39b6451fe0 != null) {
         local6_45_mde43be39b6451fe0.setBeamTarget(arg2_mde43be39b6451fe0.getCrystalBeamTarget());
         local6_45_mde43be39b6451fe0.setInvulnerable(arg2_mde43be39b6451fe0.isCrystalInvulnerable());
         local6_45_mde43be39b6451fe0.moveTo(
            arg3_mde43be39b6451fe0.getCenterX() + 0.5,
            arg3_mde43be39b6451fe0.getHeight() + 1,
            arg3_mde43be39b6451fe0.getCenterZ() + 0.5,
            arg1_mde43be39b6451fe0.nextFloat() * 360.0F,
            0.0F
         );
         arg0_mde43be39b6451fe0.addFreshEntity(local6_45_mde43be39b6451fe0);
         BlockPos local7_46_mde43be39b6451fe0 = local6_45_mde43be39b6451fe0.blockPosition();
         this.setBlock(arg0_mde43be39b6451fe0, local7_46_mde43be39b6451fe0.below(), Blocks.BEDROCK.defaultBlockState());
         this.setBlock(arg0_mde43be39b6451fe0, local7_46_mde43be39b6451fe0, FireBlock.getState(arg0_mde43be39b6451fe0, local7_46_mde43be39b6451fe0));
      }
   }

   public static List<SpikeFeature.EndSpike> getSpikesForLevel(WorldGenLevel arg0_mc912898df87b2211) {
      RandomSource local1_1_mc912898df87b2211 = RandomSource.create(arg0_mc912898df87b2211.getSeed());
      long local2_2_mc912898df87b2211 = local1_1_mc912898df87b2211.nextLong() & 65535L;
      return SPIKE_CACHE.getUnchecked(local2_2_mc912898df87b2211);
   }

   public static class EndSpike {
      public static final Codec<SpikeFeature.EndSpike> CODEC = RecordCodecBuilder.create(
         arg0_m8db0b84606fd271c -> arg0_m8db0b84606fd271c.group(
               Codec.INT.fieldOf("centerX").orElse(0).forGetter(arg0_m0b95cb8368bb13bd -> arg0_m0b95cb8368bb13bd.centerX),
               Codec.INT.fieldOf("centerZ").orElse(0).forGetter(arg0_m81e24911c871a711 -> arg0_m81e24911c871a711.centerZ),
               Codec.INT.fieldOf("radius").orElse(0).forGetter(arg0_m7d42301f6038c2e6 -> arg0_m7d42301f6038c2e6.radius),
               Codec.INT.fieldOf("height").orElse(0).forGetter(arg0_m9b969419a91b9f4b -> arg0_m9b969419a91b9f4b.height),
               Codec.BOOL.fieldOf("guarded").orElse(false).forGetter(arg0_mf20f00ac004c738c -> arg0_mf20f00ac004c738c.guarded)
            )
            .apply(arg0_m8db0b84606fd271c, SpikeFeature.EndSpike::new)
      );
      private final int centerX;
      private final int centerZ;
      private final int radius;
      private final int height;
      private final boolean guarded;
      private final AABB topBoundingBox;

      public EndSpike(
         int arg0_m74b6adde313dba2e, int arg1_m74b6adde313dba2e, int arg2_m74b6adde313dba2e, int arg3_m74b6adde313dba2e, boolean arg4_m74b6adde313dba2e
      ) {
         this.centerX = arg0_m74b6adde313dba2e;
         this.centerZ = arg1_m74b6adde313dba2e;
         this.radius = arg2_m74b6adde313dba2e;
         this.height = arg3_m74b6adde313dba2e;
         this.guarded = arg4_m74b6adde313dba2e;
         this.topBoundingBox = new AABB(
            arg0_m74b6adde313dba2e - arg2_m74b6adde313dba2e,
            DimensionType.MIN_Y,
            arg1_m74b6adde313dba2e - arg2_m74b6adde313dba2e,
            arg0_m74b6adde313dba2e + arg2_m74b6adde313dba2e,
            DimensionType.MAX_Y,
            arg1_m74b6adde313dba2e + arg2_m74b6adde313dba2e
         );
      }

      public int getRadius() {
         return this.radius;
      }

      public int getCenterZ() {
         return this.centerZ;
      }

      public boolean isGuarded() {
         return this.guarded;
      }

      public boolean isCenterWithinChunk(BlockPos arg0_mdfc21daab4f04417) {
         return SectionPos.blockToSectionCoord(arg0_mdfc21daab4f04417.getX()) == SectionPos.blockToSectionCoord(this.centerX)
            && SectionPos.blockToSectionCoord(arg0_mdfc21daab4f04417.getZ()) == SectionPos.blockToSectionCoord(this.centerZ);
      }

      public int getHeight() {
         return this.height;
      }

      public int getCenterX() {
         return this.centerX;
      }

      public AABB getTopBoundingBox() {
         return this.topBoundingBox;
      }
   }

   static class SpikeCacheLoader extends CacheLoader<Long, List<SpikeFeature.EndSpike>> {
      public List<SpikeFeature.EndSpike> load(Long arg0_m27ec6a79f752c81a) {
         IntArrayList local2_1_m27ec6a79f752c81a = Util.toShuffledList(IntStream.range(0, 10), RandomSource.create(arg0_m27ec6a79f752c81a));
         List<SpikeFeature.EndSpike> local3_2_m27ec6a79f752c81a = Lists.newArrayList();

         for (int local4_3_m27ec6a79f752c81a = 0; local4_3_m27ec6a79f752c81a < 10; local4_3_m27ec6a79f752c81a++) {
            int local5_4_m27ec6a79f752c81a = Mth.floor(42.0 * Math.cos(2.0 * (-Math.PI + (Math.PI / 10) * local4_3_m27ec6a79f752c81a)));
            int local6_5_m27ec6a79f752c81a = Mth.floor(42.0 * Math.sin(2.0 * (-Math.PI + (Math.PI / 10) * local4_3_m27ec6a79f752c81a)));
            int local7_6_m27ec6a79f752c81a = local2_1_m27ec6a79f752c81a.get(local4_3_m27ec6a79f752c81a);
            int local8_7_m27ec6a79f752c81a = 2 + local7_6_m27ec6a79f752c81a / 3;
            int local9_8_m27ec6a79f752c81a = 76 + local7_6_m27ec6a79f752c81a * 3;
            boolean local10_12_m27ec6a79f752c81a = local7_6_m27ec6a79f752c81a == 1 || local7_6_m27ec6a79f752c81a == 2;
            local3_2_m27ec6a79f752c81a.add(
               new SpikeFeature.EndSpike(
                  local5_4_m27ec6a79f752c81a, local6_5_m27ec6a79f752c81a, local8_7_m27ec6a79f752c81a, local9_8_m27ec6a79f752c81a, local10_12_m27ec6a79f752c81a
               )
            );
         }

         return local3_2_m27ec6a79f752c81a;
      }
   }
}
