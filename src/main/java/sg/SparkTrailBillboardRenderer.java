package sg;

import britva.client.render.particle.HitParticleAtlas;
import com.mojang.blaze3d.vertex.BufferBuilder;
import java.util.List;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public final class SparkTrailBillboardRenderer {
   private static final float цР = 0.6666667F;
   private static final float цМ = 0.12F;
   private static final float цб = 0.62F;
   private static final float цГ = 0.2F;
   private static final float цЕ = 1.18F;
   private static final float цю = 0.92F;
   private static final float цТ = 0.78F;
   private static final float цН = 0.11F;
   private static final float цИ = 0.9F;
   private static final float цА = 0.82F;
   private static final float цЯ = 0.0F;
   private static final float цO = 0.62F;
   private static final float цф = 0.55F;
   private static final float цы = 0.16F;
   private static final float ць = 1.4F;
   private static final float ц必 = 0.008333334F;
   private static final float ц0 = 0.35F;
   private static final float FADE_IN_FRACTION = 0.12F;
   private static final float FADE_OUT_START = 0.62F;
   private static final float FADE_OUT_OFFSET = 0.62F;
   private static final float FADE_OUT_SPAN = 0.38F;
   private static final float MIN_VISIBILITY = 0.02F;
   private static final float SCALE_REVEAL_FRACTION = 0.2F;
   private static final float SIZE_PULSE_BASE = 0.9F;
   private static final float SIZE_PULSE_AMPLITUDE = 0.1F;
   private static final float SIZE_PULSE_TIME_SCALE = 0.008333334F;
   private static final float SIZE_PULSE_RATE = 1.6F;
   private static final float AGE_SIZE_SHRINK = 0.12F;
   private static final float MIN_VISIBLE_SIZE = 0.35F;
   private static final float VISIBILITY_SIZE_SCALE = 0.65F;
   private static final double VISIBILITY_SIZE_EXPONENT = 0.55F;
   private static final double MILLIS_TO_SECONDS = 0.001;
   private static final double SWAY_FREQUENCY = 0.9F;
   private static final double SWAY_PI = Math.PI;
   private static final double SWAY_CYCLE_FACTOR = 2.0;
   private static final float SWAY_AMPLITUDE = 0.11F;
   private static final float RETREAT_START = 0.62F;
   private static final float RETREAT_SPAN = 0.38F;
   private static final double RETREAT_EXPONENT = 0.71428573F;
   private static final float RETREAT_X_SCALE = 0.55F;
   private static final float VERTICAL_OFFSET = 0.82F;
   private static final float RETREAT_Z_SCALE = 0.16F;
   private static final float MAX_RENDER_DISTANCE = 64.0F;
   private static final float ROTATION_MILLIS_TO_SECONDS = 0.001F;
   private static final float AGE_ROTATION_DAMPING = 0.78F;
   private static final float ROTATION_WAVE_FREQUENCY = 6.0F;
   private static final float ROTATION_WAVE_AMPLITUDE = 5.5F;
   private static final float NEGATIVE_TURN_SIGN = -1.0F;
   private static final float RETREAT_ROTATION_DEGREES = 40.0F;
   private static final float ALPHA_INTERPOLATION_START = 0.92F;
   private static final float ALPHA_REVEAL_SCALE = 0.22F;
   private static final float BILLBOARD_SIZE_SCALE = 0.6666667F;
   private static final float HALF_SIZE = 0.5F;
   private static final float SMOOTHERSTEP_QUINTIC_COEFFICIENT = 6.0F;
   private static final float SMOOTHERSTEP_QUARTIC_COEFFICIENT = 15.0F;
   private static final float SMOOTHERSTEP_CUBIC_COEFFICIENT = 10.0F;
   private static final float BACK_OVERSHOOT = 1.98F;

   private static float easeOutBack(float progress) {
      float clampedProgress = clampUnit(progress);
      float shiftedProgress = clampedProgress - 1.0F;
      float overshoot = BACK_OVERSHOOT;
      return 1.0F
         + shiftedProgress
            * shiftedProgress
            * ((overshoot + 1.0F) * shiftedProgress + overshoot);
   }

   private static float easeOutCubic(float progress) {
      float inverseProgress = 1.0F - clampUnit(progress);
      return 1.0F - inverseProgress * inverseProgress * inverseProgress;
   }

   private static float clampUnit(float progress) {
      return Mth.clamp(progress, 0.0F, 1.0F);
   }

   private static float smootherstep(float progress) {
      return progress * progress * progress * (progress * (progress * SMOOTHERSTEP_QUINTIC_COEFFICIENT - SMOOTHERSTEP_QUARTIC_COEFFICIENT) + SMOOTHERSTEP_CUBIC_COEFFICIENT);
   }

   public static void render(Camera camera, float partialTick) {
      Minecraft minecraft = Minecraft.getInstance();
      List<sg.SparkTrailState.Spark> sparks = sg.SparkTrailState.update(minecraft, partialTick);
      if (!sparks.isEmpty()) {
         sg.RenderEffectSettingsSnapshot settings = sg.RenderEffectSettingsSnapshot.refreshAndGet();
         boolean depthTest = settings.sparkGlow;
         float[] uv = HitParticleAtlas.Sprite.STAR.getUv(true);
         Vec3 cameraPosition = camera.getPosition();
         Vector3f cameraRight = new Vector3f(1.0F, 0.0F, 0.0F).rotate(camera.rotation());
         Vector3f cameraUp = new Vector3f(0.0F, 1.0F, 0.0F).rotate(camera.rotation());
         long nowMillis = System.currentTimeMillis();
         long lifespanMillis = sg.SparkTrailState.lifespanMillis(settings);
         float inverseLifespan = 1.0F / (float)lifespanMillis;
         int sparkCount = sparks.size();
         float inverseSparkCount = 1.0F / sparkCount;
         float opacity = Mth.clamp(settings.sparkOpacity, 0.0F, 1.0F);
         BufferBuilder buffer = sg.HitParticleBillboards.begin();

         for (int index = 0; index < sparkCount; index++) {
            sg.SparkTrailState.Spark spark = sparks.get(index);
            long ageMillis = spark.ageMillis(nowMillis);
            if (ageMillis <= lifespanMillis) {
               float normalizedAge = (float)ageMillis * inverseLifespan;
               float fadeIn = clampUnit(normalizedAge / FADE_IN_FRACTION);
               float fadeOut = normalizedAge < FADE_OUT_START ? 1.0F : clampUnit(1.0F - (normalizedAge - FADE_OUT_OFFSET) / FADE_OUT_SPAN);
               float visibility = smootherstep(Math.min(fadeIn, fadeOut));
               if (!(visibility <= MIN_VISIBILITY)) {
                  float scaleReveal = easeOutBack(clampUnit(normalizedAge / SCALE_REVEAL_FRACTION));
                  float easedAge = easeOutCubic(normalizedAge);
                  float sizePulse = SIZE_PULSE_BASE + SIZE_PULSE_AMPLITUDE * Mth.sin(spark.pulsePhase + (float)ageMillis * SIZE_PULSE_TIME_SCALE * SIZE_PULSE_RATE);
                  float size = spark.baseSize
                     * interpolateToOne(spark.revealStart, scaleReveal)
                     * (1.0F - normalizedAge * AGE_SIZE_SHRINK)
                     * sizePulse
                     * spark.sizeJitter
                     * (MIN_VISIBLE_SIZE + VISIBILITY_SIZE_SCALE * (float)Math.pow(visibility, VISIBILITY_SIZE_EXPONENT));
                  float swayProgress = easedAge * easedAge;
                  float swayWave = Mth.sin(spark.swayPhase + (float)(ageMillis * MILLIS_TO_SECONDS * SWAY_FREQUENCY * SWAY_PI * SWAY_CYCLE_FACTOR));
                  float sway = swayProgress * SWAY_AMPLITUDE * swayWave;
                  float retreatProgress = clampUnit((normalizedAge - RETREAT_START) / RETREAT_SPAN);
                  float retreat = (float)Math.pow(retreatProgress, RETREAT_EXPONENT);
                  double relativeX = spark.x
                     + spark.driftX * sway
                     - spark.driftX * (retreat * RETREAT_X_SCALE)
                     - cameraPosition.x();
                  double relativeY = spark.y
                     + VERTICAL_OFFSET * (float)Math.pow(easedAge, 0.0)
                     + spark.riseDistance * easedAge
                     - cameraPosition.y();
                  double relativeZ = spark.z
                     + spark.driftZ * sway
                     - spark.driftZ * (retreat * RETREAT_Z_SCALE)
                     - cameraPosition.z();
                  float distance = (float)Math.sqrt(
                     relativeX * relativeX
                        + relativeY * relativeY
                        + relativeZ * relativeZ
                  );
                  if (!(distance > MAX_RENDER_DISTANCE)) {
                     float rotationDelta = spark.rotationSpeed * (float)ageMillis * ROTATION_MILLIS_TO_SECONDS;
                     float rotation = (spark.initialRotation + rotationDelta)
                           * (1.0F - normalizedAge * AGE_ROTATION_DAMPING)
                        + Mth.sin(spark.pulsePhase + normalizedAge * ROTATION_WAVE_FREQUENCY) * ROTATION_WAVE_AMPLITUDE
                        + retreat * (spark.driftX < 0.0 ? 1.0F : NEGATIVE_TURN_SIGN) * RETREAT_ROTATION_DEGREES;
                     float alpha = clampUnit(interpolateToOne(ALPHA_INTERPOLATION_START, scaleReveal * ALPHA_REVEAL_SCALE) * visibility)
                        * opacity
                        * sg.HitParticleBillboards.distanceAlpha(distance);
                     int color = sg.RgbColorMath.withAlpha(
                        sg.RgbColorMath.lerpRgb(
                           settings.sparkPrimaryColor, settings.sparkTailColor, clampUnit(index * inverseSparkCount * 2.0F)
                        ),
                        alpha
                     );
                     if (color >>> 24 != 0) {
                        sg.HitParticleBillboards.emitQuad(
                           buffer,
                           cameraRight,
                           cameraUp,
                           (float)relativeX,
                           (float)relativeY,
                           (float)relativeZ,
                           size * BILLBOARD_SIZE_SCALE * HALF_SIZE,
                           rotation,
                           uv,
                           color
                        );
                     }
                  }
               }
            }
         }

         sg.HitParticleBillboards.draw(buffer, depthTest);
      }
   }

   private static float interpolateToOne(float start, float progress) {
      return start + (1.0F - start) * progress;
   }
}
