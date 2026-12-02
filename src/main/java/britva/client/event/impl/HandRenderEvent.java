package britva.client.event.impl;

import britva.client.event.CancellableEvent;
import com.mojang.blaze3d.vertex.PoseStack;
import lombok.Generated;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;

public class HandRenderEvent extends CancellableEvent {
   private PoseStack poseStack;
   private final InteractionHand hand;
   private final HumanoidArm arm;
   private float swingProgress;

   @Generated
   public HumanoidArm getArm() {
      return this.arm;
   }

   @Generated
   public HandRenderEvent(
      PoseStack poseStack, InteractionHand hand, HumanoidArm arm, float swingProgress
   ) {
      this.poseStack = poseStack;
      this.hand = hand;
      this.arm = arm;
      this.swingProgress = swingProgress;
   }

   @Generated
   public InteractionHand getHand() {
      return this.hand;
   }

   @Generated
   public PoseStack getPoseStack() {
      return this.poseStack;
   }

   @Generated
   public float getSwingProgress() {
      return this.swingProgress;
   }
}
