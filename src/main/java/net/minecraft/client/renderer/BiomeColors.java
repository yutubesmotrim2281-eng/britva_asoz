package net.minecraft.client.renderer;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.biome.Biome;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class BiomeColors {
   public static final ColorResolver GRASS_COLOR_RESOLVER = Biome::getGrassColor;
   public static final ColorResolver FOLIAGE_COLOR_RESOLVER = (arg0_mfaf09cc5d9fe6057, arg1_mfaf09cc5d9fe6057, arg2_mfaf09cc5d9fe6057) -> arg0_mfaf09cc5d9fe6057.getFoliageColor();
   public static final ColorResolver WATER_COLOR_RESOLVER = (arg0_m6e3171381c42a87b, arg1_m6e3171381c42a87b, arg2_m6e3171381c42a87b) -> arg0_m6e3171381c42a87b.getWaterColor();

   public static int getAverageFoliageColor(BlockAndTintGetter arg0_mf876d054968233f0, BlockPos arg1_mf876d054968233f0) {
      return getAverageColor(arg0_mf876d054968233f0, arg1_mf876d054968233f0, FOLIAGE_COLOR_RESOLVER);
   }

   private static int getAverageColor(BlockAndTintGetter arg0_m0acfe4c5d0ee5dcd, BlockPos arg1_m0acfe4c5d0ee5dcd, ColorResolver arg2_m0acfe4c5d0ee5dcd) {
      return arg0_m0acfe4c5d0ee5dcd.getBlockTint(arg1_m0acfe4c5d0ee5dcd, arg2_m0acfe4c5d0ee5dcd);
   }

   public static int getAverageWaterColor(BlockAndTintGetter arg0_m2e443c46c313e827, BlockPos arg1_m2e443c46c313e827) {
      return getAverageColor(arg0_m2e443c46c313e827, arg1_m2e443c46c313e827, WATER_COLOR_RESOLVER);
   }

   public static int getAverageGrassColor(BlockAndTintGetter arg0_m84266bffeddfbc34, BlockPos arg1_m84266bffeddfbc34) {
      return getAverageColor(arg0_m84266bffeddfbc34, arg1_m84266bffeddfbc34, GRASS_COLOR_RESOLVER);
   }
}
