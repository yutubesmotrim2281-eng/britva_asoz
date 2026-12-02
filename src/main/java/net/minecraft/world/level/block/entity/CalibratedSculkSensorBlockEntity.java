package net.minecraft.world.level.block.entity;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CalibratedSculkSensorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.vibrations.VibrationSystem;

public class CalibratedSculkSensorBlockEntity extends SculkSensorBlockEntity {
   public CalibratedSculkSensorBlockEntity(BlockPos var1, BlockState var2) {
      super(BlockEntityType.CALIBRATED_SCULK_SENSOR, var1, var2);
   }

   @Override
   public VibrationSystem.User createVibrationUser() {
      return new CalibratedSculkSensorBlockEntity.VibrationUser(this.getBlockPos());
   }

   protected class VibrationUser extends SculkSensorBlockEntity.VibrationUser {
      public VibrationUser(BlockPos arg1_m788e7010414a14e5) {
         super(arg1_m788e7010414a14e5);
      }

      @Override
      public boolean canReceiveVibration(
         ServerLevel arg0_m988913042b493a1a,
         BlockPos arg1_m988913042b493a1a,
         Holder<GameEvent> arg2_m988913042b493a1a,
         @Nullable GameEvent.Context arg3_m988913042b493a1a
      ) {
         int local5_1_m988913042b493a1a = this.getBackSignal(arg0_m988913042b493a1a, this.blockPos, CalibratedSculkSensorBlockEntity.this.getBlockState());
         return local5_1_m988913042b493a1a != 0 && VibrationSystem.getGameEventFrequency(arg2_m988913042b493a1a) != local5_1_m988913042b493a1a
            ? false
            : super.canReceiveVibration(arg0_m988913042b493a1a, arg1_m988913042b493a1a, arg2_m988913042b493a1a, arg3_m988913042b493a1a);
      }

      private int getBackSignal(Level arg0_m724d0fd7bea5db1f, BlockPos arg1_m724d0fd7bea5db1f, BlockState arg2_m724d0fd7bea5db1f) {
         Direction local4_1_m724d0fd7bea5db1f = arg2_m724d0fd7bea5db1f.getValue(CalibratedSculkSensorBlock.FACING).getOpposite();
         return arg0_m724d0fd7bea5db1f.getSignal(arg1_m724d0fd7bea5db1f.relative(local4_1_m724d0fd7bea5db1f), local4_1_m724d0fd7bea5db1f);
      }

      @Override
      public int getListenerRadius() {
         return 16;
      }
   }
}
