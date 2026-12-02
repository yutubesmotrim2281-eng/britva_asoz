package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.state.ExperienceOrbRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ExperienceOrbRenderer extends EntityRenderer<ExperienceOrb, ExperienceOrbRenderState> {
   private static final ResourceLocation EXPERIENCE_ORB_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/experience_orb.png");
   private static final RenderType RENDER_TYPE = RenderType.itemEntityTranslucentCull(EXPERIENCE_ORB_LOCATION);

   public void extractRenderState(ExperienceOrb arg0_ma9766910d72aa45c, ExperienceOrbRenderState arg1_ma9766910d72aa45c, float arg2_ma9766910d72aa45c) {
      super.extractRenderState(arg0_ma9766910d72aa45c, arg1_ma9766910d72aa45c, arg2_ma9766910d72aa45c);
      arg1_ma9766910d72aa45c.icon = arg0_ma9766910d72aa45c.getIcon();
   }

   protected int getBlockLightLevel(ExperienceOrb arg0_m0ebca193dedc8597, BlockPos arg1_m0ebca193dedc8597) {
      return Mth.clamp(super.getBlockLightLevel(arg0_m0ebca193dedc8597, arg1_m0ebca193dedc8597) + 7, 0, 15);
   }

   public void render(
      ExperienceOrbRenderState arg0_m0cf1e71af8281a67, PoseStack arg1_m0cf1e71af8281a67, MultiBufferSource arg2_m0cf1e71af8281a67, int arg3_m0cf1e71af8281a67
   ) {
      arg1_m0cf1e71af8281a67.pushPose();
      int local5_1_m0cf1e71af8281a67 = arg0_m0cf1e71af8281a67.icon;
      float local6_2_m0cf1e71af8281a67 = (local5_1_m0cf1e71af8281a67 % 4 * 16 + 0) / 64.0F;
      float local7_3_m0cf1e71af8281a67 = (local5_1_m0cf1e71af8281a67 % 4 * 16 + 16) / 64.0F;
      float local8_4_m0cf1e71af8281a67 = (local5_1_m0cf1e71af8281a67 / 4 * 16 + 0) / 64.0F;
      float local9_5_m0cf1e71af8281a67 = (local5_1_m0cf1e71af8281a67 / 4 * 16 + 16) / 64.0F;
      float local10_6_m0cf1e71af8281a67 = 1.0F;
      float local11_7_m0cf1e71af8281a67 = 0.5F;
      float local12_8_m0cf1e71af8281a67 = 0.25F;
      float local13_9_m0cf1e71af8281a67 = 255.0F;
      float local14_10_m0cf1e71af8281a67 = arg0_m0cf1e71af8281a67.ageInTicks / 2.0F;
      int local15_11_m0cf1e71af8281a67 = (int)((Mth.sin(local14_10_m0cf1e71af8281a67 + 0.0F) + 1.0F) * 0.5F * 255.0F);
      int local16_12_m0cf1e71af8281a67 = 255;
      int local17_13_m0cf1e71af8281a67 = (int)((Mth.sin(local14_10_m0cf1e71af8281a67 + (float) (Math.PI * 4.0 / 3.0)) + 1.0F) * 0.1F * 255.0F);
      arg1_m0cf1e71af8281a67.translate(0.0F, 0.1F, 0.0F);
      arg1_m0cf1e71af8281a67.mulPose(this.entityRenderDispatcher.cameraOrientation());
      float local18_14_m0cf1e71af8281a67 = 0.3F;
      arg1_m0cf1e71af8281a67.scale(0.3F, 0.3F, 0.3F);
      VertexConsumer local19_15_m0cf1e71af8281a67 = arg2_m0cf1e71af8281a67.getBuffer(RENDER_TYPE);
      PoseStack.Pose local20_16_m0cf1e71af8281a67 = arg1_m0cf1e71af8281a67.last();
      vertex(
         local19_15_m0cf1e71af8281a67,
         local20_16_m0cf1e71af8281a67,
         -0.5F,
         -0.25F,
         local15_11_m0cf1e71af8281a67,
         255,
         local17_13_m0cf1e71af8281a67,
         local6_2_m0cf1e71af8281a67,
         local9_5_m0cf1e71af8281a67,
         arg3_m0cf1e71af8281a67
      );
      vertex(
         local19_15_m0cf1e71af8281a67,
         local20_16_m0cf1e71af8281a67,
         0.5F,
         -0.25F,
         local15_11_m0cf1e71af8281a67,
         255,
         local17_13_m0cf1e71af8281a67,
         local7_3_m0cf1e71af8281a67,
         local9_5_m0cf1e71af8281a67,
         arg3_m0cf1e71af8281a67
      );
      vertex(
         local19_15_m0cf1e71af8281a67,
         local20_16_m0cf1e71af8281a67,
         0.5F,
         0.75F,
         local15_11_m0cf1e71af8281a67,
         255,
         local17_13_m0cf1e71af8281a67,
         local7_3_m0cf1e71af8281a67,
         local8_4_m0cf1e71af8281a67,
         arg3_m0cf1e71af8281a67
      );
      vertex(
         local19_15_m0cf1e71af8281a67,
         local20_16_m0cf1e71af8281a67,
         -0.5F,
         0.75F,
         local15_11_m0cf1e71af8281a67,
         255,
         local17_13_m0cf1e71af8281a67,
         local6_2_m0cf1e71af8281a67,
         local8_4_m0cf1e71af8281a67,
         arg3_m0cf1e71af8281a67
      );
      arg1_m0cf1e71af8281a67.popPose();
      super.render(arg0_m0cf1e71af8281a67, arg1_m0cf1e71af8281a67, arg2_m0cf1e71af8281a67, arg3_m0cf1e71af8281a67);
   }

   public ExperienceOrbRenderState createRenderState() {
      return new ExperienceOrbRenderState();
   }

   private static void vertex(
      VertexConsumer arg0_m90818ba1ba2aef3f,
      PoseStack.Pose arg1_m90818ba1ba2aef3f,
      float arg2_m90818ba1ba2aef3f,
      float arg3_m90818ba1ba2aef3f,
      int arg4_m90818ba1ba2aef3f,
      int arg5_m90818ba1ba2aef3f,
      int arg6_m90818ba1ba2aef3f,
      float arg7_m90818ba1ba2aef3f,
      float arg8_m90818ba1ba2aef3f,
      int arg9_m90818ba1ba2aef3f
   ) {
      arg0_m90818ba1ba2aef3f.addVertex(arg1_m90818ba1ba2aef3f, arg2_m90818ba1ba2aef3f, arg3_m90818ba1ba2aef3f, 0.0F)
         .setColor(arg4_m90818ba1ba2aef3f, arg5_m90818ba1ba2aef3f, arg6_m90818ba1ba2aef3f, 128)
         .setUv(arg7_m90818ba1ba2aef3f, arg8_m90818ba1ba2aef3f)
         .setOverlay(OverlayTexture.NO_OVERLAY)
         .setLight(arg9_m90818ba1ba2aef3f)
         .setNormal(arg1_m90818ba1ba2aef3f, 0.0F, 1.0F, 0.0F);
   }

   public ExperienceOrbRenderer(EntityRendererProvider.Context arg0_m92ab242c02c39584) {
      super(arg0_m92ab242c02c39584);
      this.shadowRadius = 0.15F;
      this.shadowStrength = 0.75F;
   }
}
