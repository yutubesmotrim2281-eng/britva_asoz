package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.FloatProvider;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Column;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.configurations.LargeDripstoneConfiguration;
import net.minecraft.world.phys.Vec3;

public class LargeDripstoneFeature extends Feature<LargeDripstoneConfiguration> {
   private static LargeDripstoneFeature.LargeDripstone makeDripstone(
      BlockPos arg0_m641d880258feb415,
      boolean arg1_m641d880258feb415,
      RandomSource arg2_m641d880258feb415,
      int arg3_m641d880258feb415,
      FloatProvider arg4_m641d880258feb415,
      FloatProvider arg5_m641d880258feb415
   ) {
      return new LargeDripstoneFeature.LargeDripstone(
         arg0_m641d880258feb415,
         arg1_m641d880258feb415,
         arg3_m641d880258feb415,
         arg4_m641d880258feb415.sample(arg2_m641d880258feb415),
         arg5_m641d880258feb415.sample(arg2_m641d880258feb415)
      );
   }

   @Override
   public boolean place(FeaturePlaceContext<LargeDripstoneConfiguration> arg0_m3ca4840043c2a7fe) {
      WorldGenLevel local2_1_m3ca4840043c2a7fe = arg0_m3ca4840043c2a7fe.level();
      BlockPos local3_2_m3ca4840043c2a7fe = arg0_m3ca4840043c2a7fe.origin();
      LargeDripstoneConfiguration local4_3_m3ca4840043c2a7fe = arg0_m3ca4840043c2a7fe.config();
      RandomSource local5_4_m3ca4840043c2a7fe = arg0_m3ca4840043c2a7fe.random();
      if (!DripstoneUtils.isEmptyOrWater(local2_1_m3ca4840043c2a7fe, local3_2_m3ca4840043c2a7fe)) {
         return false;
      }

      Optional<Column> local6_6_m3ca4840043c2a7fe = Column.scan(
         local2_1_m3ca4840043c2a7fe,
         local3_2_m3ca4840043c2a7fe,
         local4_3_m3ca4840043c2a7fe.floorToCeilingSearchRange,
         DripstoneUtils::isEmptyOrWater,
         DripstoneUtils::isDripstoneBaseOrLava
      );
      if (!local6_6_m3ca4840043c2a7fe.isEmpty() && local6_6_m3ca4840043c2a7fe.get() instanceof Column.Range) {
         Column.Range local7_7_m3ca4840043c2a7fe = (Column.Range)local6_6_m3ca4840043c2a7fe.get();
         if (local7_7_m3ca4840043c2a7fe.height() < 4) {
            return false;
         }

         int local8_9_m3ca4840043c2a7fe = (int)(local7_7_m3ca4840043c2a7fe.height() * local4_3_m3ca4840043c2a7fe.maxColumnRadiusToCaveHeightRatio);
         int local9_10_m3ca4840043c2a7fe = Mth.clamp(
            local8_9_m3ca4840043c2a7fe, local4_3_m3ca4840043c2a7fe.columnRadius.getMinValue(), local4_3_m3ca4840043c2a7fe.columnRadius.getMaxValue()
         );
         int local10_11_m3ca4840043c2a7fe = Mth.randomBetweenInclusive(
            local5_4_m3ca4840043c2a7fe, local4_3_m3ca4840043c2a7fe.columnRadius.getMinValue(), local9_10_m3ca4840043c2a7fe
         );
         LargeDripstoneFeature.LargeDripstone local11_12_m3ca4840043c2a7fe = makeDripstone(
            local3_2_m3ca4840043c2a7fe.atY(local7_7_m3ca4840043c2a7fe.ceiling() - 1),
            false,
            local5_4_m3ca4840043c2a7fe,
            local10_11_m3ca4840043c2a7fe,
            local4_3_m3ca4840043c2a7fe.stalactiteBluntness,
            local4_3_m3ca4840043c2a7fe.heightScale
         );
         LargeDripstoneFeature.LargeDripstone local12_13_m3ca4840043c2a7fe = makeDripstone(
            local3_2_m3ca4840043c2a7fe.atY(local7_7_m3ca4840043c2a7fe.floor() + 1),
            true,
            local5_4_m3ca4840043c2a7fe,
            local10_11_m3ca4840043c2a7fe,
            local4_3_m3ca4840043c2a7fe.stalagmiteBluntness,
            local4_3_m3ca4840043c2a7fe.heightScale
         );
         LargeDripstoneFeature.WindOffsetter local13_14_m3ca4840043c2a7fe;
         if (local11_12_m3ca4840043c2a7fe.isSuitableForWind(local4_3_m3ca4840043c2a7fe)
            && local12_13_m3ca4840043c2a7fe.isSuitableForWind(local4_3_m3ca4840043c2a7fe)) {
            local13_14_m3ca4840043c2a7fe = new LargeDripstoneFeature.WindOffsetter(
               local3_2_m3ca4840043c2a7fe.getY(), local5_4_m3ca4840043c2a7fe, local4_3_m3ca4840043c2a7fe.windSpeed
            );
         } else {
            local13_14_m3ca4840043c2a7fe = LargeDripstoneFeature.WindOffsetter.noWind();
         }

         boolean local14_17_m3ca4840043c2a7fe = local11_12_m3ca4840043c2a7fe.moveBackUntilBaseIsInsideStoneAndShrinkRadiusIfNecessary(
            local2_1_m3ca4840043c2a7fe, local13_14_m3ca4840043c2a7fe
         );
         boolean local15_18_m3ca4840043c2a7fe = local12_13_m3ca4840043c2a7fe.moveBackUntilBaseIsInsideStoneAndShrinkRadiusIfNecessary(
            local2_1_m3ca4840043c2a7fe, local13_14_m3ca4840043c2a7fe
         );
         if (local14_17_m3ca4840043c2a7fe) {
            local11_12_m3ca4840043c2a7fe.placeBlocks(local2_1_m3ca4840043c2a7fe, local5_4_m3ca4840043c2a7fe, local13_14_m3ca4840043c2a7fe);
         }

         if (local15_18_m3ca4840043c2a7fe) {
            local12_13_m3ca4840043c2a7fe.placeBlocks(local2_1_m3ca4840043c2a7fe, local5_4_m3ca4840043c2a7fe, local13_14_m3ca4840043c2a7fe);
         }

         return true;
      } else {
         return false;
      }
   }

   public LargeDripstoneFeature(Codec<LargeDripstoneConfiguration> arg0_m183bdb9a97cec268) {
      super(arg0_m183bdb9a97cec268);
   }

   private void placeDebugMarkers(
      WorldGenLevel arg0_m5aa93a0b88c6bb48,
      BlockPos arg1_m5aa93a0b88c6bb48,
      Column.Range arg2_m5aa93a0b88c6bb48,
      LargeDripstoneFeature.WindOffsetter arg3_m5aa93a0b88c6bb48
   ) {
      arg0_m5aa93a0b88c6bb48.setBlock(
         arg3_m5aa93a0b88c6bb48.offset(arg1_m5aa93a0b88c6bb48.atY(arg2_m5aa93a0b88c6bb48.ceiling() - 1)), Blocks.DIAMOND_BLOCK.defaultBlockState(), 2
      );
      arg0_m5aa93a0b88c6bb48.setBlock(
         arg3_m5aa93a0b88c6bb48.offset(arg1_m5aa93a0b88c6bb48.atY(arg2_m5aa93a0b88c6bb48.floor() + 1)), Blocks.GOLD_BLOCK.defaultBlockState(), 2
      );

      for (BlockPos.MutableBlockPos local5_1_m5aa93a0b88c6bb48 = arg1_m5aa93a0b88c6bb48.atY(arg2_m5aa93a0b88c6bb48.floor() + 2).mutable();
         local5_1_m5aa93a0b88c6bb48.getY() < arg2_m5aa93a0b88c6bb48.ceiling() - 1;
         local5_1_m5aa93a0b88c6bb48.move(Direction.UP)
      ) {
         BlockPos local6_2_m5aa93a0b88c6bb48 = arg3_m5aa93a0b88c6bb48.offset(local5_1_m5aa93a0b88c6bb48);
         if (DripstoneUtils.isEmptyOrWater(arg0_m5aa93a0b88c6bb48, local6_2_m5aa93a0b88c6bb48)
            || arg0_m5aa93a0b88c6bb48.getBlockState(local6_2_m5aa93a0b88c6bb48).is(Blocks.DRIPSTONE_BLOCK)) {
            arg0_m5aa93a0b88c6bb48.setBlock(local6_2_m5aa93a0b88c6bb48, Blocks.CREEPER_HEAD.defaultBlockState(), 2);
         }
      }
   }

   static final class LargeDripstone {
      private BlockPos root;
      private final boolean pointingUp;
      private int radius;
      private final double bluntness;
      private final double scale;

      boolean moveBackUntilBaseIsInsideStoneAndShrinkRadiusIfNecessary(
         WorldGenLevel arg0_mb88457d557fc992b, LargeDripstoneFeature.WindOffsetter arg1_mb88457d557fc992b
      ) {
         while (this.radius > 1) {
            BlockPos.MutableBlockPos local3_1_mb88457d557fc992b = this.root.mutable();
            int local4_2_mb88457d557fc992b = Math.min(10, this.getHeight());

            for (int local5_3_mb88457d557fc992b = 0; local5_3_mb88457d557fc992b < local4_2_mb88457d557fc992b; local5_3_mb88457d557fc992b++) {
               if (arg0_mb88457d557fc992b.getBlockState(local3_1_mb88457d557fc992b).is(Blocks.LAVA)) {
                  return false;
               }

               if (DripstoneUtils.isCircleMostlyEmbeddedInStone(arg0_mb88457d557fc992b, arg1_mb88457d557fc992b.offset(local3_1_mb88457d557fc992b), this.radius)
                  )
                {
                  this.root = local3_1_mb88457d557fc992b;
                  return true;
               }

               local3_1_mb88457d557fc992b.move(this.pointingUp ? Direction.DOWN : Direction.UP);
            }

            this.radius /= 2;
         }

         return false;
      }

      private int getHeightAtRadius(float arg0_mc2099c4dcb7a8430) {
         return (int)DripstoneUtils.getDripstoneHeight(arg0_mc2099c4dcb7a8430, this.radius, this.scale, this.bluntness);
      }

      private int getMinY() {
         return this.pointingUp ? this.root.getY() : this.root.getY() - this.getHeight();
      }

      boolean isSuitableForWind(LargeDripstoneConfiguration arg0_md868ae4e96f2daf1) {
         return this.radius >= arg0_md868ae4e96f2daf1.minRadiusForWind && this.bluntness >= arg0_md868ae4e96f2daf1.minBluntnessForWind;
      }

      private int getMaxY() {
         return !this.pointingUp ? this.root.getY() : this.root.getY() + this.getHeight();
      }

      LargeDripstone(
         BlockPos arg0_mcaf18c01ef758c64,
         boolean arg1_mcaf18c01ef758c64,
         int arg2_mcaf18c01ef758c64,
         double arg3_mcaf18c01ef758c64,
         double arg4_mcaf18c01ef758c64
      ) {
         this.root = arg0_mcaf18c01ef758c64;
         this.pointingUp = arg1_mcaf18c01ef758c64;
         this.radius = arg2_mcaf18c01ef758c64;
         this.bluntness = arg3_mcaf18c01ef758c64;
         this.scale = arg4_mcaf18c01ef758c64;
      }

      void placeBlocks(WorldGenLevel arg0_me9cbfe0dbc4d65be, RandomSource arg1_me9cbfe0dbc4d65be, LargeDripstoneFeature.WindOffsetter arg2_me9cbfe0dbc4d65be) {
         for (int local4_1_me9cbfe0dbc4d65be = -this.radius; local4_1_me9cbfe0dbc4d65be <= this.radius; local4_1_me9cbfe0dbc4d65be++) {
            for (int local5_2_me9cbfe0dbc4d65be = -this.radius; local5_2_me9cbfe0dbc4d65be <= this.radius; local5_2_me9cbfe0dbc4d65be++) {
               float local6_3_me9cbfe0dbc4d65be = Mth.sqrt(
                  local4_1_me9cbfe0dbc4d65be * local4_1_me9cbfe0dbc4d65be + local5_2_me9cbfe0dbc4d65be * local5_2_me9cbfe0dbc4d65be
               );
               if (!(local6_3_me9cbfe0dbc4d65be > this.radius)) {
                  int local7_4_me9cbfe0dbc4d65be = this.getHeightAtRadius(local6_3_me9cbfe0dbc4d65be);
                  if (local7_4_me9cbfe0dbc4d65be > 0) {
                     if (arg1_me9cbfe0dbc4d65be.nextFloat() < 0.2) {
                        local7_4_me9cbfe0dbc4d65be = (int)(local7_4_me9cbfe0dbc4d65be * Mth.randomBetween(arg1_me9cbfe0dbc4d65be, 0.8F, 1.0F));
                     }

                     BlockPos.MutableBlockPos local8_6_me9cbfe0dbc4d65be = this.root
                        .offset(local4_1_me9cbfe0dbc4d65be, 0, local5_2_me9cbfe0dbc4d65be)
                        .mutable();
                     boolean local9_7_me9cbfe0dbc4d65be = false;
                     int local10_10_me9cbfe0dbc4d65be = this.pointingUp
                        ? arg0_me9cbfe0dbc4d65be.getHeight(
                           Heightmap.Types.WORLD_SURFACE_WG, local8_6_me9cbfe0dbc4d65be.getX(), local8_6_me9cbfe0dbc4d65be.getZ()
                        )
                        : Integer.MAX_VALUE;

                     for (int local11_11_me9cbfe0dbc4d65be = 0;
                        local11_11_me9cbfe0dbc4d65be < local7_4_me9cbfe0dbc4d65be && local8_6_me9cbfe0dbc4d65be.getY() < local10_10_me9cbfe0dbc4d65be;
                        local11_11_me9cbfe0dbc4d65be++
                     ) {
                        BlockPos local12_12_me9cbfe0dbc4d65be = arg2_me9cbfe0dbc4d65be.offset(local8_6_me9cbfe0dbc4d65be);
                        if (DripstoneUtils.isEmptyOrWaterOrLava(arg0_me9cbfe0dbc4d65be, local12_12_me9cbfe0dbc4d65be)) {
                           local9_7_me9cbfe0dbc4d65be = true;
                           Block local13_13_me9cbfe0dbc4d65be = Blocks.DRIPSTONE_BLOCK;
                           arg0_me9cbfe0dbc4d65be.setBlock(local12_12_me9cbfe0dbc4d65be, local13_13_me9cbfe0dbc4d65be.defaultBlockState(), 2);
                        } else if (local9_7_me9cbfe0dbc4d65be
                           && arg0_me9cbfe0dbc4d65be.getBlockState(local12_12_me9cbfe0dbc4d65be).is(BlockTags.BASE_STONE_OVERWORLD)) {
                           break;
                        }

                        local8_6_me9cbfe0dbc4d65be.move(this.pointingUp ? Direction.UP : Direction.DOWN);
                     }
                  }
               }
            }
         }
      }

      private int getHeight() {
         return this.getHeightAtRadius(0.0F);
      }
   }

   static final class WindOffsetter {
      private final int originY;
      @Nullable
      private final Vec3 windSpeed;

      BlockPos offset(BlockPos arg0_m380badb484b8fd6a) {
         if (this.windSpeed == null) {
            return arg0_m380badb484b8fd6a;
         }

         int local2_2_m380badb484b8fd6a = this.originY - arg0_m380badb484b8fd6a.getY();
         Vec3 local3_3_m380badb484b8fd6a = this.windSpeed.scale(local2_2_m380badb484b8fd6a);
         return arg0_m380badb484b8fd6a.offset(Mth.floor(local3_3_m380badb484b8fd6a.x), 0, Mth.floor(local3_3_m380badb484b8fd6a.z));
      }

      static LargeDripstoneFeature.WindOffsetter noWind() {
         return new LargeDripstoneFeature.WindOffsetter();
      }

      WindOffsetter(int arg0_m5472f177f110df20, RandomSource arg1_m5472f177f110df20, FloatProvider arg2_m5472f177f110df20) {
         this.originY = arg0_m5472f177f110df20;
         float local4_1_m5472f177f110df20 = arg2_m5472f177f110df20.sample(arg1_m5472f177f110df20);
         float local5_2_m5472f177f110df20 = Mth.randomBetween(arg1_m5472f177f110df20, 0.0F, (float) Math.PI);
         this.windSpeed = new Vec3(
            Mth.cos(local5_2_m5472f177f110df20) * local4_1_m5472f177f110df20, 0.0, Mth.sin(local5_2_m5472f177f110df20) * local4_1_m5472f177f110df20
         );
      }

      private WindOffsetter() {
         this.originY = 0;
         this.windSpeed = null;
      }
   }
}
