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

public class CoralFanBlock extends BaseCoralFanBlock {
   public static final MapCodec<CoralFanBlock> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m61c20bc4dbbada0c -> arg0_m61c20bc4dbbada0c.group(
            CoralBlock.DEAD_CORAL_FIELD.forGetter(arg0_m90ed1a0e06f39c71 -> arg0_m90ed1a0e06f39c71.deadBlock), propertiesCodec()
         )
         .apply(arg0_m61c20bc4dbbada0c, CoralFanBlock::new)
   );
   private final Block deadBlock;

   @Override
   protected BlockState updateShape(
      BlockState arg0_mbffc2272357709d4,
      LevelReader arg1_mbffc2272357709d4,
      ScheduledTickAccess arg2_mbffc2272357709d4,
      BlockPos arg3_mbffc2272357709d4,
      Direction arg4_mbffc2272357709d4,
      BlockPos arg5_mbffc2272357709d4,
      BlockState arg6_mbffc2272357709d4,
      RandomSource arg7_mbffc2272357709d4
   ) {
      if (arg4_mbffc2272357709d4 == Direction.DOWN && !arg0_mbffc2272357709d4.canSurvive(arg1_mbffc2272357709d4, arg3_mbffc2272357709d4)) {
         return Blocks.AIR.defaultBlockState();
      }

      this.tryScheduleDieTick(arg0_mbffc2272357709d4, arg1_mbffc2272357709d4, arg2_mbffc2272357709d4, arg7_mbffc2272357709d4, arg3_mbffc2272357709d4);
      if (arg0_mbffc2272357709d4.getValue(WATERLOGGED)) {
         arg2_mbffc2272357709d4.scheduleTick(arg3_mbffc2272357709d4, Fluids.WATER, Fluids.WATER.getTickDelay(arg1_mbffc2272357709d4));
      }

      return super.updateShape(
         arg0_mbffc2272357709d4,
         arg1_mbffc2272357709d4,
         arg2_mbffc2272357709d4,
         arg3_mbffc2272357709d4,
         arg4_mbffc2272357709d4,
         arg5_mbffc2272357709d4,
         arg6_mbffc2272357709d4,
         arg7_mbffc2272357709d4
      );
   }

   @Override
   protected void tick(
      BlockState arg0_m6e6e74493f718494, ServerLevel arg1_m6e6e74493f718494, BlockPos arg2_m6e6e74493f718494, RandomSource arg3_m6e6e74493f718494
   ) {
      if (!scanForWater(arg0_m6e6e74493f718494, arg1_m6e6e74493f718494, arg2_m6e6e74493f718494)) {
         arg1_m6e6e74493f718494.setBlock(arg2_m6e6e74493f718494, this.deadBlock.defaultBlockState().setValue(WATERLOGGED, false), 2);
      }
   }

   @Override
   protected void onPlace(
      BlockState arg0_m39f55ebf05801e9e,
      Level arg1_m39f55ebf05801e9e,
      BlockPos arg2_m39f55ebf05801e9e,
      BlockState arg3_m39f55ebf05801e9e,
      boolean arg4_m39f55ebf05801e9e
   ) {
      this.tryScheduleDieTick(arg0_m39f55ebf05801e9e, arg1_m39f55ebf05801e9e, arg1_m39f55ebf05801e9e, arg1_m39f55ebf05801e9e.random, arg2_m39f55ebf05801e9e);
   }

   protected CoralFanBlock(Block arg0_mfe0c00c99064e811, BlockBehaviour.Properties arg1_mfe0c00c99064e811) {
      super(arg1_mfe0c00c99064e811);
      this.deadBlock = arg0_mfe0c00c99064e811;
   }

   @Override
   public MapCodec<CoralFanBlock> codec() {
      return CODEC;
   }
}
