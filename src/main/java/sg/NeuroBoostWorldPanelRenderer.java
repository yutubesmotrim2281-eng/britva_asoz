package sg;

import britva.client.render.ColorUtils;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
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

public final class NeuroBoostWorldPanelRenderer {
   private static final double BASE_OUTLINE_WIDTH = 1.3;
   private static final float[] colorComponents = new float[4];
   private static final Quaternionf inverseCameraRotation = new Quaternionf();
   private static final Vector3f cameraRelativePoint = new Vector3f();
   private static final Vector4f projectedPoint = new Vector4f();
   private static final double INTERACTION_RANGE = 8.0;
   private static final float MIN_SCENE_VISIBILITY = 0.01F;
   private static final double INTERACTION_RANGE_SQUARED = 64.0;
   private static final float IDLE_ALPHA = 0.45F;
   private static final float INTERACTION_ALPHA_SCALE = 0.55F;
   private static final double OUTLINE_WIDTH_BASE = 1.3;
   private static final double OUTLINE_WIDTH_IDLE_FACTOR = 1.6;
   private static final double OUTLINE_WIDTH_ACTIVATION_FACTOR = 1.6;
   private static final float RED_NORMALIZATION = 255.0F;
   private static final float GREEN_NORMALIZATION = 255.0F;
   private static final float BLUE_NORMALIZATION = 255.0F;
   private static final float ALPHA_NORMALIZATION = 255.0F;
   private static final double MIN_OCCLUSION_CHECK_DISTANCE = 0.35;
   private static final double OCCLUSION_END_PADDING = 0.15;
   private static final float MIN_CLIP_W = 1.0E-4F;
   private static final float NDC_X_SCALE = 0.5F;
   private static final float NDC_X_OFFSET = 0.5F;
   private static final float NDC_Y_SCALE = 0.5F;
   private static final float NDC_Y_OFFSET = 0.5F;

   private static boolean projectToScreen(Vec3 worldPosition, Vec3 cameraPosition, Matrix4f projection) {
      cameraRelativePoint.set(
         (float)(worldPosition.x - cameraPosition.x),
         (float)(worldPosition.y - cameraPosition.y),
         (float)(worldPosition.z - cameraPosition.z)
      );
      inverseCameraRotation.transform(cameraRelativePoint);
      projectedPoint.set(cameraRelativePoint.x, cameraRelativePoint.y, cameraRelativePoint.z, 1.0F);
      projection.transform(projectedPoint);
      if (projectedPoint.w <= MIN_CLIP_W) {
         return false;
      }

      Window window = Minecraft.getInstance().getWindow();
      float screenX = (projectedPoint.x / projectedPoint.w * NDC_X_SCALE + NDC_X_OFFSET) * window.getGuiScaledWidth();
      float screenY = (1.0F - (projectedPoint.y / projectedPoint.w * NDC_Y_SCALE + NDC_Y_OFFSET)) * window.getGuiScaledHeight();
      projectedPoint.set(screenX, screenY, 0.0F, 1.0F);
      return true;
   }

   private static void flush(BufferBuilder buffer) {
      MeshData mesh = buffer.build();
      if (mesh != null) {
         com.mojang.blaze3d.vertex.BufferUploader.drawWithShader(mesh);
      }
   }

   private static boolean withinInteractionRange(Vec3 position) {
      LocalPlayer player = Minecraft.getInstance().player;
      return player != null && player.position().distanceToSqr(position) <= INTERACTION_RANGE_SQUARED;
   }

   private NeuroBoostWorldPanelRenderer() {
   }

   private static void setColorComponents(int argb) {
      colorComponents[0] = (argb >> 16 & 0xFF) / RED_NORMALIZATION;
      colorComponents[1] = (argb >> 8 & 0xFF) / GREEN_NORMALIZATION;
      colorComponents[2] = (argb & 0xFF) / BLUE_NORMALIZATION;
      colorComponents[3] = (argb >>> 24 & 0xFF) / ALPHA_NORMALIZATION;
   }

   private static void appendOutline(BufferBuilder buffer, Vec3 cameraPosition, AABB bounds, double lineWidth) {
      sg.WorldLineQuads.appendBoxOutline(
         buffer,
         bounds.minX - cameraPosition.x,
         bounds.minY - cameraPosition.y,
         bounds.minZ - cameraPosition.z,
         bounds.maxX - cameraPosition.x,
         bounds.maxY - cameraPosition.y,
         bounds.maxZ - cameraPosition.z,
         lineWidth,
         colorComponents
      );
   }

   public static void render(sg.CombatTrainingSession scene, Camera camera, Matrix4f projection, float partialTick) {
      float visibility = scene.getTransitionProgress(partialTick);
      sg.TrainingArenaBuilder arena = scene.getRoom();
      if (!(visibility <= MIN_SCENE_VISIBILITY) && arena != null) {
         Vec3 cameraPosition = camera.getPosition();
         int themeColor = ColorUtils.replaceAlpha(ColorUtils.getThemeColor(), 255);
         RenderSystem.enableBlend();
         RenderSystem.disableCull();
         RenderSystem.enableDepthTest();
         RenderSystem.setShader(CoreShaders.POSITION_COLOR);
         RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
         RenderSystem.depthMask(false);
         renderPanelOutlines(
            scene,
            arena,
            cameraPosition,
            themeColor,
            visibility,
            partialTick
         );
         inverseCameraRotation.set(camera.rotation()).conjugate();

         for (sg.CombatTrainingSession.Panel panel : scene.getPanels()) {
            panel.screenX = Float.NaN;
            if (withinInteractionRange(panel.center)
               && isUnobstructed(cameraPosition, panel.center)
               && projectToScreen(panel.center, cameraPosition, projection)) {
               panel.screenX = projectedPoint.x;
               panel.screenY = projectedPoint.y;
            }
         }

         RenderSystem.depthMask(true);
         RenderSystem.enableDepthTest();
         RenderSystem.enableCull();
         RenderSystem.disableBlend();
         RenderSystem.defaultBlendFunc();
      }
   }

   private static void renderPanelOutlines(
      sg.CombatTrainingSession scene,
      sg.TrainingArenaBuilder arena,
      Vec3 cameraPosition,
      int themeColor,
      float visibility,
      float partialTick
   ) {
      BufferBuilder buffer = sg.WorldLineQuads.begin();

      for (sg.CombatTrainingSession.Panel panel : scene.getPanels()) {
         if (withinInteractionRange(panel.center)) {
            float hover = Mth.lerp(partialTick, panel.previousHoverProgress, panel.hoverProgress);
            float activation = Mth.lerp(partialTick, panel.previousClickProgress, panel.clickProgress);
            setColorComponents(
               ColorUtils.multiplyAlpha(
                  themeColor, (IDLE_ALPHA + INTERACTION_ALPHA_SCALE * Math.max(hover, activation)) * visibility
               )
            );
            appendOutline(
               buffer,
               cameraPosition,
               panel.bounds,
               sg.WorldLineQuads.screenWidthScale(OUTLINE_WIDTH_BASE * (OUTLINE_WIDTH_IDLE_FACTOR + OUTLINE_WIDTH_ACTIVATION_FACTOR * activation))
            );
         }
      }

      flush(buffer);
   }

   private static boolean isUnobstructed(Vec3 from, Vec3 to) {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.level != null && minecraft.player != null) {
         Vec3 direction = to.subtract(from);
         double distance = direction.length();
         if (distance < MIN_OCCLUSION_CHECK_DISTANCE) {
            return true;
         }

         Vec3 end = from.add(
            direction.scale((distance - OCCLUSION_END_PADDING) / distance)
         );
         BlockHitResult hit = minecraft.level
            .clip(
               new ClipContext(
                  from, end, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, minecraft.player
               )
            );
         return hit.getType() == HitResult.Type.MISS;
      } else {
         return true;
      }
   }
}
