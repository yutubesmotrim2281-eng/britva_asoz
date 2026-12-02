package sg;

import britva.client.util.rotation.CameraRotationHandler;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import javax.annotation.Nullable;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public final class HandTrailRenderer {
   private static final float[] WHITE_TINT = new float[]{1.0F, 1.0F, 1.0F};
   private static final float кФ = 0.9F;
   @Nullable
   private static com.mojang.blaze3d.pipeline.TextureTarget beforeHands;
   @Nullable
   private static com.mojang.blaze3d.pipeline.TextureTarget afterHands;
   @Nullable
   private static com.mojang.blaze3d.pipeline.TextureTarget handMask;
   @Nullable
   private static com.mojang.blaze3d.pipeline.TextureTarget trailHistory;
   @Nullable
   private static com.mojang.blaze3d.pipeline.TextureTarget trailWork;
   @Nullable
   private static com.mojang.blaze3d.pipeline.TextureTarget blurWork;
   @Nullable
   private static com.mojang.blaze3d.pipeline.TextureTarget blurResult;
   private static boolean capturePending;
   private static long lastFrameMillis;
   private static float smoothedDeltaSeconds = sg.HandTrailRenderer.INITIAL_FRAME_SECONDS;
   private static float activity;
   private static final long startNanos = System.nanoTime();
   private static float previousYaw;
   private static float previousPitch;
   private static boolean previousRotationValid;
   private static float rightHandActivity;
   private static float leftHandActivity;
   private static final float[] motionTransform = new float[3];
   private static final float ка = 1.4F;
   private static final float ко = 6.0F;
   private static final float ке = 0.04F;
   private static final float ки = 0.15F;
   private static final float к诶 = 0.35F;
   private static float motionShiftX;
   private static float motionShiftY;
   private static float motionScale = 1.0F;
   private static final float NANOS_PER_SECOND = 1.0E9F;
   private static final float YAW_SHIFT_GAIN = 0.35F;
   private static final float PITCH_SHIFT_GAIN = 0.35F;
   private static final float RED_CHANNEL_MAX = 255.0F;
   private static final float GREEN_CHANNEL_MAX = 255.0F;
   private static final float BLUE_CHANNEL_MAX = 255.0F;
   private static final float TRAIL_DECAY_BASE = 0.9F;
   private static final float BLUR_TEXEL_X_SCALE = 0.5F;
   private static final float BLUR_TEXEL_Y_SCALE = 0.5F;
   private static final float MIN_DECAY_BASE = 0.1F;
   private static final float MAX_DECAY_BASE = 0.999F;
   private static final float DECAY_REFERENCE_FPS = 60.0F;
   private static final float MILLIS_PER_SECOND = 1000.0F;
   private static final float DEFAULT_FRAME_SECONDS = 0.016666668F;
   private static final float MAX_MEASURED_FRAME_SECONDS = 0.05F;
   private static final float MIN_FRAME_SECONDS = 0.0069444445F;
   private static final float MAX_FRAME_SECONDS = 0.033333335F;
   private static final float FRAME_TIME_SMOOTHING = 0.1F;
   private static final double ACTIVITY_SPEED_GAIN = 2.2;
   private static final float USE_ACTIVITY_BASE = 0.55F;
   private static final float USE_ACTIVITY_EXTRA_MAX = 0.45F;
   private static final float USE_ACTIVITY_TICK_GAIN = 0.06F;
   private static final float HAND_ACTIVITY_SMOOTHING_RATE = 6.0F;
   private static final float ACTIVITY_SMOOTHING_RATE = 6.0F;
   private static final double TICKS_PER_SECOND = 20.0;
   private static final double MAX_MOTION_SPEED = 6.0;
   private static final double CLAMPED_MOTION_SPEED = 6.0;
   private static final double MOTION_HALF_FOV_FACTOR = 0.5;
   private static final float MOTION_X_PROJECTION_SCALE = 2.8F;
   private static final float MIN_MOTION_SHIFT_X = -0.04F;
   private static final float MAX_MOTION_SHIFT_X = 0.04F;
   private static final float MOTION_Y_PROJECTION_SCALE = 2.8F;
   private static final float MIN_MOTION_SHIFT_Y = -0.04F;
   private static final float MAX_MOTION_SHIFT_Y = 0.04F;
   private static final float MOTION_DEPTH_SCALE = 1.4F;
   private static final float MIN_MOTION_SCALE = 0.96F;
   private static final float MAX_MOTION_SCALE = 1.04F;
   private static final float MOTION_SMOOTHING_TIME_SECONDS = 0.15F;
   private static final double YAW_HALF_FOV_FACTOR = 0.5;
   private static final float MIN_YAW_SHIFT = -0.25F;
   private static final float MAX_YAW_SHIFT = 0.25F;
   private static final double PITCH_HALF_FOV_FACTOR = 0.5;
   private static final float MIN_PITCH_SHIFT = -0.25F;
   private static final float MAX_PITCH_SHIFT = 0.25F;
   private static final float QUAD_BOTTOM_LEFT_X = -1.0F;
   private static final float QUAD_BOTTOM_LEFT_Y = -1.0F;
   private static final float QUAD_TOP_LEFT_X = -1.0F;
   private static final float QUAD_BOTTOM_RIGHT_Y = -1.0F;
   private static final float INITIAL_FRAME_SECONDS = 0.016666668F;

   private static void ensureBlurTargets(int width, int height) {
      if (blurWork == null) {
         blurWork = createTarget(width, height, true);
         blurResult = createTarget(width, height, true);
      } else if (blurWork.width != width || blurWork.height != height) {
         blurWork.resize(width, height);
         blurResult.resize(width, height);
      }
   }

   private static void ensureCaptureTargets(int width, int height) {
      int halfWidth = halfDimension(width);
      int halfHeight = halfDimension(height);
      if (beforeHands == null) {
         beforeHands = createTarget(width, height, true);
         afterHands = createTarget(width, height, true);
         handMask = createTarget(halfWidth, halfHeight, true);
         trailHistory = createTarget(halfWidth, halfHeight, true);
         trailWork = createTarget(halfWidth, halfHeight, true);
      } else if (afterHands.width != width || afterHands.height != height) {
         beforeHands.resize(width, height);
         afterHands.resize(width, height);
         handMask.resize(halfWidth, halfHeight);
         trailHistory.resize(halfWidth, halfHeight);
         trailWork.resize(halfWidth, halfHeight);
      }
   }

   private static void restoreRenderState() {
      RenderSystem.enableDepthTest();
      RenderSystem.enableCull();
      RenderSystem.defaultBlendFunc();
      RenderSystem.disableBlend();
   }

   private static float yawShift(Minecraft minecraft, int width, int height) {
      float yaw = CameraRotationHandler.getYaw();
      float shift = 0.0F;
      if (previousRotationValid) {
         float yawDelta = Mth.wrapDegrees(yaw - previousYaw);
         double fov = minecraft.options.fov().get().intValue();
         float tanHalfFov = (float)Math.tan(Math.toRadians(Math.max(1.0, fov)) * YAW_HALF_FOV_FACTOR);
         float aspect = height > 0 ? (float)width / height : 1.0F;
         shift = Mth.clamp(
            (float)Math.toRadians(yawDelta) / (2.0F * tanHalfFov * aspect), MIN_YAW_SHIFT, MAX_YAW_SHIFT
         );
      }

      previousYaw = yaw;
      return shift;
   }

   private static float rightHandActivity() {
      return rightHandActivity;
   }

   public static void renderAfterHands() {
      if (canRender() && capturePending && !sg.HandTrailShaders.hasCompileFailure()) {
         Minecraft minecraft = Minecraft.getInstance();
         RenderTarget mainTarget = minecraft.getMainRenderTarget();
         int width = mainTarget.width;
         int height = mainTarget.height;
         ensureCaptureTargets(width, height);
         capturePending = false;
         prepareRenderState();
         copyTexture(mainTarget.getColorTextureId(), afterHands);
         sg.RenderEffectSettings settings = sg.RenderEffectSettings.get();
         float deltaSeconds = frameDeltaSeconds();
         float elapsedSeconds = (float)(System.nanoTime() - startNanos) / NANOS_PER_SECOND;
         float handActivity = updateHandActivity(minecraft, deltaSeconds);
         float[] motion = updateMotionTransform(
            minecraft, deltaSeconds, width, height
         );
         float shiftX = yawShift(minecraft, width, height) * YAW_SHIFT_GAIN
            + motion[0];
         float shiftY = pitchShift(minecraft, width, height) * PITCH_SHIFT_GAIN
            + motion[1];
         float red = (settings.smokeColor >> 16 & 0xFF) / RED_CHANNEL_MAX;
         float green = (settings.smokeColor >> 8 & 0xFF) / GREEN_CHANNEL_MAX;
         float blue = (settings.smokeColor & 0xFF) / BLUE_CHANNEL_MAX;
         handMask.bindWrite(true);
         RenderSystem.disableBlend();
         RenderSystem.setShaderTexture(0, beforeHands.getColorTextureId());
         RenderSystem.setShaderTexture(1, afterHands.getColorTextureId());
         sg.HandTrailShaders.bindMask();
         drawFullscreenQuad();
         trailWork.bindWrite(true);
         RenderSystem.disableBlend();
         RenderSystem.setShaderTexture(0, trailHistory.getColorTextureId());
         RenderSystem.setShaderTexture(1, afterHands.getColorTextureId());
         RenderSystem.setShaderTexture(2, handMask.getColorTextureId());
         sg.HandTrailShaders.bindTrail(
            halfDimension(width),
            halfDimension(height),
            elapsedSeconds,
            settings.smokeSpeed,
            settings.smokeBlur,
            handActivity,
            frameDecay(TRAIL_DECAY_BASE, deltaSeconds),
            shiftX,
            shiftY,
            motion[2],
            rightHandActivity(),
            leftHandActivity(),
            red,
            green,
            blue
         );
         drawFullscreenQuad();
         int blurredTexture = blurTrail(
            halfDimension(width), halfDimension(height), trailWork.getColorTextureId(), settings.smokeBlur
         );
         mainTarget.bindWrite(true);
         RenderSystem.disableBlend();
         RenderSystem.setShaderTexture(0, afterHands.getColorTextureId());
         RenderSystem.setShaderTexture(1, blurredTexture);
         RenderSystem.setShaderTexture(2, handMask.getColorTextureId());
         sg.HandTrailShaders.bindComposite(
            width,
            height,
            handActivity,
            red,
            green,
            blue
         );
         drawFullscreenQuad();
         com.mojang.blaze3d.pipeline.TextureTarget previousHistory = trailHistory;
         trailHistory = trailWork;
         trailWork = previousHistory;
         restoreRenderState();
         mainTarget.bindWrite(true);
      } else {
         capturePending = false;
      }
   }

   public static void disposeTargets() {
      if (RenderSystem.isOnRenderThread()) {
         for (com.mojang.blaze3d.pipeline.TextureTarget target : new com.mojang.blaze3d.pipeline.TextureTarget[]{beforeHands, afterHands, handMask, trailHistory, trailWork, blurWork, blurResult}) {
            if (target != null) {
               target.destroyBuffers();
            }
         }

         beforeHands = null;
         afterHands = null;
         handMask = null;
         trailHistory = null;
         trailWork = null;
         blurWork = null;
         blurResult = null;
         capturePending = false;
      }
   }

   private static float frameDecay(float base, float deltaSeconds) {
      float clampedBase = Mth.clamp(base, MIN_DECAY_BASE, MAX_DECAY_BASE);
      return (float)Math.pow(clampedBase, deltaSeconds * DECAY_REFERENCE_FPS);
   }

   private static float pitchShift(Minecraft minecraft, int width, int height) {
      float pitch = CameraRotationHandler.getPitch();
      float shift = 0.0F;
      if (previousRotationValid) {
         float pitchDelta = pitch - previousPitch;
         double fov = minecraft.options.fov().get().intValue();
         float tanHalfFov = (float)Math.tan(Math.toRadians(Math.max(1.0, fov)) * PITCH_HALF_FOV_FACTOR);
         shift = Mth.clamp(-((float)Math.toRadians(pitchDelta)) / (2.0F * tanHalfFov), MIN_PITCH_SHIFT, MAX_PITCH_SHIFT);
      }

      previousPitch = pitch;
      previousRotationValid = true;
      return shift;
   }

   private static float[] updateMotionTransform(
      Minecraft minecraft, float deltaSeconds, int width, int height
   ) {
      motionTransform[0] = 0.0F;
      motionTransform[1] = 0.0F;
      motionTransform[2] = 1.0F;
      LocalPlayer player = minecraft.player;
      if (player == null) {
         motionShiftX = 0.0F;
         motionShiftY = 0.0F;
         motionScale = 1.0F;
         return motionTransform;
      }

      Vec3 velocity = player.getDeltaMovement().scale(TICKS_PER_SECOND);
      double speed = velocity.length();
      if (speed > MAX_MOTION_SPEED) {
         velocity = velocity.scale(CLAMPED_MOTION_SPEED / speed);
      }

      velocity = velocity.scale(deltaSeconds);
      Camera camera = minecraft.gameRenderer.getMainCamera();
      Vector3f left = camera.getLeftVector();
      Vector3f up = camera.getUpVector();
      Vector3f look = camera.getLookVector();
      float motionX = (float)(
         -(
            velocity.x * left.x
               + velocity.y * left.y
               + velocity.z * left.z
         )
      );
      float motionY = (float)(
         velocity.x * up.x
            + velocity.y * up.y
            + velocity.z * up.z
      );
      float motionZ = (float)(
         velocity.x * look.x
            + velocity.y * look.y
            + velocity.z * look.z
      );
      double fov = minecraft.options.fov().get().intValue();
      float tanHalfFov = (float)Math.tan(Math.toRadians(Math.max(1.0, fov)) * MOTION_HALF_FOV_FACTOR);
      float aspect = height > 0 ? (float)width / height : 1.0F;
      float targetShiftX = Mth.clamp(motionX / (MOTION_X_PROJECTION_SCALE * tanHalfFov * aspect), MIN_MOTION_SHIFT_X, MAX_MOTION_SHIFT_X);
      float targetShiftY = Mth.clamp(motionY / (MOTION_Y_PROJECTION_SCALE * tanHalfFov), MIN_MOTION_SHIFT_Y, MAX_MOTION_SHIFT_Y);
      float targetScale = Mth.clamp(1.0F - motionZ / MOTION_DEPTH_SCALE, MIN_MOTION_SCALE, MAX_MOTION_SCALE);
      float smoothing = 1.0F - (float)Math.exp(-deltaSeconds / MOTION_SMOOTHING_TIME_SECONDS);
      motionShiftX = motionShiftX + (targetShiftX - motionShiftX) * smoothing;
      motionShiftY = motionShiftY + (targetShiftY - motionShiftY) * smoothing;
      motionScale = motionScale + (targetScale - motionScale) * smoothing;
      motionTransform[0] = motionShiftX;
      motionTransform[1] = motionShiftY;
      motionTransform[2] = motionScale;
      return motionTransform;
   }

   private static void blurPass(
      boolean firstProgram,
      com.mojang.blaze3d.pipeline.TextureTarget target,
      int texture,
      float radius,
      int width,
      int height,
      @Nullable float[] tint
   ) {
      target.bindWrite(true);
      RenderSystem.disableBlend();
      RenderSystem.setShaderTexture(0, texture);
      sg.HandTrailShaders.bindKawase(
         firstProgram,
         radius,
         BLUR_TEXEL_X_SCALE / width,
         BLUR_TEXEL_Y_SCALE / height,
         width,
         height,
         tint
      );
      drawFullscreenQuad();
   }

   private static int blurTrail(int width, int height, int texture, float strength) {
      ensureBlurTargets(width, height);
      float radius = Math.max(1.0F, 1.0F + strength);
      blurPass(true, blurWork, texture, radius, width, height, null);
      blurPass(true, blurResult, blurWork.getColorTextureId(), radius * 2.0F, width, height, null);
      blurPass(false, blurWork, blurResult.getColorTextureId(), radius * 2.0F, width, height, WHITE_TINT);
      blurPass(false, blurResult, blurWork.getColorTextureId(), radius, width, height, WHITE_TINT);
      return blurResult.getColorTextureId();
   }

   private static float updateHandActivity(Minecraft minecraft, float deltaSeconds) {
      LocalPlayer player = minecraft.player;
      float rightActivity = 0.0F;
      float leftActivity = 0.0F;
      if (player != null) {
         double velocityX = player.getDeltaMovement().x;
         double velocityZ = player.getDeltaMovement().z;
         float movementActivity = (float)Math.min(
            1.0, Math.sqrt(velocityX * velocityX + velocityZ * velocityZ) * ACTIVITY_SPEED_GAIN
         );
         rightActivity = movementActivity;
         leftActivity = movementActivity;
         if (player.swinging) {
            float swingActivity = 1.0F - Math.min(1.0F, player.getAttackAnim(1.0F));
            if (isRightHand(player, player.swingingArm)) {
               rightActivity = Math.max(rightActivity, swingActivity);
            } else {
               leftActivity = Math.max(leftActivity, swingActivity);
            }
         }

         if (player.isUsingItem()) {
            float useActivity = USE_ACTIVITY_BASE + Math.min(USE_ACTIVITY_EXTRA_MAX, player.getTicksUsingItem() * USE_ACTIVITY_TICK_GAIN);
            if (isRightHand(player, player.getUsedItemHand())) {
               rightActivity = Math.max(rightActivity, useActivity);
            } else {
               leftActivity = Math.max(leftActivity, useActivity);
            }
         }
      }

      float smoothing = 1.0F - (float)Math.exp(-deltaSeconds * HAND_ACTIVITY_SMOOTHING_RATE);
      rightHandActivity = rightHandActivity + (rightActivity - rightHandActivity) * smoothing;
      leftHandActivity = leftHandActivity + (leftActivity - leftHandActivity) * smoothing;
      float combinedActivity = Math.max(rightActivity, leftActivity);
      activity = activity + (combinedActivity - activity) * (1.0F - (float)Math.exp(-deltaSeconds * ACTIVITY_SMOOTHING_RATE));
      return activity;
   }

   private static void drawFullscreenQuad() {
      BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_TEX_COLOR);
      buffer.addVertex(QUAD_BOTTOM_LEFT_X, QUAD_BOTTOM_LEFT_Y, 0.0F).setUv(0.0F, 0.0F).setColor(-1);
      buffer.addVertex(QUAD_TOP_LEFT_X, 1.0F, 0.0F).setUv(0.0F, 1.0F).setColor(-1);
      buffer.addVertex(1.0F, 1.0F, 0.0F).setUv(1.0F, 1.0F).setColor(-1);
      buffer.addVertex(1.0F, QUAD_BOTTOM_RIGHT_Y, 0.0F).setUv(1.0F, 0.0F).setColor(-1);
      MeshData mesh = buffer.build();
      if (mesh != null) {
         com.mojang.blaze3d.vertex.BufferUploader.drawWithShader(mesh);
      }
   }

   private static int halfDimension(int dimension) {
      return Math.max(1, dimension / 2);
   }

   private static boolean canRender() {
      Minecraft minecraft = Minecraft.getInstance();
      return sg.RenderEffectSettings.get().smokeEnabled && minecraft.getWindow().getWidth() > 0 && minecraft.getWindow().getHeight() > 0;
   }

   private static float frameDeltaSeconds() {
      long now = System.currentTimeMillis();
      float measuredDeltaSeconds = lastFrameMillis > 0L ? (float)(now - lastFrameMillis) / MILLIS_PER_SECOND : DEFAULT_FRAME_SECONDS;
      lastFrameMillis = now;
      if (measuredDeltaSeconds <= 0.0F || measuredDeltaSeconds > MAX_MEASURED_FRAME_SECONDS) {
         measuredDeltaSeconds = smoothedDeltaSeconds;
      }

      measuredDeltaSeconds = Mth.clamp(measuredDeltaSeconds, MIN_FRAME_SECONDS, MAX_FRAME_SECONDS);
      smoothedDeltaSeconds = smoothedDeltaSeconds + (measuredDeltaSeconds - smoothedDeltaSeconds) * FRAME_TIME_SMOOTHING;
      return smoothedDeltaSeconds;
   }

   public static boolean isEnabled() {
      return sg.RenderEffectSettings.get().smokeEnabled;
   }

   private static float leftHandActivity() {
      return leftHandActivity;
   }

   private static void copyTexture(int texture, com.mojang.blaze3d.pipeline.TextureTarget target) {
      target.bindWrite(true);
      RenderSystem.disableBlend();
      RenderSystem.setShaderTexture(0, texture);
      sg.HandTrailShaders.bindBlit();
      drawFullscreenQuad();
   }

   public static void captureBeforeHands() {
      if (canRender() && !sg.HandTrailShaders.hasCompileFailure()) {
         RenderTarget mainTarget = Minecraft.getInstance().getMainRenderTarget();
         ensureCaptureTargets(mainTarget.width, mainTarget.height);
         prepareRenderState();
         copyTexture(mainTarget.getColorTextureId(), beforeHands);
         restoreRenderState();
         mainTarget.bindWrite(true);
         capturePending = true;
      }
   }

   private static void prepareRenderState() {
      RenderSystem.disableDepthTest();
      RenderSystem.disableCull();
      RenderSystem.disableBlend();
   }

   private static com.mojang.blaze3d.pipeline.TextureTarget createTarget(int width, int height, boolean linearFiltering) {
      com.mojang.blaze3d.pipeline.TextureTarget target = new com.mojang.blaze3d.pipeline.TextureTarget(width, height, false);
      target.setClearColor(0.0F, 0.0F, 0.0F, 0.0F);
      if (linearFiltering) {
         target.setFilterMode(9729);
      }

      return target;
   }

   private static boolean isRightHand(LocalPlayer player, InteractionHand hand) {
      HumanoidArm arm = hand == InteractionHand.MAIN_HAND
         ? player.getMainArm()
         : player.getMainArm().getOpposite();
      return arm == HumanoidArm.RIGHT;
   }
}
