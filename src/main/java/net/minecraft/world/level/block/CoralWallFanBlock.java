package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;

public class CoralWallFanBlock extends BaseCoralWallFanBlock {
   public static final MapCodec<CoralWallFanBlock> CODEC = RecordCodecBuilder.mapCodec(
      arg0_mae4fd0f4b0eaae89 -> arg0_mae4fd0f4b0eaae89.group(
            CoralBlock.DEAD_CORAL_FIELD.forGetter(arg0_m2355309d8a8d6a78 -> arg0_m2355309d8a8d6a78.deadBlock), propertiesCodec()
         )
         .apply(arg0_mae4fd0f4b0eaae89, CoralWallFanBlock::new)
   );
   private final Block deadBlock;

   @Override
   protected BlockState updateShape(
      BlockState arg0_m81573ddf3d04b152,
      LevelReader arg1_m81573ddf3d04b152,
      ScheduledTickAccess arg2_m81573ddf3d04b152,
      BlockPos arg3_m81573ddf3d04b152,
      Direction arg4_m81573ddf3d04b152,
      BlockPos arg5_m81573ddf3d04b152,
      BlockState arg6_m81573ddf3d04b152,
      RandomSource arg7_m81573ddf3d04b152
   ) {
      if (arg4_m81573ddf3d04b152.getOpposite() == arg0_m81573ddf3d04b152.getValue(FACING)
         && !arg0_m81573ddf3d04b152.canSurvive(arg1_m81573ddf3d04b152, arg3_m81573ddf3d04b152)) {
         return Blocks.AIR.defaultBlockState();
      }

      if (arg0_m81573ddf3d04b152.getValue(WATERLOGGED)) {
         arg2_m81573ddf3d04b152.scheduleTick(arg3_m81573ddf3d04b152, Fluids.WATER, Fluids.WATER.getTickDelay(arg1_m81573ddf3d04b152));
      }

      this.tryScheduleDieTick(arg0_m81573ddf3d04b152, arg1_m81573ddf3d04b152, arg2_m81573ddf3d04b152, arg7_m81573ddf3d04b152, arg3_m81573ddf3d04b152);
      return super.updateShape(
         arg0_m81573ddf3d04b152,
         arg1_m81573ddf3d04b152,
         arg2_m81573ddf3d04b152,
         arg3_m81573ddf3d04b152,
         arg4_m81573ddf3d04b152,
         arg5_m81573ddf3d04b152,
         arg6_m81573ddf3d04b152,
         arg7_m81573ddf3d04b152
      );
   }

   @Override
   protected void tick(
      BlockState arg0_meb6974c6e9e6116c, ServerLevel arg1_meb6974c6e9e6116c, BlockPos arg2_meb6974c6e9e6116c, RandomSource arg3_meb6974c6e9e6116c
   ) {
      if (!scanForWater(arg0_meb6974c6e9e6116c, arg1_meb6974c6e9e6116c, arg2_meb6974c6e9e6116c)) {
         arg1_meb6974c6e9e6116c.setBlock(
            arg2_meb6974c6e9e6116c,
            this.deadBlock.defaultBlockState().setValue(WATERLOGGED, false).setValue(FACING, arg0_meb6974c6e9e6116c.getValue(FACING)),
            2
         );
      }
   }

   protected CoralWallFanBlock(Block arg0_m0ea44821b2c56214, BlockBehaviour.Properties arg1_m0ea44821b2c56214) {
      super(arg1_m0ea44821b2c56214);
      this.deadBlock = arg0_m0ea44821b2c56214;
   }

   @Override
   public MapCodec<CoralWallFanBlock> codec() {
      return CODEC;
   }

   @Override
   protected void onPlace(
      BlockState arg0_m3cfc8c1d8475a2d4,
      Level arg1_m3cfc8c1d8475a2d4,
      BlockPos arg2_m3cfc8c1d8475a2d4,
      BlockState arg3_m3cfc8c1d8475a2d4,
      boolean arg4_m3cfc8c1d8475a2d4
   ) {
      this.tryScheduleDieTick(arg0_m3cfc8c1d8475a2d4, arg1_m3cfc8c1d8475a2d4, arg1_m3cfc8c1d8475a2d4, arg1_m3cfc8c1d8475a2d4.random, arg2_m3cfc8c1d8475a2d4);
   }
}
