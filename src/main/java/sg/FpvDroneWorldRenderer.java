package sg;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.CoreShaders;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

public final class FpvDroneWorldRenderer {
   private static final String Ьр = "fpv/drone.png";
   private static final String Ьй = "fpv/prop_blur.png";
   private static final String Ьв = "fpv/spark.png";
   private static final float MIN_RENDER_ROLL = -62.0F;
   private static final float MAX_RENDER_ROLL = 62.0F;
   private static final String DRONE_TEXTURE = "fpv/drone.png";
   private static final float PROP_BLUR_THROTTLE_THRESHOLD = 0.45F;
   private static final float PROP_PHASE_OFFSET = 63.0F;
   private static final float FULL_ROTATION_DEGREES = 360.0F;
   private static final float INACTIVE_STATUS_RED = 0.2F;
   private static final float ACTIVE_STATUS_GREEN = 0.12F;
   private static final float STATUS_BLUE = 0.08F;
   private static final float SECONDARY_LIGHT_RED = 0.55F;
   private static final float SECONDARY_LIGHT_GREEN = 0.7F;
   private static final float SECONDARY_LIGHT_ALPHA = 0.9F;
   private static final float BLUR_RENDER_THROTTLE_THRESHOLD = 0.45F;
   private static final String PROP_BLUR_TEXTURE = "fpv/prop_blur.png";
   private static final float PROP_BLUR_ALPHA_SCALE = 0.55F;
   private static final float PROP_BLUR_HEIGHT_OFFSET = 0.005F;
   private static final float PROP_BLUR_ROTATION_SCALE = 2.4F;
   private static final float PROP_BLUR_HALF_SIZE = 0.175F;
   private static final double SHADOW_RAYCAST_Y_OFFSET = -6.0;
   private static final double MAX_SHADOW_HEIGHT = 5.5;
   private static final String SHADOW_TEXTURE = "fpv/spark.png";
   private static final double SHADOW_FADE_HEIGHT = 6.0;
   private static final float SHADOW_SIZE_SCALE = 0.45F;
   private static final float SHADOW_BASE_SIZE = 0.5F;
   private static final float SHADOW_NEAR_SIZE_SCALE = 0.5F;
   private static final float SHADOW_ALPHA = 0.35F;
   private static final double SHADOW_SURFACE_OFFSET = 0.03;
   private static final int BLOCK_LIGHT_MASK = 65535;
   private static final int SKY_LIGHT_MASK = 65535;
   private static final float MIN_AMBIENT_BRIGHTNESS = 0.3F;
   private static final float AMBIENT_BRIGHTNESS_GAIN = 0.7F;
   private static final float MAX_PACKED_LIGHT_COMPONENT = 240.0F;

   private static void renderStatusLights(PoseStack pose, sg.FpvDroneState state) {
      boolean statusLightVisible = !state.armed || state.ageTicks / 5 % 2 == 0;
      RenderSystem.blendFuncSeparate(
         GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO
      );
      RenderSystem.depthMask(false);

      try {
         BufferBuilder buffer = beginTexturedQuads();
         if (statusLightVisible) {
            float red = state.armed ? 1.0F : INACTIVE_STATUS_RED;
            float green = state.armed ? ACTIVE_STATUS_GREEN : 1.0F;

            for (sg.FpvDroneBoxModel.Box box : sg.FpvDroneBoxModel.boxes) {
               if (box.group() == 5) {
                  sg.FpvDroneBoxModel.emitBox(
                     pose,
                     buffer,
                     box,
                     red,
                     green,
                     STATUS_BLUE,
                     1.0F,
                     1.0F
                  );
               }
            }
         }

         for (sg.FpvDroneBoxModel.Box box : sg.FpvDroneBoxModel.boxes) {
            if (box.group() == 6) {
               sg.FpvDroneBoxModel.emitBox(
                  pose, buffer, box, SECONDARY_LIGHT_RED, SECONDARY_LIGHT_GREEN, 1.0F, SECONDARY_LIGHT_ALPHA, 1.0F
               );
            }
         }

         drawBuffer(buffer);
      } finally {
         RenderSystem.depthMask(true);
         RenderSystem.blendFuncSeparate(
            GlStateManager.SourceFactor.SRC_ALPHA,
            GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
            GlStateManager.SourceFactor.ONE,
            GlStateManager.DestFactor.ZERO
         );
      }
   }

   private static float ambientBrightness(Vec3 position) {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.level == null) {
         return 1.0F;
      }

      int packedLight = LevelRenderer.getLightColor(minecraft.level, BlockPos.containing(position));
      int blockLight = packedLight & BLOCK_LIGHT_MASK;
      int skyLight = packedLight >> 16 & SKY_LIGHT_MASK;
      return MIN_AMBIENT_BRIGHTNESS + AMBIENT_BRIGHTNESS_GAIN * sg.AnimationMath.clampUnit(Math.max(blockLight, skyLight) / MAX_PACKED_LIGHT_COMPONENT);
   }

   private static void drawBuffer(BufferBuilder buffer) {
      MeshData mesh = buffer.build();
      if (mesh != null) {
         com.mojang.blaze3d.vertex.BufferUploader.drawWithShader(mesh);
      }
   }

   private static void renderGroundShadow(Minecraft minecraft, Vec3 position, Vec3 cameraPosition) {
      BlockHitResult groundHit = minecraft.level
         .clip(
            new ClipContext(
               position,
               position.add(0.0, SHADOW_RAYCAST_Y_OFFSET, 0.0),
               ClipContext.Block.COLLIDER,
               ClipContext.Fluid.NONE,
               minecraft.player
            )
         );
      if (groundHit.getType() == HitResult.Type.BLOCK) {
         double heightAboveGround = position.y - groundHit.getLocation().y;
         if (!(heightAboveGround > MAX_SHADOW_HEIGHT)) {
            DynamicTexture texture = sg.ClientTextureCache.get(SHADOW_TEXTURE);
            if (texture != null) {
               float proximity = (float)(1.0 - heightAboveGround / SHADOW_FADE_HEIGHT);
               float halfSize = SHADOW_SIZE_SCALE * (SHADOW_BASE_SIZE + proximity * SHADOW_NEAR_SIZE_SCALE);
               float alpha = SHADOW_ALPHA * proximity * proximity;
               Vec3 relativePosition = groundHit.getLocation().add(0.0, SHADOW_SURFACE_OFFSET, 0.0).subtract(cameraPosition);
               RenderSystem.setShaderTexture(0, texture.getId());
               RenderSystem.depthMask(false);

               try {
                  BufferBuilder buffer = beginTexturedQuads();
                  float x = (float)relativePosition.x;
                  float y = (float)relativePosition.y;
                  float z = (float)relativePosition.z;
                  buffer.addVertex(
                        x - halfSize,
                        y,
                        z - halfSize
                     )
                     .setUv(0.0F, 0.0F)
                     .setColor(0.0F, 0.0F, 0.0F, alpha);
                  buffer.addVertex(
                        x - halfSize,
                        y,
                        z + halfSize
                     )
                     .setUv(0.0F, 1.0F)
                     .setColor(0.0F, 0.0F, 0.0F, alpha);
                  buffer.addVertex(
                        x + halfSize,
                        y,
                        z + halfSize
                     )
                     .setUv(1.0F, 1.0F)
                     .setColor(0.0F, 0.0F, 0.0F, alpha);
                  buffer.addVertex(
                        x + halfSize,
                        y,
                        z - halfSize
                     )
                     .setUv(1.0F, 0.0F)
                     .setColor(0.0F, 0.0F, 0.0F, alpha);
                  drawBuffer(buffer);
               } finally {
                  RenderSystem.depthMask(true);
               }
            }
         }
      }
   }

   private static BufferBuilder beginTexturedQuads() {
      return Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_TEX_COLOR);
   }

   public static void render(float partialTick, Vec3 cameraPosition) {
      if (sg.FpvDroneController.isPhysicalDroneInCurrentDimension()) {
         Minecraft minecraft = Minecraft.getInstance();
         if (minecraft.level != null) {
            sg.FpvDroneState state = sg.FpvDroneController.STATE;
            Vec3 position = state.interpolatedPosition(partialTick);
            float brightness = ambientBrightness(position);
            PoseStack pose = new PoseStack();
            pose.translate(
               position.x - cameraPosition.x,
               position.y - cameraPosition.y,
               position.z - cameraPosition.z
            );
            float renderRoll = sg.AnimationMath.clamp(
               state.interpolatedRoll(partialTick) * (float)sg.FpvDroneSettings.get().modelBankMultiplier, MIN_RENDER_ROLL, MAX_RENDER_ROLL
            );
            Quaternionf orientation = new Quaternionf()
               .rotationYXZ(
                  sg.AnimationMath.toRadians(-state.interpolatedYaw(partialTick)),
                  sg.AnimationMath.toRadians(state.interpolatedBodyPitch(partialTick)),
                  sg.AnimationMath.toRadians(renderRoll)
               );
            float extraPitch = state.interpolatedTrickPitch(partialTick);
            float extraRoll = state.interpolatedTrickRoll(partialTick);
            if (extraPitch != 0.0F) {
               orientation.rotateX(sg.AnimationMath.toRadians(extraPitch));
            }

            if (extraRoll != 0.0F) {
               orientation.rotateZ(sg.AnimationMath.toRadians(extraRoll));
            }

            pose.mulPose(orientation);
            RenderSystem.enableBlend();
            RenderSystem.enableDepthTest();
            RenderSystem.depthMask(true);
            RenderSystem.disableCull();
            RenderSystem.blendFuncSeparate(
               GlStateManager.SourceFactor.SRC_ALPHA,
               GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
               GlStateManager.SourceFactor.ONE,
               GlStateManager.DestFactor.ZERO
            );
            RenderSystem.setShader(CoreShaders.POSITION_TEX_COLOR);

            try {
               DynamicTexture texture = sg.ClientTextureCache.get(DRONE_TEXTURE);
               if (texture != null) {
                  RenderSystem.setShaderTexture(0, texture.getId());
                  renderModel(pose, state, partialTick, brightness);
                  renderStatusLights(pose, state);
               }

               renderPropellerBlur(pose, state, partialTick);
               renderGroundShadow(minecraft, position, cameraPosition);
            } finally {
               RenderSystem.depthMask(true);
               RenderSystem.enableCull();
               RenderSystem.disableBlend();
            }
         }
      }
   }

   private FpvDroneWorldRenderer() {
   }

   private static void renderModel(PoseStack pose, sg.FpvDroneState state, float partialTick, float brightness) {
      BufferBuilder buffer = beginTexturedQuads();

      for (sg.FpvDroneBoxModel.Box box : sg.FpvDroneBoxModel.boxes) {
         if (box.group() == 0) {
            sg.FpvDroneBoxModel.emitBox(pose, buffer, box, 1.0F, 1.0F, 1.0F, 1.0F, brightness);
         }
      }

      float propellerAngle = state.interpolatedRotorPhase(partialTick);
      boolean blurEnabled = state.throttle > PROP_BLUR_THROTTLE_THRESHOLD && sg.FpvDroneSettings.get().propellerBlurEnabled;
      if (!blurEnabled) {
         for (int propeller = 0; propeller < 4; propeller++) {
            float[] propellerPosition = sg.FpvDroneBoxModel.rotorCenters[propeller];
            pose.pushPose();
            pose.translate(propellerPosition[0], propellerPosition[1], propellerPosition[2]);
            pose.mulPose(
               new Quaternionf()
                  .rotationY(
                     sg.AnimationMath.toRadians(
                        (propellerAngle * sg.FpvDroneBoxModel.rotorSpinSigns[propeller] + propeller * PROP_PHASE_OFFSET)
                           % FULL_ROTATION_DEGREES
                     )
                  )
            );

            for (sg.FpvDroneBoxModel.Box box : sg.FpvDroneBoxModel.boxes) {
               if (box.group() == 1 + propeller) {
                  sg.FpvDroneBoxModel.emitBox(
                     pose, buffer, box, 1.0F, 1.0F, 1.0F, 1.0F, brightness
                  );
               }
            }

            pose.popPose();
         }
      }

      drawBuffer(buffer);
   }

   private static void renderPropellerBlur(PoseStack pose, sg.FpvDroneState state, float partialTick) {
      if (state.throttle > BLUR_RENDER_THROTTLE_THRESHOLD && sg.FpvDroneSettings.get().propellerBlurEnabled) {
         DynamicTexture texture = sg.ClientTextureCache.get(PROP_BLUR_TEXTURE);
         if (texture != null) {
            RenderSystem.setShaderTexture(0, texture.getId());
            RenderSystem.blendFuncSeparate(
               GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO
            );
            RenderSystem.depthMask(false);

            try {
               BufferBuilder buffer = beginTexturedQuads();
               float propellerAngle = state.interpolatedRotorPhase(partialTick);
               float alpha = sg.AnimationMath.clampUnit(PROP_BLUR_ALPHA_SCALE * state.throttle);

               for (int propeller = 0; propeller < 4; propeller++) {
                  float[] propellerPosition = sg.FpvDroneBoxModel.rotorCenters[propeller];
                  pose.pushPose();
                  pose.translate(
                     propellerPosition[0], propellerPosition[1] + PROP_BLUR_HEIGHT_OFFSET, propellerPosition[2]
                  );
                  pose.mulPose(
                     new Quaternionf()
                        .rotationY(sg.AnimationMath.toRadians(propellerAngle * PROP_BLUR_ROTATION_SCALE * sg.FpvDroneBoxModel.rotorSpinSigns[propeller]))
                  );
                  emitBlurQuad(pose.last().pose(), buffer, PROP_BLUR_HALF_SIZE, alpha);
                  pose.popPose();
               }

               drawBuffer(buffer);
            } finally {
               RenderSystem.depthMask(true);
               RenderSystem.blendFuncSeparate(
                  GlStateManager.SourceFactor.SRC_ALPHA,
                  GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                  GlStateManager.SourceFactor.ONE,
                  GlStateManager.DestFactor.ZERO
               );
            }
         }
      }
   }

   private static void emitBlurQuad(Matrix4f matrix, BufferBuilder buffer, float halfSize, float alpha) {
      buffer.addVertex(matrix, -halfSize, 0.0F, -halfSize)
         .setUv(0.0F, 0.0F)
         .setColor(1.0F, 1.0F, 1.0F, alpha);
      buffer.addVertex(matrix, -halfSize, 0.0F, halfSize)
         .setUv(0.0F, 1.0F)
         .setColor(1.0F, 1.0F, 1.0F, alpha);
      buffer.addVertex(matrix, halfSize, 0.0F, halfSize)
         .setUv(1.0F, 1.0F)
         .setColor(1.0F, 1.0F, 1.0F, alpha);
      buffer.addVertex(matrix, halfSize, 0.0F, -halfSize)
         .setUv(1.0F, 0.0F)
         .setColor(1.0F, 1.0F, 1.0F, alpha);
   }
}
