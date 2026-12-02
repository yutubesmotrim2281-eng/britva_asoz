package net.minecraft.world.level.biome;

import com.google.common.hash.Hashing;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.util.LinearCongruentialGenerator;
import net.minecraft.util.Mth;

public class BiomeManager {
   public static final int CHUNK_CENTER_QUART = QuartPos.fromBlock(8);
   private static final int ZOOM_BITS = 2;
   private static final int ZOOM = 4;
   private static final int ZOOM_MASK = 3;
   private final BiomeManager.NoiseBiomeSource noiseBiomeSource;
   private final long biomeZoomSeed;

   private static double getFiddledDistance(
      long arg0_m25e4c85d84fdd7e8,
      int arg1_m25e4c85d84fdd7e8,
      int arg2_m25e4c85d84fdd7e8,
      int arg3_m25e4c85d84fdd7e8,
      double arg4_m25e4c85d84fdd7e8,
      double arg5_m25e4c85d84fdd7e8,
      double arg6_m25e4c85d84fdd7e8
   ) {
      long local11_1_m25e4c85d84fdd7e8 = LinearCongruentialGenerator.next(arg0_m25e4c85d84fdd7e8, arg1_m25e4c85d84fdd7e8);
      local11_1_m25e4c85d84fdd7e8 = LinearCongruentialGenerator.next(local11_1_m25e4c85d84fdd7e8, arg2_m25e4c85d84fdd7e8);
      local11_1_m25e4c85d84fdd7e8 = LinearCongruentialGenerator.next(local11_1_m25e4c85d84fdd7e8, arg3_m25e4c85d84fdd7e8);
      local11_1_m25e4c85d84fdd7e8 = LinearCongruentialGenerator.next(local11_1_m25e4c85d84fdd7e8, arg1_m25e4c85d84fdd7e8);
      local11_1_m25e4c85d84fdd7e8 = LinearCongruentialGenerator.next(local11_1_m25e4c85d84fdd7e8, arg2_m25e4c85d84fdd7e8);
      local11_1_m25e4c85d84fdd7e8 = LinearCongruentialGenerator.next(local11_1_m25e4c85d84fdd7e8, arg3_m25e4c85d84fdd7e8);
      double local13_2_m25e4c85d84fdd7e8 = getFiddle(local11_1_m25e4c85d84fdd7e8);
      local11_1_m25e4c85d84fdd7e8 = LinearCongruentialGenerator.next(local11_1_m25e4c85d84fdd7e8, arg0_m25e4c85d84fdd7e8);
      double local15_3_m25e4c85d84fdd7e8 = getFiddle(local11_1_m25e4c85d84fdd7e8);
      local11_1_m25e4c85d84fdd7e8 = LinearCongruentialGenerator.next(local11_1_m25e4c85d84fdd7e8, arg0_m25e4c85d84fdd7e8);
      double local17_4_m25e4c85d84fdd7e8 = getFiddle(local11_1_m25e4c85d84fdd7e8);
      return Mth.square(arg6_m25e4c85d84fdd7e8 + local17_4_m25e4c85d84fdd7e8)
         + Mth.square(arg5_m25e4c85d84fdd7e8 + local15_3_m25e4c85d84fdd7e8)
         + Mth.square(arg4_m25e4c85d84fdd7e8 + local13_2_m25e4c85d84fdd7e8);
   }

   public BiomeManager withDifferentSource(BiomeManager.NoiseBiomeSource arg0_m32d36d8f5f99d997) {
      return new BiomeManager(arg0_m32d36d8f5f99d997, this.biomeZoomSeed);
   }

   public Holder<Biome> getNoiseBiomeAtQuart(int arg0_m48966fa21836caea, int arg1_m48966fa21836caea, int arg2_m48966fa21836caea) {
      return this.noiseBiomeSource.getNoiseBiome(arg0_m48966fa21836caea, arg1_m48966fa21836caea, arg2_m48966fa21836caea);
   }

   public Holder<Biome> getNoiseBiomeAtPosition(double arg0_m91e83f481e218744, double arg1_m91e83f481e218744, double arg2_m91e83f481e218744) {
      int local7_1_m91e83f481e218744 = QuartPos.fromBlock(Mth.floor(arg0_m91e83f481e218744));
      int local8_2_m91e83f481e218744 = QuartPos.fromBlock(Mth.floor(arg1_m91e83f481e218744));
      int local9_3_m91e83f481e218744 = QuartPos.fromBlock(Mth.floor(arg2_m91e83f481e218744));
      return this.getNoiseBiomeAtQuart(local7_1_m91e83f481e218744, local8_2_m91e83f481e218744, local9_3_m91e83f481e218744);
   }

   private static double getFiddle(long arg0_mc47a870abe9d6e6b) {
      double local2_1_mc47a870abe9d6e6b = Math.floorMod(arg0_mc47a870abe9d6e6b >> 24, 1024) / 1024.0;
      return (local2_1_mc47a870abe9d6e6b - 0.5) * 0.9;
   }

   public BiomeManager(BiomeManager.NoiseBiomeSource arg0_m8001d2303cc3c53b, long arg1_m8001d2303cc3c53b) {
      this.noiseBiomeSource = arg0_m8001d2303cc3c53b;
      this.biomeZoomSeed = arg1_m8001d2303cc3c53b;
   }

   public static long obfuscateSeed(long arg0_m44ed8df92ef65a3a) {
      return Hashing.sha256().hashLong(arg0_m44ed8df92ef65a3a).asLong();
   }

   public Holder<Biome> getBiome(BlockPos arg0_mf4601e8f887d908e) {
      int local2_1_mf4601e8f887d908e = arg0_mf4601e8f887d908e.getX() - 2;
      int local3_2_mf4601e8f887d908e = arg0_mf4601e8f887d908e.getY() - 2;
      int local4_3_mf4601e8f887d908e = arg0_mf4601e8f887d908e.getZ() - 2;
      int local5_4_mf4601e8f887d908e = local2_1_mf4601e8f887d908e >> 2;
      int local6_5_mf4601e8f887d908e = local3_2_mf4601e8f887d908e >> 2;
      int local7_6_mf4601e8f887d908e = local4_3_mf4601e8f887d908e >> 2;
      double local8_7_mf4601e8f887d908e = (local2_1_mf4601e8f887d908e & 3) / 4.0;
      double local10_8_mf4601e8f887d908e = (local3_2_mf4601e8f887d908e & 3) / 4.0;
      double local12_9_mf4601e8f887d908e = (local4_3_mf4601e8f887d908e & 3) / 4.0;
      int local14_10_mf4601e8f887d908e = 0;
      double local15_11_mf4601e8f887d908e = Double.POSITIVE_INFINITY;

      for (int local17_12_mf4601e8f887d908e = 0; local17_12_mf4601e8f887d908e < 8; local17_12_mf4601e8f887d908e++) {
         boolean local18_15_mf4601e8f887d908e = (local17_12_mf4601e8f887d908e & 4) == 0;
         boolean local19_18_mf4601e8f887d908e = (local17_12_mf4601e8f887d908e & 2) == 0;
         boolean local20_21_mf4601e8f887d908e = (local17_12_mf4601e8f887d908e & 1) == 0;
         int local21_24_mf4601e8f887d908e = local18_15_mf4601e8f887d908e ? local5_4_mf4601e8f887d908e : local5_4_mf4601e8f887d908e + 1;
         int local22_27_mf4601e8f887d908e = local19_18_mf4601e8f887d908e ? local6_5_mf4601e8f887d908e : local6_5_mf4601e8f887d908e + 1;
         int local23_30_mf4601e8f887d908e = local20_21_mf4601e8f887d908e ? local7_6_mf4601e8f887d908e : local7_6_mf4601e8f887d908e + 1;
         double local24_33_mf4601e8f887d908e = local18_15_mf4601e8f887d908e ? local8_7_mf4601e8f887d908e : local8_7_mf4601e8f887d908e - 1.0;
         double local26_36_mf4601e8f887d908e = local19_18_mf4601e8f887d908e ? local10_8_mf4601e8f887d908e : local10_8_mf4601e8f887d908e - 1.0;
         double local28_39_mf4601e8f887d908e = local20_21_mf4601e8f887d908e ? local12_9_mf4601e8f887d908e : local12_9_mf4601e8f887d908e - 1.0;
         double local30_40_mf4601e8f887d908e = getFiddledDistance(
            this.biomeZoomSeed,
            local21_24_mf4601e8f887d908e,
            local22_27_mf4601e8f887d908e,
            local23_30_mf4601e8f887d908e,
            local24_33_mf4601e8f887d908e,
            local26_36_mf4601e8f887d908e,
            local28_39_mf4601e8f887d908e
         );
         if (local15_11_mf4601e8f887d908e > local30_40_mf4601e8f887d908e) {
            local14_10_mf4601e8f887d908e = local17_12_mf4601e8f887d908e;
            local15_11_mf4601e8f887d908e = local30_40_mf4601e8f887d908e;
         }
      }

      int local17_45_mf4601e8f887d908e = (local14_10_mf4601e8f887d908e & 4) == 0 ? local5_4_mf4601e8f887d908e : local5_4_mf4601e8f887d908e + 1;
      int local18_48_mf4601e8f887d908e = (local14_10_mf4601e8f887d908e & 2) == 0 ? local6_5_mf4601e8f887d908e : local6_5_mf4601e8f887d908e + 1;
      int local19_51_mf4601e8f887d908e = (local14_10_mf4601e8f887d908e & 1) == 0 ? local7_6_mf4601e8f887d908e : local7_6_mf4601e8f887d908e + 1;
      return this.noiseBiomeSource.getNoiseBiome(local17_45_mf4601e8f887d908e, local18_48_mf4601e8f887d908e, local19_51_mf4601e8f887d908e);
   }

   public Holder<Biome> getNoiseBiomeAtPosition(BlockPos arg0_m7355874964234bbf) {
      int local2_1_m7355874964234bbf = QuartPos.fromBlock(arg0_m7355874964234bbf.getX());
      int local3_2_m7355874964234bbf = QuartPos.fromBlock(arg0_m7355874964234bbf.getY());
      int local4_3_m7355874964234bbf = QuartPos.fromBlock(arg0_m7355874964234bbf.getZ());
      return this.getNoiseBiomeAtQuart(local2_1_m7355874964234bbf, local3_2_m7355874964234bbf, local4_3_m7355874964234bbf);
   }

   public interface NoiseBiomeSource {
      Holder<Biome> getNoiseBiome(int var1, int var2, int var3);
   }
}
