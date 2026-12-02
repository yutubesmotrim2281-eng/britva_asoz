package britva.client.event.impl;

import britva.client.event.CancellableEvent;
import com.mojang.blaze3d.vertex.PoseStack;
import lombok.Generated;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class BlockRenderEvent extends CancellableEvent {
   private PoseStack poseStack;
   private BlockState blockState;
   private BlockPos blockPos;

   @Generated
   public void setBlockState(BlockState blockState) {
      this.blockState = blockState;
   }

   @Generated
   public void setBlockPos(BlockPos blockPos) {
      this.blockPos = blockPos;
   }

   @Generated
   public BlockRenderEvent(PoseStack poseStack, BlockState blockState, BlockPos blockPos) {
      this.poseStack = poseStack;
      this.blockState = blockState;
      this.blockPos = blockPos;
   }

   @Generated
   public PoseStack getPoseStack() {
      return this.poseStack;
   }

   @Generated
   public void setPoseStack(PoseStack poseStack) {
      this.poseStack = poseStack;
   }

   @Generated
   public BlockState getBlockState() {
      return this.blockState;
   }

   @Generated
   public BlockPos getBlockPos() {
      return this.blockPos;
   }
}
