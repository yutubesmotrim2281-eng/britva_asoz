package sg;

import britva.client.render.ColorUtils;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.CoreShaders;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector4f;

public final class GeometryDashWorldRenderer {
   private static final double н1 = 1.6;
   private static final float[] rgba = new float[4];
   private static final Quaternionf inverseCameraRotation = new Quaternionf();
   private static final Vector3f cameraRelativePosition = new Vector3f();
   private static final Vector4f projectedPosition = new Vector4f();
   private static final float MIN_VISIBLE_ALPHA = 0.01F;
   private static final float ACTIVE_PANEL_THRESHOLD = 0.5F;
   private static final float FILL_ALPHA_FACTOR = 0.22F;
   private static final float BASE_OUTLINE_ALPHA = 0.4F;
   private static final float HIGHLIGHT_OUTLINE_ALPHA = 0.6F;
   private static final double BASE_OUTLINE_WIDTH = 1.6;
   private static final double CLICK_WIDTH_GAIN = 1.2;
   private static final float RED_CHANNEL_SCALE = 255.0F;
   private static final float GREEN_CHANNEL_SCALE = 255.0F;
   private static final float BLUE_CHANNEL_SCALE = 255.0F;
   private static final float ALPHA_CHANNEL_SCALE = 255.0F;
   private static final double MIN_VISIBILITY_TRACE_DISTANCE = 0.35;
   private static final double TRACE_ENDPOINT_MARGIN = 0.15;
   private static final float MIN_PROJECTED_W = 1.0E-4F;
   private static final float NDC_X_SCALE = 0.5F;
   private static final float NDC_X_OFFSET = 0.5F;
   private static final float NDC_Y_SCALE = 0.5F;
   private static final float NDC_Y_OFFSET = 0.5F;

   private static void drawPanels(
      sg.GeometryDashGame game,
      BufferBuilder buffer,
      Vec3 cameraPosition,
      int color,
      float alpha,
      float partialTick
   ) {
      for (sg.GeometryDashGame.Panel panel : game.getPanels()) {
         float hoverProgress = Mth.lerp(partialTick, panel.previousHoverProgress, panel.hoverProgress);
         float clickProgress = Mth.lerp(partialTick, panel.previousClickProgress, panel.clickProgress);
         float activeProgress = panel.isSelected() ? 1.0F : 0.0F;
         float highlightProgress = Math.max(activeProgress, Math.max(hoverProgress, clickProgress));
         if (activeProgress > ACTIVE_PANEL_THRESHOLD) {
            drawFilledBox(
               buffer,
               cameraPosition,
               panel.bounds,
               ColorUtils.multiplyAlpha(color, FILL_ALPHA_FACTOR * alpha)
            );
         }

         unpackColor(ColorUtils.multiplyAlpha(color, (BASE_OUTLINE_ALPHA + HIGHLIGHT_OUTLINE_ALPHA * highlightProgress) * alpha));
         drawOutline(buffer, cameraPosition, panel.bounds, sg.WorldLineQuads.screenWidthScale(BASE_OUTLINE_WIDTH * (1.0 + CLICK_WIDTH_GAIN * clickProgress)));
      }
   }

   private static void unpackColor(int color) {
      rgba[0] = (color >> 16 & 0xFF) / RED_CHANNEL_SCALE;
      rgba[1] = (color >> 8 & 0xFF) / GREEN_CHANNEL_SCALE;
      rgba[2] = (color & 0xFF) / BLUE_CHANNEL_SCALE;
      rgba[3] = (color >>> 24 & 0xFF) / ALPHA_CHANNEL_SCALE;
   }

   private static void emitQuad(
      BufferBuilder buffer,
      int color,
      double x0,
      double y0,
      double z0,
      double x1,
      double y1,
      double z1,
      double x2,
      double y2,
      double z2,
      double x3,
      double y3,
      double z3
   ) {
      emitVertex(buffer, x0, y0, z0, color);
      emitVertex(buffer, x1, y1, z1, color);
      emitVertex(buffer, x2, y2, z2, color);
      emitVertex(buffer, x3, y3, z3, color);
   }

   private GeometryDashWorldRenderer() {
   }

   private static void uploadMesh(BufferBuilder buffer) {
      MeshData mesh = buffer.build();
      if (mesh != null) {
         com.mojang.blaze3d.vertex.BufferUploader.drawWithShader(mesh);
      }
   }

   private static void emitVertex(
      BufferBuilder buffer,
      double x,
      double y,
      double z,
      int color
   ) {
      buffer.addVertex((float)x, (float)y, (float)z)
         .setColor(color);
   }

   private static boolean hasVisualLineOfSight(Vec3 start, Vec3 end) {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.level != null && minecraft.player != null) {
         Vec3 delta = end.subtract(start);
         double distance = delta.length();
         if (distance < MIN_VISIBILITY_TRACE_DISTANCE) {
            return true;
         }

         Vec3 traceEnd = start.add(
            delta.scale((distance - TRACE_ENDPOINT_MARGIN) / distance)
         );
         BlockHitResult hit = minecraft.level
            .clip(
               new ClipContext(
                  start, traceEnd, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, minecraft.player
               )
            );
         return hit.getType() == HitResult.Type.MISS;
      } else {
         return true;
      }
   }

   public static void render(sg.GeometryDashGame game, Camera camera, Matrix4f projection, float partialTick) {
      float alpha = game.getTransitionProgress(partialTick);
      if (!(alpha <= MIN_VISIBLE_ALPHA) && game.getCorridor() != null) {
         Vec3 cameraPosition = camera.getPosition();
         int color = ColorUtils.replaceAlpha(ColorUtils.getThemeColor(), 255);
         RenderSystem.enableBlend();
         RenderSystem.disableCull();
         RenderSystem.enableDepthTest();
         RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
         RenderSystem.depthMask(false);
         RenderSystem.setShader(CoreShaders.POSITION_COLOR);
         BufferBuilder buffer = sg.WorldLineQuads.begin();
         drawPanels(
            game,
            buffer,
            cameraPosition,
            color,
            alpha,
            partialTick
         );
         uploadMesh(buffer);
         inverseCameraRotation.set(camera.rotation()).conjugate();

         for (sg.GeometryDashGame.Panel panel : game.getPanels()) {
            panel.screenX = Float.NaN;
            if (hasVisualLineOfSight(cameraPosition, panel.center)
               && projectToScreen(panel.center, cameraPosition, projection)) {
               panel.screenX = projectedPosition.x;
               panel.screenY = projectedPosition.y;
            }
         }

         RenderSystem.depthMask(true);
         RenderSystem.enableCull();
         RenderSystem.disableBlend();
         RenderSystem.defaultBlendFunc();
      }
   }

   private static boolean projectToScreen(Vec3 position, Vec3 cameraPosition, Matrix4f projection) {
      cameraRelativePosition.set(
         (float)(position.x - cameraPosition.x),
         (float)(position.y - cameraPosition.y),
         (float)(position.z - cameraPosition.z)
      );
      inverseCameraRotation.transform(cameraRelativePosition);
      projectedPosition.set(cameraRelativePosition.x, cameraRelativePosition.y, cameraRelativePosition.z, 1.0F);
      projection.transform(projectedPosition);
      if (projectedPosition.w <= MIN_PROJECTED_W) {
         return false;
      }

      Window window = Minecraft.getInstance().getWindow();
      float screenX = (projectedPosition.x / projectedPosition.w * NDC_X_SCALE + NDC_X_OFFSET) * window.getGuiScaledWidth();
      float screenY = (1.0F - (projectedPosition.y / projectedPosition.w * NDC_Y_SCALE + NDC_Y_OFFSET)) * window.getGuiScaledHeight();
      projectedPosition.set(screenX, screenY, 0.0F, 1.0F);
      return true;
   }

   private static void drawOutline(BufferBuilder buffer, Vec3 cameraPosition, AABB bounds, double width) {
      sg.WorldLineQuads.appendBoxOutline(
         buffer,
         bounds.minX - cameraPosition.x,
         bounds.minY - cameraPosition.y,
         bounds.minZ - cameraPosition.z,
         bounds.maxX - cameraPosition.x,
         bounds.maxY - cameraPosition.y,
         bounds.maxZ - cameraPosition.z,
         width,
         rgba
      );
   }

   private static void drawFilledBox(BufferBuilder buffer, Vec3 cameraPosition, AABB bounds, int color) {
      double minX = bounds.minX - cameraPosition.x;
      double minY = bounds.minY - cameraPosition.y;
      double minZ = bounds.minZ - cameraPosition.z;
      double maxX = bounds.maxX - cameraPosition.x;
      double maxY = bounds.maxY - cameraPosition.y;
      double maxZ = bounds.maxZ - cameraPosition.z;
      emitQuad(
         buffer,
         color,
         minX,
         minY,
         minZ,
         maxX,
         minY,
         minZ,
         maxX,
         minY,
         maxZ,
         minX,
         minY,
         maxZ
      );
      emitQuad(
         buffer,
         color,
         minX,
         maxY,
         minZ,
         minX,
         maxY,
         maxZ,
         maxX,
         maxY,
         maxZ,
         maxX,
         maxY,
         minZ
      );
      emitQuad(
         buffer,
         color,
         minX,
         minY,
         minZ,
         minX,
         maxY,
         minZ,
         maxX,
         maxY,
         minZ,
         maxX,
         minY,
         minZ
      );
      emitQuad(
         buffer,
         color,
         minX,
         minY,
         maxZ,
         maxX,
         minY,
         maxZ,
         maxX,
         maxY,
         maxZ,
         minX,
         maxY,
         maxZ
      );
      emitQuad(
         buffer,
         color,
         minX,
         minY,
         minZ,
         minX,
         minY,
         maxZ,
         minX,
         maxY,
         maxZ,
         minX,
         maxY,
         minZ
      );
      emitQuad(
         buffer,
         color,
         maxX,
         minY,
         minZ,
         maxX,
         maxY,
         minZ,
         maxX,
         maxY,
         maxZ,
         maxX,
         minY,
         maxZ
      );
   }
}
