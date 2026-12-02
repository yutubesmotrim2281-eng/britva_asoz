package britva.client.module.impl.render;

import britva.client.BritvaClient;
import britva.client.bot.BotSessionManager;
import britva.client.event.Subscribe;
import britva.client.event.impl.MotionEvent;
import britva.client.event.impl.WorldChangeEvent;
import britva.client.event.impl.WorldRenderEvent;
import britva.client.module.api.Category;
import britva.client.module.api.Module;
import britva.client.render.ColorUtils;
import britva.client.setting.BooleanSetting;
import britva.client.setting.SliderSetting;
import britva.client.util.time.Stopwatch;
import britva.client.util.world.ClientWorldUtils;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ThreadLocalRandom;
import lombok.Generated;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.CoreShaders;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import sg.LazyValue;
import sg.IndependentUpdateScheduler;
import sg.MatrixGlyphAtlas;
import com.mojang.math.Axis;
import sg.SecondsEasings;
import sg.SecondsAnimation;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import sg.ClientTextureCache;
import com.mojang.blaze3d.vertex.BufferUploader;
import sg.ClientMath;

public class WorldParticles extends Module {
   public static sg.LazyValue<WorldParticles> INSTANCE = sg.LazyValue.of(() -> Module.getModule(WorldParticles.class));
   BooleanSetting particlesEnabled;
   public SliderSetting particleCount;
   public SliderSetting particleLifetime;
   public SliderSetting fallSpeed;
   private final CopyOnWriteArrayList<WorldParticles.Particle> particles;
   private static final String Ьl = "wpUpdate";
   private static final String ЬВ = "wpAnim";
   private final BooleanSetting matrixEnabled;
   private final SliderSetting matrixColumns;
   private final SliderSetting matrixRadius;
   private final SliderSetting matrixSpeed;
   private final SliderSetting matrixTailLength;
   private final SliderSetting matrixGlyphSize;
   private final SliderSetting matrixGlow;
   private static final float 西п = 40.0F;
   private static final int нч = 56;
   private static final float 西Р = 1.0F;
   private static final boolean Ьм = true;
   private static final Quaternionf BILLBOARD_FLIP = com.mojang.math.Axis.ZP.rotationDegrees(WorldParticles.BILLBOARD_FLIP_DEGREES);
   private final Quaternionf billboardRotation;
   private final Vector3f billboardRight;
   private final Vector3f billboardUp;
   public static final List<WorldParticles.Vec2fColored> coloredPoints = new ArrayList<>();
   private static final String Ь9 = "wpMatrix";
   private static final int нЬ = 40;
   private static final long longValue3 = 220L;
   private static final long INITIAL_MATRIX_FADE_OUT_MILLIS = 420L;
   private final CopyOnWriteArrayList<WorldParticles.Rain> rainColumns;
   private long lastMatrixUpdateMillis;
   private static final String MODULE_NAME = "WorldParticles";
   private static final String MODULE_DESCRIPTION = "Партиклы мира";
   private static final String PARTICLES_LABEL = "Particles";
   private static final String PARTICLES_DESCRIPTION = "Particles";
   private static final String PARTICLE_COUNT_LABEL = "Количество";
   private static final float DEFAULT_PARTICLE_COUNT = 10.0F;
   private static final float MAX_PARTICLE_COUNT = 20.0F;
   private static final String PARTICLE_COUNT_DESCRIPTION = "Particles";
   private static final String PARTICLE_LIFETIME_LABEL = "Время жизни";
   private static final float DEFAULT_PARTICLE_LIFETIME = 1500.0F;
   private static final float MIN_PARTICLE_LIFETIME = 1000.0F;
   private static final float MAX_PARTICLE_LIFETIME = 3500.0F;
   private static final float PARTICLE_LIFETIME_STEP = 100.0F;
   private static final String PARTICLE_LIFETIME_DESCRIPTION = "Particles";
   private static final String FALL_SPEED_LABEL = "Скорость падения";
   private static final float DEFAULT_FALL_SPEED = 5.0F;
   private static final float MAX_FALL_SPEED = 20.0F;
   private static final String FALL_SPEED_DESCRIPTION = "Particles";
   private static final String MATRIX_LABEL = "Матричный дождь";
   private static final String MATRIX_DESCRIPTION = "Matrix";
   private static final String MATRIX_COLUMNS_LABEL = "Колонок";
   private static final float DEFAULT_MATRIX_COLUMNS = 250.0F;
   private static final float MIN_MATRIX_COLUMNS = 10.0F;
   private static final float MAX_MATRIX_COLUMNS = 250.0F;
   private static final float MATRIX_COLUMNS_STEP = 5.0F;
   private static final String MATRIX_COLUMNS_DESCRIPTION = "Matrix";
   private static final String MATRIX_RADIUS_LABEL = "Радиус";
   private static final float DEFAULT_MATRIX_RADIUS = 48.0F;
   private static final float MIN_MATRIX_RADIUS = 8.0F;
   private static final float MAX_MATRIX_RADIUS = 48.0F;
   private static final String MATRIX_RADIUS_DESCRIPTION = "Matrix";
   private static final String MATRIX_SPEED_LABEL = "Скорость";
   private static final float DEFAULT_MATRIX_SPEED = 9.0F;
   private static final float MAX_MATRIX_SPEED = 15.0F;
   private static final float MATRIX_SPEED_STEP = 0.5F;
   private static final String MATRIX_SPEED_DESCRIPTION = "Matrix";
   private static final String MATRIX_TAIL_LABEL = "Длина хвоста";
   private static final float DEFAULT_MATRIX_TAIL = 40.0F;
   private static final float MIN_MATRIX_TAIL = 15.0F;
   private static final float MAX_MATRIX_TAIL = 40.0F;
   private static final String MATRIX_TAIL_DESCRIPTION = "Matrix";
   private static final String MATRIX_GLYPH_LABEL = "Размер символа";
   private static final float DEFAULT_MATRIX_GLYPH_SIZE = 0.2F;
   private static final float MIN_MATRIX_GLYPH_SIZE = 0.2F;
   private static final float MAX_MATRIX_GLYPH_SIZE = 0.3F;
   private static final float MATRIX_GLYPH_SIZE_STEP = 0.05F;
   private static final String MATRIX_GLYPH_DESCRIPTION = "Matrix";
   private static final String MATRIX_GLOW_LABEL = "Доп. свечение";
   private static final float DEFAULT_MATRIX_GLOW = 100.0F;
   private static final float MAX_MATRIX_GLOW = 100.0F;
   private static final float MATRIX_GLOW_STEP = 5.0F;
   private static final String MATRIX_GLOW_DESCRIPTION = "Matrix";
   private static final String MATRIX_SEARCH_ALIAS = "matrix";
   private static final String RUSSIAN_MATRIX_SEARCH_ALIAS = "матрица";
   private static final String MATRIX_ADJECTIVE_SEARCH_ALIAS = "матричный";
   private static final String RAIN_RUSSIAN_SEARCH_ALIAS = "дождь";
   private static final String RAIN_SEARCH_ALIAS = "rain";
   private static final String KATAKANA_SEARCH_ALIAS = "katakana";
   private static final String PARTICLE_UPDATE_TASK = "wpUpdate";
   private static final long PARTICLE_UPDATE_INTERVAL_MILLIS = 5L;
   private static final String PARTICLE_ANIMATION_TASK = "wpAnim";
   private static final long PARTICLE_ANIMATION_INTERVAL_MILLIS = 5L;
   private static final String MATRIX_UPDATE_TASK = "wpMatrix";
   private static final long MATRIX_UPDATE_INTERVAL_MILLIS = 5L;
   private static final String REMOVE_PARTICLE_UPDATE_TASK = "wpUpdate";
   private static final String REMOVE_PARTICLE_ANIMATION_TASK = "wpAnim";
   private static final String REMOVE_MATRIX_UPDATE_TASK = "wpMatrix";
   private static final float PARTICLE_EXPIRY_EXTRA_MILLIS = 500.0F;
   private static final float FALL_SPEED_SCALE = 1.0E-5F;
   private static final double PARTICLE_FADE_DURATION_MILLIS = 500.0;
   private static final double FADE_IN_MILLIS_PER_SECOND = 1000.0;
   private static final double FADE_OUT_MILLIS_PER_SECOND = 1000.0;
   private static final double INITIAL_FALL_DIRECTION = -1.0;
   private static final String PARTICLE_TEXTURE = "image/fireflys.png";
   private static final float PARTICLE_ALPHA_SCALE = 255.0F;
   private static final double PARTICLE_PULSE_PERIOD_MILLIS = 200.0;
   private static final double PARTICLE_PULSE_NORMALIZER = 2.0;
   private static final float PARTICLE_GLOW_SIZE_SCALE = 4.0F;
   private static final float PARTICLE_GLOW_ALPHA_SCALE = 0.1F;
   private static final float PARTICLE_RED_NORMALIZER = 255.0F;
   private static final float PARTICLE_GREEN_NORMALIZER = 255.0F;
   private static final float PARTICLE_BLUE_NORMALIZER = 255.0F;
   private static final float PARTICLE_ALPHA_NORMALIZER = 255.0F;
   private static final float PARTICLE_RADIUS = 0.15F;
   private static final float MAX_PARTICLE_ROTATION = 360.0F;
   private static final double PARTICLE_ROTATION_STEP = 15.0;
   private static final float MILLIS_PER_SECOND = 1000.0F;
   private static final float MAX_MATRIX_DELTA_SECONDS = 0.1F;
   private static final long MATRIX_REPLACEMENT_FADE_MILLIS = 420L;
   private static final float MATRIX_SYMBOL_CHANGE_RATE = 12.0F;
   private static final double MATRIX_DESPAWN_RADIUS_SCALE = 1.6;
   private static final float MATRIX_GLYPH_SPACING_SCALE = 1.05F;
   private static final double PI_RADIANS = Math.PI;
   private static final double FULL_CIRCLE_SCALE = 2.0;
   private static final double MATRIX_SPAWN_EYE_OFFSET = 2.0;
   private static final double MATRIX_SPAWN_HEIGHT_RANGE = 40.0;
   private static final double MATRIX_FALLBACK_DROP_HEIGHT = 56.0;
   private static final double MATRIX_GROUND_SCAN_HEIGHT = 56.0;
   private static final float MIN_MATRIX_DROP_GLYPHS = 3.0F;
   private static final float MIN_MATRIX_SPEED_SCALE = 0.6F;
   private static final float MATRIX_SPEED_VARIATION = 0.8F;
   private static final float MIN_MATRIX_OPACITY = 0.55F;
   private static final float MATRIX_OPACITY_VARIATION = 0.45F;
   private static final float MATRIX_PULSE_PHASE_RANGE = 6.28F;
   private static final float GLOW_PERCENT_NORMALIZER = 100.0F;
   private static final int WHITE_RGB = 16777215;
   private static final float HEAD_WHITE_PROGRESS = 0.85F;
   private static final double TAIL_ALPHA_EXPONENT = 1.6;
   private static final float TAIL_COLOR_WHITE_PROGRESS = 0.45F;
   private static final float TAIL_COLOR_WHITE_DECREMENT = 0.22F;
   private static final double FOV_HALF_SCALE = 2.0;
   private static final double HORIZONTAL_FOV_MARGIN_DEGREES = 20.0;
   private static final double MAX_HORIZONTAL_FOV_DEGREES = 89.0;
   private static final float MIN_MATRIX_FADE = 0.01F;
   private static final double UNCULLED_HORIZONTAL_RADIUS = 2.0;
   private static final float MIN_MATRIX_DISTANCE_FADE = 0.01F;
   private static final float MATRIX_PULSE_BASE = 0.85F;
   private static final float MATRIX_PULSE_AMPLITUDE = 0.15F;
   private static final double MATRIX_PULSE_PERIOD_MILLIS = 260.0;
   private static final float GLYPH_RENDER_SIZE_SCALE = 0.72F;
   private static final float MIN_GLYPH_ALPHA = 0.015F;
   private static final float GLYPH_DISTANCE_ALPHA_THRESHOLD = 0.05F;
   private static final float GLOW_SIZE_SCALE = 1.8F;
   private static final float GLOW_ALPHA_SCALE = 0.25F;
   private static final float MATRIX_FADE_IN_MILLIS = 220.0F;
   private static final float MATRIX_FADE_OUT_MILLIS = 420.0F;
   private static final double MATRIX_NEAR_DISTANCE = 0.7F;
   private static final float MATRIX_NEAR_FADE_RANGE = 1.3F;
   private static final float MATRIX_FAR_FADE_START_SCALE = 0.6F;
   private static final float MATRIX_FAR_FADE_RANGE_SCALE = 0.6F;
   private static final float GLYPH_RED_NORMALIZER = 255.0F;
   private static final float GLYPH_GREEN_NORMALIZER = 255.0F;
   private static final float GLYPH_BLUE_NORMALIZER = 255.0F;
   private static final float GLYPH_ALPHA_NORMALIZER = 255.0F;
   private static final double CULLED_PARTICLE_PULSE_PERIOD_MILLIS = 200.0;
   private static final double CULLED_PARTICLE_PULSE_NORMALIZER = 2.0;
   private static final float MAX_CULLED_PARTICLE_ALPHA = 0.2F;
   private static final float BILLBOARD_FLIP_DEGREES = 180.0F;

   private static void emitMatrixGlyph(
      BufferBuilder buffer,
      float x,
      float y,
      float z,
      float rightX,
      float rightZ,
      float yOffset,
      float halfSize,
      float uLeft,
      float uRight,
      float vTop,
      float vBottom,
      int color
   ) {
      float red = (color >> 16 & 0xFF) / GLYPH_RED_NORMALIZER;
      float green = (color >> 8 & 0xFF) / GLYPH_GREEN_NORMALIZER;
      float blue = (color & 0xFF) / GLYPH_BLUE_NORMALIZER;
      float alpha = (color >>> 24) / GLYPH_ALPHA_NORMALIZER;
      float halfRightX = rightX * halfSize;
      float halfRightZ = rightZ * halfSize;
      float bottomY = y + yOffset - halfSize;
      float topY = y + yOffset + halfSize;
      buffer.addVertex(
            x - halfRightX, bottomY, z - halfRightZ
         )
         .setUv(uLeft, vBottom)
         .setColor(red, green, blue, alpha);
      buffer.addVertex(
            x - halfRightX, topY, z - halfRightZ
         )
         .setUv(uLeft, vTop)
         .setColor(red, green, blue, alpha);
      buffer.addVertex(
            x + halfRightX, topY, z + halfRightZ
         )
         .setUv(uRight, vTop)
         .setColor(red, green, blue, alpha);
      buffer.addVertex(
            x + halfRightX, bottomY, z + halfRightZ
         )
         .setUv(uRight, vBottom)
         .setColor(red, green, blue, alpha);
   }

   private WorldParticles.Rain createRainColumn(int glyphCount) {
      LocalPlayer player = getSessionPlayer();
      if (player != null && getSessionLevel() != null) {
         float radius = this.matrixRadius.getValue();
         float glyphSpacing = this.matrixGlyphSize.getValue() * MATRIX_GLYPH_SPACING_SCALE;

         for (int attempt = 0; attempt < 5; attempt++) {
            double angle = ThreadLocalRandom.current().nextDouble() * PI_RADIANS * FULL_CIRCLE_SCALE;
            double distance = Math.sqrt(ThreadLocalRandom.current().nextDouble()) * radius;
            double x = player.getX() + Math.cos(angle) * distance;
            double z = player.getZ() + Math.sin(angle) * distance;
            double spawnY = player.getY()
               + player.getEyeHeight()
               + MATRIX_SPAWN_EYE_OFFSET
               + ThreadLocalRandom.current().nextDouble() * MATRIX_SPAWN_HEIGHT_RANGE;
            if (!isBlockingBlock(x, spawnY, z)) {
               double groundY = spawnY - MATRIX_FALLBACK_DROP_HEIGHT;

               for (double scanY = spawnY - 1.0;
                  scanY > spawnY - MATRIX_GROUND_SCAN_HEIGHT;
                  scanY--
               ) {
                  if (isBlockingBlock(x, scanY, z)) {
                     groundY = scanY + 1.0;
                     break;
                  }
               }

               if (!(spawnY - groundY < glyphSpacing * MIN_MATRIX_DROP_GLYPHS)) {
                  float speed = this.matrixSpeed.getValue() * (MIN_MATRIX_SPEED_SCALE + ThreadLocalRandom.current().nextFloat() * MATRIX_SPEED_VARIATION);
                  float opacity = MIN_MATRIX_OPACITY + ThreadLocalRandom.current().nextFloat() * MATRIX_OPACITY_VARIATION;
                  float pulsePhase = ThreadLocalRandom.current().nextFloat() * MATRIX_PULSE_PHASE_RANGE;
                  return new WorldParticles.Rain(
                     x,
                     z,
                     spawnY,
                     groundY,
                     speed,
                     glyphSpacing,
                     opacity,
                     pulsePhase,
                     glyphCount
                  );
               }
            }
         }

         return null;
      } else {
         return null;
      }
   }

   public static void translateToCamera(PoseStack poseStack, float x, float y, float z) {
      translateToCamera(poseStack, (double)x, (double)y, (double)z);
   }

   private static float matrixFade(WorldParticles.Rain rain, long nowMillis) {
      float fadeIn = Math.min(1.0F, (float)(nowMillis - rain.createdAtMillis) / MATRIX_FADE_IN_MILLIS);
      return rain.fadeStartedAtMillis == 0L
         ? fadeIn
         : fadeIn * Math.max(0.0F, 1.0F - (float)(nowMillis - rain.fadeStartedAtMillis) / MATRIX_FADE_OUT_MILLIS);
   }

   private void updateParticles() {
      if (getSessionLevel() != null && getSessionPlayer() != null) {
         this.pruneParticles(this.particles, this.particleLifetime.getValue() + PARTICLE_EXPIRY_EXTRA_MILLIS);
         float fallAcceleration = this.fallSpeed.getValue() * FALL_SPEED_SCALE;

         for (WorldParticles.Particle particle : this.particles) {
            particle.updateMotion(fallAcceleration);
         }
      }
   }

   @Override
   public void onEnabled() {
      super.onEnabled();
      this.clearParticles();
      this.scheduleUpdates();
   }

   private void scheduleUpdates() {
      sg.IndependentUpdateScheduler scheduler = sg.IndependentUpdateScheduler.getInstance();
      scheduler.schedule(PARTICLE_UPDATE_TASK, this::updateParticles, PARTICLE_UPDATE_INTERVAL_MILLIS);
      scheduler.schedule(PARTICLE_ANIMATION_TASK, this::updateParticleAnimations, PARTICLE_ANIMATION_INTERVAL_MILLIS);
      this.lastMatrixUpdateMillis = 0L;
      scheduler.schedule(MATRIX_UPDATE_TASK, this::updateMatrixRain, MATRIX_UPDATE_INTERVAL_MILLIS);
   }

   private static ClientLevel getSessionLevel() {
      return BotSessionManager.getInstance().getForegroundLevel();
   }

   private boolean isRainOutsideRadius(WorldParticles.Rain rain) {
      LocalPlayer player = getSessionPlayer();
      if (player == null) {
         return true;
      }

      double offsetX = rain.x - player.getX();
      double offsetZ = rain.z - player.getZ();
      double despawnRadius = this.matrixRadius.getValue().floatValue() * MATRIX_DESPAWN_RADIUS_SCALE;
      return offsetX * offsetX + offsetZ * offsetZ
         > despawnRadius * despawnRadius;
   }

   private void restoreRenderState() {
      RenderSystem.blendFuncSeparate(
         GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO
      );
      RenderSystem.enableCull();
      RenderSystem.depthMask(true);
   }

   private void updateParticleAnimations() {
      if (!this.particles.isEmpty()) {
         double lifetimeMillis = this.particleLifetime.getValue().floatValue();
         double fadeMillis = PARTICLE_FADE_DURATION_MILLIS;

         for (WorldParticles.Particle particle : this.particles) {
            sg.SecondsAnimation animation = particle.getVisibilityAnimation();
            animation.update();
            float visibility = animation.floatValue();
            if (visibility != 1.0F && !particle.getStopwatch().hasElapsedAtLeast(fadeMillis)) {
               animation.animate(1.0, fadeMillis / FADE_IN_MILLIS_PER_SECOND, sg.SecondsEasings.CUBIC_OUT, true);
            }

            if (visibility != 0.0F && particle.getStopwatch().hasElapsedAtLeast(lifetimeMillis)) {
               animation.animate(0.0, fadeMillis / FADE_OUT_MILLIS_PER_SECOND, sg.SecondsEasings.CUBIC_OUT, true);
            }
         }
      }
   }

   private void emitParticleQuad(
      BufferBuilder buffer,
      float x,
      float y,
      float z,
      float halfSize,
      int color
   ) {
      float red = ColorUtils.getRed(color) / PARTICLE_RED_NORMALIZER;
      float green = ColorUtils.getGreen(color) / PARTICLE_GREEN_NORMALIZER;
      float blue = ColorUtils.getBlue(color) / PARTICLE_BLUE_NORMALIZER;
      float alpha = ColorUtils.getAlpha(color) / PARTICLE_ALPHA_NORMALIZER;
      float rightX = this.billboardRight.x * halfSize;
      float rightY = this.billboardRight.y * halfSize;
      float rightZ = this.billboardRight.z * halfSize;
      float upX = this.billboardUp.x * halfSize;
      float upY = this.billboardUp.y * halfSize;
      float upZ = this.billboardUp.z * halfSize;
      buffer.addVertex(
            x - rightX - upX,
            y - rightY - upY,
            z - rightZ - upZ
         )
         .setUv(0.0F, 0.0F)
         .setColor(red, green, blue, alpha);
      buffer.addVertex(
            x - rightX + upX,
            y - rightY + upY,
            z - rightZ + upZ
         )
         .setUv(0.0F, 1.0F)
         .setColor(red, green, blue, alpha);
      buffer.addVertex(
            x + rightX + upX,
            y + rightY + upY,
            z + rightZ + upZ
         )
         .setUv(1.0F, 1.0F)
         .setColor(red, green, blue, alpha);
      buffer.addVertex(
            x + rightX - upX,
            y + rightY - upY,
            z + rightZ - upZ
         )
         .setUv(1.0F, 0.0F)
         .setColor(red, green, blue, alpha);
   }

   private void clearParticles() {
      this.particles.clear();
      this.rainColumns.clear();
   }

   @Subscribe
   public void onWorldChange(WorldChangeEvent event) {
      this.clearParticles();
      this.cancelUpdates();
      if (this.isEnabled()) {
         this.scheduleUpdates();
      }
   }

   @Subscribe
   public void onMotion(MotionEvent event) {
      if (this.particlesEnabled.getValue()) {
         int horizontalRadius = 16;
         int verticalRadius = 6;

         for (int index = 0; index < this.particleCount.getValue().intValue(); index++) {
            assert getSessionPlayer() != null;
            double x = getSessionPlayer().getX() + sg.ClientMath.randomFloat(-horizontalRadius, horizontalRadius);
            double y = getSessionPlayer().getY() + sg.ClientMath.randomFloat(-verticalRadius, verticalRadius + getSessionPlayer().getBbHeight());
            double z = getSessionPlayer().getZ() + sg.ClientMath.randomFloat(-horizontalRadius, horizontalRadius);
            BlockPos blockPosition = new BlockPos(
               (int)x, (int)y, (int)z
            );
            if (getSessionLevel() != null && getSessionLevel().getBlockState(blockPosition).isAir()) {
               Vec3 position = new Vec3(
                  blockPosition.getX() + sg.ClientMath.randomFloat(0.0F, 1.0F),
                  blockPosition.getY() + sg.ClientMath.randomDouble(0.0, 1.0),
                  blockPosition.getZ() + sg.ClientMath.randomFloat(0.0F, 1.0F)
               );
               Vec3 velocity = new Vec3(0.0, sg.ClientMath.randomDouble(0.0, 1.0) * INITIAL_FALL_DIRECTION, 0.0);
               this.spawnParticle(position, velocity);
            }
         }
      }
   }

   @Subscribe
   public void renderMatrixRain(WorldRenderEvent event) {
      if (this.matrixEnabled.getValue()) {
         sg.MatrixGlyphAtlas atlas = sg.MatrixGlyphAtlas.getInstance();
         if (atlas.isReady() && !this.rainColumns.isEmpty()) {
            long nowMillis = System.currentTimeMillis();
            int tailLength = Math.min(this.matrixTailLength.getValue().intValue(), 40);
            float glow = this.matrixGlow.getValue() / GLOW_PERCENT_NORMALIZER;
            float radius = this.matrixRadius.getValue();
            boolean mirrorGlyphs = true;
            int themeColor = ColorUtils.getThemeColor();
            int headColor = ColorUtils.lerp(themeColor, WHITE_RGB, HEAD_WHITE_PROGRESS);
            float[] tailAlphas = new float[tailLength];
            int[] tailColors = new int[tailLength];

            for (int tailIndex = 0; tailIndex < tailLength; tailIndex++) {
               float tailProgress = tailLength <= 1
                  ? 0.0F
                  : (float)tailIndex / (tailLength - 1);
               tailAlphas[tailIndex] = (float)Math.pow(1.0F - tailProgress, TAIL_ALPHA_EXPONENT);
               tailColors[tailIndex] = tailIndex == 0
                  ? headColor
                  : ColorUtils.lerp(themeColor, headColor, Math.max(0.0F, TAIL_COLOR_WHITE_PROGRESS - tailIndex * TAIL_COLOR_WHITE_DECREMENT));
            }

            Vec3 cameraPosition = mc.gameRenderer.getMainCamera().getPosition();
            Quaternionf yawRotation = new Quaternionf().rotationY((float)Math.toRadians(-mc.gameRenderer.getMainCamera().getYRot()));
            Vector3f lookVector = mc.gameRenderer.getMainCamera().getLookVector();
            this.prepareRenderState();
            RenderSystem.setShader(CoreShaders.POSITION_TEX_COLOR);
            bindTexture(atlas.getTextureId());
            Tesselator tesselator = Tesselator.getInstance();
            BufferBuilder buffer = tesselator.begin(VertexFormat.Mode.QUADS, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_TEX_COLOR);
            Vector3f rightVector = new Vector3f(1.0F, 0.0F, 0.0F).rotate(yawRotation);
            float rightX = rightVector.x;
            float rightZ = rightVector.z;
            double verticalFov = Math.toRadians(Math.max(30, Math.min(150, mc.options.fov().get())));
            double aspectRatio = (double)Math.max(1, mc.getWindow().getWidth()) / Math.max(1, mc.getWindow().getHeight());
            double horizontalFov = Math.atan(Math.tan(verticalFov / FOV_HALF_SCALE) * aspectRatio) + Math.toRadians(HORIZONTAL_FOV_MARGIN_DEGREES);
            float minLookDot = (float)Math.cos(Math.min(Math.toRadians(MAX_HORIZONTAL_FOV_DEGREES), horizontalFov));

            for (WorldParticles.Rain rain : this.rainColumns) {
               float fade = matrixFade(rain, nowMillis);
               if (!(fade <= MIN_MATRIX_FADE)) {
                  int headIndex = rain.headIndex;
                  double headY = rain.spawnY
                     - headIndex * rain.glyphSpacing;
                  double offsetX = rain.x - cameraPosition.x;
                  double offsetZ = rain.z - cameraPosition.z;
                  double horizontalDistance = Math.sqrt(
                     offsetX * offsetX + offsetZ * offsetZ
                  );
                  if (!(horizontalDistance > UNCULLED_HORIZONTAL_RADIUS)
                     || !(
                        (offsetX * lookVector.x + offsetZ * lookVector.z)
                              / horizontalDistance
                           < minLookDot
                     )) {
                     float distanceFade = matrixDistanceFade(
                        offsetX,
                        headY - cameraPosition.y,
                        offsetZ,
                        radius
                     );
                     if (!(distanceFade <= MIN_MATRIX_DISTANCE_FADE)) {
                        float pulse = MATRIX_PULSE_BASE
                           + MATRIX_PULSE_AMPLITUDE * (float)Math.sin(nowMillis / MATRIX_PULSE_PERIOD_MILLIS + rain.pulsePhase);
                        float alpha = fade
                           * distanceFade
                           * rain.opacity
                           * pulse;
                        float x = (float)offsetX;
                        float y = (float)(headY - cameraPosition.y);
                        float z = (float)offsetZ;
                        float glyphHalfSize = atlas.scaleToGlyphSize(rain.glyphSpacing * GLYPH_RENDER_SIZE_SCALE);
                        float minAlpha = MIN_GLYPH_ALPHA + GLYPH_DISTANCE_ALPHA_THRESHOLD * (1.0F - distanceFade);
                        int visibleGlyphs = Math.min(tailLength, headIndex + 1);

                        for (int glyphIndex = 0; glyphIndex < visibleGlyphs; glyphIndex++) {
                           int glyph = rain.glyphs[(
                                 headIndex - glyphIndex
                              )
                              % rain.glyphs.length];
                           float glyphAlpha = alpha * tailAlphas[glyphIndex];
                           if (glyphAlpha <= minAlpha) {
                              break;
                           }

                           int glyphColor = tailColors[glyphIndex];
                           float uLeft = mirrorGlyphs
                              ? atlas.getU1(glyph)
                              : atlas.getU0(glyph);
                           float uRight = mirrorGlyphs
                              ? atlas.getU0(glyph)
                              : atlas.getU1(glyph);
                           float vTop = atlas.getV0(glyph);
                           float vBottom = atlas.getV1(glyph);
                           float yOffset = glyphIndex * rain.glyphSpacing;
                           emitMatrixGlyph(
                              buffer,
                              x,
                              y,
                              z,
                              rightX,
                              rightZ,
                              yOffset,
                              glyphHalfSize,
                              uLeft,
                              uRight,
                              vTop,
                              vBottom,
                              ColorUtils.withNormalizedAlpha(glyphColor, glyphAlpha)
                           );
                           if (glow > 0.0F) {
                              emitMatrixGlyph(
                                 buffer,
                                 x,
                                 y,
                                 z,
                                 rightX,
                                 rightZ,
                                 yOffset,
                                 glyphHalfSize * GLOW_SIZE_SCALE,
                                 uLeft,
                                 uRight,
                                 vTop,
                                 vBottom,
                                 ColorUtils.withNormalizedAlpha(glyphColor, glyphAlpha * glow * GLOW_ALPHA_SCALE)
                              );
                           }
                        }
                     }
                  }
               }
            }

            MeshData mesh = buffer.build();
            if (mesh == null) {
               this.restoreRenderState();
            } else {
               com.mojang.blaze3d.vertex.BufferUploader.drawWithShader(mesh);
               this.restoreRenderState();
            }
         }
      }
   }

   private void cancelUpdates() {
      sg.IndependentUpdateScheduler scheduler = sg.IndependentUpdateScheduler.getInstance();
      scheduler.remove(REMOVE_PARTICLE_UPDATE_TASK);
      scheduler.remove(REMOVE_PARTICLE_ANIMATION_TASK);
      scheduler.remove(REMOVE_MATRIX_UPDATE_TASK);
   }

   private static LocalPlayer getSessionPlayer() {
      return BotSessionManager.getInstance().getForegroundPlayer();
   }

   public static void translateToCamera(PoseStack poseStack, double x, double y, double z) {
      EntityRenderDispatcher dispatcher = mc.getEntityRenderDispatcher();
      Vec3 cameraPosition = dispatcher.camera.getPosition();
      poseStack.translate(
         x - cameraPosition.x,
         y - cameraPosition.y,
         z - cameraPosition.z
      );
   }

   private void pruneParticles(List<WorldParticles.Particle> particles, double lifetimeMillis) {
      particles.removeIf(particle -> {
         boolean visible = ClientWorldUtils.isPointVisible(particle.position);
         return !visible && (float)((Math.sin((System.currentTimeMillis() - particle.getCreatedAtMillis()) / CULLED_PARTICLE_PULSE_PERIOD_MILLIS) + 1.0) / CULLED_PARTICLE_PULSE_NORMALIZER) <= MAX_CULLED_PARTICLE_ALPHA;
      });
      particles.removeIf(particle -> particle.getStopwatch().hasElapsedAtLeast(lifetimeMillis));
   }

   private void prepareRenderState() {
      RenderSystem.enableBlend();
      RenderSystem.enableDepthTest();
      RenderSystem.depthMask(false);
      RenderSystem.disableCull();
      RenderSystem.blendFuncSeparate(
         GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO
      );
   }

   public WorldParticles() {
      super(MODULE_NAME, Category.Render, -1, MODULE_DESCRIPTION);
      this.particlesEnabled = new BooleanSetting(PARTICLES_LABEL, true).withDescription(PARTICLES_DESCRIPTION);
      this.particleCount = new SliderSetting(PARTICLE_COUNT_LABEL, DEFAULT_PARTICLE_COUNT, 1.0F, MAX_PARTICLE_COUNT, 1.0F).withDescription(PARTICLE_COUNT_DESCRIPTION).visibleWhen(() -> this.particlesEnabled.getValue());
      this.particleLifetime = new SliderSetting(PARTICLE_LIFETIME_LABEL, DEFAULT_PARTICLE_LIFETIME, MIN_PARTICLE_LIFETIME, MAX_PARTICLE_LIFETIME, PARTICLE_LIFETIME_STEP).withDescription(PARTICLE_LIFETIME_DESCRIPTION).visibleWhen(() -> this.particlesEnabled.getValue());
      this.fallSpeed = new SliderSetting(FALL_SPEED_LABEL, DEFAULT_FALL_SPEED, 1.0F, MAX_FALL_SPEED, 1.0F).withDescription(FALL_SPEED_DESCRIPTION).visibleWhen(() -> this.particlesEnabled.getValue());
      this.particles = new CopyOnWriteArrayList<>();
      this.matrixEnabled = new BooleanSetting(MATRIX_LABEL, false).withDescription(MATRIX_DESCRIPTION);
      this.matrixColumns = new SliderSetting(MATRIX_COLUMNS_LABEL, DEFAULT_MATRIX_COLUMNS, MIN_MATRIX_COLUMNS, MAX_MATRIX_COLUMNS, MATRIX_COLUMNS_STEP).withDescription(MATRIX_COLUMNS_DESCRIPTION).visibleWhen(() -> this.matrixEnabled.getValue());
      this.matrixRadius = new SliderSetting(MATRIX_RADIUS_LABEL, DEFAULT_MATRIX_RADIUS, MIN_MATRIX_RADIUS, MAX_MATRIX_RADIUS, 1.0F).withDescription(MATRIX_RADIUS_DESCRIPTION).visibleWhen(() -> this.matrixEnabled.getValue());
      this.matrixSpeed = new SliderSetting(MATRIX_SPEED_LABEL, DEFAULT_MATRIX_SPEED, 2.0F, MAX_MATRIX_SPEED, MATRIX_SPEED_STEP).withDescription(MATRIX_SPEED_DESCRIPTION).visibleWhen(() -> this.matrixEnabled.getValue());
      this.matrixTailLength = new SliderSetting(MATRIX_TAIL_LABEL, DEFAULT_MATRIX_TAIL, MIN_MATRIX_TAIL, MAX_MATRIX_TAIL, 1.0F).withDescription(MATRIX_TAIL_DESCRIPTION).visibleWhen(() -> this.matrixEnabled.getValue());
      this.matrixGlyphSize = new SliderSetting(MATRIX_GLYPH_LABEL, DEFAULT_MATRIX_GLYPH_SIZE, MIN_MATRIX_GLYPH_SIZE, MAX_MATRIX_GLYPH_SIZE, MATRIX_GLYPH_SIZE_STEP).withDescription(MATRIX_GLYPH_DESCRIPTION).visibleWhen(() -> this.matrixEnabled.getValue());
      this.matrixGlow = new SliderSetting(MATRIX_GLOW_LABEL, DEFAULT_MATRIX_GLOW, 0.0F, MAX_MATRIX_GLOW, MATRIX_GLOW_STEP).withDescription(MATRIX_GLOW_DESCRIPTION).visibleWhen(() -> this.matrixEnabled.getValue());
      this.billboardRotation = new Quaternionf();
      this.billboardRight = new Vector3f();
      this.billboardUp = new Vector3f();
      this.rainColumns = new CopyOnWriteArrayList<>();
      this.addSettings(
         this.particlesEnabled, this.particleCount, this.particleLifetime, this.fallSpeed, this.matrixEnabled, this.matrixColumns, this.matrixRadius, this.matrixSpeed, this.matrixTailLength, this.matrixGlyphSize, this.matrixGlow
      );
      this.addSearchAliases(MATRIX_SEARCH_ALIAS, RUSSIAN_MATRIX_SEARCH_ALIAS, MATRIX_ADJECTIVE_SEARCH_ALIAS, RAIN_RUSSIAN_SEARCH_ALIAS, RAIN_SEARCH_ALIAS, KATAKANA_SEARCH_ALIAS);
   }

   private static float matrixDistanceFade(double x, double y, double z, float radius) {
      double horizontalDistance = Math.sqrt(x * x + z * z);
      float nearFade = Mth.clamp((float)(horizontalDistance - MATRIX_NEAR_DISTANCE) / MATRIX_NEAR_FADE_RANGE, 0.0F, 1.0F);
      if (nearFade <= 0.0F) {
         return 0.0F;
      }

      double distance = Math.sqrt(
         x * x + y * y + z * z
      );
      float farFade = 1.0F
         - Mth.clamp((float)(distance - radius * MATRIX_FAR_FADE_START_SCALE) / (radius * MATRIX_FAR_FADE_RANGE_SCALE), 0.0F, 1.0F);
      return nearFade * farFade;
   }

   @Subscribe
   public void renderParticles(WorldRenderEvent event) {
      if (!this.particles.isEmpty()) {
         this.prepareRenderState();
         RenderSystem.setShader(CoreShaders.POSITION_TEX_COLOR);
         DynamicTexture texture = sg.ClientTextureCache.get(PARTICLE_TEXTURE);
         assert texture != null;
         bindTexture(texture.getId());
         Quaternionf cameraRotation = mc.getEntityRenderDispatcher().cameraOrientation();
         Vec3 cameraPosition = mc.getEntityRenderDispatcher().camera.getPosition();
         Tesselator tesselator = Tesselator.getInstance();
         long nowMillis = System.currentTimeMillis();
         this.billboardRotation.set(cameraRotation).mul(BILLBOARD_FLIP);
         this.billboardRight.set(1.0F, 0.0F, 0.0F).rotate(this.billboardRotation);
         this.billboardUp.set(0.0F, 1.0F, 0.0F).rotate(this.billboardRotation);
         Vector3f lookVector = mc.gameRenderer.getMainCamera().getLookVector();
         BufferBuilder buffer = tesselator.begin(VertexFormat.Mode.QUADS, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_TEX_COLOR);

         for (WorldParticles.Particle particle : this.particles) {
            Vec3 position = particle.getPosition();
            float x = (float)(position.x - cameraPosition.x);
            float y = (float)(position.y - cameraPosition.y);
            float z = (float)(position.z - cameraPosition.z);
            if (!(
               x * lookVector.x
                     + y * lookVector.y
                     + z * lookVector.z
                  <= 0.0F
            )) {
               float visibility = particle.getVisibilityAnimation().floatValue();
               int color = ColorUtils.multiplyAlpha(
                  ColorUtils.replaceAlpha(particle.getColor(), Math.round(visibility * PARTICLE_ALPHA_SCALE)),
                  (float)((Math.sin((nowMillis - particle.getCreatedAtMillis()) / PARTICLE_PULSE_PERIOD_MILLIS) + 1.0) / PARTICLE_PULSE_NORMALIZER)
               );
               float radius = particle.radius;
               this.emitParticleQuad(
                  buffer,
                  x,
                  y,
                  z,
                  radius * PARTICLE_GLOW_SIZE_SCALE,
                  ColorUtils.multiplyAlpha(color, PARTICLE_GLOW_ALPHA_SCALE)
               );
               this.emitParticleQuad(
                  buffer,
                  x,
                  y,
                  z,
                  radius,
                  color
               );
            }
         }

         MeshData mesh = buffer.build();
         if (mesh != null) {
            com.mojang.blaze3d.vertex.BufferUploader.drawWithShader(mesh);
         }

         this.restoreRenderState();
      }
   }

   private void spawnParticle(Vec3 position, Vec3 velocity) {
      float radius = PARTICLE_RADIUS;
      int color = BritvaClient.getTheme().accentColor();
      this.particles
         .add(
            new WorldParticles.Particle(
               position.add(0.0, radius, 0.0),
               velocity,
               this.particles.size(),
               color,
               radius,
               (int)sg.ClientMath.roundAndTruncate(sg.ClientMath.randomFloat(0.0F, MAX_PARTICLE_ROTATION), PARTICLE_ROTATION_STEP)
            )
         );
   }

   @Override
   public void onDisabled() {
      super.onDisabled();
      this.cancelUpdates();
      this.clearParticles();
   }

   private static boolean isBlockingBlock(double x, double y, double z) {
      ClientLevel level = getSessionLevel();
      return level != null
         && level.getBlockState(BlockPos.containing(x, y, z))
            .blocksMotion();
   }

   public static void bindTexture(int textureId) {
      RenderSystem.setShaderTexture(0, textureId);
   }

   private void updateMatrixRain() {
      long nowMillis = System.currentTimeMillis();
      long previousMillis = this.lastMatrixUpdateMillis;
      this.lastMatrixUpdateMillis = nowMillis;
      if (this.matrixEnabled.getValue() && getSessionPlayer() != null && getSessionLevel() != null) {
         sg.MatrixGlyphAtlas atlas = sg.MatrixGlyphAtlas.getExistingInstance();
         if (atlas != null && atlas.isReady()) {
            float deltaSeconds = previousMillis == 0L
               ? 0.0F
               : Math.min((float)(nowMillis - previousMillis) / MILLIS_PER_SECOND, MAX_MATRIX_DELTA_SECONDS);
            int desiredColumns = this.matrixColumns.getValue().intValue();

            while (this.rainColumns.size() > desiredColumns) {
               this.rainColumns.remove(this.rainColumns.size() - 1);
            }

            int glyphCount = atlas.getGlyphCount();
            int spawnBudget = 4;

            for (int columnIndex = 0; columnIndex < this.rainColumns.size(); columnIndex++) {
               WorldParticles.Rain rain = this.rainColumns.get(columnIndex);
               if (rain.fadeStartedAtMillis != 0L) {
                  if (spawnBudget > 0 && nowMillis - rain.fadeStartedAtMillis > MATRIX_REPLACEMENT_FADE_MILLIS) {
                     spawnBudget--;
                     WorldParticles.Rain replacement = this.createRainColumn(glyphCount);
                     if (replacement != null) {
                        this.rainColumns.set(columnIndex, replacement);
                     }
                  }
               } else if (this.isRainOutsideRadius(rain)) {
                  rain.fadeStartedAtMillis = nowMillis;
               } else {
                  rain.fallAccumulator = rain.fallAccumulator + rain.speed * deltaSeconds;

                  while (rain.fallAccumulator >= rain.glyphSpacing) {
                     rain.fallAccumulator = rain.fallAccumulator - rain.glyphSpacing;
                     int nextHeadIndex = rain.headIndex + 1;
                     double nextHeadY = rain.spawnY
                        - nextHeadIndex * rain.glyphSpacing;
                     if (nextHeadY <= rain.groundY
                        || isBlockingBlock(rain.x, nextHeadY, rain.z)) {
                        rain.fadeStartedAtMillis = nowMillis;
                        break;
                     }

                     rain.headIndex = nextHeadIndex;
                     rain.glyphs[nextHeadIndex % rain.glyphs.length] = ThreadLocalRandom.current()
                        .nextInt(glyphCount);
                  }

                  float symbolChangeScale = 1.0F;
                  if (symbolChangeScale > 0.0F
                     && ThreadLocalRandom.current().nextFloat() < symbolChangeScale * deltaSeconds * MATRIX_SYMBOL_CHANGE_RATE) {
                     int visibleTail = Math.min(Math.min(this.matrixTailLength.getValue().intValue(), 40), rain.headIndex + 1);
                     int changedGlyphIndex = (
                           rain.headIndex - ThreadLocalRandom.current().nextInt(visibleTail)
                        )
                        % rain.glyphs.length;
                     rain.glyphs[changedGlyphIndex] = ThreadLocalRandom.current()
                        .nextInt(glyphCount);
                  }
               }
            }

            while (spawnBudget-- > 0 && this.rainColumns.size() < desiredColumns) {
               WorldParticles.Rain newColumn = this.createRainColumn(glyphCount);
               if (newColumn == null) {
                  break;
               }

               this.rainColumns.add(newColumn);
            }
         }
      } else {
         if (!this.rainColumns.isEmpty()) {
            this.rainColumns.clear();
         }
      }
   }

   public static class Particle {
      private final long createdAtMillis = System.currentTimeMillis();
      private final AABB bounds;
      private volatile Vec3 position;
      private volatile Vec3 velocity;
      private final int rotationDegrees;
      private final int index;
      private final int color;
      private final float radius;
      private final Stopwatch stopwatch = new Stopwatch();
      private final sg.SecondsAnimation visibilityAnimation = new sg.SecondsAnimation();
      private static final double INITIAL_VELOCITY_X_SCALE = 0.01F;
      private static final double INITIAL_VELOCITY_Y_SCALE = 0.01F;
      private static final double INITIAL_VELOCITY_Z_SCALE = 0.01F;
      private static final double Z_BOUNCE_SCALE = -0.8;
      private static final double Y_BOUNCE_X_DRAG = 0.999;
      private static final double Y_BOUNCE_SCALE = -0.6;
      private static final double Y_BOUNCE_Z_DRAG = 0.999;
      private static final double X_BOUNCE_SCALE = -0.8;
      private static final double VELOCITY_X_DRAG = 0.999999;
      private static final double VELOCITY_Y_DRAG = 0.999999;
      private static final double VELOCITY_Z_DRAG = 0.999999;
      private static final float DEFAULT_FALL_ACCELERATION = 5.0E-5F;

      @Generated
      public int getColor() {
         return this.color;
      }

      public void update() {
         this.updateMotion(DEFAULT_FALL_ACCELERATION);
      }

      @Generated
      public AABB getBounds() {
         return this.bounds;
      }

      @Generated
      public int getRotationDegrees() {
         return this.rotationDegrees;
      }

      @Generated
      public Vec3 getPosition() {
         return this.position;
      }

      @Generated
      public sg.SecondsAnimation getVisibilityAnimation() {
         return this.visibilityAnimation;
      }

      public Particle(
         Vec3 position,
         Vec3 velocity,
         int index,
         int color,
         float radius,
         int rotationDegrees
      ) {
         this.rotationDegrees = rotationDegrees;
         this.bounds = new AABB(position, position).inflate(radius);
         this.position = position;
         this.velocity = velocity.multiply(INITIAL_VELOCITY_X_SCALE, INITIAL_VELOCITY_Y_SCALE, INITIAL_VELOCITY_Z_SCALE);
         this.index = index;
         this.color = color;
         this.radius = radius;
         this.stopwatch.reset();
      }

      @Generated
      public float getRadius() {
         return this.radius;
      }

      @Generated
      public int getIndex() {
         return this.index;
      }

      @Generated
      public Stopwatch getStopwatch() {
         return this.stopwatch;
      }

      @Deprecated
      public void updateIfEnabled(boolean enabled) {
         if (enabled) {
            this.update();
         }
      }

      @Generated
      public long getCreatedAtMillis() {
         return this.createdAtMillis;
      }

      @Generated
      public Vec3 getVelocity() {
         return this.velocity;
      }

      public void updateMotion(float fallAcceleration) {
         if (ClientWorldUtils.isSolidBlockAt(this.position.x, this.position.y, this.position.z + this.velocity.z)) {
            this.velocity = this.velocity.multiply(1.0, 1.0, Z_BOUNCE_SCALE);
         }

         if (ClientWorldUtils.isSolidBlockAt(this.position.x, this.position.y + this.velocity.y, this.position.z)) {
            this.velocity = this.velocity.multiply(Y_BOUNCE_X_DRAG, Y_BOUNCE_SCALE, Y_BOUNCE_Z_DRAG);
         }

         if (ClientWorldUtils.isSolidBlockAt(this.position.x + this.velocity.x, this.position.y, this.position.z)) {
            this.velocity = this.velocity.multiply(X_BOUNCE_SCALE, 1.0, 1.0);
         }

         this.velocity = this.velocity.multiply(VELOCITY_X_DRAG, VELOCITY_Y_DRAG, VELOCITY_Z_DRAG).subtract(new Vec3(0.0, fallAcceleration, 0.0));
         this.position = this.position.add(this.velocity);
      }
   }

   private static final class Rain {
      final double x;
      final double z;
      final double spawnY;
      final double groundY;
      final float speed;
      final float glyphSpacing;
      final float opacity;
      final float pulsePhase;
      final long createdAtMillis = System.currentTimeMillis();
      final int[] glyphs = new int[40];
      volatile int headIndex;
      volatile long fadeStartedAtMillis;
      double fallAccumulator;

      Rain(
         double x,
         double z,
         double spawnY,
         double groundY,
         float speed,
         float glyphSpacing,
         float opacity,
         float pulsePhase,
         int glyphCount
      ) {
         this.x = x;
         this.z = z;
         this.spawnY = spawnY;
         this.groundY = groundY;
         this.speed = speed;
         this.glyphSpacing = glyphSpacing;
         this.opacity = opacity;
         this.pulsePhase = pulsePhase;

         for (int index = 0; index < this.glyphs.length; index++) {
            this.glyphs[index] = ThreadLocalRandom.current().nextInt(glyphCount);
         }
      }
   }

   public static class Vec2fColored {
      private double firstCoordinate;
      private double secondCoordinate;
      private int color;

      @Generated
      public double getSecondCoordinate() {
         return this.secondCoordinate;
      }

      public Vec2fColored(double firstCoordinate, double secondCoordinate) {
         this.firstCoordinate = firstCoordinate;
         this.secondCoordinate = secondCoordinate;
         this.color = -1;
      }

      @Generated
      public double getFirstCoordinate() {
         return this.firstCoordinate;
      }

      @Generated
      public int getColor() {
         return this.color;
      }

      @Generated
      public Vec2fColored(double firstCoordinate, double secondCoordinate, int color) {
         this.firstCoordinate = firstCoordinate;
         this.secondCoordinate = secondCoordinate;
         this.color = color;
      }
   }
}
