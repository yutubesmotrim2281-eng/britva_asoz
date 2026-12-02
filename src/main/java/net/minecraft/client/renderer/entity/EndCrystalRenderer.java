package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EndCrystalModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.state.EndCrystalRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class EndCrystalRenderer extends EntityRenderer<EndCrystal, EndCrystalRenderState> {
   private static final ResourceLocation END_CRYSTAL_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/end_crystal/end_crystal.png");
   private static final RenderType RENDER_TYPE = RenderType.entityCutoutNoCull(END_CRYSTAL_LOCATION);
   private final EndCrystalModel model;

   public void render(
      EndCrystalRenderState arg0_mbd245c0dddfe35b0, PoseStack arg1_mbd245c0dddfe35b0, MultiBufferSource arg2_mbd245c0dddfe35b0, int arg3_mbd245c0dddfe35b0
   ) {
      arg1_mbd245c0dddfe35b0.pushPose();
      arg1_mbd245c0dddfe35b0.scale(2.0F, 2.0F, 2.0F);
      arg1_mbd245c0dddfe35b0.translate(0.0F, -0.5F, 0.0F);
      this.model.setupAnim(arg0_mbd245c0dddfe35b0);
      this.model.renderToBuffer(arg1_mbd245c0dddfe35b0, arg2_mbd245c0dddfe35b0.getBuffer(RENDER_TYPE), arg3_mbd245c0dddfe35b0, OverlayTexture.NO_OVERLAY);
      arg1_mbd245c0dddfe35b0.popPose();
      Vec3 local5_1_mbd245c0dddfe35b0 = arg0_mbd245c0dddfe35b0.beamOffset;
      if (local5_1_mbd245c0dddfe35b0 != null) {
         float local6_2_mbd245c0dddfe35b0 = getY(arg0_mbd245c0dddfe35b0.ageInTicks);
         float local7_3_mbd245c0dddfe35b0 = (float)local5_1_mbd245c0dddfe35b0.x;
         float local8_4_mbd245c0dddfe35b0 = (float)local5_1_mbd245c0dddfe35b0.y;
         float local9_5_mbd245c0dddfe35b0 = (float)local5_1_mbd245c0dddfe35b0.z;
         arg1_mbd245c0dddfe35b0.translate(local5_1_mbd245c0dddfe35b0);
         EnderDragonRenderer.renderCrystalBeams(
            -local7_3_mbd245c0dddfe35b0,
            -local8_4_mbd245c0dddfe35b0 + local6_2_mbd245c0dddfe35b0,
            -local9_5_mbd245c0dddfe35b0,
            arg0_mbd245c0dddfe35b0.ageInTicks,
            arg1_mbd245c0dddfe35b0,
            arg2_mbd245c0dddfe35b0,
            arg3_mbd245c0dddfe35b0
         );
      }

      super.render(arg0_mbd245c0dddfe35b0, arg1_mbd245c0dddfe35b0, arg2_mbd245c0dddfe35b0, arg3_mbd245c0dddfe35b0);
   }

   public EndCrystalRenderState createRenderState() {
      return new EndCrystalRenderState();
   }

   public static float getY(float arg0_m00da2c55afda3e5a) {
      float local1_1_m00da2c55afda3e5a = Mth.sin(arg0_m00da2c55afda3e5a * 0.2F) / 2.0F + 0.5F;
      local1_1_m00da2c55afda3e5a = (local1_1_m00da2c55afda3e5a * local1_1_m00da2c55afda3e5a + local1_1_m00da2c55afda3e5a) * 0.4F;
      return local1_1_m00da2c55afda3e5a - 1.4F;
   }

   public boolean shouldRender(
      EndCrystal arg0_mc8b165862a82b9f5,
      Frustum arg1_mc8b165862a82b9f5,
      double arg2_mc8b165862a82b9f5,
      double arg3_mc8b165862a82b9f5,
      double arg4_mc8b165862a82b9f5
   ) {
      return super.shouldRender(arg0_mc8b165862a82b9f5, arg1_mc8b165862a82b9f5, arg2_mc8b165862a82b9f5, arg3_mc8b165862a82b9f5, arg4_mc8b165862a82b9f5)
         || arg0_mc8b165862a82b9f5.getBeamTarget() != null;
   }

   public void extractRenderState(EndCrystal arg0_ma815f0c37266da38, EndCrystalRenderState arg1_ma815f0c37266da38, float arg2_ma815f0c37266da38) {
      super.extractRenderState(arg0_ma815f0c37266da38, arg1_ma815f0c37266da38, arg2_ma815f0c37266da38);
      arg1_ma815f0c37266da38.ageInTicks = arg0_ma815f0c37266da38.time + arg2_ma815f0c37266da38;
      arg1_ma815f0c37266da38.showsBottom = arg0_ma815f0c37266da38.showsBottom();
      BlockPos local4_1_ma815f0c37266da38 = arg0_ma815f0c37266da38.getBeamTarget();
      if (local4_1_ma815f0c37266da38 != null) {
         arg1_ma815f0c37266da38.beamOffset = Vec3.atCenterOf(local4_1_ma815f0c37266da38).subtract(arg0_ma815f0c37266da38.getPosition(arg2_ma815f0c37266da38));
      } else {
         arg1_ma815f0c37266da38.beamOffset = null;
      }
   }

   public EndCrystalRenderer(EntityRendererProvider.Context arg0_m06532f9dfc8714bb) {
      super(arg0_m06532f9dfc8714bb);
      this.shadowRadius = 0.5F;
      this.model = new EndCrystalModel(arg0_m06532f9dfc8714bb.bakeLayer(ModelLayers.END_CRYSTAL));
   }
}
