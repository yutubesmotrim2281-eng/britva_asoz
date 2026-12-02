package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.ParrotModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ParrotRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.ParrotRenderState;
import net.minecraft.client.renderer.entity.state.PlayerRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.animal.Parrot;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ParrotOnShoulderLayer extends RenderLayer<PlayerRenderState, PlayerModel> {
   private final ParrotModel model;
   private final ParrotRenderState parrotState = new ParrotRenderState();

   public ParrotOnShoulderLayer(RenderLayerParent<PlayerRenderState, PlayerModel> arg0_ma0e0ba053934907a, EntityModelSet arg1_ma0e0ba053934907a) {
      super(arg0_ma0e0ba053934907a);
      this.model = new ParrotModel(arg1_ma0e0ba053934907a.bakeLayer(ModelLayers.PARROT));
      this.parrotState.pose = ParrotModel.Pose.ON_SHOULDER;
   }

   public void render(
      PoseStack arg0_mc9b302749aeaced5,
      MultiBufferSource arg1_mc9b302749aeaced5,
      int arg2_mc9b302749aeaced5,
      PlayerRenderState arg3_mc9b302749aeaced5,
      float arg4_mc9b302749aeaced5,
      float arg5_mc9b302749aeaced5
   ) {
      Parrot.Variant local7_1_mc9b302749aeaced5 = arg3_mc9b302749aeaced5.parrotOnLeftShoulder;
      if (local7_1_mc9b302749aeaced5 != null) {
         this.renderOnShoulder(
            arg0_mc9b302749aeaced5,
            arg1_mc9b302749aeaced5,
            arg2_mc9b302749aeaced5,
            arg3_mc9b302749aeaced5,
            local7_1_mc9b302749aeaced5,
            arg4_mc9b302749aeaced5,
            arg5_mc9b302749aeaced5,
            true
         );
      }

      Parrot.Variant local8_3_mc9b302749aeaced5 = arg3_mc9b302749aeaced5.parrotOnRightShoulder;
      if (local8_3_mc9b302749aeaced5 != null) {
         this.renderOnShoulder(
            arg0_mc9b302749aeaced5,
            arg1_mc9b302749aeaced5,
            arg2_mc9b302749aeaced5,
            arg3_mc9b302749aeaced5,
            local8_3_mc9b302749aeaced5,
            arg4_mc9b302749aeaced5,
            arg5_mc9b302749aeaced5,
            false
         );
      }
   }

   private void renderOnShoulder(
      PoseStack arg0_m735d51ab45d4a0ce,
      MultiBufferSource arg1_m735d51ab45d4a0ce,
      int arg2_m735d51ab45d4a0ce,
      PlayerRenderState arg3_m735d51ab45d4a0ce,
      Parrot.Variant arg4_m735d51ab45d4a0ce,
      float arg5_m735d51ab45d4a0ce,
      float arg6_m735d51ab45d4a0ce,
      boolean arg7_m735d51ab45d4a0ce
   ) {
      arg0_m735d51ab45d4a0ce.pushPose();
      arg0_m735d51ab45d4a0ce.translate(arg7_m735d51ab45d4a0ce ? 0.4F : -0.4F, arg3_m735d51ab45d4a0ce.isCrouching ? -1.3F : -1.5F, 0.0F);
      this.parrotState.ageInTicks = arg3_m735d51ab45d4a0ce.ageInTicks;
      this.parrotState.walkAnimationPos = arg3_m735d51ab45d4a0ce.walkAnimationPos;
      this.parrotState.walkAnimationSpeed = arg3_m735d51ab45d4a0ce.walkAnimationSpeed;
      this.parrotState.yRot = arg5_m735d51ab45d4a0ce;
      this.parrotState.xRot = arg6_m735d51ab45d4a0ce;
      this.model.setupAnim(this.parrotState);
      this.model
         .renderToBuffer(
            arg0_m735d51ab45d4a0ce,
            arg1_m735d51ab45d4a0ce.getBuffer(this.model.renderType(ParrotRenderer.getVariantTexture(arg4_m735d51ab45d4a0ce))),
            arg2_m735d51ab45d4a0ce,
            OverlayTexture.NO_OVERLAY
         );
      arg0_m735d51ab45d4a0ce.popPose();
   }
}
