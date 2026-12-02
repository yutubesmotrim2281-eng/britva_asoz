package sg;

import britva.client.api.MinecraftAccess;
import java.util.Locale;
import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class AuraBlockTapTask implements MinecraftAccess {
   private static final double БТ = 4.5;
   private static final int й1 = 8;
   private static final float йж = 0.2F;
   private static final float йI = 0.5F;
   private static final float йК = 10.0F;
   private static final int йО = 600;
   private final Random random = new Random();
   private int hitsSinceTap;
   private int nextTapHitCount = -1;
   private boolean active;
   private int elapsedTicks;
   private int lastTapTick = -1;
   private float targetYaw;
   private float targetPitch;
   private static final float ACTIVE_ATTACK_STRENGTH_LIMIT = 0.5F;
   private static final String EMPTY_TAP_MESSAGE = "ПУСТО, стук не ушёл";
   private static final String SUCCESSFUL_TAP_MESSAGE = "стук ушёл";
   private static final float START_ATTACK_STRENGTH_LIMIT = 0.2F;
   private static final String START_DIAGNOSTIC_FORMAT = "[DTAura/стук] отлучка | тик %d | ударов с прошлой %d (нужно было %d) | тиков с прошлой %d | увод yaw %+.1f питч %.1f";
   private static final float YAW_ALIGNMENT_TOLERANCE = 10.0F;
   private static final float PITCH_ALIGNMENT_TOLERANCE = 10.0F;
   private static final double PICK_DISTANCE = 4.5;
   private static final float NEGATIVE_TURN_DIRECTION = -1.0F;
   private static final float MIN_YAW_OFFSET = 15.0F;
   private static final float YAW_OFFSET_RANGE = 25.0F;
   private static final float MIN_SEARCH_PITCH = 25.0F;
   private static final float SEARCH_PITCH_RANGE = 30.0F;
   private static final double SEARCH_DISTANCE = 4.5;
   private static final double ATAN2_YAW_OFFSET = 90.0;

   public boolean isActive() {
      return this.active;
   }

   public boolean tick(int minHitCount, int maxHitCount, float attackStrength) {
      if (mc.player != null && mc.level != null && mc.gameMode != null) {
         if (this.nextTapHitCount < 0) {
            this.nextTapHitCount = minHitCount + this.random.nextInt(Math.max(1, maxHitCount - minHitCount + 1));
         }

         if (this.active) {
            this.elapsedTicks++;
            if (this.elapsedTicks > 8 || attackStrength > ACTIVE_ATTACK_STRENGTH_LIMIT) {
               this.logResult(EMPTY_TAP_MESSAGE, this.elapsedTicks);
               this.finish();
               return false;
            } else if (this.isAligned() && this.tapBlock()) {
               this.logResult(SUCCESSFUL_TAP_MESSAGE, this.elapsedTicks);
               this.finish();
               return false;
            } else {
               return true;
            }
         } else {
            if (this.hitsSinceTap < this.nextTapHitCount || attackStrength > START_ATTACK_STRENGTH_LIMIT) {
               return false;
            }

            if (this.isOnCooldown()) {
               return false;
            }

            if (mc.gameMode.getPlayerMode().isCreative()) {
               return false;
            }

            if (!this.start()) {
               return false;
            }

            System.out
               .println(
                  String.format(
                     Locale.ROOT,
                     START_DIAGNOSTIC_FORMAT,
                     mc.player.tickCount,
                     this.hitsSinceTap,
                     this.nextTapHitCount,
                     this.lastTapTick < 0 ? -1 : mc.player.tickCount - this.lastTapTick,
                     Mth.wrapDegrees(this.targetYaw - mc.player.getYRot()),
                     this.targetPitch
                  )
               );
            this.lastTapTick = mc.player.tickCount;
            return true;
         }
      } else {
         this.active = false;
         return false;
      }
   }

   private boolean start() {
      Vec3 eyePosition = mc.player.getEyePosition();

      for (int attempt = 0; attempt < 4; attempt++) {
         float turnDirection = this.random.nextBoolean() ? 1.0F : NEGATIVE_TURN_DIRECTION;
         float searchYaw = mc.player.getYRot() + turnDirection * (MIN_YAW_OFFSET + this.random.nextFloat() * YAW_OFFSET_RANGE);
         float searchPitch = MIN_SEARCH_PITCH + this.random.nextFloat() * SEARCH_PITCH_RANGE;
         Vec3 lookDirection = Vec3.directionFromRotation(searchPitch, searchYaw);
         BlockHitResult blockHit = mc.level
            .clip(
               new ClipContext(
                  eyePosition,
                  eyePosition.add(lookDirection.scale(SEARCH_DISTANCE)),
                  ClipContext.Block.OUTLINE,
                  ClipContext.Fluid.NONE,
                  mc.player
               )
            );
         if (blockHit.getType() == HitResult.Type.BLOCK && this.isValidTapBlock(blockHit.getBlockPos())) {
            Vec3 targetDelta = blockHit.getLocation().subtract(eyePosition);
            this.targetYaw = (float)Mth.wrapDegrees(Math.toDegrees(Math.atan2(targetDelta.z, targetDelta.x)) - ATAN2_YAW_OFFSET);
            this.targetPitch = (float)(
               -Math.toDegrees(Math.atan2(targetDelta.y, Math.hypot(targetDelta.x, targetDelta.z)))
            );
            this.active = true;
            this.elapsedTicks = 0;
            return true;
         }
      }

      return false;
   }

   public void reset() {
      this.hitsSinceTap = 0;
      this.nextTapHitCount = -1;
      this.active = false;
      this.elapsedTicks = 0;
      this.lastTapTick = -1;
   }

   private void logResult(String resultMessage, int elapsedTicks) {
      System.out.println("[DTAura/стук] " + resultMessage + " | тик " + mc.player.tickCount + " | отлучка " + elapsedTicks + " тиков");
   }

   public void recordHit() {
      this.hitsSinceTap++;
   }

   private boolean isValidTapBlock(BlockPos blockPos) {
      BlockState blockState = mc.level.getBlockState(blockPos);
      return blockState.isAir() ? false : blockState.getDestroyProgress(mc.player, mc.level, blockPos) < 1.0F;
   }

   public float getTargetPitch() {
      return this.targetPitch;
   }

   private void finish() {
      this.active = false;
      this.elapsedTicks = 0;
      this.hitsSinceTap = 0;
      this.nextTapHitCount = -1;
   }

   private boolean isOnCooldown() {
      if (this.lastTapTick < 0) {
         return false;
      } else {
         int currentTick = mc.player.tickCount;
         if (currentTick < this.lastTapTick) {
            this.lastTapTick = -1;
            return false;
         } else {
            return currentTick - this.lastTapTick < 600;
         }
      }
   }

   private boolean isAligned() {
      return Math.abs(Mth.wrapDegrees(this.targetYaw - mc.player.getYRot())) < YAW_ALIGNMENT_TOLERANCE && Math.abs(this.targetPitch - mc.player.getXRot()) < PITCH_ALIGNMENT_TOLERANCE;
   }

   public float getTargetYaw() {
      return this.targetYaw;
   }

   private boolean tapBlock() {
      if (mc.player.pick(PICK_DISTANCE, 1.0F, false) instanceof BlockHitResult blockHit) {
         BlockPos blockPos = blockHit.getBlockPos();
         if (!this.isValidTapBlock(blockPos)) {
            return false;
         }

         mc.gameMode.startDestroyBlock(blockPos, blockHit.getDirection());
         mc.player.swing(InteractionHand.MAIN_HAND);
         return true;
      } else {
         return false;
      }
   }
}
