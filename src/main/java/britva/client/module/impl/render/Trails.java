package britva.client.module.impl.render;

import britva.client.BritvaClient;
import britva.client.event.Subscribe;
import britva.client.event.impl.WorldRenderEvent;
import britva.client.module.api.Category;
import britva.client.module.api.Module;
import britva.client.render.ColorUtils;
import britva.client.util.time.Stopwatch;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.List;
import lombok.Generated;
import net.minecraft.client.CameraType;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.CoreShaders;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import sg.LazyValue;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.BufferUploader;

public class Trails extends Module {
   public static sg.LazyValue<Trails> INSTANCE = sg.LazyValue.of(() -> Module.getModule(Trails.class));
   private static final String MODULE_NAME = "Trails";
   private static final String DESCRIPTION = "Треилс";
   private static final float LINE_WIDTH = 3.0F;
   private static final long COLOR_CYCLE_MILLIS = 4000L;
   private static final float COLOR_CYCLE_DIVISOR = 4000.0F;
   private static final float FILL_ALPHA_SCALE = 0.5F;
   private static final float FILL_RED_SCALE = 255.0F;
   private static final float FILL_GREEN_SCALE = 255.0F;
   private static final float FILL_BLUE_SCALE = 255.0F;
   private static final float FILL_ALPHA_CHANNEL_SCALE = 255.0F;
   private static final float LOWER_RED_SCALE = 255.0F;
   private static final float LOWER_GREEN_SCALE = 255.0F;
   private static final float LOWER_BLUE_SCALE = 255.0F;
   private static final float LOWER_ALPHA_SCALE = 255.0F;
   private static final float UPPER_RED_SCALE = 255.0F;
   private static final float UPPER_GREEN_SCALE = 255.0F;
   private static final float UPPER_BLUE_SCALE = 255.0F;
   private static final float UPPER_ALPHA_SCALE = 255.0F;
   private static final float GRADIENT_MIDPOINT = 0.5F;
   private static final float ALPHA_CHANNEL_SCALE = 255.0F;
   private static final double POINT_LIFETIME_MILLIS = 500.0;

   @Subscribe
   public void onWorldRender(WorldRenderEvent event) {
      if (this.isEnabled()) {
         this.render(event.getPartialTick());
      }
   }

   private int interpolateThemeColor(float phase, float alpha) {
      int firstColor = ColorUtils.getThemeColor();
      int secondColor = firstColor;
      float gradientProgress = phase < GRADIENT_MIDPOINT ? phase * 2.0F : (1.0F - phase) * 2.0F;
      int firstRed = firstColor >> 16 & 0xFF;
      int firstGreen = firstColor >> 8 & 0xFF;
      int firstBlue = firstColor & 0xFF;
      int secondRed = secondColor >> 16 & 0xFF;
      int secondGreen = secondColor >> 8 & 0xFF;
      int secondBlue = secondColor & 0xFF;
      int red = (int)(
         firstRed + (secondRed - firstRed) * gradientProgress
      );
      int green = (int)(
         firstGreen + (secondGreen - firstGreen) * gradientProgress
      );
      int blue = (int)(
         firstBlue + (secondBlue - firstBlue) * gradientProgress
      );
      int alphaByte = (int)(Mth.clamp(alpha, 0.0F, 1.0F) * ALPHA_CHANNEL_SCALE);
      return alphaByte << 24 | red << 16 | green << 8 | blue;
   }

   public void render(float partialTick) {
      if (mc.level != null && mc.player != null) {
         for (Player player : mc.level.players()) {
            player.points.removeIf(point -> point.ageTimer.hasElapsedAtLeast(POINT_LIFETIME_MILLIS));
            if (player instanceof LocalPlayer
               && (player != mc.player || mc.options.getCameraType() != CameraType.FIRST_PERSON)) {
               Vec3 interpolatedPosition = new Vec3(
                  Mth.lerp(partialTick, player.xOld, player.getX()),
                  Mth.lerp(partialTick, player.yOld, player.getY()),
                  Mth.lerp(partialTick, player.zOld, player.getZ())
               );
               player.points.add(new Trails.Point(interpolatedPosition));
            }
         }

         Vec3 cameraPosition = mc.gameRenderer.getMainCamera().getPosition();
         RenderSystem.enableBlend();
         RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
         RenderSystem.disableCull();
         RenderSystem.enableDepthTest();
         RenderSystem.depthFunc(515);
         RenderSystem.depthMask(false);
         RenderSystem.lineWidth(LINE_WIDTH);
         RenderSystem.setShader(CoreShaders.POSITION_COLOR);
         Tesselator tesselator = Tesselator.getInstance();
         float cyclePhase = (float)(System.currentTimeMillis() % COLOR_CYCLE_MILLIS) / COLOR_CYCLE_DIVISOR;

         for (Entity entity : mc.level.entitiesForRendering()) {
            List<Trails.Point> points = entity.points;
            if (!points.isEmpty()) {
               float height = entity.getBbHeight();
               int pointCount = points.size();
               BufferBuilder fillBuffer = tesselator.begin(VertexFormat.Mode.TRIANGLE_STRIP, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR);

               for (int fillIndex = 0; fillIndex < pointCount; fillIndex++) {
                  Trails.Point fillPoint = points.get(fillIndex);
                  float fillProgress = (float)fillIndex / pointCount;
                  float fillPhase = ((float)fillIndex / pointCount + cyclePhase) % 1.0F;
                  int fillColor = this.interpolateThemeColor(fillPhase, fillProgress * FILL_ALPHA_SCALE);
                  float fillRed = ColorUtils.getRed(fillColor) / FILL_RED_SCALE;
                  float fillGreen = ColorUtils.getGreen(fillColor) / FILL_GREEN_SCALE;
                  float fillBlue = ColorUtils.getBlue(fillColor) / FILL_BLUE_SCALE;
                  float fillAlpha = ColorUtils.getAlpha(fillColor) / FILL_ALPHA_CHANNEL_SCALE;
                  Vec3 fillPosition = fillPoint.getPosition();
                  float x = (float)(fillPosition.x - cameraPosition.x);
                  float y = (float)(fillPosition.y - cameraPosition.y);
                  float z = (float)(fillPosition.z - cameraPosition.z);
                  fillBuffer.addVertex(x, y, z)
                     .setColor(fillRed, fillGreen, fillBlue, fillAlpha);
                  fillBuffer.addVertex(
                        x, y + height, z
                     )
                     .setColor(fillRed, fillGreen, fillBlue, fillAlpha);
               }

               com.mojang.blaze3d.vertex.BufferUploader.drawWithShader(fillBuffer.buildOrThrow());
               BufferBuilder lowerLineBuffer = tesselator.begin(VertexFormat.Mode.DEBUG_LINE_STRIP, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR);

               for (int lowerLineIndex = 0; lowerLineIndex < pointCount; lowerLineIndex++) {
                  Trails.Point lowerLinePoint = points.get(lowerLineIndex);
                  float lowerLineProgress = (float)lowerLineIndex / pointCount;
                  int lowerLineColor = ColorUtils.withNormalizedAlpha(BritvaClient.getTheme().accentColor(), lowerLineProgress);
                  float lowerLineRed = ColorUtils.getRed(lowerLineColor) / LOWER_RED_SCALE;
                  float lowerLineGreen = ColorUtils.getGreen(lowerLineColor) / LOWER_GREEN_SCALE;
                  float lowerLineBlue = ColorUtils.getBlue(lowerLineColor) / LOWER_BLUE_SCALE;
                  float lowerLineAlpha = ColorUtils.getAlpha(lowerLineColor) / LOWER_ALPHA_SCALE;
                  Vec3 lowerLinePosition = lowerLinePoint.getPosition();
                  lowerLineBuffer.addVertex(
                        (float)(lowerLinePosition.x - cameraPosition.x),
                        (float)(lowerLinePosition.y - cameraPosition.y),
                        (float)(lowerLinePosition.z - cameraPosition.z)
                     )
                     .setColor(lowerLineRed, lowerLineGreen, lowerLineBlue, lowerLineAlpha);
               }

               com.mojang.blaze3d.vertex.BufferUploader.drawWithShader(lowerLineBuffer.buildOrThrow());
               BufferBuilder upperLineBuffer = tesselator.begin(VertexFormat.Mode.DEBUG_LINE_STRIP, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR);

               for (int upperLineIndex = 0; upperLineIndex < pointCount; upperLineIndex++) {
                  Trails.Point upperLinePoint = points.get(upperLineIndex);
                  float upperLineProgress = (float)upperLineIndex / pointCount;
                  int upperLineColor = ColorUtils.withNormalizedAlpha(BritvaClient.getTheme().accentColor(), upperLineProgress);
                  float upperLineRed = ColorUtils.getRed(upperLineColor) / UPPER_RED_SCALE;
                  float upperLineGreen = ColorUtils.getGreen(upperLineColor) / UPPER_GREEN_SCALE;
                  float upperLineBlue = ColorUtils.getBlue(upperLineColor) / UPPER_BLUE_SCALE;
                  float upperLineAlpha = ColorUtils.getAlpha(upperLineColor) / UPPER_ALPHA_SCALE;
                  Vec3 upperLinePosition = upperLinePoint.getPosition();
                  upperLineBuffer.addVertex(
                        (float)(upperLinePosition.x - cameraPosition.x),
                        (float)(upperLinePosition.y + height - cameraPosition.y),
                        (float)(upperLinePosition.z - cameraPosition.z)
                     )
                     .setColor(upperLineRed, upperLineGreen, upperLineBlue, upperLineAlpha);
               }

               com.mojang.blaze3d.vertex.BufferUploader.drawWithShader(upperLineBuffer.buildOrThrow());
            }
         }

         RenderSystem.disableBlend();
         RenderSystem.enableCull();
         RenderSystem.depthMask(true);
         RenderSystem.lineWidth(1.0F);
         RenderSystem.depthFunc(515);
      }
   }

   public Trails() {
      super(MODULE_NAME, Category.Render, -1, DESCRIPTION);
   }

   public static class Point {
      private final Vec3 position;
      private final Stopwatch ageTimer = new Stopwatch();

      @Generated
      public Vec3 getPosition() {
         return this.position;
      }

      @Generated
      public Stopwatch getAgeTimer() {
         return this.ageTimer;
      }

      public Point(Vec3 position) {
         this.position = position;
      }
   }
}
