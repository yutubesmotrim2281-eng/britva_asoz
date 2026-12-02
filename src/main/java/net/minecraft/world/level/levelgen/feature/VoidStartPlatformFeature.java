package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class VoidStartPlatformFeature extends Feature<NoneFeatureConfiguration> {
   private static final BlockPos PLATFORM_OFFSET = new BlockPos(8, 3, 8);
   private static final ChunkPos PLATFORM_ORIGIN_CHUNK = new ChunkPos(PLATFORM_OFFSET);
   private static final int PLATFORM_RADIUS = 16;
   private static final int PLATFORM_RADIUS_CHUNKS = 1;

   public VoidStartPlatformFeature(Codec<NoneFeatureConfiguration> arg0_m995d022a7b1c120a) {
      super(arg0_m995d022a7b1c120a);
   }

   @Override
   public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> arg0_maa81cbb7874c683c) {
      WorldGenLevel local2_1_maa81cbb7874c683c = arg0_maa81cbb7874c683c.level();
      ChunkPos local3_2_maa81cbb7874c683c = new ChunkPos(arg0_maa81cbb7874c683c.origin());
      if (checkerboardDistance(local3_2_maa81cbb7874c683c.x, local3_2_maa81cbb7874c683c.z, PLATFORM_ORIGIN_CHUNK.x, PLATFORM_ORIGIN_CHUNK.z) > 1) {
         return true;
      }

      BlockPos local4_4_maa81cbb7874c683c = PLATFORM_OFFSET.atY(arg0_maa81cbb7874c683c.origin().getY() + PLATFORM_OFFSET.getY());
      BlockPos.MutableBlockPos local5_5_maa81cbb7874c683c = new BlockPos.MutableBlockPos();

      for (int local6_6_maa81cbb7874c683c = local3_2_maa81cbb7874c683c.getMinBlockZ();
         local6_6_maa81cbb7874c683c <= local3_2_maa81cbb7874c683c.getMaxBlockZ();
         local6_6_maa81cbb7874c683c++
      ) {
         for (int local7_7_maa81cbb7874c683c = local3_2_maa81cbb7874c683c.getMinBlockX();
            local7_7_maa81cbb7874c683c <= local3_2_maa81cbb7874c683c.getMaxBlockX();
            local7_7_maa81cbb7874c683c++
         ) {
            if (checkerboardDistance(
                  local4_4_maa81cbb7874c683c.getX(), local4_4_maa81cbb7874c683c.getZ(), local7_7_maa81cbb7874c683c, local6_6_maa81cbb7874c683c
               )
               <= 16) {
               local5_5_maa81cbb7874c683c.set(local7_7_maa81cbb7874c683c, local4_4_maa81cbb7874c683c.getY(), local6_6_maa81cbb7874c683c);
               if (local5_5_maa81cbb7874c683c.equals(local4_4_maa81cbb7874c683c)) {
                  local2_1_maa81cbb7874c683c.setBlock(local5_5_maa81cbb7874c683c, Blocks.COBBLESTONE.defaultBlockState(), 2);
               } else {
                  local2_1_maa81cbb7874c683c.setBlock(local5_5_maa81cbb7874c683c, Blocks.STONE.defaultBlockState(), 2);
               }
            }
         }
      }

      return true;
   }

   private static int checkerboardDistance(int arg0_me25867a00fa31f95, int arg1_me25867a00fa31f95, int arg2_me25867a00fa31f95, int arg3_me25867a00fa31f95) {
      return Math.max(Math.abs(arg0_me25867a00fa31f95 - arg2_me25867a00fa31f95), Math.abs(arg1_me25867a00fa31f95 - arg3_me25867a00fa31f95));
   }
}
