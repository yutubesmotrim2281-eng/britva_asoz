package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public class NetherrackBlock extends Block implements BonemealableBlock {
   public static final MapCodec<NetherrackBlock> CODEC = simpleCodec(NetherrackBlock::new);

   @Override
   public BonemealableBlock.Type getType() {
      return BonemealableBlock.Type.NEIGHBOR_SPREADER;
   }

   @Override
   public void performBonemeal(
      ServerLevel arg0_m1bffbd0966a165b3, RandomSource arg1_m1bffbd0966a165b3, BlockPos arg2_m1bffbd0966a165b3, BlockState arg3_m1bffbd0966a165b3
   ) {
      boolean local5_1_m1bffbd0966a165b3 = false;
      boolean local6_2_m1bffbd0966a165b3 = false;

      for (BlockPos local8_4_m1bffbd0966a165b3 : BlockPos.betweenClosed(arg2_m1bffbd0966a165b3.offset(-1, -1, -1), arg2_m1bffbd0966a165b3.offset(1, 1, 1))) {
         BlockState local9_5_m1bffbd0966a165b3 = arg0_m1bffbd0966a165b3.getBlockState(local8_4_m1bffbd0966a165b3);
         if (local9_5_m1bffbd0966a165b3.is(Blocks.WARPED_NYLIUM)) {
            local6_2_m1bffbd0966a165b3 = true;
         }

         if (local9_5_m1bffbd0966a165b3.is(Blocks.CRIMSON_NYLIUM)) {
            local5_1_m1bffbd0966a165b3 = true;
         }

         if (local6_2_m1bffbd0966a165b3 && local5_1_m1bffbd0966a165b3) {
            break;
         }
      }

      if (local6_2_m1bffbd0966a165b3 && local5_1_m1bffbd0966a165b3) {
         arg0_m1bffbd0966a165b3.setBlock(
            arg2_m1bffbd0966a165b3,
            arg1_m1bffbd0966a165b3.nextBoolean() ? Blocks.WARPED_NYLIUM.defaultBlockState() : Blocks.CRIMSON_NYLIUM.defaultBlockState(),
            3
         );
      } else if (local6_2_m1bffbd0966a165b3) {
         arg0_m1bffbd0966a165b3.setBlock(arg2_m1bffbd0966a165b3, Blocks.WARPED_NYLIUM.defaultBlockState(), 3);
      } else if (local5_1_m1bffbd0966a165b3) {
         arg0_m1bffbd0966a165b3.setBlock(arg2_m1bffbd0966a165b3, Blocks.CRIMSON_NYLIUM.defaultBlockState(), 3);
      }
   }

   @Override
   public boolean isBonemealSuccess(
      Level arg0_mf109c67438224ee6, RandomSource arg1_mf109c67438224ee6, BlockPos arg2_mf109c67438224ee6, BlockState arg3_mf109c67438224ee6
   ) {
      return true;
   }

   @Override
   public MapCodec<NetherrackBlock> codec() {
      return CODEC;
   }

   @Override
   public boolean isValidBonemealTarget(LevelReader arg0_mae218adfbbc74f60, BlockPos arg1_mae218adfbbc74f60, BlockState arg2_mae218adfbbc74f60) {
      if (!arg0_mae218adfbbc74f60.getBlockState(arg1_mae218adfbbc74f60.above()).propagatesSkylightDown()) {
         return false;
      }

      for (BlockPos local5_3_mae218adfbbc74f60 : BlockPos.betweenClosed(arg1_mae218adfbbc74f60.offset(-1, -1, -1), arg1_mae218adfbbc74f60.offset(1, 1, 1))) {
         if (arg0_mae218adfbbc74f60.getBlockState(local5_3_mae218adfbbc74f60).is(BlockTags.NYLIUM)) {
            return true;
         }
      }

      return false;
   }

   public NetherrackBlock(BlockBehaviour.Properties arg0_m3f3d49b0ebaa0017) {
      super(arg0_m3f3d49b0ebaa0017);
   }
}
