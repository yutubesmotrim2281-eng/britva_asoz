package britva.client.event.impl;

import britva.client.event.CancellableEvent;
import com.mojang.blaze3d.vertex.PoseStack;
import lombok.Generated;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.world.entity.player.Player;

public class PlayerRenderEvent extends CancellableEvent {
   private final PlayerRenderer renderer;
   private final float partialTick;
   private final PoseStack poseStack;
   private final Player player;
   private final MultiBufferSource buffers;
   private final int packedLight;

   @Generated
   public PlayerRenderEvent(
      PlayerRenderer renderer,
      float partialTick,
      PoseStack poseStack,
      Player player,
      MultiBufferSource buffers,
      int packedLight
   ) {
      this.renderer = renderer;
      this.partialTick = partialTick;
      this.poseStack = poseStack;
      this.player = player;
      this.buffers = buffers;
      this.packedLight = packedLight;
   }

   public float getPartialTick() {
      return this.partialTick;
   }

   public int getPackedLight() {
      return this.packedLight;
   }

   public PoseStack poseStack() {
      return this.poseStack;
   }

   public PlayerRenderEvent(
      Player player,
      PlayerRenderer renderer,
      float partialTick,
      PoseStack poseStack,
      MultiBufferSource buffers,
      int packedLight
   ) {
      this.player = player;
      this.renderer = renderer;
      this.partialTick = partialTick;
      this.poseStack = poseStack;
      this.buffers = buffers;
      this.packedLight = packedLight;
   }

   public MultiBufferSource getBuffers() {
      return this.buffers;
   }

   @Generated
   public Player getPlayer() {
      return this.player;
   }

   @Generated
   public PoseStack getPoseStack() {
      return this.poseStack;
   }

   public PlayerRenderer getRenderer() {
      return this.renderer;
   }

   public static class PostPlayerRenderEvent extends PlayerRenderEvent {
      public PostPlayerRenderEvent(
         Player player,
         PlayerRenderer renderer,
         float partialTick,
         PoseStack poseStack,
         MultiBufferSource buffers,
         int packedLight
      ) {
         super(player, renderer, partialTick, poseStack, buffers, packedLight);
      }
   }

   public static class PrePlayerRenderEvent extends PlayerRenderEvent {
      public PrePlayerRenderEvent(
         Player player,
         PlayerRenderer renderer,
         float partialTick,
         PoseStack poseStack,
         MultiBufferSource buffers,
         int packedLight
      ) {
         super(player, renderer, partialTick, poseStack, buffers, packedLight);
      }
   }
}
