package sg;

import britva.client.event.Subscribe;
import britva.client.event.impl.WorldRenderEvent;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.CoreShaders;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import ru.hogoshi.Animation;
import ru.hogoshi.util.Easings;

public final class AnimeAuraRenderer {
   public static final sg.AnimeAuraRenderer INSTANCE = new sg.AnimeAuraRenderer();
   private static final RandomSource RANDOM = RandomSource.create();
   private static final float жЪ = 1.0F;
   private static final float жЧ = 0.44F;
   private static final float жп = 0.71F;
   private static final float жР = 1.0F;
   private static final float жМ = 0.84F;
   private static final float жб = 0.92F;
   public static float intensity = 0.0F;
   public static float targetIntensity = 0.0F;
   private static int ticks = 0;
   private static float rotation = 0.0F;
   private static long flashStartedAt = sg.AnimeAuraRenderer.NO_INITIAL_FLASH;
   private static final Animation activationAnimation = new Animation();
   private static final float жТ = 1.45F;
   private static final int ц弟 = 48;
   private static final int цт = 16;
   private static final int ц7 = 12;
   private static final float жН = 0.022F;
   private static final int цщ = 3;
   private static final float жИ = 2.9F;
   private static final float жА = 0.055F;
   private static final float[] ringHeights = new float[3];
   private static final int цЖ = 26;
   private static final float жЯ = 2.8F;
   private static final float[] fireflyAngles = new float[26];
   private static final float[] fireflyRadii = new float[26];
   private static final float[] fireflyHeights = new float[26];
   private static final float[] fireflyRiseSpeeds = new float[26];
   private static final float[] fireflySizes = new float[26];
   private static final int цЩ = 34;
   private static final float[] rayAngles = new float[34];
   private static final float[] rayPhases = new float[34];
   private static final float[] rayFrequencies = new float[34];
   private static final float[] rayLengthFractions = new float[34];
   private static final float[] rayHalfWidths = new float[34];
   private final Vector3f cameraRight = new Vector3f();
   private final Vector3f cameraUp = new Vector3f();
   private static final float INTENSITY_RISE_STEP = 0.06F;
   private static final float INTENSITY_FALL_STEP = 0.06F;
   private static final float MIN_TICK_INTENSITY = 0.001F;
   private static final float ROTATION_STEP = 0.022F;
   private static final float ROTATION_FULL_TURN = (float) (Math.PI * 2);
   private static final float ROTATION_WRAP = (float) (Math.PI * 2);
   private static final float FIREFLY_MAX_HEIGHT = 2.8F;
   private static final float RING_RISE_STEP = 0.055F;
   private static final float RING_MAX_HEIGHT = 2.9F;
   private static final float RING_HEIGHT_WRAP = 2.9F;
   private static final float FIREFLY_ANGLE_RANGE = (float) (Math.PI * 2);
   private static final float FIREFLY_MIN_RADIUS = 0.35F;
   private static final float FIREFLY_RADIUS_RANGE = 1.15F;
   private static final float FIREFLY_INITIAL_HEIGHT_RANGE = 0.4F;
   private static final float FIREFLY_MIN_RISE_SPEED = 0.018F;
   private static final float FIREFLY_RISE_SPEED_RANGE = 0.03F;
   private static final float FIREFLY_MIN_SIZE = 0.06F;
   private static final float FIREFLY_SIZE_RANGE = 0.07F;
   private static final float CHERRY_ROTATION_GAIN = 6.0F;
   private static final float CHERRY_PAIR_ANGLE = (float) Math.PI;
   private static final float CHERRY_RANDOM_ANGLE_RANGE = 0.9F;
   private static final float CHERRY_MIN_RADIUS = 2.5F;
   private static final float CHERRY_RADIUS_RANGE = 3.5F;
   private static final double CHERRY_MIN_EYE_HEIGHT = 2.5;
   private static final double CHERRY_HEIGHT_RANGE = 3.0;
   private static final float MIN_WORLD_INTENSITY = 0.01F;
   private static final float MIN_WORLD_SCALE = 0.01F;
   private static final String FIREFLY_TEXTURE_PATH = "image/firefly.png";
   private static final float FIREFLY_PULSE_BASE = 0.75F;
   private static final float FIREFLY_PULSE_GAIN = 0.25F;
   private static final float FIREFLY_PULSE_SPEED = 0.11F;
   private static final float GROUND_SPRITE_RADIUS = 2.4650002F;
   private static final double GROUND_SPRITE_Y_OFFSET = 0.03;
   private static final float GROUND_SPRITE_GREEN = 0.44F;
   private static final float GROUND_SPRITE_BLUE = 0.71F;
   private static final float GROUND_SPRITE_ALPHA = 0.5F;
   private static final float FIREFLY_RENDER_MAX_HEIGHT = 2.8F;
   private static final float FIREFLY_HEIGHT_DIVISOR = 2.8F;
   private static final float FIREFLY_FADE_IN_THRESHOLD = 0.15F;
   private static final float FIREFLY_FADE_IN_DIVISOR = 0.15F;
   private static final float FIREFLY_FADE_OUT_DIVISOR = 0.85F;
   private static final float MIN_FIREFLY_ALPHA = 0.01F;
   private static final float FIREFLY_ROTATION_GAIN = 2.5F;
   private static final float FIREFLY_HEIGHT_TWIST = 0.8F;
   private static final float FIREFLY_RADIUS_SHRINK = 0.35F;
   private static final float FIREFLY_GREEN = 0.84F;
   private static final float FIREFLY_BLUE = 0.92F;
   private static final float FIREFLY_ALPHA = 0.9F;
   private static final float MIN_CIRCLE_SCALE = 0.01F;
   private static final double CIRCLE_Y_OFFSET = 0.055;
   private static final float CIRCLE_RADIUS = 1.45F;
   private static final float CIRCLE_FULL_TURN = (float) (Math.PI * 2);
   private static final float CIRCLE_WIDTH = 0.05F;
   private static final float CIRCLE_GREEN = 0.84F;
   private static final float CIRCLE_BLUE = 0.92F;
   private static final float CIRCLE_ALPHA = 0.9F;
   private static final float DASH_RADIUS_FRACTION = 0.86F;
   private static final float DASH_ANGLE_STEP = (float) (Math.PI / 8);
   private static final float DASH_ROTATION_GAIN = 1.8F;
   private static final float DASH_ANGLE_FRACTION = 0.45F;
   private static final float DASH_WIDTH = 0.055F;
   private static final float DASH_GREEN = 0.44F;
   private static final float DASH_BLUE = 0.71F;
   private static final float DASH_ALPHA = 0.95F;
   private static final float SPOKE_ANGLE_STEP = (float) (Math.PI / 6);
   private static final float SPOKE_ROTATION_GAIN = 0.9F;
   private static final float SPOKE_HALF_WIDTH = 0.012F;
   private static final float SPOKE_GREEN = 0.44F;
   private static final float SPOKE_BLUE = 0.71F;
   private static final float SPOKE_ALPHA = 0.55F;
   private static final float INNER_CIRCLE_RADIUS_FRACTION = 0.52F;
   private static final float INNER_CIRCLE_FULL_TURN = (float) (Math.PI * 2);
   private static final float INNER_CIRCLE_WIDTH = 0.03F;
   private static final float INNER_CIRCLE_ROTATION_GAIN = 0.6F;
   private static final float INNER_CIRCLE_GREEN = 0.84F;
   private static final float INNER_CIRCLE_BLUE = 0.92F;
   private static final float INNER_CIRCLE_ALPHA = 0.7F;
   private static final float STAR_ROTATION_GAIN = 0.6F;
   private static final float STAR_START_FULL_TURN = (float) (Math.PI * 2);
   private static final float STAR_START_DIVISOR = 6.0F;
   private static final float STAR_END_FULL_TURN = (float) (Math.PI * 2);
   private static final float STAR_END_DIVISOR = 6.0F;
   private static final float STAR_HALF_WIDTH = 0.014F;
   private static final float STAR_GREEN = 0.44F;
   private static final float STAR_BLUE = 0.71F;
   private static final float STAR_ALPHA = 0.6F;
   private static final float RENDER_RING_RISE_STEP = 0.055F;
   private static final float RENDER_RING_MAX_HEIGHT = 2.9F;
   private static final float RENDER_RING_HEIGHT_WRAP = 2.9F;
   private static final float RING_HEIGHT_DIVISOR = 2.9F;
   private static final float RING_ALPHA_HALF_TURN = (float) Math.PI;
   private static final float MIN_RING_ALPHA = 0.02F;
   private static final float RING_RADIUS_BASE = 0.72F;
   private static final float RING_RADIUS_HEIGHT_GAIN = 0.34F;
   private static final float RING_FULL_TURN = (float) (Math.PI * 2);
   private static final float RING_WIDTH = 0.035F;
   private static final float RING_ROTATION_GAIN = 1.4F;
   private static final float RING_GREEN = 0.84F;
   private static final float RING_BLUE = 0.92F;
   private static final float RING_ALPHA = 0.75F;
   private static final float MIN_GROUND_QUAD_ALPHA = 0.004F;
   private static final float MIN_BILLBOARD_ALPHA = 0.004F;
   private static final float MIN_ARC_ALPHA = 0.004F;
   private static final float MIN_RIBBON_ALPHA = 0.004F;
   private static final float MIN_RIBBON_LENGTH = 1.0E-5F;
   private static final float FLASH_DURATION_MILLIS = 380.0F;
   private static final long NO_ACTIVE_FLASH = -1L;
   private static final float FLASH_ALPHA = 190.0F;
   private static final float MIN_OVERLAY_INTENSITY = 0.01F;
   private static final float OVERLAY_ALPHA = 22.0F;
   private static final float MOVEMENT_SPEED_DIVISOR = 0.22F;
   private static final float RAY_INTENSITY_BASE = 0.15F;
   private static final float RAY_MOVEMENT_GAIN = 0.85F;
   private static final float MIN_RAY_INTENSITY = 0.02F;
   private static final float RAY_OUTER_RADIUS_PADDING = 8.0F;
   private static final long RAY_TIME_WRAP_MILLIS = 100000L;
   private static final float MILLIS_PER_SECOND = 1000.0F;
   private static final float RAY_PULSE_BASE = 0.4F;
   private static final float RAY_PULSE_GAIN = 0.6F;
   private static final float RAY_ALPHA = 170.0F;
   private static final float RAY_INNER_RADIUS_BASE = 0.3F;
   private static final float RAY_INNER_RADIUS_GAIN = 0.38F;
   private static final double ACTIVATION_SECONDS = 0.55;
   private static final float ACTIVATION_RING_HEIGHT_RANGE = 2.9F;
   private static final float ACTIVATION_RING_COUNT_DIVISOR = 3.0F;
   private static final double DEACTIVATION_SECONDS = 0.35;
   private static final float MIN_ACTIVE_INTENSITY = 0.01F;
   private static final long NO_INITIAL_FLASH = -1L;
   private static final float INITIAL_FIREFLY_HEIGHT_RANGE = 2.8F;
   private static final float INITIAL_RING_HEIGHT_RANGE = 2.9F;
   private static final float INITIAL_RING_COUNT_DIVISOR = 3.0F;
   private static final long RAY_RANDOM_SEED = 661477L;
   private static final float RAY_ANGLE_RANGE = 360.0F;
   private static final float RAY_PHASE_RANGE = (float) (Math.PI * 2);
   private static final float RAY_MIN_FREQUENCY = 2.5F;
   private static final float RAY_FREQUENCY_RANGE = 4.0F;
   private static final float RAY_HALF_WIDTH_RANGE = 2.5F;

   private void drawBillboardQuad(
      BufferBuilder vertices,
      double x,
      double y,
      double z,
      float size,
      float red,
      float green,
      float blue,
      float alpha
   ) {
      if (!(alpha <= MIN_BILLBOARD_ALPHA) && !(size <= 0.0F)) {
         float rightX = this.cameraRight.x * size;
         float rightY = this.cameraRight.y * size;
         float rightZ = this.cameraRight.z * size;
         float upX = this.cameraUp.x * size;
         float upY = this.cameraUp.y * size;
         float upZ = this.cameraUp.z * size;
         float centerX = (float)x;
         float centerY = (float)y;
         float centerZ = (float)z;
         vertices.addVertex(
               centerX - rightX - upX,
               centerY - rightY - upY,
               centerZ - rightZ - upZ
            )
            .setUv(0.0F, 0.0F)
            .setColor(red, green, blue, alpha);
         vertices.addVertex(
               centerX - rightX + upX,
               centerY - rightY + upY,
               centerZ - rightZ + upZ
            )
            .setUv(0.0F, 1.0F)
            .setColor(red, green, blue, alpha);
         vertices.addVertex(
               centerX + rightX + upX,
               centerY + rightY + upY,
               centerZ + rightZ + upZ
            )
            .setUv(1.0F, 1.0F)
            .setColor(red, green, blue, alpha);
         vertices.addVertex(
               centerX + rightX - upX,
               centerY + rightY - upY,
               centerZ + rightZ - upZ
            )
            .setUv(1.0F, 0.0F)
            .setColor(red, green, blue, alpha);
      }
   }

   private static void drawGroundQuad(
      BufferBuilder vertices,
      double x,
      double y,
      double z,
      float radius,
      float red,
      float green,
      float blue,
      float alpha
   ) {
      if (!(alpha <= MIN_GROUND_QUAD_ALPHA) && !(radius <= 0.0F)) {
         float minX = (float)(x - radius);
         float maxX = (float)(x + radius);
         float minZ = (float)(z - radius);
         float maxZ = (float)(z + radius);
         float height = (float)y;
         vertices.addVertex(minX, height, minZ)
            .setUv(0.0F, 0.0F)
            .setColor(red, green, blue, alpha);
         vertices.addVertex(minX, height, maxZ)
            .setUv(0.0F, 1.0F)
            .setColor(red, green, blue, alpha);
         vertices.addVertex(maxX, height, maxZ)
            .setUv(1.0F, 1.0F)
            .setColor(red, green, blue, alpha);
         vertices.addVertex(maxX, height, minZ)
            .setUv(1.0F, 0.0F)
            .setColor(red, green, blue, alpha);
      }
   }

   private static void drawAnnularArc(
      BufferBuilder vertices,
      double x,
      double y,
      double z,
      float startAngle,
      float endAngle,
      float innerRadius,
      float outerRadius,
      int segments,
      float rotation,
      float red,
      float green,
      float blue,
      float alpha
   ) {
      if (!(alpha <= MIN_ARC_ALPHA) && !(innerRadius <= 0.0F)) {
         float angleStep = (endAngle - startAngle) / segments;
         float height = (float)y;

         for (int segmentIndex = 0; segmentIndex < segments; segmentIndex++) {
            float angle = startAngle + angleStep * segmentIndex + rotation;
            float nextAngle = angle + angleStep;
            float cosine = Mth.cos(angle);
            float sine = Mth.sin(angle);
            float nextCosine = Mth.cos(nextAngle);
            float nextSine = Mth.sin(nextAngle);
            vertices.addVertex(
                  (float)(x + cosine * innerRadius),
                  height,
                  (float)(z + sine * innerRadius)
               )
               .setColor(red, green, blue, alpha);
            vertices.addVertex(
                  (float)(x + cosine * outerRadius),
                  height,
                  (float)(z + sine * outerRadius)
               )
               .setColor(red, green, blue, alpha);
            vertices.addVertex(
                  (float)(x + nextCosine * outerRadius),
                  height,
                  (float)(z + nextSine * outerRadius)
               )
               .setColor(red, green, blue, alpha);
            vertices.addVertex(
                  (float)(x + nextCosine * innerRadius),
                  height,
                  (float)(z + nextSine * innerRadius)
               )
               .setColor(red, green, blue, alpha);
         }
      }
   }

   public static void activate(float intensity) {
      boolean wasInactive = targetIntensity <= 0.0F;
      targetIntensity = Mth.clamp(intensity, 0.0F, 1.0F);
      if (wasInactive) {
         flashStartedAt = System.currentTimeMillis();
         activationAnimation.animate(1.0, ACTIVATION_SECONDS, Easings.BACK_OUT);

         for (int ringIndex = 0; ringIndex < 3; ringIndex++) {
            ringHeights[ringIndex] = ACTIVATION_RING_HEIGHT_RANGE * ringIndex / ACTIVATION_RING_COUNT_DIVISOR;
         }
      }
   }

   public static boolean isActive() {
      return intensity > MIN_ACTIVE_INTENSITY;
   }

   public static void renderOverlay(GuiGraphics graphics) {
      long now = System.currentTimeMillis();
      int width = graphics.guiWidth();
      int height = graphics.guiHeight();
      if (flashStartedAt > 0L) {
         float flashFraction = (float)(now - flashStartedAt) / FLASH_DURATION_MILLIS;
         if (flashFraction >= 1.0F) {
            flashStartedAt = NO_ACTIVE_FLASH;
         } else {
            float flashAlpha = 1.0F - flashFraction;
            graphics.fill(
               RenderType.guiOverlay(),
               0,
               0,
               width,
               height,
               ARGB.color((int)(flashAlpha * flashAlpha * FLASH_ALPHA), 255, 225, 240)
            );
         }
      }

      if (!(intensity <= MIN_OVERLAY_INTENSITY)) {
         graphics.fill(
            RenderType.guiOverlay(), 0, 0, width, height, ARGB.color((int)(intensity * OVERLAY_ALPHA), 255, 140, 195)
         );
         Minecraft minecraft = Minecraft.getInstance();
         float movementFraction = 0.0F;
         if (minecraft.player != null) {
            Vec3 velocity = minecraft.player.getDeltaMovement();
            movementFraction = Mth.clamp(
               (float)Math.sqrt(velocity.x * velocity.x + velocity.z * velocity.z)
                  / MOVEMENT_SPEED_DIVISOR,
               0.0F,
               1.0F
            );
         }

         float rayIntensity = intensity * (RAY_INTENSITY_BASE + RAY_MOVEMENT_GAIN * movementFraction);
         if (!(rayIntensity <= MIN_RAY_INTENSITY)) {
            float centerX = width / 2.0F;
            float centerY = height / 2.0F;
            float outerRadius = Mth.sqrt(
                  centerX * centerX + centerY * centerY
               )
               + RAY_OUTER_RADIUS_PADDING;
            float elapsedSeconds = (float)(now % RAY_TIME_WRAP_MILLIS) / MILLIS_PER_SECOND;
            PoseStack pose = graphics.pose();

            for (int rayIndex = 0; rayIndex < 34; rayIndex++) {
               float pulse = RAY_PULSE_BASE
                  + RAY_PULSE_GAIN * Mth.sin(elapsedSeconds * rayFrequencies[rayIndex] + rayPhases[rayIndex]);
               int alpha = (int)(rayIntensity * RAY_ALPHA * pulse);
               if (alpha > 3) {
                  float innerRadius = outerRadius * (RAY_INNER_RADIUS_BASE + rayLengthFractions[rayIndex] * RAY_INNER_RADIUS_GAIN);
                  float halfWidth = rayHalfWidths[rayIndex];
                  pose.pushPose();
                  pose.rotateAround(
                     com.mojang.math.Axis.ZP.rotationDegrees(rayAngles[rayIndex]), centerX, centerY, 0.0F
                  );
                  graphics.fill(
                     RenderType.guiOverlay(),
                     (int)(centerX - halfWidth),
                     (int)(centerY - outerRadius),
                     (int)(centerX + halfWidth),
                     (int)(centerY - innerRadius),
                     ARGB.color(Math.min(alpha, 255), 255, 255, 255)
                  );
                  pose.popPose();
               }
            }
         }
      }
   }

   public static void tick() {
      if (intensity < targetIntensity) {
         intensity = Math.min(targetIntensity, intensity + INTENSITY_RISE_STEP);
      } else if (intensity > targetIntensity) {
         intensity = Math.max(targetIntensity, intensity - INTENSITY_FALL_STEP);
      }

      if (!(intensity <= MIN_TICK_INTENSITY)) {
         ticks++;
         rotation = rotation + ROTATION_STEP;
         if (rotation > ROTATION_FULL_TURN) {
            rotation = rotation - ROTATION_WRAP;
         }

         for (int fireflyIndex = 0; fireflyIndex < 26; fireflyIndex++) {
            fireflyHeights[fireflyIndex] = fireflyHeights[fireflyIndex] + fireflyRiseSpeeds[fireflyIndex];
            if (fireflyHeights[fireflyIndex] > FIREFLY_MAX_HEIGHT) {
               resetFirefly(fireflyIndex);
            }
         }

         for (int ringIndex = 0; ringIndex < 3; ringIndex++) {
            ringHeights[ringIndex] = ringHeights[ringIndex] + RING_RISE_STEP;
            if (ringHeights[ringIndex] > RING_MAX_HEIGHT) {
               ringHeights[ringIndex] = ringHeights[ringIndex] - RING_HEIGHT_WRAP;
            }
         }

         spawnCherryLeaves();
      }
   }

   private void renderFireflies(
      Minecraft minecraft,
      double x,
      double y,
      double z,
      float intensity,
      float scale,
      float partialTick
   ) {
      DynamicTexture texture = sg.ClientTextureCache.get(FIREFLY_TEXTURE_PATH);
      if (texture != null) {
         RenderSystem.setShader(CoreShaders.POSITION_TEX_COLOR);
         RenderSystem.setShaderTexture(0, texture.getId());
         BufferBuilder vertices = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_TEX_COLOR);
         float pulse = FIREFLY_PULSE_BASE + FIREFLY_PULSE_GAIN * Mth.sin((ticks + partialTick) * FIREFLY_PULSE_SPEED);
         float groundRadius = GROUND_SPRITE_RADIUS * scale;
         drawGroundQuad(
            vertices,
            x,
            y + GROUND_SPRITE_Y_OFFSET,
            z,
            groundRadius,
            1.0F,
            GROUND_SPRITE_GREEN,
            GROUND_SPRITE_BLUE,
            intensity * GROUND_SPRITE_ALPHA * pulse
         );
         Quaternionf cameraRotation = minecraft.getEntityRenderDispatcher().cameraOrientation();
         this.cameraRight.set(1.0F, 0.0F, 0.0F).rotate(cameraRotation);
         this.cameraUp.set(0.0F, 1.0F, 0.0F).rotate(cameraRotation);

         for (int fireflyIndex = 0; fireflyIndex < 26; fireflyIndex++) {
            float height = fireflyHeights[fireflyIndex] + fireflyRiseSpeeds[fireflyIndex] * partialTick;
            if (!(height < 0.0F) && !(height > FIREFLY_RENDER_MAX_HEIGHT)) {
               float heightFraction = height / FIREFLY_HEIGHT_DIVISOR;
               float alpha = heightFraction < FIREFLY_FADE_IN_THRESHOLD
                  ? heightFraction / FIREFLY_FADE_IN_DIVISOR
                  : (1.0F - heightFraction) / FIREFLY_FADE_OUT_DIVISOR;
               if (!(alpha <= MIN_FIREFLY_ALPHA)) {
                  float angle = fireflyAngles[fireflyIndex] + rotation * FIREFLY_ROTATION_GAIN + height * FIREFLY_HEIGHT_TWIST;
                  float radius = fireflyRadii[fireflyIndex] * (1.0F - heightFraction * FIREFLY_RADIUS_SHRINK);
                  this.drawBillboardQuad(
                     vertices,
                     x + Mth.cos(angle) * radius,
                     y + height,
                     z + Mth.sin(angle) * radius,
                     fireflySizes[fireflyIndex] * scale,
                     1.0F,
                     FIREFLY_GREEN,
                     FIREFLY_BLUE,
                     intensity * alpha * FIREFLY_ALPHA
                  );
               }
            }
         }

         MeshData mesh = vertices.build();
         if (mesh != null) {
            com.mojang.blaze3d.vertex.BufferUploader.drawWithShader(mesh);
         }
      }
   }

   public static void deactivate() {
      if (!(targetIntensity <= 0.0F)) {
         targetIntensity = 0.0F;
         activationAnimation.animate(0.0, DEACTIVATION_SECONDS, Easings.BACK_IN);
      }
   }

   private static void drawGroundRibbon(
      BufferBuilder vertices,
      double x,
      double y,
      double z,
      float startX,
      float startZ,
      float endX,
      float endZ,
      float halfWidth,
      float red,
      float green,
      float blue,
      float alpha
   ) {
      if (!(alpha <= MIN_RIBBON_ALPHA)) {
         float deltaX = endX - startX;
         float deltaZ = endZ - startZ;
         float length = Mth.sqrt(
            deltaX * deltaX + deltaZ * deltaZ
         );
         if (!(length < MIN_RIBBON_LENGTH)) {
            float normalX = -deltaZ / length * halfWidth;
            float normalZ = deltaX / length * halfWidth;
            float height = (float)y;
            vertices.addVertex(
                  (float)(x + startX + normalX),
                  height,
                  (float)(z + startZ + normalZ)
               )
               .setColor(red, green, blue, alpha);
            vertices.addVertex(
                  (float)(x + startX - normalX),
                  height,
                  (float)(z + startZ - normalZ)
               )
               .setColor(red, green, blue, alpha);
            vertices.addVertex(
                  (float)(x + endX - normalX),
                  height,
                  (float)(z + endZ - normalZ)
               )
               .setColor(red, green, blue, alpha);
            vertices.addVertex(
                  (float)(x + endX + normalX),
                  height,
                  (float)(z + endZ + normalZ)
               )
               .setColor(red, green, blue, alpha);
         }
      }
   }

   private AnimeAuraRenderer() {
   }

   static {
      for (int fireflyIndex = 0; fireflyIndex < 26; fireflyIndex++) {
         resetFirefly(fireflyIndex);
         fireflyHeights[fireflyIndex] = RANDOM.nextFloat() * INITIAL_FIREFLY_HEIGHT_RANGE;
      }

      for (int ringIndex = 0; ringIndex < 3; ringIndex++) {
         ringHeights[ringIndex] = INITIAL_RING_HEIGHT_RANGE * ringIndex / INITIAL_RING_COUNT_DIVISOR;
      }

      RandomSource rayRandom = RandomSource.create(RAY_RANDOM_SEED);

      for (int rayIndex = 0; rayIndex < 34; rayIndex++) {
         rayAngles[rayIndex] = rayRandom.nextFloat() * RAY_ANGLE_RANGE;
         rayPhases[rayIndex] = rayRandom.nextFloat() * RAY_PHASE_RANGE;
         rayFrequencies[rayIndex] = RAY_MIN_FREQUENCY + rayRandom.nextFloat() * RAY_FREQUENCY_RANGE;
         rayLengthFractions[rayIndex] = rayRandom.nextFloat();
         rayHalfWidths[rayIndex] = 1.0F + rayRandom.nextFloat() * RAY_HALF_WIDTH_RANGE;
      }
   }

   @Subscribe
   public void onWorldRender(WorldRenderEvent event) {
      activationAnimation.update();
      float scale = Math.max(0.0F, (float)activationAnimation.getValue());
      if (!(intensity <= MIN_WORLD_INTENSITY) || !(scale <= MIN_WORLD_SCALE)) {
         Minecraft minecraft = Minecraft.getInstance();
         if (minecraft.player != null && minecraft.level != null) {
            float partialTick = event.getPartialTick();
            Vec3 camera = event.getCamera().getPosition();
            double x = Mth.lerp(
                  partialTick, minecraft.player.xOld, minecraft.player.getX()
               )
               - camera.x;
            double y = Mth.lerp(
                  partialTick, minecraft.player.yOld, minecraft.player.getY()
               )
               - camera.y;
            double z = Mth.lerp(
                  partialTick, minecraft.player.zOld, minecraft.player.getZ()
               )
               - camera.z;
            RenderSystem.enableBlend();
            RenderSystem.enableDepthTest();
            RenderSystem.depthMask(false);
            RenderSystem.disableCull();
            RenderSystem.blendFuncSeparate(
               GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO
            );

            try {
               this.renderFireflies(
                  minecraft,
                  x,
                  y,
                  z,
                  intensity,
                  scale,
                  partialTick
               );
               this.renderMagicCircle(
                  x,
                  y,
                  z,
                  intensity,
                  scale,
                  partialTick
               );
            } finally {
               RenderSystem.blendFuncSeparate(
                  GlStateManager.SourceFactor.SRC_ALPHA,
                  GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                  GlStateManager.SourceFactor.ONE,
                  GlStateManager.DestFactor.ZERO
               );
               RenderSystem.depthMask(true);
               RenderSystem.enableCull();
               RenderSystem.disableBlend();
            }
         }
      }
   }

   private static void spawnCherryLeaves() {
      if ((ticks & 1) == 0) {
         Minecraft minecraft = Minecraft.getInstance();
         if (minecraft.player != null && minecraft.level != null) {
            for (int particleIndex = 0; particleIndex < 2; particleIndex++) {
               float angle = rotation * CHERRY_ROTATION_GAIN + particleIndex * CHERRY_PAIR_ANGLE + RANDOM.nextFloat() * CHERRY_RANDOM_ANGLE_RANGE;
               float radius = CHERRY_MIN_RADIUS + RANDOM.nextFloat() * CHERRY_RADIUS_RANGE;
               double x = minecraft.player.getX() + Mth.cos(angle) * radius;
               double z = minecraft.player.getZ() + Mth.sin(angle) * radius;
               double y = minecraft.player.getEyeY() + CHERRY_MIN_EYE_HEIGHT + RANDOM.nextDouble() * CHERRY_HEIGHT_RANGE;
               minecraft.level
                  .addAlwaysVisibleParticle(
                     ParticleTypes.CHERRY_LEAVES, x, y, z, 0.0, 0.0, 0.0
                  );
            }
         }
      }
   }

   private void renderMagicCircle(
      double x,
      double y,
      double z,
      float intensity,
      float scale,
      float partialTick
   ) {
      if (!(scale <= MIN_CIRCLE_SCALE)) {
         RenderSystem.setShader(CoreShaders.POSITION_COLOR);
         BufferBuilder vertices = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR);
         double groundY = y + CIRCLE_Y_OFFSET;
         float radius = CIRCLE_RADIUS * scale;
         drawAnnularArc(
            vertices,
            x,
            groundY,
            z,
            0.0F,
            CIRCLE_FULL_TURN,
            radius,
            radius + CIRCLE_WIDTH,
            48,
            rotation,
            1.0F,
            CIRCLE_GREEN,
            CIRCLE_BLUE,
            intensity * CIRCLE_ALPHA
         );
         float dashedRadius = radius * DASH_RADIUS_FRACTION;
         float dashAngleStep = DASH_ANGLE_STEP;

         for (int dashIndex = 0; dashIndex < 16; dashIndex++) {
            float dashAngle = -rotation * DASH_ROTATION_GAIN + dashAngleStep * dashIndex;
            drawAnnularArc(
               vertices,
               x,
               groundY,
               z,
               dashAngle,
               dashAngle + dashAngleStep * DASH_ANGLE_FRACTION,
               dashedRadius,
               dashedRadius + DASH_WIDTH,
               3,
               0.0F,
               1.0F,
               DASH_GREEN,
               DASH_BLUE,
               intensity * DASH_ALPHA
            );
         }

         float spokeAngleStep = SPOKE_ANGLE_STEP;

         for (int spokeIndex = 0; spokeIndex < 12; spokeIndex++) {
            float spokeAngle = rotation * SPOKE_ROTATION_GAIN + spokeAngleStep * spokeIndex;
            float cosine = Mth.cos(spokeAngle);
            float sine = Mth.sin(spokeAngle);
            drawGroundRibbon(
               vertices,
               x,
               groundY,
               z,
               cosine * dashedRadius,
               sine * dashedRadius,
               cosine * radius,
               sine * radius,
               SPOKE_HALF_WIDTH,
               1.0F,
               SPOKE_GREEN,
               SPOKE_BLUE,
               intensity * SPOKE_ALPHA
            );
         }

         float innerRadius = radius * INNER_CIRCLE_RADIUS_FRACTION;
         drawAnnularArc(
            vertices,
            x,
            groundY,
            z,
            0.0F,
            INNER_CIRCLE_FULL_TURN,
            innerRadius,
            innerRadius + INNER_CIRCLE_WIDTH,
            48,
            -rotation * INNER_CIRCLE_ROTATION_GAIN,
            1.0F,
            INNER_CIRCLE_GREEN,
            INNER_CIRCLE_BLUE,
            intensity * INNER_CIRCLE_ALPHA
         );
         float starRotation = -rotation * STAR_ROTATION_GAIN;

         for (int starIndex = 0; starIndex < 6; starIndex++) {
            float starStartAngle = starRotation + STAR_START_FULL_TURN * starIndex / STAR_START_DIVISOR;
            float starEndAngle = starRotation + STAR_END_FULL_TURN * ((starIndex + 2) % 6) / STAR_END_DIVISOR;
            drawGroundRibbon(
               vertices,
               x,
               groundY,
               z,
               Mth.cos(starStartAngle) * innerRadius,
               Mth.sin(starStartAngle) * innerRadius,
               Mth.cos(starEndAngle) * innerRadius,
               Mth.sin(starEndAngle) * innerRadius,
               STAR_HALF_WIDTH,
               1.0F,
               STAR_GREEN,
               STAR_BLUE,
               intensity * STAR_ALPHA
            );
         }

         for (int ringIndex = 0; ringIndex < 3; ringIndex++) {
            float ringHeight = ringHeights[ringIndex] + RENDER_RING_RISE_STEP * partialTick;
            if (ringHeight > RENDER_RING_MAX_HEIGHT) {
               ringHeight -= RENDER_RING_HEIGHT_WRAP;
            }

            float ringProgress = ringHeight / RING_HEIGHT_DIVISOR;
            float ringAlpha = Mth.sin(ringProgress * RING_ALPHA_HALF_TURN);
            if (!(ringAlpha <= MIN_RING_ALPHA)) {
               float ringRadius = radius * (RING_RADIUS_BASE + ringProgress * RING_RADIUS_HEIGHT_GAIN);
               drawAnnularArc(
                  vertices,
                  x,
                  y + ringHeight,
                  z,
                  0.0F,
                  RING_FULL_TURN,
                  ringRadius,
                  ringRadius + RING_WIDTH,
                  48,
                  rotation * RING_ROTATION_GAIN,
                  1.0F,
                  RING_GREEN,
                  RING_BLUE,
                  intensity * ringAlpha * RING_ALPHA
               );
            }
         }

         MeshData mesh = vertices.build();
         if (mesh != null) {
            com.mojang.blaze3d.vertex.BufferUploader.drawWithShader(mesh);
         }
      }
   }

   private static void resetFirefly(int index) {
      fireflyAngles[index] = RANDOM.nextFloat() * FIREFLY_ANGLE_RANGE;
      fireflyRadii[index] = FIREFLY_MIN_RADIUS + RANDOM.nextFloat() * FIREFLY_RADIUS_RANGE;
      fireflyHeights[index] = -RANDOM.nextFloat() * FIREFLY_INITIAL_HEIGHT_RANGE;
      fireflyRiseSpeeds[index] = FIREFLY_MIN_RISE_SPEED + RANDOM.nextFloat() * FIREFLY_RISE_SPEED_RANGE;
      fireflySizes[index] = FIREFLY_MIN_SIZE + RANDOM.nextFloat() * FIREFLY_SIZE_RANGE;
   }
}
