package sg;

import britva.client.render.particle.HitParticleAtlas;
import com.mojang.blaze3d.vertex.BufferBuilder;
import java.util.List;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public final class FxMoteRenderer {
   private static final long Й必 = 220L;
   private static final double Б3 = 0.35;
   private static final long Й0 = 250L;
   private static final long Йс = 900L;
   private static final float ве = 0.35F;
   private static final float MIN_VISIBLE_ALPHA = 0.02F;
   private static final float MAX_DISTANCE = 64.0F;
   private static final float QUAD_HALF_SIZE_FACTOR = 0.5F;
   private static final long MAX_FADE_IN_MS = 220L;
   private static final double FADE_OUT_LIFESPAN_FACTOR = 0.35;
   private static final long MIN_FADE_OUT_MS = 250L;
   private static final long MAX_FADE_OUT_MS = 900L;
   private static final float BASE_SIZE_FACTOR = 0.35F;
   private static final float ALPHA_SIZE_FACTOR = 0.65F;
   private static final double ALPHA_SIZE_EXPONENT = 0.55;
   private static final float SMOOTHERSTEP_SIX = 6.0F;
   private static final float SMOOTHERSTEP_FIFTEEN = 15.0F;
   private static final float SMOOTHERSTEP_TEN = 10.0F;

   private static float lifespanAlpha(long ageMillis, long lifespanMillis) {
      if (lifespanMillis <= 0L) {
         return 0.0F;
      }

      long nonNegativeAgeMillis = Math.max(0L, ageMillis);
      if (nonNegativeAgeMillis >= lifespanMillis) {
         return 0.0F;
      }

      long halfLifespan = Math.max(1L, lifespanMillis >> 1);
      long fadeInMillis = Math.min(MAX_FADE_IN_MS, halfLifespan);
      long scaledFadeOutMillis = (long)(lifespanMillis * FADE_OUT_LIFESPAN_FACTOR);
      long fadeOutMillis = Math.min(Math.max(scaledFadeOutMillis, MIN_FADE_OUT_MS), Math.min(MAX_FADE_OUT_MS, halfLifespan));
      float fadeInAlpha = Mth.clamp((float)nonNegativeAgeMillis / (float)fadeInMillis, 0.0F, 1.0F);
      float fadeOutAlpha = Mth.clamp(
         (float)(lifespanMillis - nonNegativeAgeMillis) / (float)fadeOutMillis, 0.0F, 1.0F
      );
      return smootherstep(Math.min(fadeInAlpha, fadeOutAlpha));
   }

   private static float smootherstep(float progress) {
      return progress * progress * progress * (progress * (progress * SMOOTHERSTEP_SIX - SMOOTHERSTEP_FIFTEEN) + SMOOTHERSTEP_TEN);
   }

   public static void render(Camera camera, float partialTick) {
      Minecraft minecraft = Minecraft.getInstance();
      List<sg.AirParticleEmitter.Mote> motes = sg.AirParticleEmitter.update(minecraft, partialTick);
      if (!motes.isEmpty()) {
         sg.RenderEffectSettingsSnapshot settings = sg.RenderEffectSettingsSnapshot.refreshAndGet();
         boolean glow = settings.airGlow;
         float[] uv = HitParticleAtlas.Sprite.STAR.getUv(true);
         Vec3 cameraPosition = camera.getPosition();
         Vector3f cameraRight = new Vector3f(1.0F, 0.0F, 0.0F).rotate(camera.rotation());
         Vector3f cameraUp = new Vector3f(0.0F, 1.0F, 0.0F).rotate(camera.rotation());
         long nowMillis = System.currentTimeMillis();
         long lifespanMillis = sg.AirParticleEmitter.lifetimeMillis(settings);
         float opacity = Mth.clamp(settings.airOpacity, 0.0F, 1.0F);
         BufferBuilder buffer = sg.HitParticleBillboards.begin();

         for (sg.AirParticleEmitter.Mote mote : motes) {
            float alpha = lifespanAlpha(mote.ageMillis(nowMillis), lifespanMillis);
            if (!(alpha <= MIN_VISIBLE_ALPHA)) {
               double relativeX = mote.x - cameraPosition.x();
               double relativeY = mote.y - cameraPosition.y();
               double relativeZ = mote.z - cameraPosition.z();
               float distance = (float)Math.sqrt(
                  relativeX * relativeX
                     + relativeY * relativeY
                     + relativeZ * relativeZ
               );
               if (!(distance > MAX_DISTANCE)) {
                  int color = sg.RgbColorMath.withAlpha(
                     sg.RgbColorMath.lerpRgb(settings.airPrimaryColor, settings.airSecondaryColor, mote.colorBlend),
                     alpha * opacity * sg.HitParticleBillboards.distanceAlpha(distance)
                  );
                  if (color >>> 24 != 0) {
                     sg.HitParticleBillboards.emitQuad(
                        buffer,
                        cameraRight,
                        cameraUp,
                        (float)relativeX,
                        (float)relativeY,
                        (float)relativeZ,
                        mote.size * sizeFactor(alpha) * QUAD_HALF_SIZE_FACTOR,
                        mote.rotationDegrees,
                        uv,
                        color
                     );
                  }
               }
            }
         }

         sg.HitParticleBillboards.draw(buffer, glow);
      }
   }

   private static float sizeFactor(float alpha) {
      return BASE_SIZE_FACTOR + ALPHA_SIZE_FACTOR * (float)Math.pow(alpha, ALPHA_SIZE_EXPONENT);
   }
}
