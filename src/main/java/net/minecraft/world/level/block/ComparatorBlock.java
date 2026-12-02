package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ComparatorBlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.ComparatorMode;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.ticks.TickPriority;

public class ComparatorBlock extends DiodeBlock implements EntityBlock {
   public static final MapCodec<ComparatorBlock> CODEC = simpleCodec(ComparatorBlock::new);
   public static final EnumProperty<ComparatorMode> MODE = BlockStateProperties.MODE_COMPARATOR;

   private void refreshOutputState(Level arg0_m388449a4d2c21971, BlockPos arg1_m388449a4d2c21971, BlockState arg2_m388449a4d2c21971) {
      int local4_1_m388449a4d2c21971 = this.calculateOutputSignal(arg0_m388449a4d2c21971, arg1_m388449a4d2c21971, arg2_m388449a4d2c21971);
      BlockEntity local5_2_m388449a4d2c21971 = arg0_m388449a4d2c21971.getBlockEntity(arg1_m388449a4d2c21971);
      int local6_3_m388449a4d2c21971 = 0;
      if (local5_2_m388449a4d2c21971 instanceof ComparatorBlockEntity local7_4_m388449a4d2c21971) {
         local6_3_m388449a4d2c21971 = local7_4_m388449a4d2c21971.getOutputSignal();
         local7_4_m388449a4d2c21971.setOutputSignal(local4_1_m388449a4d2c21971);
      }

      if (local6_3_m388449a4d2c21971 != local4_1_m388449a4d2c21971 || arg2_m388449a4d2c21971.getValue(MODE) == ComparatorMode.COMPARE) {
         boolean local7_7_m388449a4d2c21971 = this.shouldTurnOn(arg0_m388449a4d2c21971, arg1_m388449a4d2c21971, arg2_m388449a4d2c21971);
         boolean local8_8_m388449a4d2c21971 = arg2_m388449a4d2c21971.getValue(POWERED);
         if (local8_8_m388449a4d2c21971 && !local7_7_m388449a4d2c21971) {
            arg0_m388449a4d2c21971.setBlock(arg1_m388449a4d2c21971, arg2_m388449a4d2c21971.setValue(POWERED, false), 2);
         } else if (!local8_8_m388449a4d2c21971 && local7_7_m388449a4d2c21971) {
            arg0_m388449a4d2c21971.setBlock(arg1_m388449a4d2c21971, arg2_m388449a4d2c21971.setValue(POWERED, true), 2);
         }

         this.updateNeighborsInFront(arg0_m388449a4d2c21971, arg1_m388449a4d2c21971, arg2_m388449a4d2c21971);
      }
   }

   @Override
   protected void tick(
      BlockState arg0_m8fe4e79d8c54c549, ServerLevel arg1_m8fe4e79d8c54c549, BlockPos arg2_m8fe4e79d8c54c549, RandomSource arg3_m8fe4e79d8c54c549
   ) {
      this.refreshOutputState(arg1_m8fe4e79d8c54c549, arg2_m8fe4e79d8c54c549, arg0_m8fe4e79d8c54c549);
   }

   @Override
   public BlockEntity newBlockEntity(BlockPos arg0_m5198bd6d3b99cc65, BlockState arg1_m5198bd6d3b99cc65) {
      return new ComparatorBlockEntity(arg0_m5198bd6d3b99cc65, arg1_m5198bd6d3b99cc65);
   }

   @Override
   protected int getDelay(BlockState arg0_m2d31a67e09e70c33) {
      return 2;
   }

   @Override
   protected void checkTickOnNeighbor(Level arg0_mb0452bb684a40fb7, BlockPos arg1_mb0452bb684a40fb7, BlockState arg2_mb0452bb684a40fb7) {
      if (!arg0_mb0452bb684a40fb7.getBlockTicks().willTickThisTick(arg1_mb0452bb684a40fb7, this)) {
         int local4_1_mb0452bb684a40fb7 = this.calculateOutputSignal(arg0_mb0452bb684a40fb7, arg1_mb0452bb684a40fb7, arg2_mb0452bb684a40fb7);
         BlockEntity local5_2_mb0452bb684a40fb7 = arg0_mb0452bb684a40fb7.getBlockEntity(arg1_mb0452bb684a40fb7);
         int local6_5_mb0452bb684a40fb7 = local5_2_mb0452bb684a40fb7 instanceof ComparatorBlockEntity
            ? ((ComparatorBlockEntity)local5_2_mb0452bb684a40fb7).getOutputSignal()
            : 0;
         if (local4_1_mb0452bb684a40fb7 != local6_5_mb0452bb684a40fb7
            || arg2_mb0452bb684a40fb7.getValue(POWERED) != this.shouldTurnOn(arg0_mb0452bb684a40fb7, arg1_mb0452bb684a40fb7, arg2_mb0452bb684a40fb7)) {
            TickPriority local7_9_mb0452bb684a40fb7 = this.shouldPrioritize(arg0_mb0452bb684a40fb7, arg1_mb0452bb684a40fb7, arg2_mb0452bb684a40fb7)
               ? TickPriority.HIGH
               : TickPriority.NORMAL;
            arg0_mb0452bb684a40fb7.scheduleTick(arg1_mb0452bb684a40fb7, this, 2, local7_9_mb0452bb684a40fb7);
         }
      }
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_m686fcc3ee47a1323) {
      arg0_m686fcc3ee47a1323.add(FACING, MODE, POWERED);
   }

   private int calculateOutputSignal(Level arg0_m0f0a0b216ea4804f, BlockPos arg1_m0f0a0b216ea4804f, BlockState arg2_m0f0a0b216ea4804f) {
      int local4_1_m0f0a0b216ea4804f = this.getInputSignal(arg0_m0f0a0b216ea4804f, arg1_m0f0a0b216ea4804f, arg2_m0f0a0b216ea4804f);
      if (local4_1_m0f0a0b216ea4804f == 0) {
         return 0;
      } else {
         int local5_3_m0f0a0b216ea4804f = this.getAlternateSignal(arg0_m0f0a0b216ea4804f, arg1_m0f0a0b216ea4804f, arg2_m0f0a0b216ea4804f);
         if (local5_3_m0f0a0b216ea4804f > local4_1_m0f0a0b216ea4804f) {
            return 0;
         } else {
            return arg2_m0f0a0b216ea4804f.getValue(MODE) == ComparatorMode.SUBTRACT
               ? local4_1_m0f0a0b216ea4804f - local5_3_m0f0a0b216ea4804f
               : local4_1_m0f0a0b216ea4804f;
         }
      }
   }

   public ComparatorBlock(BlockBehaviour.Properties arg0_mfd1a0cba362138d6) {
      super(arg0_mfd1a0cba362138d6);
      this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(POWERED, false).setValue(MODE, ComparatorMode.COMPARE));
   }

   @Override
   protected int getOutputSignal(BlockGetter arg0_m041fb2f7ec8db6ba, BlockPos arg1_m041fb2f7ec8db6ba, BlockState arg2_m041fb2f7ec8db6ba) {
      BlockEntity local4_1_m041fb2f7ec8db6ba = arg0_m041fb2f7ec8db6ba.getBlockEntity(arg1_m041fb2f7ec8db6ba);
      return local4_1_m041fb2f7ec8db6ba instanceof ComparatorBlockEntity ? ((ComparatorBlockEntity)local4_1_m041fb2f7ec8db6ba).getOutputSignal() : 0;
   }

   @Nullable
   private ItemFrame getItemFrame(Level arg0_mf5cdf6a21e752359, Direction arg1_mf5cdf6a21e752359, BlockPos arg2_mf5cdf6a21e752359) {
      List<ItemFrame> local4_1_mf5cdf6a21e752359 = arg0_mf5cdf6a21e752359.getEntitiesOfClass(
         ItemFrame.class,
         new AABB(
            arg2_mf5cdf6a21e752359.getX(),
            arg2_mf5cdf6a21e752359.getY(),
            arg2_mf5cdf6a21e752359.getZ(),
            arg2_mf5cdf6a21e752359.getX() + 1,
            arg2_mf5cdf6a21e752359.getY() + 1,
            arg2_mf5cdf6a21e752359.getZ() + 1
         ),
         arg1_mbb01df96e9ad5b2d -> arg1_mbb01df96e9ad5b2d != null && arg1_mbb01df96e9ad5b2d.getDirection() == arg1_mf5cdf6a21e752359
      );
      return local4_1_mf5cdf6a21e752359.size() == 1 ? local4_1_mf5cdf6a21e752359.get(0) : null;
   }

   @Override
   public BlockState updateShape(
      BlockState arg0_m238d407cace4719e,
      LevelReader arg1_m238d407cace4719e,
      ScheduledTickAccess arg2_m238d407cace4719e,
      BlockPos arg3_m238d407cace4719e,
      Direction arg4_m238d407cace4719e,
      BlockPos arg5_m238d407cace4719e,
      BlockState arg6_m238d407cace4719e,
      RandomSource arg7_m238d407cace4719e
   ) {
      return arg4_m238d407cace4719e == Direction.DOWN && !this.canSurviveOn(arg1_m238d407cace4719e, arg5_m238d407cace4719e, arg6_m238d407cace4719e)
         ? Blocks.AIR.defaultBlockState()
         : super.updateShape(
            arg0_m238d407cace4719e,
            arg1_m238d407cace4719e,
            arg2_m238d407cace4719e,
            arg3_m238d407cace4719e,
            arg4_m238d407cace4719e,
            arg5_m238d407cace4719e,
            arg6_m238d407cace4719e,
            arg7_m238d407cace4719e
         );
   }

   @Override
   protected boolean shouldTurnOn(Level arg0_m2d774a9545836a4b, BlockPos arg1_m2d774a9545836a4b, BlockState arg2_m2d774a9545836a4b) {
      int local4_1_m2d774a9545836a4b = this.getInputSignal(arg0_m2d774a9545836a4b, arg1_m2d774a9545836a4b, arg2_m2d774a9545836a4b);
      if (local4_1_m2d774a9545836a4b == 0) {
         return false;
      }

      int local5_3_m2d774a9545836a4b = this.getAlternateSignal(arg0_m2d774a9545836a4b, arg1_m2d774a9545836a4b, arg2_m2d774a9545836a4b);
      return local4_1_m2d774a9545836a4b > local5_3_m2d774a9545836a4b
         ? true
         : local4_1_m2d774a9545836a4b == local5_3_m2d774a9545836a4b && arg2_m2d774a9545836a4b.getValue(MODE) == ComparatorMode.COMPARE;
   }

   @Override
   protected int getInputSignal(Level arg0_m4c0c92c436583346, BlockPos arg1_m4c0c92c436583346, BlockState arg2_m4c0c92c436583346) {
      int local4_1_m4c0c92c436583346 = super.getInputSignal(arg0_m4c0c92c436583346, arg1_m4c0c92c436583346, arg2_m4c0c92c436583346);
      Direction local5_2_m4c0c92c436583346 = arg2_m4c0c92c436583346.getValue(FACING);
      BlockPos local6_3_m4c0c92c436583346 = arg1_m4c0c92c436583346.relative(local5_2_m4c0c92c436583346);
      BlockState local7_4_m4c0c92c436583346 = arg0_m4c0c92c436583346.getBlockState(local6_3_m4c0c92c436583346);
      if (local7_4_m4c0c92c436583346.hasAnalogOutputSignal()) {
         local4_1_m4c0c92c436583346 = local7_4_m4c0c92c436583346.getAnalogOutputSignal(arg0_m4c0c92c436583346, local6_3_m4c0c92c436583346);
      } else if (local4_1_m4c0c92c436583346 < 15 && local7_4_m4c0c92c436583346.isRedstoneConductor(arg0_m4c0c92c436583346, local6_3_m4c0c92c436583346)) {
         local6_3_m4c0c92c436583346 = local6_3_m4c0c92c436583346.relative(local5_2_m4c0c92c436583346);
         local7_4_m4c0c92c436583346 = arg0_m4c0c92c436583346.getBlockState(local6_3_m4c0c92c436583346);
         ItemFrame local8_6_m4c0c92c436583346 = this.getItemFrame(arg0_m4c0c92c436583346, local5_2_m4c0c92c436583346, local6_3_m4c0c92c436583346);
         int local9_11_m4c0c92c436583346 = Math.max(
            local8_6_m4c0c92c436583346 == null ? Integer.MIN_VALUE : local8_6_m4c0c92c436583346.getAnalogOutput(),
            local7_4_m4c0c92c436583346.hasAnalogOutputSignal()
               ? local7_4_m4c0c92c436583346.getAnalogOutputSignal(arg0_m4c0c92c436583346, local6_3_m4c0c92c436583346)
               : Integer.MIN_VALUE
         );
         if (local9_11_m4c0c92c436583346 != Integer.MIN_VALUE) {
            local4_1_m4c0c92c436583346 = local9_11_m4c0c92c436583346;
         }
      }

      return local4_1_m4c0c92c436583346;
   }

   @Override
   protected InteractionResult useWithoutItem(
      BlockState arg0_m5074d824a75c13f1,
      Level arg1_m5074d824a75c13f1,
      BlockPos arg2_m5074d824a75c13f1,
      Player arg3_m5074d824a75c13f1,
      BlockHitResult arg4_m5074d824a75c13f1
   ) {
      if (!arg3_m5074d824a75c13f1.getAbilities().mayBuild) {
         return InteractionResult.PASS;
      }

      arg0_m5074d824a75c13f1 = arg0_m5074d824a75c13f1.cycle(MODE);
      float local6_4_m5074d824a75c13f1 = arg0_m5074d824a75c13f1.getValue(MODE) == ComparatorMode.SUBTRACT ? 0.55F : 0.5F;
      arg1_m5074d824a75c13f1.playSound(
         arg3_m5074d824a75c13f1, arg2_m5074d824a75c13f1, SoundEvents.COMPARATOR_CLICK, SoundSource.BLOCKS, 0.3F, local6_4_m5074d824a75c13f1
      );
      arg1_m5074d824a75c13f1.setBlock(arg2_m5074d824a75c13f1, arg0_m5074d824a75c13f1, 2);
      this.refreshOutputState(arg1_m5074d824a75c13f1, arg2_m5074d824a75c13f1, arg0_m5074d824a75c13f1);
      return InteractionResult.SUCCESS;
   }

   @Override
   public MapCodec<ComparatorBlock> codec() {
      return CODEC;
   }

   @Override
   protected boolean triggerEvent(
      BlockState arg0_m033ffc18147a24d8, Level arg1_m033ffc18147a24d8, BlockPos arg2_m033ffc18147a24d8, int arg3_m033ffc18147a24d8, int arg4_m033ffc18147a24d8
   ) {
      super.triggerEvent(arg0_m033ffc18147a24d8, arg1_m033ffc18147a24d8, arg2_m033ffc18147a24d8, arg3_m033ffc18147a24d8, arg4_m033ffc18147a24d8);
      BlockEntity local6_1_m033ffc18147a24d8 = arg1_m033ffc18147a24d8.getBlockEntity(arg2_m033ffc18147a24d8);
      return local6_1_m033ffc18147a24d8 != null && local6_1_m033ffc18147a24d8.triggerEvent(arg3_m033ffc18147a24d8, arg4_m033ffc18147a24d8);
   }
}
