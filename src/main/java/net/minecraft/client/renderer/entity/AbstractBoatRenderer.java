package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.state.BoatRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.vehicle.AbstractBoat;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Quaternionf;
import com.mojang.math.Axis;

@OnlyIn(Dist.CLIENT)
public abstract class AbstractBoatRenderer extends EntityRenderer<AbstractBoat, BoatRenderState> {
   public void render(
      BoatRenderState arg0_m8d73978d42c7c20f, PoseStack arg1_m8d73978d42c7c20f, MultiBufferSource arg2_m8d73978d42c7c20f, int arg3_m8d73978d42c7c20f
   ) {
      arg1_m8d73978d42c7c20f.pushPose();
      arg1_m8d73978d42c7c20f.translate(0.0F, 0.375F, 0.0F);
      arg1_m8d73978d42c7c20f.mulPose(com.mojang.math.Axis.YP.rotationDegrees(180.0F - arg0_m8d73978d42c7c20f.yRot));
      float local5_1_m8d73978d42c7c20f = arg0_m8d73978d42c7c20f.hurtTime;
      if (local5_1_m8d73978d42c7c20f > 0.0F) {
         arg1_m8d73978d42c7c20f.mulPose(
            com.mojang.math.Axis.XP
               .rotationDegrees(Mth.sin(local5_1_m8d73978d42c7c20f) * local5_1_m8d73978d42c7c20f * arg0_m8d73978d42c7c20f.damageTime / 10.0F * arg0_m8d73978d42c7c20f.hurtDir)
         );
      }

      if (!Mth.equal(arg0_m8d73978d42c7c20f.bubbleAngle, 0.0F)) {
         arg1_m8d73978d42c7c20f.mulPose(new Quaternionf().setAngleAxis(arg0_m8d73978d42c7c20f.bubbleAngle * (float) (Math.PI / 180.0), 1.0F, 0.0F, 1.0F));
      }

      arg1_m8d73978d42c7c20f.scale(-1.0F, -1.0F, 1.0F);
      arg1_m8d73978d42c7c20f.mulPose(com.mojang.math.Axis.YP.rotationDegrees(90.0F));
      EntityModel<BoatRenderState> local6_4_m8d73978d42c7c20f = this.model();
      local6_4_m8d73978d42c7c20f.setupAnim(arg0_m8d73978d42c7c20f);
      VertexConsumer local7_5_m8d73978d42c7c20f = arg2_m8d73978d42c7c20f.getBuffer(this.renderType());
      local6_4_m8d73978d42c7c20f.renderToBuffer(arg1_m8d73978d42c7c20f, local7_5_m8d73978d42c7c20f, arg3_m8d73978d42c7c20f, OverlayTexture.NO_OVERLAY);
      this.renderTypeAdditions(arg0_m8d73978d42c7c20f, arg1_m8d73978d42c7c20f, arg2_m8d73978d42c7c20f, arg3_m8d73978d42c7c20f);
      arg1_m8d73978d42c7c20f.popPose();
      super.render(arg0_m8d73978d42c7c20f, arg1_m8d73978d42c7c20f, arg2_m8d73978d42c7c20f, arg3_m8d73978d42c7c20f);
   }

   public AbstractBoatRenderer(EntityRendererProvider.Context arg0_md967f96ea84fd7aa) {
      super(arg0_md967f96ea84fd7aa);
      this.shadowRadius = 0.8F;
   }

   public void extractRenderState(AbstractBoat arg0_m60bde445146d09d0, BoatRenderState arg1_m60bde445146d09d0, float arg2_m60bde445146d09d0) {
      super.extractRenderState(arg0_m60bde445146d09d0, arg1_m60bde445146d09d0, arg2_m60bde445146d09d0);
      arg1_m60bde445146d09d0.yRot = arg0_m60bde445146d09d0.getYRot(arg2_m60bde445146d09d0);
      arg1_m60bde445146d09d0.hurtTime = arg0_m60bde445146d09d0.getHurtTime() - arg2_m60bde445146d09d0;
      arg1_m60bde445146d09d0.hurtDir = arg0_m60bde445146d09d0.getHurtDir();
      arg1_m60bde445146d09d0.damageTime = Math.max(arg0_m60bde445146d09d0.getDamage() - arg2_m60bde445146d09d0, 0.0F);
      arg1_m60bde445146d09d0.bubbleAngle = arg0_m60bde445146d09d0.getBubbleAngle(arg2_m60bde445146d09d0);
      arg1_m60bde445146d09d0.isUnderWater = arg0_m60bde445146d09d0.isUnderWater();
      arg1_m60bde445146d09d0.rowingTimeLeft = arg0_m60bde445146d09d0.getRowingTime(0, arg2_m60bde445146d09d0);
      arg1_m60bde445146d09d0.rowingTimeRight = arg0_m60bde445146d09d0.getRowingTime(1, arg2_m60bde445146d09d0);
   }

   protected void renderTypeAdditions(
      BoatRenderState arg0_mf763993dfb8198aa, PoseStack arg1_mf763993dfb8198aa, MultiBufferSource arg2_mf763993dfb8198aa, int arg3_mf763993dfb8198aa
   ) {
   }

   protected abstract EntityModel<BoatRenderState> model();

   public BoatRenderState createRenderState() {
      return new BoatRenderState();
   }

   protected abstract RenderType renderType();
}
