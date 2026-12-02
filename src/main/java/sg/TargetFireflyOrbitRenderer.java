package sg;

import britva.client.api.MinecraftAccess;
import britva.client.event.Subscribe;
import britva.client.event.impl.WorldRenderEvent;
import britva.client.render.ColorUtils;
import britva.client.ui.theme.ThemeManager;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.CoreShaders;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public final class TargetFireflyOrbitRenderer implements MinecraftAccess {
   private static final String кщ = "image/fireflys.png";
   private static final int ъН = 3;
   private static final int ъИ = 3;
   private static final int ъА = 22;
   private static final float еБ = 62.0F;
   private static final double кФ = 0.55;
   private static final float е2 = 70.0F;
   private static final float е西 = 34.0F;
   private static final double кш = 0.1;
   private static final float еЙ = 0.17F;
   private static final double кж = 0.625;
   private static final float ен = 450.0F;
   private static final float ек = 320.0F;
   private static final long жк = 200L;
   private LivingEntity target;
   private boolean visible;
   private long fadeChangedAtMillis;
   private float fadeAtChange;
   private long targetUpdatedAtMillis;
   private float animationTime;
   private long lastRenderAtMillis;
   private float hurtPulse;
   private float previousHurtPulse;
   private int previousHurtTime;
   private final Vector3f cameraRight = new Vector3f();
   private final Vector3f cameraUp = new Vector3f();
   private static final float HURT_PULSE_DECAY = 0.7F;
   private static final float HURT_PULSE_SUBTRACTION = 0.02F;
   private static final float FADE_IN_MILLIS = 450.0F;
   private static final float FADE_OUT_MILLIS = 320.0F;
   private static final long MAX_ANIMATION_DELTA_MILLIS = 200L;
   private static final float ANIMATION_TIME_SCALE = 50.0F;
   private static final long TARGET_STALE_MILLIS = 200L;
   private static final float MIN_ALPHA = 0.002F;
   private static final float MIN_ORBIT_SCALE = 0.45F;
   private static final float ORBIT_SCALE_RANGE = 0.55F;
   private static final String TEXTURE_PATH = "image/fireflys.png";
   private static final double ORBIT_RADIUS = 0.55;
   private static final double TARGET_HEIGHT_FRACTION = 0.625;
   private static final float ANIMATION_PHASE_DIVISOR = 20.0F;
   private static final float BASE_OPACITY = 0.75F;
   private static final float HURT_OPACITY_BOOST = 0.85F;
   private static final float ANGULAR_SPEED = 70.0F;
   private static final double RING_SPEED_STAGGER = 0.14;
   private static final double ARM_ANGLE_SPACING = 120.0;
   private static final double RING_PHASE_OFFSET = 27.0;
   private static final float TAIL_ANGLE_LENGTH = 62.0F;
   private static final double TAIL_ANGLE_DIVISOR = 22.0;
   private static final double TAIL_FADE_DIVISOR = 22.0;
   private static final double BOB_PHASE_SPEED = 90.0;
   private static final double BOB_AMPLITUDE = 0.1;
   private static final float RING_TILT = 34.0F;
   private static final double RING_YAW = 120.0;
   private static final float PARTICLE_SIZE = 0.17F;
   private static final double MIN_TAIL_SIZE_FACTOR = 0.35;
   private static final double TAIL_SIZE_RANGE = 0.65;
   private static final double HALF_SIZE_DIVISOR = 2.0;
   private static final float BACK_EASING_OVERSHOOT = 1.4F;

   private float visibilityAlpha(long nowMillis) {
      float elapsedMillis = (float)(nowMillis - this.fadeChangedAtMillis);
      return this.visible ? Math.min(1.0F, this.fadeAtChange + elapsedMillis / FADE_IN_MILLIS) : Math.max(0.0F, this.fadeAtChange - elapsedMillis / FADE_OUT_MILLIS);
   }

   @Subscribe
   public void onWorldRender(WorldRenderEvent event) {
      this.render(event.getPartialTick());
   }

   private static float easeOutCubic(float progress) {
      float remaining = 1.0F - progress;
      return 1.0F - remaining * remaining * remaining;
   }

   private void appendQuad(
      BufferBuilder buffer,
      double x,
      double y,
      double z,
      double halfSize,
      int leftColor,
      int rightColor
   ) {
      this.appendVertex(
         buffer,
         x,
         y,
         z,
         -halfSize,
         -halfSize,
         0.0F,
         1.0F,
         leftColor
      );
      this.appendVertex(
         buffer,
         x,
         y,
         z,
         halfSize,
         -halfSize,
         1.0F,
         1.0F,
         rightColor
      );
      this.appendVertex(
         buffer,
         x,
         y,
         z,
         halfSize,
         halfSize,
         1.0F,
         0.0F,
         rightColor
      );
      this.appendVertex(
         buffer,
         x,
         y,
         z,
         -halfSize,
         halfSize,
         0.0F,
         0.0F,
         leftColor
      );
   }

   private static int themeColor(int index) {
      int[] colors = ThemeManager.getInstance().getColors();
      return colors != null && colors.length != 0
         ? ColorUtils.replaceAlpha(colors[Math.floorMod(index, colors.length)], 255)
         : ColorUtils.argb(255, 255, 255, 255);
   }

   private void setVisible(boolean visible, long nowMillis) {
      if (this.visible != visible) {
         this.fadeAtChange = this.visibilityAlpha(nowMillis);
         this.fadeChangedAtMillis = nowMillis;
         this.visible = visible;
      }
   }

   public void updateTarget(LivingEntity target) {
      long nowMillis = System.currentTimeMillis();
      this.targetUpdatedAtMillis = nowMillis;
      boolean switchingTarget = target != null && this.target != null && target != this.target;
      boolean showTarget = target != null && !switchingTarget;
      if (showTarget) {
         this.target = target;
      }

      this.setVisible(showTarget, nowMillis);
      if (!showTarget && this.visibilityAlpha(nowMillis) <= 0.0F) {
         this.target = switchingTarget ? target : null;
      }

      this.previousHurtPulse = this.hurtPulse;
      this.hurtPulse = Math.max(0.0F, this.hurtPulse * HURT_PULSE_DECAY - HURT_PULSE_SUBTRACTION);
      if (this.target != null) {
         if (this.target.hurtTime > this.previousHurtTime) {
            this.hurtPulse = 1.0F;
         }

         this.previousHurtTime = this.target.hurtTime;
      } else {
         this.previousHurtTime = 0;
      }
   }

   private void appendVertex(
      BufferBuilder buffer,
      double x,
      double y,
      double z,
      double rightOffset,
      double upOffset,
      float u,
      float v,
      int color
   ) {
      buffer.addVertex(
            (float)(x + this.cameraRight.x * rightOffset + this.cameraUp.x * upOffset),
            (float)(y + this.cameraRight.y * rightOffset + this.cameraUp.y * upOffset),
            (float)(z + this.cameraRight.z * rightOffset + this.cameraUp.z * upOffset)
         )
         .setUv(u, v)
         .setColor(color);
   }

   private void drawOrbit(
      double x,
      double y,
      double z,
      double targetHeight,
      float animationTime,
      float alpha,
      float scale,
      float hurtPulse
   ) {
      BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_TEX_COLOR);
      double radius = ORBIT_RADIUS * scale;
      double centerY = y + targetHeight * TARGET_HEIGHT_FRACTION;
      float phase = animationTime / ANIMATION_PHASE_DIVISOR;
      float opacity = Math.min(1.0F, alpha * (BASE_OPACITY + HURT_OPACITY_BOOST * hurtPulse));

      for (int ring = 0; ring < 3; ring++) {
         int leftColor = themeColor(ring);
         int rightColor = themeColor(ring + 1);
         double ringAngle = phase * ANGULAR_SPEED * (1.0 + ring * RING_SPEED_STAGGER);

         for (int arm = 0; arm < 3; arm++) {
            double armAngle = ringAngle + arm * ARM_ANGLE_SPACING + ring * RING_PHASE_OFFSET;

            for (int sample = 0; sample < 22; sample++) {
               double tailAngle = TAIL_ANGLE_LENGTH * sample / TAIL_ANGLE_DIVISOR;
               double angle = armAngle - tailAngle;
               double tailWeight = 1.0 - sample / TAIL_FADE_DIVISOR;
               tailWeight *= tailWeight;
               double angleRadians = Math.toRadians(angle);
               double orbitX = Math.cos(angleRadians) * radius;
               double orbitZ = Math.sin(angleRadians) * radius;
               double bobY = Math.sin(Math.toRadians(angle + phase * BOB_PHASE_SPEED)) * BOB_AMPLITUDE;
               double tiltRadians = Math.toRadians(RING_TILT * ring);
               double tiltedY = bobY * Math.cos(tiltRadians)
                  - orbitZ * Math.sin(tiltRadians);
               double tiltedZ = bobY * Math.sin(tiltRadians)
                  + orbitZ * Math.cos(tiltRadians);
               double yawRadians = Math.toRadians(RING_YAW * ring);
               double rotatedX = orbitX * Math.cos(yawRadians)
                  - tiltedZ * Math.sin(yawRadians);
               double rotatedZ = orbitX * Math.sin(yawRadians)
                  + tiltedZ * Math.cos(yawRadians);
               float size = (float)(PARTICLE_SIZE * scale * (MIN_TAIL_SIZE_FACTOR + TAIL_SIZE_RANGE * tailWeight));
               float sampleAlpha = (float)(opacity * tailWeight);
               this.appendQuad(
                  buffer,
                  x + rotatedX,
                  centerY + tiltedY,
                  z + rotatedZ,
                  size / HALF_SIZE_DIVISOR,
                  ColorUtils.multiplyAlpha(leftColor, sampleAlpha),
                  ColorUtils.multiplyAlpha(rightColor, sampleAlpha)
               );
            }
         }
      }

      this.drawBuffer(buffer);
   }

   private void render(float partialTick) {
      long nowMillis = System.currentTimeMillis();
      if (this.lastRenderAtMillis != 0L) {
         this.animationTime = this.animationTime + (float)Math.min(nowMillis - this.lastRenderAtMillis, MAX_ANIMATION_DELTA_MILLIS) / ANIMATION_TIME_SCALE;
      }

      this.lastRenderAtMillis = nowMillis;
      if (this.visible && nowMillis - this.targetUpdatedAtMillis > TARGET_STALE_MILLIS) {
         this.setVisible(false, nowMillis);
      }

      if (this.target != null && mc.level != null && mc.gameRenderer != null) {
         float visibility = this.visibilityAlpha(nowMillis);
         if (visibility <= MIN_ALPHA) {
            if (!this.visible) {
               this.target = null;
            }
         } else {
            float alpha = easeOutCubic(visibility);
            float scale = MIN_ORBIT_SCALE + ORBIT_SCALE_RANGE * easeOutBack(visibility);
            float hurtPulse = Mth.lerp(partialTick, this.previousHurtPulse, this.hurtPulse);
            float animationTime = this.animationTime;
            Camera camera = mc.gameRenderer.getMainCamera();
            Vec3 cameraPosition = camera.getPosition();
            this.cameraRight.set(1.0F, 0.0F, 0.0F);
            camera.rotation().transform(this.cameraRight);
            this.cameraUp.set(0.0F, 1.0F, 0.0F);
            camera.rotation().transform(this.cameraUp);
            double x = Mth.lerp(partialTick, this.target.xo, this.target.getX()) - cameraPosition.x;
            double y = Mth.lerp(partialTick, this.target.yo, this.target.getY()) - cameraPosition.y;
            double z = Mth.lerp(partialTick, this.target.zo, this.target.getZ()) - cameraPosition.z;
            DynamicTexture texture = sg.ClientTextureCache.get(TEXTURE_PATH);
            if (texture != null) {
               RenderSystem.enableBlend();
               RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
               RenderSystem.enableDepthTest();
               RenderSystem.depthMask(false);
               RenderSystem.disableCull();
               RenderSystem.setShader(CoreShaders.POSITION_TEX_COLOR);
               RenderSystem.setShaderTexture(0, texture.getId());
               this.drawOrbit(
                  x,
                  y,
                  z,
                  this.target.getBbHeight(),
                  animationTime,
                  alpha,
                  scale,
                  hurtPulse
               );
               RenderSystem.setShaderTexture(0, 0);
               RenderSystem.depthMask(true);
               RenderSystem.enableCull();
               RenderSystem.disableBlend();
               RenderSystem.defaultBlendFunc();
            }
         }
      }
   }

   private static float easeOutBack(float progress) {
      float overshoot = BACK_EASING_OVERSHOOT;
      float cubicFactor = overshoot + 1.0F;
      float remaining = progress - 1.0F;
      return 1.0F
         + cubicFactor * remaining * remaining * remaining
         + overshoot * remaining * remaining;
   }

   private void drawBuffer(BufferBuilder buffer) {
      MeshData mesh = buffer.build();
      if (mesh != null) {
         com.mojang.blaze3d.vertex.BufferUploader.drawWithShader(mesh);
      }
   }

   public void clear() {
      this.setVisible(false, System.currentTimeMillis());
      this.hurtPulse = 0.0F;
      this.previousHurtPulse = 0.0F;
      this.previousHurtTime = 0;
   }
}
