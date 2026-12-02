package baritone.process;

import baritone.api.IBaritone;
import baritone.api.utils.IPlayerContext;
import baritone.api.utils.Rotation;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;

public class SmoothAim {
   private static final float MAX_STEP = 22.0F;
   private static final float TOLERANCE = 4.0F;
   private static final int TIMEOUT_TICKS = 12;
   private BlockPos aimBlock = null;
   private int aimTicks = 0;

   private static float clampAbs(float arg0_maca15fac29b4c2ba, float arg1_maca15fac29b4c2ba) {
      if (arg0_maca15fac29b4c2ba > arg1_maca15fac29b4c2ba) {
         return arg1_maca15fac29b4c2ba;
      } else {
         return arg0_maca15fac29b4c2ba < -arg1_maca15fac29b4c2ba ? -arg1_maca15fac29b4c2ba : arg0_maca15fac29b4c2ba;
      }
   }

   public boolean aim(IBaritone arg0_mb88352c6d69060d0, Rotation arg1_mb88352c6d69060d0, BlockPos arg2_mb88352c6d69060d0) {
      IPlayerContext local4_1_mb88352c6d69060d0 = arg0_mb88352c6d69060d0.getPlayerContext();
      if (this.aimBlock == null || !this.aimBlock.equals(arg2_mb88352c6d69060d0)) {
         this.aimBlock = arg2_mb88352c6d69060d0;
         this.aimTicks = 0;
      }

      this.aimTicks++;
      float local5_4_mb88352c6d69060d0 = local4_1_mb88352c6d69060d0.player().getYRot();
      float local6_5_mb88352c6d69060d0 = local4_1_mb88352c6d69060d0.player().getXRot();
      float local7_6_mb88352c6d69060d0 = arg1_mb88352c6d69060d0.getYaw();
      float local8_7_mb88352c6d69060d0 = arg1_mb88352c6d69060d0.getPitch();
      float local9_8_mb88352c6d69060d0 = Mth.wrapDegrees(local7_6_mb88352c6d69060d0 - local5_4_mb88352c6d69060d0);
      float local10_9_mb88352c6d69060d0 = local8_7_mb88352c6d69060d0 - local6_5_mb88352c6d69060d0;
      boolean local11_12_mb88352c6d69060d0 = Math.abs(local9_8_mb88352c6d69060d0) <= 4.0F && Math.abs(local10_9_mb88352c6d69060d0) <= 4.0F;
      if (this.aimTicks < 12 && !local11_12_mb88352c6d69060d0) {
         float local12_15_mb88352c6d69060d0 = clampAbs(local9_8_mb88352c6d69060d0, 22.0F);
         float local13_16_mb88352c6d69060d0 = clampAbs(local10_9_mb88352c6d69060d0, 22.0F);
         Rotation local14_17_mb88352c6d69060d0 = new Rotation(
            local5_4_mb88352c6d69060d0 + local12_15_mb88352c6d69060d0, local6_5_mb88352c6d69060d0 + local13_16_mb88352c6d69060d0
         );
         arg0_mb88352c6d69060d0.getLookBehavior().updateTarget(local14_17_mb88352c6d69060d0, true);
         return false;
      } else {
         arg0_mb88352c6d69060d0.getLookBehavior().updateTarget(arg1_mb88352c6d69060d0, true);
         return true;
      }
   }

   public void reset() {
      this.aimBlock = null;
      this.aimTicks = 0;
   }
}
