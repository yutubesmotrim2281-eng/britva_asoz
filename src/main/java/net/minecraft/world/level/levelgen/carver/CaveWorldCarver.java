package net.minecraft.world.level.levelgen.carver;

import com.mojang.serialization.Codec;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.SectionPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.chunk.CarvingMask;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Aquifer;

public class CaveWorldCarver extends WorldCarver<CaveCarverConfiguration> {
   public boolean isStartChunk(CaveCarverConfiguration arg0_m0103b4db1db3e53b, RandomSource arg1_m0103b4db1db3e53b) {
      return arg1_m0103b4db1db3e53b.nextFloat() <= arg0_m0103b4db1db3e53b.probability;
   }

   private static boolean shouldSkip(double arg0_ma62c3fa6a08c8b05, double arg1_ma62c3fa6a08c8b05, double arg2_ma62c3fa6a08c8b05, double arg3_ma62c3fa6a08c8b05) {
      return arg1_ma62c3fa6a08c8b05 <= arg3_ma62c3fa6a08c8b05
         ? true
         : arg0_ma62c3fa6a08c8b05 * arg0_ma62c3fa6a08c8b05 + arg1_ma62c3fa6a08c8b05 * arg1_ma62c3fa6a08c8b05 + arg2_ma62c3fa6a08c8b05 * arg2_ma62c3fa6a08c8b05
            >= 1.0;
   }

   protected double getYScale() {
      return 1.0;
   }

   protected float getThickness(RandomSource arg0_m51233b8fbd9c22ee) {
      float local2_1_m51233b8fbd9c22ee = arg0_m51233b8fbd9c22ee.nextFloat() * 2.0F + arg0_m51233b8fbd9c22ee.nextFloat();
      if (arg0_m51233b8fbd9c22ee.nextInt(10) == 0) {
         local2_1_m51233b8fbd9c22ee *= arg0_m51233b8fbd9c22ee.nextFloat() * arg0_m51233b8fbd9c22ee.nextFloat() * 3.0F + 1.0F;
      }

      return local2_1_m51233b8fbd9c22ee;
   }

   protected int getCaveBound() {
      return 15;
   }

   public boolean carve(
      CarvingContext arg0_mef21acb12c71f9a2,
      CaveCarverConfiguration arg1_mef21acb12c71f9a2,
      ChunkAccess arg2_mef21acb12c71f9a2,
      Function<BlockPos, Holder<Biome>> arg3_mef21acb12c71f9a2,
      RandomSource arg4_mef21acb12c71f9a2,
      Aquifer arg5_mef21acb12c71f9a2,
      ChunkPos arg6_mef21acb12c71f9a2,
      CarvingMask arg7_mef21acb12c71f9a2
   ) {
      int local9_1_mef21acb12c71f9a2 = SectionPos.sectionToBlockCoord(this.getRange() * 2 - 1);
      int local10_2_mef21acb12c71f9a2 = arg4_mef21acb12c71f9a2.nextInt(
         arg4_mef21acb12c71f9a2.nextInt(arg4_mef21acb12c71f9a2.nextInt(this.getCaveBound()) + 1) + 1
      );

      for (int local11_3_mef21acb12c71f9a2 = 0; local11_3_mef21acb12c71f9a2 < local10_2_mef21acb12c71f9a2; local11_3_mef21acb12c71f9a2++) {
         double local12_4_mef21acb12c71f9a2 = arg6_mef21acb12c71f9a2.getBlockX(arg4_mef21acb12c71f9a2.nextInt(16));
         double local14_5_mef21acb12c71f9a2 = arg1_mef21acb12c71f9a2.y.sample(arg4_mef21acb12c71f9a2, arg0_mef21acb12c71f9a2);
         double local16_6_mef21acb12c71f9a2 = arg6_mef21acb12c71f9a2.getBlockZ(arg4_mef21acb12c71f9a2.nextInt(16));
         double local18_7_mef21acb12c71f9a2 = arg1_mef21acb12c71f9a2.horizontalRadiusMultiplier.sample(arg4_mef21acb12c71f9a2);
         double local20_8_mef21acb12c71f9a2 = arg1_mef21acb12c71f9a2.verticalRadiusMultiplier.sample(arg4_mef21acb12c71f9a2);
         double local22_9_mef21acb12c71f9a2 = arg1_mef21acb12c71f9a2.floorLevel.sample(arg4_mef21acb12c71f9a2);
         WorldCarver.CarveSkipChecker local24_10_mef21acb12c71f9a2 = (arg1_m358488fadc8c90ba, arg2_m358488fadc8c90ba, arg3_m358488fadc8c90ba, arg4_m358488fadc8c90ba, arg5_m358488fadc8c90ba) -> shouldSkip(
            arg2_m358488fadc8c90ba, arg3_m358488fadc8c90ba, arg4_m358488fadc8c90ba, local22_9_mef21acb12c71f9a2
         );
         int local25_11_mef21acb12c71f9a2 = 1;
         if (arg4_mef21acb12c71f9a2.nextInt(4) == 0) {
            double local26_12_mef21acb12c71f9a2 = arg1_mef21acb12c71f9a2.yScale.sample(arg4_mef21acb12c71f9a2);
            float local28_13_mef21acb12c71f9a2 = 1.0F + arg4_mef21acb12c71f9a2.nextFloat() * 6.0F;
            this.createRoom(
               arg0_mef21acb12c71f9a2,
               arg1_mef21acb12c71f9a2,
               arg2_mef21acb12c71f9a2,
               arg3_mef21acb12c71f9a2,
               arg5_mef21acb12c71f9a2,
               local12_4_mef21acb12c71f9a2,
               local14_5_mef21acb12c71f9a2,
               local16_6_mef21acb12c71f9a2,
               local28_13_mef21acb12c71f9a2,
               local26_12_mef21acb12c71f9a2,
               arg7_mef21acb12c71f9a2,
               local24_10_mef21acb12c71f9a2
            );
            local25_11_mef21acb12c71f9a2 += arg4_mef21acb12c71f9a2.nextInt(4);
         }

         for (int local26_15_mef21acb12c71f9a2 = 0; local26_15_mef21acb12c71f9a2 < local25_11_mef21acb12c71f9a2; local26_15_mef21acb12c71f9a2++) {
            float local27_16_mef21acb12c71f9a2 = arg4_mef21acb12c71f9a2.nextFloat() * (float) (Math.PI * 2);
            float local28_17_mef21acb12c71f9a2 = (arg4_mef21acb12c71f9a2.nextFloat() - 0.5F) / 4.0F;
            float local29_18_mef21acb12c71f9a2 = this.getThickness(arg4_mef21acb12c71f9a2);
            int local30_19_mef21acb12c71f9a2 = local9_1_mef21acb12c71f9a2 - arg4_mef21acb12c71f9a2.nextInt(local9_1_mef21acb12c71f9a2 / 4);
            int local31_20_mef21acb12c71f9a2 = 0;
            this.createTunnel(
               arg0_mef21acb12c71f9a2,
               arg1_mef21acb12c71f9a2,
               arg2_mef21acb12c71f9a2,
               arg3_mef21acb12c71f9a2,
               arg4_mef21acb12c71f9a2.nextLong(),
               arg5_mef21acb12c71f9a2,
               local12_4_mef21acb12c71f9a2,
               local14_5_mef21acb12c71f9a2,
               local16_6_mef21acb12c71f9a2,
               local18_7_mef21acb12c71f9a2,
               local20_8_mef21acb12c71f9a2,
               local29_18_mef21acb12c71f9a2,
               local27_16_mef21acb12c71f9a2,
               local28_17_mef21acb12c71f9a2,
               0,
               local30_19_mef21acb12c71f9a2,
               this.getYScale(),
               arg7_mef21acb12c71f9a2,
               local24_10_mef21acb12c71f9a2
            );
         }
      }

      return true;
   }

   protected void createTunnel(
      CarvingContext arg0_m7012b32280ce2d2f,
      CaveCarverConfiguration arg1_m7012b32280ce2d2f,
      ChunkAccess arg2_m7012b32280ce2d2f,
      Function<BlockPos, Holder<Biome>> arg3_m7012b32280ce2d2f,
      long arg4_m7012b32280ce2d2f,
      Aquifer arg5_m7012b32280ce2d2f,
      double arg6_m7012b32280ce2d2f,
      double arg7_m7012b32280ce2d2f,
      double arg8_m7012b32280ce2d2f,
      double arg9_m7012b32280ce2d2f,
      double arg10_m7012b32280ce2d2f,
      float arg11_m7012b32280ce2d2f,
      float arg12_m7012b32280ce2d2f,
      float arg13_m7012b32280ce2d2f,
      int arg14_m7012b32280ce2d2f,
      int arg15_m7012b32280ce2d2f,
      double arg16_m7012b32280ce2d2f,
      CarvingMask arg17_m7012b32280ce2d2f,
      WorldCarver.CarveSkipChecker arg18_m7012b32280ce2d2f
   ) {
      RandomSource local27_1_m7012b32280ce2d2f = RandomSource.create(arg4_m7012b32280ce2d2f);
      int local28_2_m7012b32280ce2d2f = local27_1_m7012b32280ce2d2f.nextInt(arg15_m7012b32280ce2d2f / 2) + arg15_m7012b32280ce2d2f / 4;
      boolean local29_5_m7012b32280ce2d2f = local27_1_m7012b32280ce2d2f.nextInt(6) == 0;
      float local30_6_m7012b32280ce2d2f = 0.0F;
      float local31_7_m7012b32280ce2d2f = 0.0F;

      for (int local32_8_m7012b32280ce2d2f = arg14_m7012b32280ce2d2f; local32_8_m7012b32280ce2d2f < arg15_m7012b32280ce2d2f; local32_8_m7012b32280ce2d2f++) {
         double local33_9_m7012b32280ce2d2f = 1.5 + Mth.sin((float) Math.PI * local32_8_m7012b32280ce2d2f / arg15_m7012b32280ce2d2f) * arg11_m7012b32280ce2d2f;
         double local35_10_m7012b32280ce2d2f = local33_9_m7012b32280ce2d2f * arg16_m7012b32280ce2d2f;
         float local37_11_m7012b32280ce2d2f = Mth.cos(arg13_m7012b32280ce2d2f);
         arg6_m7012b32280ce2d2f += Mth.cos(arg12_m7012b32280ce2d2f) * local37_11_m7012b32280ce2d2f;
         arg7_m7012b32280ce2d2f += Mth.sin(arg13_m7012b32280ce2d2f);
         arg8_m7012b32280ce2d2f += Mth.sin(arg12_m7012b32280ce2d2f) * local37_11_m7012b32280ce2d2f;
         arg13_m7012b32280ce2d2f *= local29_5_m7012b32280ce2d2f ? 0.92F : 0.7F;
         arg13_m7012b32280ce2d2f += local31_7_m7012b32280ce2d2f * 0.1F;
         arg12_m7012b32280ce2d2f += local30_6_m7012b32280ce2d2f * 0.1F;
         local31_7_m7012b32280ce2d2f *= 0.9F;
         local30_6_m7012b32280ce2d2f *= 0.75F;
         local31_7_m7012b32280ce2d2f += (local27_1_m7012b32280ce2d2f.nextFloat() - local27_1_m7012b32280ce2d2f.nextFloat())
            * local27_1_m7012b32280ce2d2f.nextFloat()
            * 2.0F;
         local30_6_m7012b32280ce2d2f += (local27_1_m7012b32280ce2d2f.nextFloat() - local27_1_m7012b32280ce2d2f.nextFloat())
            * local27_1_m7012b32280ce2d2f.nextFloat()
            * 4.0F;
         if (local32_8_m7012b32280ce2d2f == local28_2_m7012b32280ce2d2f && arg11_m7012b32280ce2d2f > 1.0F) {
            this.createTunnel(
               arg0_m7012b32280ce2d2f,
               arg1_m7012b32280ce2d2f,
               arg2_m7012b32280ce2d2f,
               arg3_m7012b32280ce2d2f,
               local27_1_m7012b32280ce2d2f.nextLong(),
               arg5_m7012b32280ce2d2f,
               arg6_m7012b32280ce2d2f,
               arg7_m7012b32280ce2d2f,
               arg8_m7012b32280ce2d2f,
               arg9_m7012b32280ce2d2f,
               arg10_m7012b32280ce2d2f,
               local27_1_m7012b32280ce2d2f.nextFloat() * 0.5F + 0.5F,
               arg12_m7012b32280ce2d2f - (float) (Math.PI / 2),
               arg13_m7012b32280ce2d2f / 3.0F,
               local32_8_m7012b32280ce2d2f,
               arg15_m7012b32280ce2d2f,
               1.0,
               arg17_m7012b32280ce2d2f,
               arg18_m7012b32280ce2d2f
            );
            this.createTunnel(
               arg0_m7012b32280ce2d2f,
               arg1_m7012b32280ce2d2f,
               arg2_m7012b32280ce2d2f,
               arg3_m7012b32280ce2d2f,
               local27_1_m7012b32280ce2d2f.nextLong(),
               arg5_m7012b32280ce2d2f,
               arg6_m7012b32280ce2d2f,
               arg7_m7012b32280ce2d2f,
               arg8_m7012b32280ce2d2f,
               arg9_m7012b32280ce2d2f,
               arg10_m7012b32280ce2d2f,
               local27_1_m7012b32280ce2d2f.nextFloat() * 0.5F + 0.5F,
               arg12_m7012b32280ce2d2f + (float) (Math.PI / 2),
               arg13_m7012b32280ce2d2f / 3.0F,
               local32_8_m7012b32280ce2d2f,
               arg15_m7012b32280ce2d2f,
               1.0,
               arg17_m7012b32280ce2d2f,
               arg18_m7012b32280ce2d2f
            );
            return;
         }

         if (local27_1_m7012b32280ce2d2f.nextInt(4) != 0) {
            if (!canReach(
               arg2_m7012b32280ce2d2f.getPos(),
               arg6_m7012b32280ce2d2f,
               arg8_m7012b32280ce2d2f,
               local32_8_m7012b32280ce2d2f,
               arg15_m7012b32280ce2d2f,
               arg11_m7012b32280ce2d2f
            )) {
               return;
            }

            this.carveEllipsoid(
               arg0_m7012b32280ce2d2f,
               arg1_m7012b32280ce2d2f,
               arg2_m7012b32280ce2d2f,
               arg3_m7012b32280ce2d2f,
               arg5_m7012b32280ce2d2f,
               arg6_m7012b32280ce2d2f,
               arg7_m7012b32280ce2d2f,
               arg8_m7012b32280ce2d2f,
               local33_9_m7012b32280ce2d2f * arg9_m7012b32280ce2d2f,
               local35_10_m7012b32280ce2d2f * arg10_m7012b32280ce2d2f,
               arg17_m7012b32280ce2d2f,
               arg18_m7012b32280ce2d2f
            );
         }
      }
   }

   protected void createRoom(
      CarvingContext arg0_mdcd30c3fae1e528a,
      CaveCarverConfiguration arg1_mdcd30c3fae1e528a,
      ChunkAccess arg2_mdcd30c3fae1e528a,
      Function<BlockPos, Holder<Biome>> arg3_mdcd30c3fae1e528a,
      Aquifer arg4_mdcd30c3fae1e528a,
      double arg5_mdcd30c3fae1e528a,
      double arg6_mdcd30c3fae1e528a,
      double arg7_mdcd30c3fae1e528a,
      float arg8_mdcd30c3fae1e528a,
      double arg9_mdcd30c3fae1e528a,
      CarvingMask arg10_mdcd30c3fae1e528a,
      WorldCarver.CarveSkipChecker arg11_mdcd30c3fae1e528a
   ) {
      double local17_1_mdcd30c3fae1e528a = 1.5 + Mth.sin((float) (Math.PI / 2)) * arg8_mdcd30c3fae1e528a;
      double local19_2_mdcd30c3fae1e528a = local17_1_mdcd30c3fae1e528a * arg9_mdcd30c3fae1e528a;
      this.carveEllipsoid(
         arg0_mdcd30c3fae1e528a,
         arg1_mdcd30c3fae1e528a,
         arg2_mdcd30c3fae1e528a,
         arg3_mdcd30c3fae1e528a,
         arg4_mdcd30c3fae1e528a,
         arg5_mdcd30c3fae1e528a + 1.0,
         arg6_mdcd30c3fae1e528a,
         arg7_mdcd30c3fae1e528a,
         local17_1_mdcd30c3fae1e528a,
         local19_2_mdcd30c3fae1e528a,
         arg10_mdcd30c3fae1e528a,
         arg11_mdcd30c3fae1e528a
      );
   }

   public CaveWorldCarver(Codec<CaveCarverConfiguration> arg0_mdfc09a9b44c6a412) {
      super(arg0_mdfc09a9b44c6a412);
   }
}
