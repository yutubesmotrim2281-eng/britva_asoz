package net.minecraft.util;

import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class ParticleUtils {
   public static void spawnParticleInBlock(
      LevelAccessor arg0_mba4fdd5cdaf0b5b1, BlockPos arg1_mba4fdd5cdaf0b5b1, int arg2_mba4fdd5cdaf0b5b1, ParticleOptions arg3_mba4fdd5cdaf0b5b1
   ) {
      double local4_1_mba4fdd5cdaf0b5b1 = 0.5;
      BlockState local6_2_mba4fdd5cdaf0b5b1 = arg0_mba4fdd5cdaf0b5b1.getBlockState(arg1_mba4fdd5cdaf0b5b1);
      double local7_5_mba4fdd5cdaf0b5b1 = local6_2_mba4fdd5cdaf0b5b1.isAir()
         ? 1.0
         : local6_2_mba4fdd5cdaf0b5b1.getShape(arg0_mba4fdd5cdaf0b5b1, arg1_mba4fdd5cdaf0b5b1).max(Direction.Axis.Y);
      spawnParticles(arg0_mba4fdd5cdaf0b5b1, arg1_mba4fdd5cdaf0b5b1, arg2_mba4fdd5cdaf0b5b1, 0.5, local7_5_mba4fdd5cdaf0b5b1, true, arg3_mba4fdd5cdaf0b5b1);
   }

   private static Vec3 getRandomSpeedRanges(RandomSource arg0_mbbf6bf1c215882b5) {
      return new Vec3(
         Mth.nextDouble(arg0_mbbf6bf1c215882b5, -0.5, 0.5),
         Mth.nextDouble(arg0_mbbf6bf1c215882b5, -0.5, 0.5),
         Mth.nextDouble(arg0_mbbf6bf1c215882b5, -0.5, 0.5)
      );
   }

   public static void spawnSmashAttackParticles(LevelAccessor arg0_m6c1f5ade5f2b2f2d, BlockPos arg1_m6c1f5ade5f2b2f2d, int arg2_m6c1f5ade5f2b2f2d) {
      Vec3 local3_1_m6c1f5ade5f2b2f2d = arg1_m6c1f5ade5f2b2f2d.getCenter().add(0.0, 0.5, 0.0);
      BlockParticleOption local4_2_m6c1f5ade5f2b2f2d = new BlockParticleOption(
         ParticleTypes.DUST_PILLAR, arg0_m6c1f5ade5f2b2f2d.getBlockState(arg1_m6c1f5ade5f2b2f2d)
      );

      for (int local5_3_m6c1f5ade5f2b2f2d = 0; local5_3_m6c1f5ade5f2b2f2d < arg2_m6c1f5ade5f2b2f2d / 3.0F; local5_3_m6c1f5ade5f2b2f2d++) {
         double local6_4_m6c1f5ade5f2b2f2d = local3_1_m6c1f5ade5f2b2f2d.x + arg0_m6c1f5ade5f2b2f2d.getRandom().nextGaussian() / 2.0;
         double local8_5_m6c1f5ade5f2b2f2d = local3_1_m6c1f5ade5f2b2f2d.y;
         double local10_6_m6c1f5ade5f2b2f2d = local3_1_m6c1f5ade5f2b2f2d.z + arg0_m6c1f5ade5f2b2f2d.getRandom().nextGaussian() / 2.0;
         double local12_7_m6c1f5ade5f2b2f2d = arg0_m6c1f5ade5f2b2f2d.getRandom().nextGaussian() * 0.2F;
         double local14_8_m6c1f5ade5f2b2f2d = arg0_m6c1f5ade5f2b2f2d.getRandom().nextGaussian() * 0.2F;
         double local16_9_m6c1f5ade5f2b2f2d = arg0_m6c1f5ade5f2b2f2d.getRandom().nextGaussian() * 0.2F;
         arg0_m6c1f5ade5f2b2f2d.addParticle(
            local4_2_m6c1f5ade5f2b2f2d,
            local6_4_m6c1f5ade5f2b2f2d,
            local8_5_m6c1f5ade5f2b2f2d,
            local10_6_m6c1f5ade5f2b2f2d,
            local12_7_m6c1f5ade5f2b2f2d,
            local14_8_m6c1f5ade5f2b2f2d,
            local16_9_m6c1f5ade5f2b2f2d
         );
      }

      for (int local5_12_m6c1f5ade5f2b2f2d = 0; local5_12_m6c1f5ade5f2b2f2d < arg2_m6c1f5ade5f2b2f2d / 1.5F; local5_12_m6c1f5ade5f2b2f2d++) {
         double local6_13_m6c1f5ade5f2b2f2d = local3_1_m6c1f5ade5f2b2f2d.x
            + 3.5 * Math.cos(local5_12_m6c1f5ade5f2b2f2d)
            + arg0_m6c1f5ade5f2b2f2d.getRandom().nextGaussian() / 2.0;
         double local8_14_m6c1f5ade5f2b2f2d = local3_1_m6c1f5ade5f2b2f2d.y;
         double local10_15_m6c1f5ade5f2b2f2d = local3_1_m6c1f5ade5f2b2f2d.z
            + 3.5 * Math.sin(local5_12_m6c1f5ade5f2b2f2d)
            + arg0_m6c1f5ade5f2b2f2d.getRandom().nextGaussian() / 2.0;
         double local12_16_m6c1f5ade5f2b2f2d = arg0_m6c1f5ade5f2b2f2d.getRandom().nextGaussian() * 0.05F;
         double local14_17_m6c1f5ade5f2b2f2d = arg0_m6c1f5ade5f2b2f2d.getRandom().nextGaussian() * 0.05F;
         double local16_18_m6c1f5ade5f2b2f2d = arg0_m6c1f5ade5f2b2f2d.getRandom().nextGaussian() * 0.05F;
         arg0_m6c1f5ade5f2b2f2d.addParticle(
            local4_2_m6c1f5ade5f2b2f2d,
            local6_13_m6c1f5ade5f2b2f2d,
            local8_14_m6c1f5ade5f2b2f2d,
            local10_15_m6c1f5ade5f2b2f2d,
            local12_16_m6c1f5ade5f2b2f2d,
            local14_17_m6c1f5ade5f2b2f2d,
            local16_18_m6c1f5ade5f2b2f2d
         );
      }
   }

   public static void spawnParticleBelow(
      Level arg0_m51d7ed09dc2a1b21, BlockPos arg1_m51d7ed09dc2a1b21, RandomSource arg2_m51d7ed09dc2a1b21, ParticleOptions arg3_m51d7ed09dc2a1b21
   ) {
      double local4_1_m51d7ed09dc2a1b21 = arg1_m51d7ed09dc2a1b21.getX() + arg2_m51d7ed09dc2a1b21.nextDouble();
      double local6_2_m51d7ed09dc2a1b21 = arg1_m51d7ed09dc2a1b21.getY() - 0.05;
      double local8_3_m51d7ed09dc2a1b21 = arg1_m51d7ed09dc2a1b21.getZ() + arg2_m51d7ed09dc2a1b21.nextDouble();
      arg0_m51d7ed09dc2a1b21.addParticle(
         arg3_m51d7ed09dc2a1b21, local4_1_m51d7ed09dc2a1b21, local6_2_m51d7ed09dc2a1b21, local8_3_m51d7ed09dc2a1b21, 0.0, 0.0, 0.0
      );
   }

   public static void spawnParticles(
      LevelAccessor arg0_m20983afccc7a2c92,
      BlockPos arg1_m20983afccc7a2c92,
      int arg2_m20983afccc7a2c92,
      double arg3_m20983afccc7a2c92,
      double arg4_m20983afccc7a2c92,
      boolean arg5_m20983afccc7a2c92,
      ParticleOptions arg6_m20983afccc7a2c92
   ) {
      RandomSource local9_1_m20983afccc7a2c92 = arg0_m20983afccc7a2c92.getRandom();

      for (int local10_2_m20983afccc7a2c92 = 0; local10_2_m20983afccc7a2c92 < arg2_m20983afccc7a2c92; local10_2_m20983afccc7a2c92++) {
         double local11_3_m20983afccc7a2c92 = local9_1_m20983afccc7a2c92.nextGaussian() * 0.02;
         double local13_4_m20983afccc7a2c92 = local9_1_m20983afccc7a2c92.nextGaussian() * 0.02;
         double local15_5_m20983afccc7a2c92 = local9_1_m20983afccc7a2c92.nextGaussian() * 0.02;
         double local17_6_m20983afccc7a2c92 = 0.5 - arg3_m20983afccc7a2c92;
         double local19_7_m20983afccc7a2c92 = arg1_m20983afccc7a2c92.getX()
            + local17_6_m20983afccc7a2c92
            + local9_1_m20983afccc7a2c92.nextDouble() * arg3_m20983afccc7a2c92 * 2.0;
         double local21_8_m20983afccc7a2c92 = arg1_m20983afccc7a2c92.getY() + local9_1_m20983afccc7a2c92.nextDouble() * arg4_m20983afccc7a2c92;
         double local23_9_m20983afccc7a2c92 = arg1_m20983afccc7a2c92.getZ()
            + local17_6_m20983afccc7a2c92
            + local9_1_m20983afccc7a2c92.nextDouble() * arg3_m20983afccc7a2c92 * 2.0;
         if (arg5_m20983afccc7a2c92
            || !arg0_m20983afccc7a2c92.getBlockState(
                  BlockPos.containing(local19_7_m20983afccc7a2c92, local21_8_m20983afccc7a2c92, local23_9_m20983afccc7a2c92).below()
               )
               .isAir()) {
            arg0_m20983afccc7a2c92.addParticle(
               arg6_m20983afccc7a2c92,
               local19_7_m20983afccc7a2c92,
               local21_8_m20983afccc7a2c92,
               local23_9_m20983afccc7a2c92,
               local11_3_m20983afccc7a2c92,
               local13_4_m20983afccc7a2c92,
               local15_5_m20983afccc7a2c92
            );
         }
      }
   }

   public static void spawnParticlesAlongAxis(
      Direction.Axis arg0_m5790cc4d6cc214ea,
      Level arg1_m5790cc4d6cc214ea,
      BlockPos arg2_m5790cc4d6cc214ea,
      double arg3_m5790cc4d6cc214ea,
      ParticleOptions arg4_m5790cc4d6cc214ea,
      UniformInt arg5_m5790cc4d6cc214ea
   ) {
      Vec3 local7_1_m5790cc4d6cc214ea = Vec3.atCenterOf(arg2_m5790cc4d6cc214ea);
      boolean local8_4_m5790cc4d6cc214ea = arg0_m5790cc4d6cc214ea == Direction.Axis.X;
      boolean local9_7_m5790cc4d6cc214ea = arg0_m5790cc4d6cc214ea == Direction.Axis.Y;
      boolean local10_10_m5790cc4d6cc214ea = arg0_m5790cc4d6cc214ea == Direction.Axis.Z;
      int local11_11_m5790cc4d6cc214ea = arg5_m5790cc4d6cc214ea.sample(arg1_m5790cc4d6cc214ea.random);

      for (int local12_12_m5790cc4d6cc214ea = 0; local12_12_m5790cc4d6cc214ea < local11_11_m5790cc4d6cc214ea; local12_12_m5790cc4d6cc214ea++) {
         double local13_15_m5790cc4d6cc214ea = local7_1_m5790cc4d6cc214ea.x
            + Mth.nextDouble(arg1_m5790cc4d6cc214ea.random, -1.0, 1.0) * (local8_4_m5790cc4d6cc214ea ? 0.5 : arg3_m5790cc4d6cc214ea);
         double local15_18_m5790cc4d6cc214ea = local7_1_m5790cc4d6cc214ea.y
            + Mth.nextDouble(arg1_m5790cc4d6cc214ea.random, -1.0, 1.0) * (local9_7_m5790cc4d6cc214ea ? 0.5 : arg3_m5790cc4d6cc214ea);
         double local17_21_m5790cc4d6cc214ea = local7_1_m5790cc4d6cc214ea.z
            + Mth.nextDouble(arg1_m5790cc4d6cc214ea.random, -1.0, 1.0) * (local10_10_m5790cc4d6cc214ea ? 0.5 : arg3_m5790cc4d6cc214ea);
         double local19_24_m5790cc4d6cc214ea = local8_4_m5790cc4d6cc214ea ? Mth.nextDouble(arg1_m5790cc4d6cc214ea.random, -1.0, 1.0) : 0.0;
         double local21_27_m5790cc4d6cc214ea = local9_7_m5790cc4d6cc214ea ? Mth.nextDouble(arg1_m5790cc4d6cc214ea.random, -1.0, 1.0) : 0.0;
         double local23_30_m5790cc4d6cc214ea = local10_10_m5790cc4d6cc214ea ? Mth.nextDouble(arg1_m5790cc4d6cc214ea.random, -1.0, 1.0) : 0.0;
         arg1_m5790cc4d6cc214ea.addParticle(
            arg4_m5790cc4d6cc214ea,
            local13_15_m5790cc4d6cc214ea,
            local15_18_m5790cc4d6cc214ea,
            local17_21_m5790cc4d6cc214ea,
            local19_24_m5790cc4d6cc214ea,
            local21_27_m5790cc4d6cc214ea,
            local23_30_m5790cc4d6cc214ea
         );
      }
   }

   public static void spawnParticleOnFace(
      Level arg0_m5299f3c7a10d46ae,
      BlockPos arg1_m5299f3c7a10d46ae,
      Direction arg2_m5299f3c7a10d46ae,
      ParticleOptions arg3_m5299f3c7a10d46ae,
      Vec3 arg4_m5299f3c7a10d46ae,
      double arg5_m5299f3c7a10d46ae
   ) {
      Vec3 local7_1_m5299f3c7a10d46ae = Vec3.atCenterOf(arg1_m5299f3c7a10d46ae);
      int local8_2_m5299f3c7a10d46ae = arg2_m5299f3c7a10d46ae.getStepX();
      int local9_3_m5299f3c7a10d46ae = arg2_m5299f3c7a10d46ae.getStepY();
      int local10_4_m5299f3c7a10d46ae = arg2_m5299f3c7a10d46ae.getStepZ();
      double local11_7_m5299f3c7a10d46ae = local7_1_m5299f3c7a10d46ae.x
         + (local8_2_m5299f3c7a10d46ae == 0 ? Mth.nextDouble(arg0_m5299f3c7a10d46ae.random, -0.5, 0.5) : local8_2_m5299f3c7a10d46ae * arg5_m5299f3c7a10d46ae);
      double local13_10_m5299f3c7a10d46ae = local7_1_m5299f3c7a10d46ae.y
         + (local9_3_m5299f3c7a10d46ae == 0 ? Mth.nextDouble(arg0_m5299f3c7a10d46ae.random, -0.5, 0.5) : local9_3_m5299f3c7a10d46ae * arg5_m5299f3c7a10d46ae);
      double local15_13_m5299f3c7a10d46ae = local7_1_m5299f3c7a10d46ae.z
         + (local10_4_m5299f3c7a10d46ae == 0 ? Mth.nextDouble(arg0_m5299f3c7a10d46ae.random, -0.5, 0.5) : local10_4_m5299f3c7a10d46ae * arg5_m5299f3c7a10d46ae);
      double local17_16_m5299f3c7a10d46ae = local8_2_m5299f3c7a10d46ae == 0 ? arg4_m5299f3c7a10d46ae.x() : 0.0;
      double local19_19_m5299f3c7a10d46ae = local9_3_m5299f3c7a10d46ae == 0 ? arg4_m5299f3c7a10d46ae.y() : 0.0;
      double local21_22_m5299f3c7a10d46ae = local10_4_m5299f3c7a10d46ae == 0 ? arg4_m5299f3c7a10d46ae.z() : 0.0;
      arg0_m5299f3c7a10d46ae.addParticle(
         arg3_m5299f3c7a10d46ae,
         local11_7_m5299f3c7a10d46ae,
         local13_10_m5299f3c7a10d46ae,
         local15_13_m5299f3c7a10d46ae,
         local17_16_m5299f3c7a10d46ae,
         local19_19_m5299f3c7a10d46ae,
         local21_22_m5299f3c7a10d46ae
      );
   }

   public static void spawnParticlesOnBlockFace(
      Level arg0_m58c372ff1f522695,
      BlockPos arg1_m58c372ff1f522695,
      ParticleOptions arg2_m58c372ff1f522695,
      IntProvider arg3_m58c372ff1f522695,
      Direction arg4_m58c372ff1f522695,
      Supplier<Vec3> arg5_m58c372ff1f522695,
      double arg6_m58c372ff1f522695
   ) {
      int local8_1_m58c372ff1f522695 = arg3_m58c372ff1f522695.sample(arg0_m58c372ff1f522695.random);

      for (int local9_2_m58c372ff1f522695 = 0; local9_2_m58c372ff1f522695 < local8_1_m58c372ff1f522695; local9_2_m58c372ff1f522695++) {
         spawnParticleOnFace(
            arg0_m58c372ff1f522695,
            arg1_m58c372ff1f522695,
            arg4_m58c372ff1f522695,
            arg2_m58c372ff1f522695,
            arg5_m58c372ff1f522695.get(),
            arg6_m58c372ff1f522695
         );
      }
   }

   public static void spawnParticlesOnBlockFaces(
      Level arg0_m78d85caadde4116e, BlockPos arg1_m78d85caadde4116e, ParticleOptions arg2_m78d85caadde4116e, IntProvider arg3_m78d85caadde4116e
   ) {
      for (Direction local7_2_m78d85caadde4116e : Direction.values()) {
         spawnParticlesOnBlockFace(
            arg0_m78d85caadde4116e,
            arg1_m78d85caadde4116e,
            arg2_m78d85caadde4116e,
            arg3_m78d85caadde4116e,
            local7_2_m78d85caadde4116e,
            () -> getRandomSpeedRanges(arg0_m78d85caadde4116e.random),
            0.55
         );
      }
   }
}
