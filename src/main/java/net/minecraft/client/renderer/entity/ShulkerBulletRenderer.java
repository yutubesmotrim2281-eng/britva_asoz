package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.ShulkerBulletModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.projectile.ShulkerBullet;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.client.renderer.entity.state.ShulkerBulletRenderState;
import com.mojang.math.Axis;

@OnlyIn(Dist.CLIENT)
public class ShulkerBulletRenderer extends EntityRenderer<ShulkerBullet, net.minecraft.client.renderer.entity.state.ShulkerBulletRenderState> {
   private static final ResourceLocation TEXTURE_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/shulker/spark.png");
   private static final RenderType RENDER_TYPE = RenderType.entityTranslucent(TEXTURE_LOCATION);
   private final ShulkerBulletModel model;

   public void render(
      net.minecraft.client.renderer.entity.state.ShulkerBulletRenderState arg0_m7fce9c0d8e6ed653, PoseStack arg1_m7fce9c0d8e6ed653, MultiBufferSource arg2_m7fce9c0d8e6ed653, int arg3_m7fce9c0d8e6ed653
   ) {
      arg1_m7fce9c0d8e6ed653.pushPose();
      float local5_1_m7fce9c0d8e6ed653 = arg0_m7fce9c0d8e6ed653.ageInTicks;
      arg1_m7fce9c0d8e6ed653.translate(0.0F, 0.15F, 0.0F);
      arg1_m7fce9c0d8e6ed653.mulPose(com.mojang.math.Axis.YP.rotationDegrees(Mth.sin(local5_1_m7fce9c0d8e6ed653 * 0.1F) * 180.0F));
      arg1_m7fce9c0d8e6ed653.mulPose(com.mojang.math.Axis.XP.rotationDegrees(Mth.cos(local5_1_m7fce9c0d8e6ed653 * 0.1F) * 180.0F));
      arg1_m7fce9c0d8e6ed653.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(Mth.sin(local5_1_m7fce9c0d8e6ed653 * 0.15F) * 360.0F));
      arg1_m7fce9c0d8e6ed653.scale(-0.5F, -0.5F, 0.5F);
      this.model.setupAnim(arg0_m7fce9c0d8e6ed653);
      VertexConsumer local6_2_m7fce9c0d8e6ed653 = arg2_m7fce9c0d8e6ed653.getBuffer(this.model.renderType(TEXTURE_LOCATION));
      this.model.renderToBuffer(arg1_m7fce9c0d8e6ed653, local6_2_m7fce9c0d8e6ed653, arg3_m7fce9c0d8e6ed653, OverlayTexture.NO_OVERLAY);
      arg1_m7fce9c0d8e6ed653.scale(1.5F, 1.5F, 1.5F);
      VertexConsumer local7_3_m7fce9c0d8e6ed653 = arg2_m7fce9c0d8e6ed653.getBuffer(RENDER_TYPE);
      this.model.renderToBuffer(arg1_m7fce9c0d8e6ed653, local7_3_m7fce9c0d8e6ed653, arg3_m7fce9c0d8e6ed653, OverlayTexture.NO_OVERLAY, 654311423);
      arg1_m7fce9c0d8e6ed653.popPose();
      super.render(arg0_m7fce9c0d8e6ed653, arg1_m7fce9c0d8e6ed653, arg2_m7fce9c0d8e6ed653, arg3_m7fce9c0d8e6ed653);
   }

   public ShulkerBulletRenderer(EntityRendererProvider.Context arg0_mc9b6d3b1102c0565) {
      super(arg0_mc9b6d3b1102c0565);
      this.model = new ShulkerBulletModel(arg0_mc9b6d3b1102c0565.bakeLayer(ModelLayers.SHULKER_BULLET));
   }

   public net.minecraft.client.renderer.entity.state.ShulkerBulletRenderState createRenderState() {
      return new net.minecraft.client.renderer.entity.state.ShulkerBulletRenderState();
   }

   public void extractRenderState(ShulkerBullet arg0_mae17a815e0e3a478, net.minecraft.client.renderer.entity.state.ShulkerBulletRenderState arg1_mae17a815e0e3a478, float arg2_mae17a815e0e3a478) {
      super.extractRenderState(arg0_mae17a815e0e3a478, arg1_mae17a815e0e3a478, arg2_mae17a815e0e3a478);
      arg1_mae17a815e0e3a478.yRot = arg0_mae17a815e0e3a478.getYRot(arg2_mae17a815e0e3a478);
      arg1_mae17a815e0e3a478.xRot = arg0_mae17a815e0e3a478.getXRot(arg2_mae17a815e0e3a478);
   }

   protected int getBlockLightLevel(ShulkerBullet arg0_m554a93502742ac7a, BlockPos arg1_m554a93502742ac7a) {
      return 15;
   }
}
