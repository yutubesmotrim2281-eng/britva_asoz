package sg;

import britva.client.render.particle.HitParticleAtlas;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.awt.Color;
import java.util.List;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public final class JumpRingRenderer {
   private static final int intValue3 = 128;
   private static final float SEGMENT_CHORD_LENGTH_FACTOR = (float)(sg.JumpRingRenderer.CHORD_LENGTH_SCALE * Math.sin(sg.JumpRingRenderer.HALF_SEGMENT_ANGLE));
   private static final float цС = 0.3F;
   private static final float цЗ = 2.0F;
   private static final float[] surfaceNormal = new float[2];
   private static final int intValue4 = 8;
   private static final float цЮ = 2.4F;
   private static final int intValue = 8;
   private static final float цЛ = 0.7F;
   private static final float ц_ = 0.22F;
   private static final float цм = 0.5F;
   private static final float цШ = 0.45F;
   private static final float цд = 0.4F;
   private static final float ач = 0.65F;
   private static final float аЬ = 0.3F;
   private static final int intValue2 = 32;
   private static final float аБ = 14.0F;
   private static final float[] bandFractions = new float[9];
   private static final float BAND_SIGMA = 2.4F;
   private static final float MIN_RING_RADIUS = 0.05F;
   private static final float MIN_RING_THICKNESS = 0.02F;
   private static final float THICKNESS_FADE = 0.5F;
   private static final float SPECIAL_RING_THICKNESS_BASE = 0.8F;
   private static final float SPECIAL_RING_THICKNESS_SCALE = 0.7F;
   private static final float FADE_IN_END_PROGRESS = 0.1F;
   private static final float FADE_IN_DURATION = 0.1F;
   private static final float RING_ALPHA_CUTOFF = 0.002F;
   private static final float EDGE_MOTION_AMPLITUDE = 0.05F;
   private static final float EDGE_MOTION_FADE = 0.5F;
   private static final float FLASH_END_PROGRESS = 0.3F;
   private static final float SEGMENT_START_DIVISOR = 128.0F;
   private static final float SEGMENT_END_DIVISOR = 128.0F;
   private static final double SEGMENT_START_FULL_TURN = Math.PI * 2;
   private static final double SEGMENT_END_FULL_TURN = Math.PI * 2;
   private static final float SEGMENT_START_COLOR_PHASE_DEGREES = 360.0F;
   private static final float SEGMENT_END_COLOR_PHASE_DEGREES = 360.0F;
   private static final float START_MIN_VIEW_ANGLE_FACTOR = 0.3F;
   private static final float END_MIN_VIEW_ANGLE_FACTOR = 0.3F;
   private static final float ECHO_START_THICKNESS_FACTOR = 0.65F;
   private static final float ECHO_END_THICKNESS_FACTOR = 0.65F;
   private static final float ECHO_ALPHA_FACTOR = 0.4F;
   private static final float ECHO_HOT_EDGE_FACTOR = 0.5F;
   private static final float START_SPLASH_CUTOFF = 0.002F;
   private static final float END_SPLASH_CUTOFF = 0.002F;
   private static final float START_SPLASH_HOT_EDGE_FACTOR = 0.5F;
   private static final float START_SPLASH_ALPHA_FACTOR = 0.45F;
   private static final float END_SPLASH_HOT_EDGE_FACTOR = 0.5F;
   private static final float END_SPLASH_ALPHA_FACTOR = 0.45F;
   private static final float START_COLLISION_LIMIT_PADDING_FACTOR = 0.5F;
   private static final float END_COLLISION_LIMIT_PADDING_FACTOR = 0.5F;
   private static final float START_SOFT_EDGE_PADDING_FACTOR = 0.5F;
   private static final float END_SOFT_EDGE_PADDING_FACTOR = 0.5F;
   private static final float FLASH_DURATION_PROGRESS = 0.3F;
   private static final float FLASH_ALPHA_CUTOFF = 0.004F;
   private static final float FLASH_STRENGTH_BASE = 0.5F;
   private static final float FLASH_STRENGTH_SCALE = 1.2F;
   private static final float FLASH_STRENGTH_START = 0.35F;
   private static final float FLASH_STRENGTH_PROGRESS_SCALE = 0.65F;
   private static final float FLASH_RADIUS_FACTOR = 0.1F;
   private static final float FLASH_RADIUS_START = 0.6F;
   private static final float FLASH_RADIUS_PROGRESS_SCALE = 0.9F;
   private static final float FLASH_OUTER_RADIUS_START = 1.6F;
   private static final float FLASH_OUTER_RADIUS_PROGRESS_SCALE = 1.2F;
   private static final float FLASH_WHITENING = 0.45F;
   private static final double FLASH_START_SEGMENT_DIVISOR = 32.0;
   private static final double FLASH_START_FULL_TURN = Math.PI * 2;
   private static final double FLASH_END_SEGMENT_DIVISOR = 32.0;
   private static final double FLASH_END_FULL_TURN = Math.PI * 2;
   private static final float MIN_SPLASH_COLLISION_WEIGHT = 0.05F;
   private static final float MIN_SPLASH_TRANSITION_SCALE = 0.05F;
   private static final float SPLASH_TRANSITION_RADIUS_FACTOR = 0.22F;
   private static final float MAX_SPLASH_COLLISION_WEIGHT = 0.5F;
   private static final float SPLASH_CURVE_SCALE = 4.0F;
   private static final float MIN_ECHO_COLLISION_WEIGHT = 0.05F;
   private static final float MIN_ECHO_FADE_RADIUS = 0.05F;
   private static final float ECHO_FADE_SCALE = 1.6F;
   private static final float EDGE_MOTION_SEGMENT_DIVISOR = 128.0F;
   private static final float EDGE_MOTION_FULL_TURN = (float) (Math.PI * 2);
   private static final float EDGE_MOTION_FIRST_FREQUENCY = 3.0F;
   private static final float EDGE_MOTION_FIRST_WEIGHT = 0.6F;
   private static final float EDGE_MOTION_SECOND_FREQUENCY = 7.0F;
   private static final float EDGE_MOTION_SECOND_TIME_SCALE = 1.7F;
   private static final float EDGE_MOTION_SECOND_WEIGHT = 0.4F;
   private static final float MIN_CAMERA_DISTANCE = 1.0E-6F;
   private static final float MIN_VIEW_ANGLE_ALPHA = 0.3F;
   private static final float WALL_EDGE_SMOOTHSTEP_SCALE = 3.0F;
   private static final float MIN_SURFACE_HEIGHT_DIFFERENCE = 1.0E-4F;
   private static final float MIN_SURFACE_RADIUS = 0.05F;
   private static final float MIN_SURFACE_SLOPE_ALPHA = 0.35F;
   private static final float MAX_WALL_BOUNCE_DISTANCE = 0.7F;
   private static final float MAX_WALL_BOUNCE_RADIUS_FRACTION = 0.25F;
   private static final float MILLIS_PER_SECOND = 1000.0F;
   private static final float SPARK_COUNT_RADIUS_SCALE = 14.0F;
   private static final float SPARK_SPAWN_PROGRESS_MIN = 0.02F;
   private static final float SPARK_SPAWN_PROGRESS_RANGE = 0.55F;
   private static final float SPARK_LIFETIME_MIN = 0.35F;
   private static final float SPARK_LIFETIME_RANGE = 0.5F;
   private static final float SPARK_SEGMENT_RANGE = 128.0F;
   private static final double SPARK_SEGMENT_DIVISOR = 128.0;
   private static final double SPARK_FULL_TURN = Math.PI * 2;
   private static final float SPARK_RADIAL_SPEED_MIN = 0.4F;
   private static final float SPARK_RADIAL_SPEED_RANGE = 1.2F;
   private static final float SPARK_UPWARD_SPEED_MIN = 1.2F;
   private static final float SPARK_UPWARD_SPEED_RANGE = 1.8F;
   private static final float SPARK_GRAVITY_FACTOR = 7.0F;
   private static final float SPARK_MIN_HEIGHT = -0.05F;
   private static final float SPARK_MAX_DISTANCE = 64.0F;
   private static final float SPARK_ALPHA_CUTOFF = 0.01F;
   private static final float SPARK_COLOR_SEGMENT_DIVISOR = 128.0F;
   private static final float SPARK_COLOR_PHASE_DEGREES = 360.0F;
   private static final float SPARK_WHITENING = 0.55F;
   private static final float SPARK_SIZE_MIN = 0.05F;
   private static final float SPARK_SIZE_RANGE = 0.07F;
   private static final float SPARK_ROTATION_RANGE = 360.0F;
   private static final int HASH_SEED_MULTIPLIER = 374761393;
   private static final int HASH_INDEX_MULTIPLIER = 668265263;
   private static final int HASH_AVALANCHE_MULTIPLIER = 1274126177;
   private static final int HASH_MASK = 16777215;
   private static final float HASH_UNIT_DIVISOR = 1.6777216E7F;
   private static final float INNER_BAND_WHITENING_FACTOR = 0.75F;
   private static final float WHITE_RED = 255.0F;
   private static final float WHITE_GREEN = 255.0F;
   private static final float WHITE_BLUE = 255.0F;
   private static final int WHITEN_ALPHA_MASK = -16777216;
   private static final int RING_OPAQUE_ALPHA = -16777216;
   private static final long RAINBOW_MILLIS_PER_DEGREE = 8L;
   private static final long RAINBOW_CYCLE_DEGREES = 360L;
   private static final int RAINBOW_OPAQUE_ALPHA = -16777216;
   private static final float RAINBOW_HUE_DIVISOR = 360.0F;
   private static final int RAINBOW_RGB_MASK = 16777215;
   private static final long COLOR_CYCLE_MILLIS_PER_DEGREE = 8L;
   private static final long COLOR_CYCLE_DEGREES = 360L;
   private static final float COLOR_BLEND_HALF_CYCLE = 180.0F;
   private static final int DARKEN_ALPHA_MASK = -16777216;
   private static final int ALPHA_RGB_MASK = 16777215;
   private static final double CHORD_LENGTH_SCALE = 2.0;
   private static final double HALF_SEGMENT_ANGLE = 0.02454369260617026;
   private static final float BAND_SUBDIVISION_DIVISOR = 8.0F;

   private static int bandColor(
      int color, float alpha, float opacity, float hotEdge, float bandFraction
   ) {
      int fadedColor = withAlpha(color, alpha * opacity);
      if (hotEdge <= 0.0F) {
         return fadedColor;
      }

      float whitening = alpha
         * alpha
         * alpha
         * hotEdge
         * (bandFraction < 0.0F ? INNER_BAND_WHITENING_FACTOR : 1.0F);
      return whiten(fadedColor, whitening);
   }

   private static float bounceRadius(float radius, float collisionRadius, float bounce) {
      float overshoot = radius - collisionRadius;
      return overshoot <= 0.0F
         ? radius
         : collisionRadius - Math.min(Math.min(overshoot * bounce, MAX_WALL_BOUNCE_DISTANCE), collisionRadius * MAX_WALL_BOUNCE_RADIUS_FRACTION);
   }

   private static int darken(int color, float amount) {
      int red = Math.round((color >> 16 & 0xFF) * (1.0F - amount));
      int green = Math.round((color >> 8 & 0xFF) * (1.0F - amount));
      int blue = Math.round((color & 0xFF) * (1.0F - amount));
      return color & DARKEN_ALPHA_MASK | red << 16 | green << 8 | blue;
   }

   private static float edgeMotionFactor(sg.JumpRingSystem.Ring ring, int segmentIndex, float amplitude) {
      if (amplitude <= 0.0F) {
         return 1.0F;
      }

      float angle = segmentIndex / EDGE_MOTION_SEGMENT_DIVISOR * EDGE_MOTION_FULL_TURN;
      return 1.0F
         + amplitude
            * (
               Mth.sin(angle * EDGE_MOTION_FIRST_FREQUENCY + ring.wavePhase) * EDGE_MOTION_FIRST_WEIGHT
                  + Mth.sin(angle * EDGE_MOTION_SECOND_FREQUENCY - ring.wavePhase * EDGE_MOTION_SECOND_TIME_SCALE) * EDGE_MOTION_SECOND_WEIGHT
            );
   }

   private static int ringColor(sg.RenderEffectSettingsSnapshot settings, int colorPhase, float alpha) {
      if (settings.jumpRingColorMode == sg.JumpRingColorMode.RAINBOW) {
         return withAlpha(rainbowColor(colorPhase), alpha);
      }

      int color = settings.jumpRingColor | RING_OPAQUE_ALPHA;
      int darkenedColor = darken(color, Mth.clamp(settings.jumpRingDarkening, 0.0F, 1.0F));
      return color == darkenedColor
         ? withAlpha(color, alpha)
         : withAlpha(cycleColors(colorPhase, color, darkenedColor), alpha);
   }

   private static float viewAngleAlpha(
      sg.JumpRingSystem.Ring ring,
      int segmentIndex,
      float radius,
      float cosAngle,
      float sinAngle,
      double originX,
      double originY,
      double originZ
   ) {
      ring.sampleSurfaceNormal(segmentIndex, radius, surfaceNormal);
      float radialDistance = ring.getRadialDistance(segmentIndex, radius);
      float height = ring.getHeight(segmentIndex, radius);
      float x = (float)(originX + cosAngle * radialDistance);
      float y = (float)(originY + height);
      float z = (float)(originZ + sinAngle * radialDistance);
      float distance = (float)Math.sqrt(
         x * x
            + y * y
            + z * z
      );
      if (distance <= MIN_CAMERA_DISTANCE) {
         return 1.0F;
      }

      float normalDotView = surfaceNormal[0] * cosAngle * x
         + surfaceNormal[1] * y
         + surfaceNormal[0] * sinAngle * z;
      return Mth.clamp(Math.abs(normalDotView / distance), MIN_VIEW_ANGLE_ALPHA, 1.0F);
   }

   private static int cycleColors(int colorPhase, int firstColor, int secondColor) {
      int phase = (int)((System.currentTimeMillis() / COLOR_CYCLE_MILLIS_PER_DEGREE + colorPhase) % COLOR_CYCLE_DEGREES);
      if (phase >= 180) {
         phase = 360 - phase;
      }

      return lerpColor(firstColor, secondColor, phase / COLOR_BLEND_HALF_CYCLE);
   }

   public static void render(Camera camera, float partialTick) {
      sg.RenderEffectSettingsSnapshot settings = sg.RenderEffectSettingsSnapshot.refreshAndGet();
      List<sg.JumpRingSystem.Ring> rings = sg.JumpRingSystem.getRings();
      if (settings.jumpRingsEnabled && !rings.isEmpty() && sg.JumpBandShader.isAvailable()) {
         float lifespanMillis = Math.max(1.0F, settings.jumpRingLifespanMillis);
         float glowWidth = Math.max(1.0F, settings.jumpRingGlowWidth);
         float glowStrength = Mth.clamp(settings.jumpRingGlowStrength, 0.0F, 1.0F);

         for (int ringIndex = rings.size() - 1; ringIndex >= 0; ringIndex--) {
            if (rings.get(ringIndex).progress(lifespanMillis) > 1.0F) {
               rings.remove(ringIndex);
            }
         }

         if (!rings.isEmpty()) {
            sg.JumpBandShader.setBandSigma(BAND_SIGMA);
            Vec3 cameraPosition = camera.getPosition();
            BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_TEX_COLOR);

            for (sg.JumpRingSystem.Ring ring : rings) {
               appendRing(
                  buffer,
                  settings,
                  ring,
                  cameraPosition,
                  ring.progress(lifespanMillis)
               );
            }

            MeshData mesh = buffer.build();
            if (mesh != null) {
               RenderType.jumpCircle().draw(mesh);
            }

            if (settings.jumpRingSparks) {
               renderSparks(camera, settings, rings, lifespanMillis);
            }
         }
      }
   }

   private static int lerpColor(int firstColor, int secondColor, float progress) {
      float clampedProgress = Mth.clamp(progress, 0.0F, 1.0F);
      int alpha = lerpChannel(clampedProgress, firstColor >>> 24, secondColor >>> 24);
      int red = lerpChannel(clampedProgress, firstColor >> 16 & 0xFF, secondColor >> 16 & 0xFF);
      int green = lerpChannel(clampedProgress, firstColor >> 8 & 0xFF, secondColor >> 8 & 0xFF);
      int blue = lerpChannel(clampedProgress, firstColor & 0xFF, secondColor & 0xFF);
      return alpha << 24 | red << 16 | green << 8 | blue;
   }

   private static int rainbowColor(int colorPhase) {
      int hueDegrees = (int)((System.currentTimeMillis() / RAINBOW_MILLIS_PER_DEGREE + colorPhase) % RAINBOW_CYCLE_DEGREES);
      return RAINBOW_OPAQUE_ALPHA | Color.HSBtoRGB(hueDegrees / RAINBOW_HUE_DIVISOR, 1.0F, 1.0F) & RAINBOW_RGB_MASK;
   }

   private static int whiten(int color, float amount) {
      float clampedAmount = Mth.clamp(amount, 0.0F, 1.0F);
      if (clampedAmount <= 0.0F) {
         return color;
      }

      int red = Mth.clamp(Math.round(Mth.lerp(clampedAmount, color >> 16 & 0xFF, WHITE_RED)), 0, 255);
      int green = Mth.clamp(Math.round(Mth.lerp(clampedAmount, color >> 8 & 0xFF, WHITE_GREEN)), 0, 255);
      int blue = Mth.clamp(Math.round(Mth.lerp(clampedAmount, color & 0xFF, WHITE_BLUE)), 0, 255);
      return color & WHITEN_ALPHA_MASK | red << 16 | green << 8 | blue;
   }

   private static int withAlpha(int color, float alpha) {
      int effectiveAlpha = Mth.clamp(Math.round((color >>> 24) * alpha), 0, 255);
      return effectiveAlpha << 24 | color & ALPHA_RGB_MASK;
   }

   private static float wallSplashStrength(
      float collisionWeight, float radius, float collisionRadius, float maxRadius, float splash
   ) {
      if (collisionWeight <= MIN_SPLASH_COLLISION_WEIGHT) {
         return 0.0F;
      }

      float progress = Mth.clamp((radius - collisionRadius) / Math.max(MIN_SPLASH_TRANSITION_SCALE, maxRadius * SPLASH_TRANSITION_RADIUS_FACTOR), 0.0F, 1.0F);
      return !(progress <= 0.0F) && !(progress >= 1.0F)
         ? Math.min(collisionWeight, MAX_SPLASH_COLLISION_WEIGHT) * SPLASH_CURVE_SCALE * progress * (1.0F - progress) * splash
         : 0.0F;
   }

   private static void appendFlash(
      BufferBuilder buffer,
      sg.JumpRingSystem.Ring ring,
      double originX,
      double originY,
      double originZ,
      float progress,
      int color,
      float alpha
   ) {
      float flashProgress = Mth.clamp(progress / FLASH_DURATION_PROGRESS, 0.0F, 1.0F);
      float flashAlpha = (1.0F - flashProgress) * (1.0F - flashProgress) * alpha;
      if (!(flashAlpha <= FLASH_ALPHA_CUTOFF)) {
         float flashStrength = (FLASH_STRENGTH_BASE + FLASH_STRENGTH_SCALE * ring.getImpactIntensity()) * (FLASH_STRENGTH_START + FLASH_STRENGTH_PROGRESS_SCALE * flashProgress);
         float innerRadius = ring.radius * FLASH_RADIUS_FACTOR * (FLASH_RADIUS_START + FLASH_RADIUS_PROGRESS_SCALE * flashProgress);
         float outerRadius = innerRadius * (FLASH_OUTER_RADIUS_START + FLASH_OUTER_RADIUS_PROGRESS_SCALE * flashProgress);
         int flashColor = withAlpha(whiten(color, FLASH_WHITENING), flashAlpha);

         for (int segmentIndex = 0; segmentIndex < 32; segmentIndex++) {
            double startAngle = segmentIndex / FLASH_START_SEGMENT_DIVISOR * FLASH_START_FULL_TURN;
            double endAngle = (segmentIndex + 1) / FLASH_END_SEGMENT_DIVISOR * FLASH_END_FULL_TURN;
            float startCos = (float)Math.cos(startAngle);
            float startSin = (float)Math.sin(startAngle);
            float endCos = (float)Math.cos(endAngle);
            float endSin = (float)Math.sin(endAngle);
            appendRaisedStrip(
               buffer,
               originX,
               originZ,
               startCos,
               startSin,
               endCos,
               endSin,
               innerRadius,
               innerRadius,
               (float)originY,
               (float)originY,
               flashStrength,
               flashStrength,
               flashColor,
               flashColor,
               outerRadius - innerRadius
            );
         }
      }
   }

   private static void appendRing(
      BufferBuilder buffer,
      sg.RenderEffectSettingsSnapshot settings,
      sg.JumpRingSystem.Ring ring,
      Vec3 cameraPosition,
      float progress
   ) {
      float maxRadius = ring.radius;
      float easedProgress = settings.jumpRingEasing.apply(progress);
      float radius = Math.max(MIN_RING_RADIUS, easedProgress * maxRadius);
      float thickness = Math.max(MIN_RING_THICKNESS, settings.jumpRingThickness) * (1.0F - progress * THICKNESS_FADE);
      if (ring.isLanding()) {
         thickness *= SPECIAL_RING_THICKNESS_BASE + SPECIAL_RING_THICKNESS_SCALE * ring.getImpactIntensity();
      }

      float edgeSoftness = Math.max(0.0F, settings.jumpRingEdgeSoftness);
      float alpha = (1.0F - progress) * (progress < FADE_IN_END_PROGRESS ? progress / FADE_IN_DURATION : 1.0F);
      if (!(alpha <= RING_ALPHA_CUTOFF)) {
         float wallBounce = Math.max(0.0F, settings.jumpRingWallBounce);
         float glowWidth = Math.max(1.0F, settings.jumpRingGlowWidth);
         float glowStrength = Mth.clamp(settings.jumpRingGlowStrength, 0.0F, 1.0F);
         float hotEdge = Mth.clamp(settings.jumpRingHotEdge, 0.0F, 1.0F);
         float edgeMotion = Mth.clamp(settings.jumpRingEdgeMotion, 0.0F, 1.0F) * EDGE_MOTION_AMPLITUDE * (1.0F - progress * EDGE_MOTION_FADE);
         float wallSplash = Mth.clamp(settings.jumpRingWallSplash, 0.0F, 1.0F);
         boolean softEdges = settings.jumpRingSoftEdges;
         double originX = ring.getX() - cameraPosition.x();
         double originY = ring.getY() - cameraPosition.y();
         double originZ = ring.getZ() - cameraPosition.z();
         if (settings.jumpRingFlash && progress < FLASH_END_PROGRESS) {
            appendFlash(
               buffer,
               ring,
               originX,
               originY,
               originZ,
               progress,
               ringColor(settings, 0, 1.0F),
               alpha
            );
         }

         for (int segmentIndex = 0; segmentIndex < 128; segmentIndex++) {
            float startFraction = segmentIndex / SEGMENT_START_DIVISOR;
            float endFraction = (segmentIndex + 1) / SEGMENT_END_DIVISOR;
            double startAngle = startFraction * SEGMENT_START_FULL_TURN;
            double endAngle = endFraction * SEGMENT_END_FULL_TURN;
            float startCos = (float)Math.cos(startAngle);
            float startSin = (float)Math.sin(startAngle);
            float endCos = (float)Math.cos(endAngle);
            float endSin = (float)Math.sin(endAngle);
            int startColor = ringColor(settings, (int)(startFraction * SEGMENT_START_COLOR_PHASE_DEGREES), alpha);
            int endColor = ringColor(settings, (int)(endFraction * SEGMENT_END_COLOR_PHASE_DEGREES), alpha);
            float startMotion = edgeMotionFactor(ring, segmentIndex, edgeMotion);
            float endMotion = edgeMotionFactor(ring, segmentIndex + 1, edgeMotion);
            startColor = withAlpha(startColor, startMotion);
            endColor = withAlpha(endColor, endMotion);
            float startThickness = thickness
               * startMotion
               * Math.min(
                  2.0F,
                  1.0F
                     / Math.max(
                        START_MIN_VIEW_ANGLE_FACTOR,
                        viewAngleAlpha(
                           ring,
                           segmentIndex,
                           radius,
                           startCos,
                           startSin,
                           originX,
                           originY,
                           originZ
                        )
                     )
               );
            float endThickness = thickness
               * endMotion
               * Math.min(
                  2.0F,
                  1.0F
                     / Math.max(
                        END_MIN_VIEW_ANGLE_FACTOR,
                        viewAngleAlpha(
                           ring,
                           segmentIndex + 1,
                           radius,
                           endCos,
                           endSin,
                           originX,
                           originY,
                           originZ
                        )
                     )
               );
            float startRadius = radius;
            float endRadius = radius;
            float startCollisionRadius = ring.getMaxPathDistance(segmentIndex);
            float endCollisionRadius = ring.getMaxPathDistance(segmentIndex + 1);
            float startBounceRadius = bounceRadius(startRadius, startCollisionRadius, wallBounce);
            float endBounceRadius = bounceRadius(endRadius, endCollisionRadius, wallBounce);
            if (startBounceRadius > 0.0F || endBounceRadius > 0.0F) {
               appendBand(
                  buffer,
                  ring,
                  segmentIndex,
                  originX,
                  originY,
                  originZ,
                  startCos,
                  startSin,
                  endCos,
                  endSin,
                  startBounceRadius,
                  endBounceRadius,
                  thickness * startMotion * glowWidth,
                  thickness * endMotion * glowWidth,
                  edgeSoftness,
                  glowStrength,
                  0.0F,
                  startColor,
                  endColor,
                  softEdges
               );
               appendBand(
                  buffer,
                  ring,
                  segmentIndex,
                  originX,
                  originY,
                  originZ,
                  startCos,
                  startSin,
                  endCos,
                  endSin,
                  startBounceRadius,
                  endBounceRadius,
                  startThickness,
                  endThickness,
                  edgeSoftness,
                  1.0F,
                  hotEdge,
                  startColor,
                  endColor,
                  softEdges
               );
            }

            if (settings.jumpRingWallEcho) {
               float startEchoRadius = echoRadius(
                  startRadius, startCollisionRadius, ring.getWallHeight(segmentIndex)
               );
               float endEchoRadius = echoRadius(
                  endRadius, endCollisionRadius, ring.getWallHeight(segmentIndex + 1)
               );
               if (startEchoRadius > 0.0F && endEchoRadius > 0.0F) {
                  appendBand(
                     buffer,
                     ring,
                     segmentIndex,
                     originX,
                     originY,
                     originZ,
                     startCos,
                     startSin,
                     endCos,
                     endSin,
                     startEchoRadius,
                     endEchoRadius,
                     startThickness * ECHO_START_THICKNESS_FACTOR,
                     endThickness * ECHO_END_THICKNESS_FACTOR,
                     edgeSoftness,
                     ECHO_ALPHA_FACTOR * echoAlpha(startRadius, startCollisionRadius, maxRadius),
                     hotEdge * ECHO_HOT_EDGE_FACTOR,
                     startColor,
                     endColor,
                     softEdges
                  );
               }
            }

            if (wallSplash > 0.0F) {
               float startSplashStrength = wallSplashStrength(
                     ring.getWallHeight(segmentIndex),
                     startRadius,
                     startCollisionRadius,
                     maxRadius,
                     wallSplash
                  )
                  * ring.getWallCollisionWeight(segmentIndex);
               float endSplashStrength = wallSplashStrength(
                     ring.getWallHeight(segmentIndex + 1),
                     endRadius,
                     endCollisionRadius,
                     maxRadius,
                     wallSplash
                  )
                  * ring.getWallCollisionWeight(segmentIndex + 1);
               if (startSplashStrength > START_SPLASH_CUTOFF && endSplashStrength > END_SPLASH_CUTOFF) {
                  appendRaisedStrip(
                     buffer,
                     originX,
                     originZ,
                     startCos,
                     startSin,
                     endCos,
                     endSin,
                     ring.getRadialDistance(segmentIndex, startCollisionRadius),
                     ring.getRadialDistance(segmentIndex + 1, endCollisionRadius),
                     (float)originY + ring.getHeight(segmentIndex, startCollisionRadius),
                     (float)originY + ring.getHeight(segmentIndex + 1, endCollisionRadius),
                     startSplashStrength,
                     endSplashStrength,
                     withAlpha(whiten(startColor, hotEdge * START_SPLASH_HOT_EDGE_FACTOR), START_SPLASH_ALPHA_FACTOR),
                     withAlpha(whiten(endColor, hotEdge * END_SPLASH_HOT_EDGE_FACTOR), END_SPLASH_ALPHA_FACTOR)
                  );
               }
            }
         }
      }
   }

   private static void appendRaisedStrip(
      BufferBuilder buffer,
      double originX,
      double originZ,
      float startCos,
      float startSin,
      float endCos,
      float endSin,
      float startRadius,
      float endRadius,
      float startY,
      float endY,
      float startHeight,
      float endHeight,
      int startColor,
      int endColor,
      float radialGrowth
   ) {
      float startX = (float)(originX + startCos * startRadius);
      float startZ = (float)(originZ + startSin * startRadius);
      float endX = (float)(originX + endCos * endRadius);
      float endZ = (float)(originZ + endSin * endRadius);
      float outerStartX = (float)(originX + startCos * (startRadius + radialGrowth));
      float outerStartZ = (float)(originZ + startSin * (startRadius + radialGrowth));
      float outerEndX = (float)(originX + endCos * (endRadius + radialGrowth));
      float outerEndZ = (float)(originZ + endSin * (endRadius + radialGrowth));
      int transparentStartColor = withAlpha(startColor, 0.0F);
      int transparentEndColor = withAlpha(endColor, 0.0F);
      appendVertex(buffer, startX, startY, startZ, startColor, 0.0F, 0.0F);
      appendVertex(
         buffer,
         outerStartX,
         startY + startHeight,
         outerStartZ,
         transparentStartColor,
         0.0F,
         0.0F
      );
      appendVertex(
         buffer,
         outerEndX,
         endY + endHeight,
         outerEndZ,
         transparentEndColor,
         0.0F,
         0.0F
      );
      appendVertex(buffer, endX, endY, endZ, endColor, 0.0F, 0.0F);
   }

   private static void appendVertex(
      BufferBuilder buffer,
      float x,
      float y,
      float z,
      int color,
      float u,
      float v
   ) {
      buffer.addVertex(x, y, z)
         .setUv(u, v)
         .setColor(color);
   }

   private static float wallEdgeAlpha(sg.JumpRingSystem.Ring ring, int segmentIndex, float radius, float softEdgeWidth) {
      if (softEdgeWidth <= 0.0F) {
         return 1.0F;
      }

      float collisionAlpha = ring.getWallCollisionWeight(segmentIndex);
      if (collisionAlpha <= 0.0F) {
         return 1.0F;
      }

      float progress = Mth.clamp(
         (ring.getMaxPathDistance(segmentIndex) - radius) / softEdgeWidth, 0.0F, 1.0F
      );
      return Mth.lerp(collisionAlpha, 1.0F, progress * progress * (WALL_EDGE_SMOOTHSTEP_SCALE - 2.0F * progress));
   }

   private static void appendBand(
      BufferBuilder buffer,
      sg.JumpRingSystem.Ring ring,
      int segmentIndex,
      double originX,
      double originY,
      double originZ,
      float startCos,
      float startSin,
      float endCos,
      float endSin,
      float startRadius,
      float endRadius,
      float startThickness,
      float endThickness,
      float edgeSoftness,
      float alpha,
      float hotEdge,
      int startColor,
      int endColor,
      boolean softEdges
   ) {
      if (!(alpha <= 0.0F)) {
         float startLimit = ring.getMaxPathDistance(segmentIndex) + ring.radialStep * START_COLLISION_LIMIT_PADDING_FACTOR;
         float endLimit = ring.getMaxPathDistance(segmentIndex + 1) + ring.radialStep * END_COLLISION_LIMIT_PADDING_FACTOR;
         float startSoftEdgeWidth = softEdges
            ? START_SOFT_EDGE_PADDING_FACTOR * ring.radialStep + startThickness * Math.max(0.0F, edgeSoftness)
            : 0.0F;
         float endSoftEdgeWidth = softEdges
            ? END_SOFT_EDGE_PADDING_FACTOR * ring.radialStep + endThickness * Math.max(0.0F, edgeSoftness)
            : 0.0F;

         for (int bandIndex = 0; bandIndex < 8; bandIndex++) {
            float startInnerRadius = Math.min(
               startLimit,
               bandRadius(startRadius, startThickness, edgeSoftness, bandFractions[bandIndex])
            );
            float startOuterRadius = Math.min(
               startLimit,
               bandRadius(startRadius, startThickness, edgeSoftness, bandFractions[bandIndex + 1])
            );
            float endInnerRadius = Math.min(
               endLimit,
               bandRadius(endRadius, endThickness, edgeSoftness, bandFractions[bandIndex])
            );
            float endOuterRadius = Math.min(
               endLimit,
               bandRadius(endRadius, endThickness, edgeSoftness, bandFractions[bandIndex + 1])
            );
            float startInnerDistance = ring.getRadialDistance(segmentIndex, startInnerRadius);
            float startOuterDistance = ring.getRadialDistance(segmentIndex, startOuterRadius);
            float endInnerDistance = ring.getRadialDistance(segmentIndex + 1, endInnerRadius);
            float endOuterDistance = ring.getRadialDistance(segmentIndex + 1, endOuterRadius);
            float startInnerHeight = ring.getHeight(segmentIndex, startInnerRadius);
            float startOuterHeight = ring.getHeight(segmentIndex, startOuterRadius);
            float endInnerHeight = ring.getHeight(segmentIndex + 1, endInnerRadius);
            float endOuterHeight = ring.getHeight(segmentIndex + 1, endOuterRadius);
            float surfaceAlpha = surfaceSlopeAlpha(
                  Math.max(startInnerDistance, endInnerDistance),
                  Math.max(
                     Math.abs(startInnerHeight - endInnerHeight),
                     Math.abs(startOuterHeight - endOuterHeight)
                  )
               )
               * viewAngleAlpha(
                  ring,
                  segmentIndex,
                  startInnerRadius,
                  startCos,
                  startSin,
                  originX,
                  originY,
                  originZ
               );
            float startInnerAlpha = wallEdgeAlpha(ring, segmentIndex, startInnerRadius, startSoftEdgeWidth)
               * surfaceAlpha;
            float startOuterAlpha = wallEdgeAlpha(ring, segmentIndex, startOuterRadius, startSoftEdgeWidth)
               * surfaceAlpha;
            float endInnerAlpha = wallEdgeAlpha(
                  ring, segmentIndex + 1, endInnerRadius, endSoftEdgeWidth
               )
               * surfaceAlpha;
            float endOuterAlpha = wallEdgeAlpha(
                  ring, segmentIndex + 1, endOuterRadius, endSoftEdgeWidth
               )
               * surfaceAlpha;
            appendBandQuad(
               buffer,
               originX,
               originZ,
               startCos,
               startSin,
               endCos,
               endSin,
               startInnerDistance,
               startOuterDistance,
               endInnerDistance,
               endOuterDistance,
               (float)originY + startInnerHeight,
               (float)originY + startOuterHeight,
               (float)originY + endInnerHeight,
               (float)originY + endOuterHeight,
               withAlpha(startColor, alpha * startInnerAlpha),
               withAlpha(endColor, alpha * endInnerAlpha),
               withAlpha(startColor, alpha * startOuterAlpha),
               withAlpha(endColor, alpha * endOuterAlpha),
               bandFractions[bandIndex],
               bandFractions[bandIndex + 1],
               hotEdge
            );
         }
      }
   }

   private static float hashUnit(int seed, int index) {
      int hash = seed * HASH_SEED_MULTIPLIER + index * HASH_INDEX_MULTIPLIER;
      hash = (hash ^ hash >>> 13) * HASH_AVALANCHE_MULTIPLIER;
      return ((hash ^ hash >>> 16) & HASH_MASK) / HASH_UNIT_DIVISOR;
   }

   private static void renderSparks(
      Camera camera, sg.RenderEffectSettingsSnapshot settings, List<sg.JumpRingSystem.Ring> rings, float lifespanMillis
   ) {
      Vec3 cameraPosition = camera.getPosition();
      Vector3f cameraRight = new Vector3f(1.0F, 0.0F, 0.0F).rotate(camera.rotation());
      Vector3f cameraUp = new Vector3f(0.0F, 1.0F, 0.0F).rotate(camera.rotation());
      float[] uv = HitParticleAtlas.Sprite.STAR.getUv(true);
      float lifespanSeconds = lifespanMillis / MILLIS_PER_SECOND;
      BufferBuilder buffer = sg.HitParticleBillboards.begin();

      for (sg.JumpRingSystem.Ring ring : rings) {
         float ringProgress = ring.progress(lifespanMillis);
         int sparkCount = Mth.clamp(Math.round(ring.radius * SPARK_COUNT_RADIUS_SCALE * ring.getImpactIntensity()), 24, 160);
         int seed = (int)ring.createdAtMillis;

         for (int sparkIndex = 0; sparkIndex < sparkCount; sparkIndex++) {
            float spawnProgress = SPARK_SPAWN_PROGRESS_MIN + hashUnit(seed, sparkIndex) * SPARK_SPAWN_PROGRESS_RANGE;
            if (!(ringProgress < spawnProgress)) {
               float ageSeconds = (ringProgress - spawnProgress) * lifespanSeconds;
               float lifetimeSeconds = SPARK_LIFETIME_MIN + hashUnit(seed, sparkIndex + 91) * SPARK_LIFETIME_RANGE;
               if (!(ageSeconds > lifetimeSeconds)) {
                  int segmentIndex = (int)(hashUnit(seed, sparkIndex + 173) * SPARK_SEGMENT_RANGE);
                  double angle = segmentIndex / SPARK_SEGMENT_DIVISOR * SPARK_FULL_TURN;
                  float cosAngle = (float)Math.cos(angle);
                  float sinAngle = (float)Math.sin(angle);
                  float spawnRadius = Math.min(
                     settings.jumpRingEasing.apply(spawnProgress) * ring.radius,
                     ring.getMaxPathDistance(segmentIndex)
                  );
                  float spawnDistance = ring.getRadialDistance(segmentIndex, spawnRadius);
                  float spawnHeight = ring.getHeight(segmentIndex, spawnRadius);
                  float radialSpeed = SPARK_RADIAL_SPEED_MIN + hashUnit(seed, sparkIndex + 251) * SPARK_RADIAL_SPEED_RANGE;
                  float upwardSpeed = SPARK_UPWARD_SPEED_MIN + hashUnit(seed, sparkIndex + 331) * SPARK_UPWARD_SPEED_RANGE;
                  float height = upwardSpeed * ageSeconds
                     - SPARK_GRAVITY_FACTOR * ageSeconds * ageSeconds;
                  if (!(height < SPARK_MIN_HEIGHT)) {
                     float radialDistance = spawnDistance + radialSpeed * ageSeconds;
                     double x = ring.getX()
                        + cosAngle * radialDistance
                        - cameraPosition.x();
                     double y = ring.getY()
                        + (spawnHeight + height)
                        - cameraPosition.y();
                     double z = ring.getZ()
                        + sinAngle * radialDistance
                        - cameraPosition.z();
                     float distance = (float)Math.sqrt(
                        x * x
                           + y * y
                           + z * z
                     );
                     if (!(distance > SPARK_MAX_DISTANCE)) {
                        float alpha = (1.0F - ageSeconds / lifetimeSeconds)
                           * (1.0F - ringProgress)
                           * sg.HitParticleBillboards.distanceAlpha(distance);
                        if (!(alpha <= SPARK_ALPHA_CUTOFF)) {
                           int ringColor = ringColor(settings, (int)(segmentIndex / SPARK_COLOR_SEGMENT_DIVISOR * SPARK_COLOR_PHASE_DEGREES), 1.0F);
                           int sparkColor = withAlpha(whiten(ringColor, SPARK_WHITENING), alpha);
                           float size = (SPARK_SIZE_MIN + hashUnit(seed, sparkIndex + 419) * SPARK_SIZE_RANGE)
                              * ring.getImpactIntensity();
                           sg.HitParticleBillboards.emitQuad(
                              buffer,
                              cameraRight,
                              cameraUp,
                              (float)x,
                              (float)y,
                              (float)z,
                              size,
                              hashUnit(seed, sparkIndex + 503) * SPARK_ROTATION_RANGE,
                              uv,
                              sparkColor
                           );
                        }
                     }
                  }
               }
            }
         }
      }

      sg.HitParticleBillboards.draw(buffer, true);
   }

   private static float echoAlpha(float radius, float collisionRadius, float maxRadius) {
      float overshootRatio = (radius - collisionRadius) / Math.max(MIN_ECHO_FADE_RADIUS, maxRadius);
      return Mth.clamp(1.0F - overshootRatio * ECHO_FADE_SCALE, 0.0F, 1.0F);
   }

   static {
      for (int bandIndex = 0; bandIndex <= 8; bandIndex++) {
         bandFractions[bandIndex] = bandIndex / BAND_SUBDIVISION_DIVISOR * 2.0F - 1.0F;
      }
   }

   private static float surfaceSlopeAlpha(float radius, float heightDifference) {
      if (heightDifference <= MIN_SURFACE_HEIGHT_DIFFERENCE) {
         return 1.0F;
      }

      float segmentLength = Math.max(MIN_SURFACE_RADIUS, radius) * SEGMENT_CHORD_LENGTH_FACTOR;
      return Math.max(
         MIN_SURFACE_SLOPE_ALPHA,
         segmentLength
            / (float)Math.sqrt(segmentLength * segmentLength + heightDifference * heightDifference)
      );
   }

   private static int lerpChannel(float progress, int first, int second) {
      return Mth.clamp(Math.round(Mth.lerp(progress, first, second)), 0, 255);
   }

   private static float echoRadius(float radius, float collisionRadius, float collisionWeight) {
      return !(collisionWeight <= MIN_ECHO_COLLISION_WEIGHT) && !(radius <= collisionRadius)
         ? Math.max(0.0F, 2.0F * collisionRadius - radius)
         : 0.0F;
   }

   private static void appendBandQuad(
      BufferBuilder buffer,
      double originX,
      double originZ,
      float startCos,
      float startSin,
      float endCos,
      float endSin,
      float startInnerRadius,
      float startOuterRadius,
      float endInnerRadius,
      float endOuterRadius,
      float startInnerY,
      float startOuterY,
      float endInnerY,
      float endOuterY,
      int startInnerColor,
      int endInnerColor,
      int startOuterColor,
      int endOuterColor,
      float innerU,
      float outerU,
      float hotEdge
   ) {
      float startInnerX = (float)(originX + startCos * startInnerRadius);
      float startInnerZ = (float)(originZ + startSin * startInnerRadius);
      float startOuterX = (float)(originX + startCos * startOuterRadius);
      float startOuterZ = (float)(originZ + startSin * startOuterRadius);
      float endOuterX = (float)(originX + endCos * endOuterRadius);
      float endOuterZ = (float)(originZ + endSin * endOuterRadius);
      float endInnerX = (float)(originX + endCos * endInnerRadius);
      float endInnerZ = (float)(originZ + endSin * endInnerRadius);
      appendVertex(
         buffer,
         startInnerX,
         startInnerY,
         startInnerZ,
         startInnerColor,
         innerU,
         hotEdge
      );
      appendVertex(
         buffer,
         startOuterX,
         startOuterY,
         startOuterZ,
         startOuterColor,
         outerU,
         hotEdge
      );
      appendVertex(
         buffer,
         endOuterX,
         endOuterY,
         endOuterZ,
         endOuterColor,
         outerU,
         hotEdge
      );
      appendVertex(
         buffer,
         endInnerX,
         endInnerY,
         endInnerZ,
         endInnerColor,
         innerU,
         hotEdge
      );
   }

   private static float bandRadius(
      float radius, float thickness, float edgeSoftness, float bandFraction
   ) {
      float sampleRadius = radius
         + thickness * bandFraction * (bandFraction < 0.0F ? 1.0F : edgeSoftness);
      return Math.max(0.0F, sampleRadius);
   }

   private static void appendRaisedStrip(
      BufferBuilder buffer,
      double originX,
      double originZ,
      float startCos,
      float startSin,
      float endCos,
      float endSin,
      float startRadius,
      float endRadius,
      float startY,
      float endY,
      float startHeight,
      float endHeight,
      int startColor,
      int endColor
   ) {
      appendRaisedStrip(
         buffer,
         originX,
         originZ,
         startCos,
         startSin,
         endCos,
         endSin,
         startRadius,
         endRadius,
         startY,
         endY,
         startHeight,
         endHeight,
         startColor,
         endColor,
         0.0F
      );
   }
}
