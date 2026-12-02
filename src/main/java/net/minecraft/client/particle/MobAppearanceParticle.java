package net.minecraft.client.particle;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.GuardianModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ElderGuardianRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.mojang.math.Axis;

@OnlyIn(Dist.CLIENT)
public class MobAppearanceParticle extends Particle {
   private final Model model;
   private final RenderType renderType = RenderType.entityTranslucent(ElderGuardianRenderer.GUARDIAN_ELDER_LOCATION);

   @Override
   public void render(VertexConsumer arg0_m067dec9a7921a9b5, Camera arg1_m067dec9a7921a9b5, float arg2_m067dec9a7921a9b5) {
   }

   MobAppearanceParticle(ClientLevel arg0_m631472464ee804a4, double arg1_m631472464ee804a4, double arg2_m631472464ee804a4, double arg3_m631472464ee804a4) {
      super(arg0_m631472464ee804a4, arg1_m631472464ee804a4, arg2_m631472464ee804a4, arg3_m631472464ee804a4);
      this.model = new GuardianModel(Minecraft.getInstance().getEntityModels().bakeLayer(ModelLayers.ELDER_GUARDIAN));
      this.gravity = 0.0F;
      this.lifetime = 30;
   }

   @Override
   public ParticleRenderType getRenderType() {
      return ParticleRenderType.CUSTOM;
   }

   @Override
   public void renderCustom(
      PoseStack arg0_m77554631982dffd4, MultiBufferSource arg1_m77554631982dffd4, Camera arg2_m77554631982dffd4, float arg3_m77554631982dffd4
   ) {
      float local5_1_m77554631982dffd4 = (this.age + arg3_m77554631982dffd4) / this.lifetime;
      float local6_2_m77554631982dffd4 = 0.05F + 0.5F * Mth.sin(local5_1_m77554631982dffd4 * (float) Math.PI);
      int local7_3_m77554631982dffd4 = ARGB.colorFromFloat(local6_2_m77554631982dffd4, 1.0F, 1.0F, 1.0F);
      arg0_m77554631982dffd4.pushPose();
      arg0_m77554631982dffd4.mulPose(arg2_m77554631982dffd4.rotation());
      arg0_m77554631982dffd4.mulPose(com.mojang.math.Axis.XP.rotationDegrees(60.0F - 150.0F * local5_1_m77554631982dffd4));
      float local8_4_m77554631982dffd4 = 0.42553192F;
      arg0_m77554631982dffd4.scale(0.42553192F, -0.42553192F, -0.42553192F);
      arg0_m77554631982dffd4.translate(0.0F, -0.56F, 3.5F);
      VertexConsumer local9_5_m77554631982dffd4 = arg1_m77554631982dffd4.getBuffer(this.renderType);
      this.model.renderToBuffer(arg0_m77554631982dffd4, local9_5_m77554631982dffd4, 15728880, OverlayTexture.NO_OVERLAY, local7_3_m77554631982dffd4);
      arg0_m77554631982dffd4.popPose();
   }

   @OnlyIn(Dist.CLIENT)
   public static class Provider implements ParticleProvider<SimpleParticleType> {
      public Particle createParticle(
         SimpleParticleType arg0_m3ed0c8fa68cc1ea5,
         ClientLevel arg1_m3ed0c8fa68cc1ea5,
         double arg2_m3ed0c8fa68cc1ea5,
         double arg3_m3ed0c8fa68cc1ea5,
         double arg4_m3ed0c8fa68cc1ea5,
         double arg5_m3ed0c8fa68cc1ea5,
         double arg6_m3ed0c8fa68cc1ea5,
         double arg7_m3ed0c8fa68cc1ea5
      ) {
         return new MobAppearanceParticle(arg1_m3ed0c8fa68cc1ea5, arg2_m3ed0c8fa68cc1ea5, arg3_m3ed0c8fa68cc1ea5, arg4_m3ed0c8fa68cc1ea5);
      }
   }
}
