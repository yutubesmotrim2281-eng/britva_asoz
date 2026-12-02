package britva.client.module.impl.player;

import baritone.Baritone;
import baritone.api.BaritoneAPI;
import baritone.api.IBaritone;
import baritone.api.utils.HumanDrift;
import baritone.api.utils.HumanPersona;
import baritone.api.utils.Rotation;
import baritone.behavior.LookBehavior;
import britva.client.bot.BotSessionManager;
import java.util.Arrays;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import sg.SessionBlockRaycast;
import sg.NeuralRotationSmoother;

final class MiningHumanBehaviorController {
   static final boolean HUMAN_AIM_ENABLED = isFeatureEnabled(MiningHumanBehaviorController.HUMAN_AIM_PROPERTY);
   static final boolean EXPLOSION_WAIT_ENABLED = isFeatureEnabled(MiningHumanBehaviorController.EXPLOSION_WAIT_PROPERTY);
   static final boolean REACTIONS_ENABLED = isFeatureEnabled(MiningHumanBehaviorController.REACTIONS_PROPERTY);
   static final boolean BREATHER_ENABLED = isFeatureEnabled(MiningHumanBehaviorController.BREATHER_PROPERTY);
   static final boolean IDLE_LOOK_ENABLED = isFeatureEnabled(MiningHumanBehaviorController.IDLE_LOOK_PROPERTY);
   static final boolean TIMING_SPREAD_ENABLED = isFeatureEnabled(MiningHumanBehaviorController.TIMING_SPREAD_PROPERTY);
   static final boolean PACED_CLICKS_ENABLED = isFeatureEnabled(MiningHumanBehaviorController.PACED_CLICKS_PROPERTY);
   static final boolean VANILLA_RIGHT_CLICK_ENABLED = isFeatureEnabled(MiningHumanBehaviorController.VANILLA_RIGHT_CLICK_PROPERTY);
   static final boolean HUB_LEAD_ENABLED = isFeatureEnabled(MiningHumanBehaviorController.HUB_LEAD_PROPERTY);
   private static final Minecraft MC = Minecraft.getInstance();
   private final Random random = new Random();
   private String reactionKey;
   private long reactionDeadline;
   private Object behaviorContext;
   private final sg.NeuralRotationSmoother rotationSmoother = new sg.NeuralRotationSmoother();
   private int lastAimTick;
   private BlockPos aimBlock;
   private Direction aimFace;
   private double faceOffsetA;
   private double faceOffsetB;
   private long aimBlockSince;
   private Vec3 idleLookTarget;
   private long nextIdleLookAt;
   private HumanDrift humanDrift;
   private Object driftPersona;
   private static final float й6 = 0.33F;
   private static final long ЙI = 180000L;
   private static final long ЙК = 240000L;
   private static final long Й4 = 1200L;
   private static final long Йц = 2600L;
   private static final double БА = 0.4;
   private long lastBreatherAt;
   private long breatherIntervalMillis;
   private long breatherUntil;
   private Vec3 breatherFixedTarget;
   private Vec3 breatherLookAnchor;
   private boolean breatherStarted;
   private long interactionReadyAt;
   private boolean clickCooldownActive;
   private boolean clickPerformed;
   private long lastClickAt;
   int saveSplitStage;
   int saveSourceSlot;
   long saveClickDelayMillis;
   long itemUseReactionDelayMillis;
   private static final long Йл = 4000L;
   private BlockPos explosionBlock;
   private long explosionTargetSince;
   private boolean observedExplosionBlock;
   private long explosionDetectedAt;
   private long explosionReactionDelayMillis;
   private String hubTarget;
   private long hubLeadDelayMillis;
   long scheduledOpeningAt;
   private static final int INITIAL_AIM_TICK = Integer.MIN_VALUE;
   private static final long INITIAL_SAVE_CLICK_DELAY_MILLIS = 150L;
   private static final String GLOBAL_DISABLED_VALUE = "false";
   private static final String HUMAN_BEHAVIOR_PROPERTY = "xray.human";
   private static final String FEATURE_DISABLED_VALUE = "false";
   private static final long NANOS_PER_MILLI = 1000000L;
   private static final double TRIANGULAR_SAMPLE_DIVISOR = 2.0;
   private static final float MISSING_AIM_ERROR = 999.0F;
   private static final int DISCONTINUOUS_AIM_TICK = Integer.MIN_VALUE;
   private static final float MIN_AIM_PITCH = -90.0F;
   private static final float MAX_AIM_PITCH = 90.0F;
   private static final float MAX_AIM_DISTANCE = 16.0F;
   private static final float AIM_TICKS_PER_SECOND = 20.0F;
   private static final int UNINITIALIZED_SMOOTH_TICK = Integer.MIN_VALUE;
   private static final float SMOOTH_TICKS_PER_SECOND = 20.0F;
   private static final float MISSING_POINT_AIM_ERROR = 999.0F;
   private static final double YAW_OFFSET_DEGREES = 90.0;
   private static final float MIN_POINT_PITCH = -89.0F;
   private static final float MAX_POINT_PITCH = 89.0F;
   private static final double OFFSET_A_CENTER = 0.5;
   private static final double OFFSET_A_SPREAD = 0.4;
   private static final double OFFSET_B_CENTER = 0.5;
   private static final double OFFSET_B_SPREAD = 0.4;
   private static final double AIM_FACE_X_OFFSET = 0.45;
   private static final double AIM_FACE_Y_OFFSET = 0.45;
   private static final double AIM_FACE_Z_OFFSET = 0.45;
   private static final double FACE_EDGE_MIN = 0.15;
   private static final double FACE_EDGE_MAX = 0.85;
   private static final double MIN_TARGET_RAY_LENGTH = 1.0E-4;
   private static final double TARGET_RAY_EXTENSION = 0.5;
   private static final double INITIAL_FACE_DOT = -Double.MAX_VALUE;
   private static final double SCAN_FACE_X_OFFSET = 0.45;
   private static final double SCAN_FACE_Y_OFFSET = 0.45;
   private static final double SCAN_FACE_Z_OFFSET = 0.45;
   private static final double MIN_FACE_RAY_LENGTH = 1.0E-4;
   private static final double FALLBACK_FACE_X_OFFSET = 0.5;
   private static final double FALLBACK_FACE_Y_OFFSET = 0.5;
   private static final double FALLBACK_FACE_Z_OFFSET = 0.5;
   private static final long ANCHORED_LOOK_MIN_MILLIS = 450L;
   private static final long ANCHORED_LOOK_MAX_MILLIS = 1500L;
   private static final long SLOW_IDLE_LOOK_MIN_MILLIS = 1400L;
   private static final long SLOW_IDLE_LOOK_MAX_MILLIS = 4200L;
   private static final long IDLE_LOOK_MIN_MILLIS = 600L;
   private static final long IDLE_LOOK_MAX_MILLIS = 1800L;
   private static final float DRIFT_YAW_WEIGHT = 0.33F;
   private static final float DRIFT_PITCH_WEIGHT = 0.33F;
   private static final double MIN_ANCHORED_LOOK_DISTANCE = 1.5;
   private static final double ANCHORED_LOOK_PROBABILITY = 0.8;
   private static final double ANCHORED_LOOK_SPREAD = 0.075;
   private static final double ANCHORED_LOOK_Y_SPREAD = 0.6;
   private static final float IDLE_YAW_MIN_OFFSET = 20.0F;
   private static final float IDLE_YAW_SPREAD = 90.0F;
   private static final float IDLE_PITCH_MIN = -6.0F;
   private static final float IDLE_PITCH_SPREAD = 34.0F;
   private static final double IDLE_LOOK_DISTANCE = 8.0;
   private static final long BREATHER_MIN_MILLIS = 1200L;
   private static final double BREATHER_SPREAD_MILLIS = 1400.0;
   private static final double FIXED_BREATHER_PROBABILITY = 0.4;
   private static final float BREATHER_YAW_MIN_OFFSET = 60.0F;
   private static final float BREATHER_YAW_SPREAD = 90.0F;
   private static final float BREATHER_PITCH_MIN = -8.0F;
   private static final float BREATHER_PITCH_SPREAD = 20.0F;
   private static final double FIXED_BREATHER_LOOK_DISTANCE = 8.0;
   private static final double ANCHORED_BREATHER_LOOK_DISTANCE = 8.0;
   private static final long BREATHER_INTERVAL_MIN_MILLIS = 180000L;
   private static final double BREATHER_INTERVAL_SPREAD_MILLIS = 60000.0;
   private static final long POST_CLICK_MIN_MILLIS = 180L;
   private static final long POST_CLICK_MAX_MILLIS = 380L;
   private static final long INTERACTION_MIN_MILLIS = 110L;
   private static final long INTERACTION_MAX_MILLIS = 260L;
   private static final long CLICK_COOLDOWN_MIN_MILLIS = 100L;
   private static final long CLICK_COOLDOWN_MAX_MILLIS = 250L;
   private static final long SAVE_CLICK_MIN_MILLIS = 110L;
   private static final long SAVE_CLICK_MAX_MILLIS = 260L;
   private static final long ITEM_USE_REACTION_MIN_MILLIS = 90L;
   private static final long ITEM_USE_REACTION_MAX_MILLIS = 220L;
   private static final long OBSERVED_EXPLOSION_WAIT_MILLIS = 3000L;
   private static final long EXPLOSION_TIMEOUT_MILLIS = 4500L;
   private static final long EXPLOSION_REACTION_MIN_MILLIS = 250L;
   private static final long EXPLOSION_REACTION_MAX_MILLIS = 750L;
   private static final double LONG_EXPLOSION_REACTION_PROBABILITY = 0.12;
   private static final long LONG_EXPLOSION_REACTION_MAX_MILLIS = 1500L;
   private static final long HUB_LEAD_MIN_MILLIS = 1600L;
   private static final long HUB_LEAD_MAX_MILLIS = 3200L;
   private static final String HUMAN_AIM_PROPERTY = "xray.humanAim";
   private static final String EXPLOSION_WAIT_PROPERTY = "xray.boomWait";
   private static final String REACTIONS_PROPERTY = "xray.reactions";
   private static final String BREATHER_PROPERTY = "xray.breather";
   private static final String IDLE_LOOK_PROPERTY = "xray.idleLook";
   private static final String TIMING_SPREAD_PROPERTY = "xray.spread";
   private static final String PACED_CLICKS_PROPERTY = "xray.pacedClicks";
   private static final String VANILLA_RIGHT_CLICK_PROPERTY = "xray.vanillaRmb";
   private static final String HUB_LEAD_PROPERTY = "xray.hubLead";

   float aimAtRotation(float yaw, float pitch, float distance) {
      LocalPlayer player = MC.player;
      if (player == null) {
         return MISSING_AIM_ERROR;
      }

      int tick = player.tickCount;
      if (tick != this.lastAimTick) {
         if (this.lastAimTick == DISCONTINUOUS_AIM_TICK || tick != this.lastAimTick + 1) {
            this.rotationSmoother.invalidate();
         }

         this.lastAimTick = tick;
         Rotation currentRotation = getEffectiveRotation(player);
         Vec3 velocity = player.getDeltaMovement();
         this.rotationSmoother
            .update(
               yaw,
               Mth.clamp(pitch, MIN_AIM_PITCH, MAX_AIM_PITCH),
               currentRotation.getYaw(),
               currentRotation.getPitch(),
               Math.min(distance, MAX_AIM_DISTANCE),
               (float)Math.sqrt(velocity.x * velocity.x + velocity.z * velocity.z),
               AIM_TICKS_PER_SECOND
            );
         applyRotation(player, this.rotationSmoother.getYaw(), this.rotationSmoother.getPitch());
      }

      return Math.max(Math.abs(Mth.wrapDegrees(yaw - this.rotationSmoother.getYaw())), Math.abs(pitch - this.rotationSmoother.getPitch()));
   }

   long getHubLeadDelay(String target, long fallbackDelay) {
      if (target == null) {
         return fallbackDelay;
      }

      if (!target.equals(this.hubTarget)) {
         this.hubTarget = target;
         this.hubLeadDelayMillis = this.sampleTriangularDelay(HUB_LEAD_MIN_MILLIS, HUB_LEAD_MAX_MILLIS);
      }

      return this.hubLeadDelayMillis;
   }

   boolean isInteractionReady() {
      return monotonicMillis() >= this.interactionReadyAt;
   }

   long sampleDelayWithTail(long minimum, long usualMaximum, double tailProbability, long tailMaximum) {
      return this.random.nextDouble() < tailProbability
         ? this.sampleTriangularDelay(usualMaximum, tailMaximum)
         : this.sampleTriangularDelay(minimum, usualMaximum);
   }

   void clearHubTarget() {
      this.hubTarget = null;
   }

   static BlockHitResult findVisibleBlockHit(BlockPos block) {
      if (block != null && MC.player != null && MC.level != null) {
         Vec3 eye = MC.player.getEyePosition(1.0F);
         Vec3 center = Vec3.atCenterOf(block);
         Vec3 eyeOffset = eye.subtract(center);
         double range = MC.player.blockInteractionRange();
         Direction[] faces = (Direction[])Direction.values().clone();
         Arrays.sort(
            faces,
            (firstFace, secondFace) -> Double.compare(
               secondFace.getStepX() * eyeOffset.x
                  + secondFace.getStepY() * eyeOffset.y
                  + secondFace.getStepZ() * eyeOffset.z,
               firstFace.getStepX() * eyeOffset.x
                  + firstFace.getStepY() * eyeOffset.y
                  + firstFace.getStepZ() * eyeOffset.z
            )
         );

         for (Direction face : faces) {
            Vec3 point = center.add(
               face.getStepX() * SCAN_FACE_X_OFFSET,
               face.getStepY() * SCAN_FACE_Y_OFFSET,
               face.getStepZ() * SCAN_FACE_Z_OFFSET
            );
            Vec3 rayDelta = point.subtract(eye);
            double rayLength = rayDelta.length();
            if (!(rayLength < MIN_FACE_RAY_LENGTH)) {
               Vec3 rayEnd = eye.add(
                  rayDelta.scale(range / rayLength)
               );
               BlockHitResult hit = MC.level
                  .clip(new ClipContext(eye, rayEnd, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, MC.player));
               if (hit.getType() == HitResult.Type.BLOCK && hit.getBlockPos().equals(block)) {
                  return hit;
               }
            }
         }

         return null;
      } else {
         return null;
      }
   }

   static InteractionResult useMainHandOnBlock(BlockHitResult hit) {
      InteractionResult result = MC.gameMode.useItemOn(MC.player, InteractionHand.MAIN_HAND, hit);
      if (result instanceof InteractionResult.Success success
         && success.swingSource() == InteractionResult.SwingSource.CLIENT) {
         MC.player.swing(InteractionHand.MAIN_HAND);
      }

      return result;
   }

   void bindBehaviorContext(Object context) {
      if (context != this.behaviorContext) {
         this.behaviorContext = context;
         this.clearReaction();
         this.idleLookTarget = null;
      }
   }

   static BlockHitResult getBlockHitOrFallback(BlockPos block) {
      BlockHitResult visibleHit = findVisibleBlockHit(block);
      if (visibleHit != null) {
         return visibleHit;
      }

      Direction face = faceTowardEye(block, MC.player.getEyePosition(1.0F));
      Vec3 point = Vec3.atCenterOf(block)
         .add(
            face.getStepX() * FALLBACK_FACE_X_OFFSET,
            face.getStepY() * FALLBACK_FACE_Y_OFFSET,
            face.getStepZ() * FALLBACK_FACE_Z_OFFSET
         );
      return new BlockHitResult(point, face, block, false);
   }

   float aimAtPoint(Vec3 point) {
      if (MC.player == null) {
         return MISSING_POINT_AIM_ERROR;
      }

      float[] angles = rotationToPoint(point);
      return this.aimAtRotation(angles[0], angles[1], (float)MC.player.getEyePosition(1.0F).distanceTo(point));
   }

   MiningHumanBehaviorController() {
      this.rotationSmoother.setYawSpeedScale(LookBehavior.AIM_PACE);
      this.rotationSmoother.setPitchScales(LookBehavior.AIM_PACE, 1.0F);
      this.lastAimTick = INITIAL_AIM_TICK;
      this.saveClickDelayMillis = INITIAL_SAVE_CLICK_DELAY_MILLIS;
   }

   void observeExplosionTarget(BlockPos block) {
      if (block != null) {
         if (!block.equals(this.explosionBlock)) {
            this.explosionBlock = block.immutable();
            this.explosionTargetSince = monotonicMillis();
            this.explosionDetectedAt = 0L;
         }

         this.observedExplosionBlock = true;
      }
   }

   void updateIdleLook(Vec3 anchor, boolean slowLook) {
      LocalPlayer player = MC.player;
      if (player != null) {
         long nowMillis = monotonicMillis();
         if (this.idleLookTarget == null || nowMillis >= this.nextIdleLookAt) {
            this.idleLookTarget = this.chooseIdleLookTarget(player, anchor);
            this.nextIdleLookAt = nowMillis
               + (
                  anchor != null
                     ? this.sampleTriangularDelay(ANCHORED_LOOK_MIN_MILLIS, ANCHORED_LOOK_MAX_MILLIS)
                     : (slowLook ? this.sampleTriangularDelay(SLOW_IDLE_LOOK_MIN_MILLIS, SLOW_IDLE_LOOK_MAX_MILLIS) : this.sampleTriangularDelay(IDLE_LOOK_MIN_MILLIS, IDLE_LOOK_MAX_MILLIS))
               );
         }

         float[] angles = rotationToPoint(this.idleLookTarget);
         HumanDrift drift = this.getHumanDrift(player);
         if (drift != null) {
            drift.step();
            angles[0] += drift.yawOffset() * DRIFT_YAW_WEIGHT;
            angles[1] += drift.pitchOffset() * DRIFT_PITCH_WEIGHT;
         }

         this.aimAtRotation(angles[0], angles[1], (float)player.getEyePosition(1.0F).distanceTo(this.idleLookTarget));
      }
   }

   boolean isExplosionReactionReady() {
      return this.explosionDetectedAt != 0L && monotonicMillis() - this.explosionDetectedAt >= this.explosionReactionDelayMillis;
   }

   boolean hasAimedAtBlockLongerThan(BlockPos block, long durationMillis) {
      return block != null && block.equals(this.aimBlock) && monotonicMillis() - this.aimBlockSince > durationMillis;
   }

   void clearReaction() {
      this.reactionKey = null;
      this.reactionDeadline = 0L;
   }

   private Vec3 chooseIdleLookTarget(LocalPlayer player, Vec3 anchor) {
      Vec3 eye = player.getEyePosition(1.0F);
      double anchorDistance = anchor == null ? 0.0 : eye.distanceTo(anchor);
      if (anchor != null && anchorDistance > MIN_ANCHORED_LOOK_DISTANCE && this.random.nextDouble() < ANCHORED_LOOK_PROBABILITY) {
         double spread = ANCHORED_LOOK_SPREAD * anchorDistance;
         return anchor.add(
            this.random.nextGaussian() * spread,
            this.random.nextGaussian() * spread * ANCHORED_LOOK_Y_SPREAD,
            this.random.nextGaussian() * spread
         );
      } else {
         float currentYaw = getEffectiveRotation(player).getYaw();
         float yaw = currentYaw
            + (this.random.nextBoolean() ? 1 : -1) * (IDLE_YAW_MIN_OFFSET + this.random.nextFloat() * IDLE_YAW_SPREAD);
         float pitch = IDLE_PITCH_MIN + this.random.nextFloat() * IDLE_PITCH_SPREAD;
         return eye.add(Vec3.directionFromRotation(pitch, yaw).scale(IDLE_LOOK_DISTANCE));
      }
   }

   boolean updateBreather(boolean canTakeBreak) {
      long nowMillis = monotonicMillis();
      if (nowMillis < this.breatherUntil) {
         if (this.breatherFixedTarget != null) {
            this.aimAtPoint(this.breatherFixedTarget);
         } else if (this.breatherLookAnchor != null) {
            this.updateIdleLook(this.breatherLookAnchor, false);
         }

         return true;
      } else {
         this.breatherFixedTarget = null;
         this.breatherLookAnchor = null;
         if (this.lastBreatherAt == 0L) {
            this.lastBreatherAt = nowMillis;
            this.breatherIntervalMillis = this.sampleBreatherInterval();
            return false;
         }

         if (canTakeBreak && nowMillis - this.lastBreatherAt >= this.breatherIntervalMillis) {
            long breakDuration = BREATHER_MIN_MILLIS + (long)(this.random.nextDouble() * BREATHER_SPREAD_MILLIS);
            this.lastBreatherAt = nowMillis;
            this.breatherIntervalMillis = this.sampleBreatherInterval();
            this.breatherUntil = nowMillis + breakDuration;
            this.breatherStarted = true;
            if (MC.player != null) {
               Rotation currentRotation = getEffectiveRotation(MC.player);
               Vec3 eye = MC.player.getEyePosition(1.0F);
               if (this.random.nextDouble() < FIXED_BREATHER_PROBABILITY) {
                  float yaw = currentRotation.getYaw()
                     + (this.random.nextBoolean() ? 1 : -1) * (BREATHER_YAW_MIN_OFFSET + this.random.nextFloat() * BREATHER_YAW_SPREAD);
                  float pitch = BREATHER_PITCH_MIN + this.random.nextFloat() * BREATHER_PITCH_SPREAD;
                  this.breatherFixedTarget = eye.add(
                     Vec3.directionFromRotation(pitch, yaw).scale(FIXED_BREATHER_LOOK_DISTANCE)
                  );
               } else {
                  this.breatherLookAnchor = eye.add(
                     Vec3.directionFromRotation(currentRotation.getPitch(), currentRotation.getYaw()).scale(ANCHORED_BREATHER_LOOK_DISTANCE)
                  );
               }
            }

            return true;
         } else {
            return false;
         }
      }
   }

   boolean waitForExplosion(BlockPos block, boolean blockPresent) {
      if (!this.isExplosionTarget(block)) {
         return false;
      }

      if (this.explosionDetectedAt != 0L) {
         return true;
      }

      if (blockPresent) {
         this.observedExplosionBlock = true;
         return false;
      }

      long elapsedMillis = monotonicMillis() - this.explosionTargetSince;
      boolean observedWaitElapsed = this.observedExplosionBlock && elapsedMillis >= OBSERVED_EXPLOSION_WAIT_MILLIS;
      boolean timeoutElapsed = elapsedMillis >= EXPLOSION_TIMEOUT_MILLIS;
      if (!observedWaitElapsed && !timeoutElapsed) {
         return false;
      }

      this.explosionDetectedAt = monotonicMillis();
      this.explosionReactionDelayMillis = this.sampleDelayWithTail(EXPLOSION_REACTION_MIN_MILLIS, EXPLOSION_REACTION_MAX_MILLIS, LONG_EXPLOSION_REACTION_PROBABILITY, LONG_EXPLOSION_REACTION_MAX_MILLIS);
      return true;
   }

   static long monotonicMillis() {
      return System.nanoTime() / NANOS_PER_MILLI;
   }

   static Rotation getEffectiveRotation(LocalPlayer player) {
      Rotation sessionRotation = BotSessionManager.getEffectivePlayerRotation((Player)player);
      return sessionRotation != null ? sessionRotation : new Rotation(player.getYRot(), player.getXRot());
   }

   long sampleItemUseReactionDelay() {
      this.itemUseReactionDelayMillis = this.sampleTriangularDelay(ITEM_USE_REACTION_MIN_MILLIS, ITEM_USE_REACTION_MAX_MILLIS);
      return this.itemUseReactionDelayMillis;
   }

   BlockHitResult getSafeBlockHit(BlockPos block, double range) {
      if (block != null && MC.player != null && MC.level != null) {
         BlockHitResult serverHit = sg.SessionBlockRaycast.raycast(range, false);
         BlockHitResult clientHit = sg.SessionBlockRaycast.raycast(range, true);
         if (serverHit == null || clientHit == null) {
            return null;
         } else if (isSameChest(block, serverHit.getBlockPos()) && isSameChest(block, clientHit.getBlockPos())) {
            return isHitNearFaceEdge(serverHit) ? null : serverHit;
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   boolean isExplosionTarget(BlockPos block) {
      return block != null && block.equals(this.explosionBlock);
   }

   static float[] rotationToPoint(Vec3 point) {
      Vec3 eye = MC.player.getEyePosition(1.0F);
      double deltaX = point.x - eye.x;
      double deltaY = point.y - eye.y;
      double deltaZ = point.z - eye.z;
      double horizontalDistance = Math.sqrt(
         deltaX * deltaX + deltaZ * deltaZ
      );
      float yaw = (float)(Math.toDegrees(Math.atan2(deltaZ, deltaX)) - YAW_OFFSET_DEGREES);
      float pitch = (float)(-Math.toDegrees(Math.atan2(deltaY, horizontalDistance)));
      return new float[]{yaw, Mth.clamp(pitch, MIN_POINT_PITCH, MAX_POINT_PITCH)};
   }

   void clearIdleLook() {
      this.idleLookTarget = null;
   }

   private static void applyRotation(LocalPlayer player, float yaw, float pitch) {
      IBaritone baritone = BaritoneAPI.getProvider().getBaritoneForPlayer(player);
      if (baritone != null && baritone.getLookBehavior() instanceof LookBehavior lookBehavior) {
         lookBehavior.moduleRotation(yaw, pitch);
      } else {
         player.setYRot(yaw);
         player.setXRot(pitch);
      }
   }

   long getExplosionReactionDelay() {
      return this.explosionReactionDelayMillis;
   }

   private long sampleBreatherInterval() {
      return BREATHER_INTERVAL_MIN_MILLIS + (long)(this.random.nextDouble() * BREATHER_INTERVAL_SPREAD_MILLIS);
   }

   static Direction faceTowardEye(BlockPos block, Vec3 eye) {
      Vec3 eyeOffset = eye.subtract(Vec3.atCenterOf(block));
      Direction bestFace = Direction.UP;
      double bestDot = INITIAL_FACE_DOT;

      for (Direction face : Direction.values()) {
         double dot = face.getStepX() * eyeOffset.x
            + face.getStepY() * eyeOffset.y
            + face.getStepZ() * eyeOffset.z;
         if (dot > bestDot) {
            bestDot = dot;
            bestFace = face;
         }
      }

      return bestFace;
   }

   private static boolean isFaceEdgeCoordinate(double coordinate) {
      return coordinate < FACE_EDGE_MIN || coordinate > FACE_EDGE_MAX;
   }

   boolean consumeBreatherStarted() {
      boolean started = this.breatherStarted;
      this.breatherStarted = false;
      return started;
   }

   private HumanDrift getHumanDrift(LocalPlayer player) {
      try {
         if (BaritoneAPI.getProvider().getBaritoneForPlayer(player) instanceof Baritone baritone) {
            HumanPersona persona = baritone.persona();
            if (this.humanDrift == null || this.driftPersona != persona) {
               this.humanDrift = new HumanDrift(
                  this.random.nextLong(), persona.driftYaw, persona.driftPitch, persona.driftTau
               );
               this.driftPersona = persona;
            }

            return this.humanDrift;
         } else {
            return null;
         }
      } catch (Throwable driftFailure) {
         return null;
      }
   }

   boolean waitForReaction(String key, long minimum, long maximum) {
      return this.waitForReaction(key, minimum, maximum, 0.0, maximum);
   }

   private static boolean isSameChest(BlockPos target, BlockPos hitBlock) {
      if (target.equals(hitBlock)) {
         return true;
      }

      BlockState state = MC.level.getBlockState(target);
      return state.getBlock() instanceof ChestBlock
            && state.hasProperty(ChestBlock.TYPE)
            && state.getValue(ChestBlock.TYPE) != ChestType.SINGLE
         ? hitBlock.equals(target.relative(ChestBlock.getConnectedDirection(state)))
         : false;
   }

   boolean isBehaviorWaiting() {
      return this.isBreathing() || this.reactionKey != null && monotonicMillis() < this.reactionDeadline;
   }

   float[] smoothRotation(float yaw, float pitch, float distance) {
      LocalPlayer player = MC.player;
      int tick = player.tickCount;
      if (tick != this.lastAimTick) {
         if (this.lastAimTick == UNINITIALIZED_SMOOTH_TICK || tick - this.lastAimTick > 1) {
            this.rotationSmoother.invalidate();
         }

         this.lastAimTick = tick;
         Vec3 velocity = player.getDeltaMovement();
         this.rotationSmoother
            .update(
               yaw,
               pitch,
               player.getYRot(),
               player.getXRot(),
               distance,
               (float)Math.sqrt(velocity.x * velocity.x + velocity.z * velocity.z),
               SMOOTH_TICKS_PER_SECOND
            );
      }

      return new float[]{this.rotationSmoother.getYaw(), this.rotationSmoother.getPitch()};
   }

   void clearExplosionTarget() {
      this.explosionBlock = null;
      this.observedExplosionBlock = false;
      this.explosionDetectedAt = 0L;
   }

   void clearClickState() {
      this.clickCooldownActive = false;
      this.clickPerformed = false;
      this.interactionReadyAt = 0L;
   }

   private static boolean rayHitsTarget(Vec3 eye, Vec3 point, BlockPos block) {
      Vec3 delta = point.subtract(eye);
      double distance = delta.length();
      if (distance < MIN_TARGET_RAY_LENGTH) {
         return false;
      }

      Vec3 rayEnd = eye.add(
         delta.scale((distance + TARGET_RAY_EXTENSION) / distance)
      );
      BlockHitResult hit = MC.level
         .clip(new ClipContext(eye, rayEnd, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, MC.player));
      return hit.getType() == HitResult.Type.BLOCK && hit.getBlockPos().equals(block);
   }

   boolean waitForClickCooldown() {
      if (!this.clickCooldownActive) {
         this.clickCooldownActive = true;
         this.interactionReadyAt = monotonicMillis() + this.sampleTriangularDelay(CLICK_COOLDOWN_MIN_MILLIS, CLICK_COOLDOWN_MAX_MILLIS);
         return true;
      }

      if (monotonicMillis() < this.interactionReadyAt) {
         return true;
      }

      this.clickCooldownActive = false;
      this.clickPerformed = false;
      return false;
   }

   boolean performVanillaRightClick() {
      LocalPlayer player = MC.player;
      if (player != null && MC.gameMode != null && MC.level != null) {
         if (!MC.gameMode.isDestroying() && !player.isHandsBusy() && !player.isUsingItem()) {
            if (!(player.getMainHandItem().getItem() instanceof PickaxeItem)) {
               return false;
            }

            ItemStack offhand = player.getOffhandItem();
            if (!offhand.isEmpty() && !offhand.is(Items.TOTEM_OF_UNDYING)) {
               return false;
            }

            BlockHitResult hit = sg.SessionBlockRaycast.raycast(player.blockInteractionRange(), true);

            for (InteractionHand hand : InteractionHand.values()) {
               ItemStack heldStack = player.getItemInHand(hand);
               if (hit != null) {
                  InteractionResult blockResult = MC.gameMode
                     .useItemOn(player, hand, hit);
                  if (blockResult instanceof InteractionResult.Success blockSuccess) {
                     if (blockSuccess.swingSource() == InteractionResult.SwingSource.CLIENT) {
                        player.swing(hand);
                     }

                     return true;
                  }

                  if (blockResult instanceof InteractionResult.Fail) {
                     return true;
                  }
               }

               if (!heldStack.isEmpty()
                  && MC.gameMode.useItem(player, hand) instanceof InteractionResult.Success itemSuccess
                  )
                {
                  if (itemSuccess.swingSource() == InteractionResult.SwingSource.CLIENT) {
                     player.swing(hand);
                  }

                  return true;
               }
            }

            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   void scheduleInteractionDelay() {
      this.interactionReadyAt = monotonicMillis() + this.sampleTriangularDelay(INTERACTION_MIN_MILLIS, INTERACTION_MAX_MILLIS);
   }

   Vec3 getAimPointOnFace(BlockPos block, BlockHitResult hit) {
      Vec3 eye = MC.player.getEyePosition(1.0F);
      Direction face = hit != null
         ? hit.getDirection()
         : faceTowardEye(block, eye);
      if (!block.equals(this.aimBlock) || face != this.aimFace) {
         if (!block.equals(this.aimBlock)) {
            this.aimBlockSince = monotonicMillis();
         }

         this.aimBlock = block.immutable();
         this.aimFace = face;
         this.faceOffsetA = (this.random.nextDouble() - OFFSET_A_CENTER) * OFFSET_A_SPREAD;
         this.faceOffsetB = (this.random.nextDouble() - OFFSET_B_CENTER) * OFFSET_B_SPREAD;
      }

      Vec3 centerPoint = Vec3.atCenterOf(block)
         .add(
            face.getStepX() * AIM_FACE_X_OFFSET,
            face.getStepY() * AIM_FACE_Y_OFFSET,
            face.getStepZ() * AIM_FACE_Z_OFFSET
         );

      Vec3 spreadPoint = switch (face.getAxis()) {
         case X -> centerPoint.add(0.0, this.faceOffsetA, this.faceOffsetB);
         case Y -> centerPoint.add(this.faceOffsetA, 0.0, this.faceOffsetB);
         case Z -> centerPoint.add(this.faceOffsetA, this.faceOffsetB, 0.0);
      };
      return rayHitsTarget(eye, spreadPoint, block) ? spreadPoint : centerPoint;
   }

   private static boolean isHitNearFaceEdge(BlockHitResult hit) {
      BlockPos block = hit.getBlockPos();
      Vec3 point = hit.getLocation();
      double localX = point.x - block.getX();
      double localY = point.y - block.getY();
      double localZ = point.z - block.getZ();

      return switch (hit.getDirection().getAxis()) {
         case X -> isFaceEdgeCoordinate(localY) || isFaceEdgeCoordinate(localZ);
         case Y -> isFaceEdgeCoordinate(localX) || isFaceEdgeCoordinate(localZ);
         case Z -> isFaceEdgeCoordinate(localX) || isFaceEdgeCoordinate(localY);
      };
   }

   boolean hasPerformedClick() {
      return this.clickPerformed;
   }

   long getRemainingBreatherMillis() {
      return Math.max(0L, this.breatherUntil - monotonicMillis());
   }

   long sampleTriangularDelay(long minimum, long maximum) {
      double sample = (this.random.nextDouble() + this.random.nextDouble()) / TRIANGULAR_SAMPLE_DIVISOR;
      return minimum + Math.round(sample * (maximum - minimum));
   }

   long sampleSaveClickDelay() {
      return this.sampleTriangularDelay(SAVE_CLICK_MIN_MILLIS, SAVE_CLICK_MAX_MILLIS);
   }

   private static boolean isFeatureEnabled(String property) {
      return !GLOBAL_DISABLED_VALUE.equalsIgnoreCase(System.getProperty(HUMAN_BEHAVIOR_PROPERTY)) && !FEATURE_DISABLED_VALUE.equalsIgnoreCase(System.getProperty(property));
   }

   boolean isBreathing() {
      return monotonicMillis() < this.breatherUntil;
   }

   boolean waitForReaction(
      String key, long minimum, long usualMaximum, double tailProbability, long tailMaximum
   ) {
      long nowMillis = monotonicMillis();
      if (!key.equals(this.reactionKey)) {
         this.reactionKey = key;
         this.reactionDeadline = nowMillis + this.sampleDelayWithTail(minimum, usualMaximum, tailProbability, tailMaximum);
      }

      return nowMillis < this.reactionDeadline;
   }

   void markClickPerformed() {
      this.clickCooldownActive = false;
      this.clickPerformed = true;
      this.lastClickAt = monotonicMillis();
      this.interactionReadyAt = this.lastClickAt + this.sampleTriangularDelay(POST_CLICK_MIN_MILLIS, POST_CLICK_MAX_MILLIS);
   }

   boolean hasTimeSinceClick(long durationMillis) {
      return monotonicMillis() - this.lastClickAt > durationMillis;
   }

   boolean hasFixedBreatherTarget() {
      return this.breatherFixedTarget != null;
   }
}
