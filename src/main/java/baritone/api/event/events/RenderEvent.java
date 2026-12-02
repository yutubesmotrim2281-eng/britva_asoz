package baritone.api.event.events;

import com.mojang.blaze3d.vertex.PoseStack;
import org.joml.Matrix4f;

public final class RenderEvent {
   private final float partialTicks;
   private final Matrix4f projectionMatrix;
   private final PoseStack modelViewStack;

   public PoseStack getModelViewStack() {
      return this.modelViewStack;
   }

   public RenderEvent(float arg0_m1859868cf1880eb8, PoseStack arg1_m1859868cf1880eb8, Matrix4f arg2_m1859868cf1880eb8) {
      this.partialTicks = arg0_m1859868cf1880eb8;
      this.modelViewStack = arg1_m1859868cf1880eb8;
      this.projectionMatrix = arg2_m1859868cf1880eb8;
   }

   public Matrix4f getProjectionMatrix() {
      return this.projectionMatrix;
   }

   public final float getPartialTicks() {
      return this.partialTicks;
   }
}
