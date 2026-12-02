package britva.client.event.impl;

import britva.client.event.CancellableEvent;
import com.mojang.blaze3d.vertex.PoseStack;
import lombok.Generated;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.LevelRenderer;
import org.joml.Matrix4f;

public final class WorldRenderEvent extends CancellableEvent {
   private final PoseStack poseStack;
   private final Matrix4f projectionMatrix;
   private final Camera camera;
   private final LevelRenderer levelRenderer;
   private final float partialTick;
   private final long renderTime;
   private final double cameraX;
   private final double cameraY;
   private final double cameraZ;

   @Generated
   public Matrix4f getProjectionMatrix() {
      return this.projectionMatrix;
   }

   @Generated
   public PoseStack getPoseStack() {
      return this.poseStack;
   }

   public WorldRenderEvent(
      PoseStack poseStack,
      Matrix4f projectionMatrix,
      Camera camera,
      LevelRenderer levelRenderer,
      float partialTick,
      long renderTime,
      double cameraX,
      double cameraY,
      double cameraZ
   ) {
      this.poseStack = poseStack;
      this.projectionMatrix = projectionMatrix;
      this.camera = camera;
      this.levelRenderer = levelRenderer;
      this.partialTick = partialTick;
      this.renderTime = renderTime;
      this.cameraX = cameraX;
      this.cameraY = cameraY;
      this.cameraZ = cameraZ;
   }

   @Generated
   public long getRenderTime() {
      return this.renderTime;
   }

   @Generated
   public Camera getCamera() {
      return this.camera;
   }

   @Generated
   public double getCameraX() {
      return this.cameraX;
   }

   @Generated
   public float getPartialTick() {
      return this.partialTick;
   }

   @Generated
   public double getCameraZ() {
      return this.cameraZ;
   }

   @Generated
   public double getCameraY() {
      return this.cameraY;
   }

   @Generated
   public LevelRenderer getLevelRenderer() {
      return this.levelRenderer;
   }
}
