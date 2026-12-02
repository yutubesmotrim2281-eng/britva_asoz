package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.HugeMushroomFeatureConfiguration;

public abstract class AbstractHugeMushroomFeature extends Feature<HugeMushroomFeatureConfiguration> {
   protected int getTreeHeight(RandomSource arg0_m61b66062526f6cfb) {
      int local2_1_m61b66062526f6cfb = arg0_m61b66062526f6cfb.nextInt(3) + 4;
      if (arg0_m61b66062526f6cfb.nextInt(12) == 0) {
         local2_1_m61b66062526f6cfb *= 2;
      }

      return local2_1_m61b66062526f6cfb;
   }

   protected boolean isValidPosition(
      LevelAccessor arg0_m73be8027a6652a0c,
      BlockPos arg1_m73be8027a6652a0c,
      int arg2_m73be8027a6652a0c,
      BlockPos.MutableBlockPos arg3_m73be8027a6652a0c,
      HugeMushroomFeatureConfiguration arg4_m73be8027a6652a0c
   ) {
      int local6_1_m73be8027a6652a0c = arg1_m73be8027a6652a0c.getY();
      if (local6_1_m73be8027a6652a0c >= arg0_m73be8027a6652a0c.getMinY() + 1
         && local6_1_m73be8027a6652a0c + arg2_m73be8027a6652a0c + 1 <= arg0_m73be8027a6652a0c.getMaxY()) {
         BlockState local7_2_m73be8027a6652a0c = arg0_m73be8027a6652a0c.getBlockState(arg1_m73be8027a6652a0c.below());
         if (!isDirt(local7_2_m73be8027a6652a0c) && !local7_2_m73be8027a6652a0c.is(BlockTags.MUSHROOM_GROW_BLOCK)) {
            return false;
         }

         for (int local8_4_m73be8027a6652a0c = 0; local8_4_m73be8027a6652a0c <= arg2_m73be8027a6652a0c; local8_4_m73be8027a6652a0c++) {
            int local9_5_m73be8027a6652a0c = this.getTreeRadiusForHeight(-1, -1, arg4_m73be8027a6652a0c.foliageRadius, local8_4_m73be8027a6652a0c);

            for (int local10_6_m73be8027a6652a0c = -local9_5_m73be8027a6652a0c;
               local10_6_m73be8027a6652a0c <= local9_5_m73be8027a6652a0c;
               local10_6_m73be8027a6652a0c++
            ) {
               for (int local11_7_m73be8027a6652a0c = -local9_5_m73be8027a6652a0c;
                  local11_7_m73be8027a6652a0c <= local9_5_m73be8027a6652a0c;
                  local11_7_m73be8027a6652a0c++
               ) {
                  BlockState local12_8_m73be8027a6652a0c = arg0_m73be8027a6652a0c.getBlockState(
                     arg3_m73be8027a6652a0c.setWithOffset(
                        arg1_m73be8027a6652a0c, local10_6_m73be8027a6652a0c, local8_4_m73be8027a6652a0c, local11_7_m73be8027a6652a0c
                     )
                  );
                  if (!local12_8_m73be8027a6652a0c.isAir() && !local12_8_m73be8027a6652a0c.is(BlockTags.LEAVES)) {
                     return false;
                  }
               }
            }
         }

         return true;
      } else {
         return false;
      }
   }

   public AbstractHugeMushroomFeature(Codec<HugeMushroomFeatureConfiguration> arg0_mcc8b4215c1844373) {
      super(arg0_mcc8b4215c1844373);
   }

   protected abstract int getTreeRadiusForHeight(int var1, int var2, int var3, int var4);

   protected void placeTrunk(
      LevelAccessor arg0_m33758b7a5a486174,
      RandomSource arg1_m33758b7a5a486174,
      BlockPos arg2_m33758b7a5a486174,
      HugeMushroomFeatureConfiguration arg3_m33758b7a5a486174,
      int arg4_m33758b7a5a486174,
      BlockPos.MutableBlockPos arg5_m33758b7a5a486174
   ) {
      for (int local7_1_m33758b7a5a486174 = 0; local7_1_m33758b7a5a486174 < arg4_m33758b7a5a486174; local7_1_m33758b7a5a486174++) {
         arg5_m33758b7a5a486174.set(arg2_m33758b7a5a486174).move(Direction.UP, local7_1_m33758b7a5a486174);
         if (!arg0_m33758b7a5a486174.getBlockState(arg5_m33758b7a5a486174).isSolidRender()) {
            this.setBlock(
               arg0_m33758b7a5a486174, arg5_m33758b7a5a486174, arg3_m33758b7a5a486174.stemProvider.getState(arg1_m33758b7a5a486174, arg2_m33758b7a5a486174)
            );
         }
      }
   }

   @Override
   public boolean place(FeaturePlaceContext<HugeMushroomFeatureConfiguration> arg0_mec898dd04bd36ca0) {
      WorldGenLevel local2_1_mec898dd04bd36ca0 = arg0_mec898dd04bd36ca0.level();
      BlockPos local3_2_mec898dd04bd36ca0 = arg0_mec898dd04bd36ca0.origin();
      RandomSource local4_3_mec898dd04bd36ca0 = arg0_mec898dd04bd36ca0.random();
      HugeMushroomFeatureConfiguration local5_4_mec898dd04bd36ca0 = arg0_mec898dd04bd36ca0.config();
      int local6_5_mec898dd04bd36ca0 = this.getTreeHeight(local4_3_mec898dd04bd36ca0);
      BlockPos.MutableBlockPos local7_6_mec898dd04bd36ca0 = new BlockPos.MutableBlockPos();
      if (!this.isValidPosition(
         local2_1_mec898dd04bd36ca0, local3_2_mec898dd04bd36ca0, local6_5_mec898dd04bd36ca0, local7_6_mec898dd04bd36ca0, local5_4_mec898dd04bd36ca0
      )) {
         return false;
      }

      this.makeCap(
         local2_1_mec898dd04bd36ca0,
         local4_3_mec898dd04bd36ca0,
         local3_2_mec898dd04bd36ca0,
         local6_5_mec898dd04bd36ca0,
         local7_6_mec898dd04bd36ca0,
         local5_4_mec898dd04bd36ca0
      );
      this.placeTrunk(
         local2_1_mec898dd04bd36ca0,
         local4_3_mec898dd04bd36ca0,
         local3_2_mec898dd04bd36ca0,
         local5_4_mec898dd04bd36ca0,
         local6_5_mec898dd04bd36ca0,
         local7_6_mec898dd04bd36ca0
      );
      return true;
   }

   protected abstract void makeCap(
      LevelAccessor var1, RandomSource var2, BlockPos var3, int var4, BlockPos.MutableBlockPos var5, HugeMushroomFeatureConfiguration var6
   );
}
