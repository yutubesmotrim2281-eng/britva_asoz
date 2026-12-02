package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.TridentModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.state.ThrownTridentRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.mojang.math.Axis;

@OnlyIn(Dist.CLIENT)
public class ThrownTridentRenderer extends EntityRenderer<ThrownTrident, ThrownTridentRenderState> {
   public static final ResourceLocation TRIDENT_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/trident.png");
   private final TridentModel model;

   public ThrownTridentRenderState createRenderState() {
      return new ThrownTridentRenderState();
   }

   public void extractRenderState(ThrownTrident arg0_m334d4b945612c4c8, ThrownTridentRenderState arg1_m334d4b945612c4c8, float arg2_m334d4b945612c4c8) {
      super.extractRenderState(arg0_m334d4b945612c4c8, arg1_m334d4b945612c4c8, arg2_m334d4b945612c4c8);
      arg1_m334d4b945612c4c8.yRot = arg0_m334d4b945612c4c8.getYRot(arg2_m334d4b945612c4c8);
      arg1_m334d4b945612c4c8.xRot = arg0_m334d4b945612c4c8.getXRot(arg2_m334d4b945612c4c8);
      arg1_m334d4b945612c4c8.isFoil = arg0_m334d4b945612c4c8.isFoil();
   }

   public ThrownTridentRenderer(EntityRendererProvider.Context arg0_m701deb1fd155955c) {
      super(arg0_m701deb1fd155955c);
      this.model = new TridentModel(arg0_m701deb1fd155955c.bakeLayer(ModelLayers.TRIDENT));
   }

   public void render(
      ThrownTridentRenderState arg0_ma617bd65c7f2921a, PoseStack arg1_ma617bd65c7f2921a, MultiBufferSource arg2_ma617bd65c7f2921a, int arg3_ma617bd65c7f2921a
   ) {
      arg1_ma617bd65c7f2921a.pushPose();
      arg1_ma617bd65c7f2921a.mulPose(com.mojang.math.Axis.YP.rotationDegrees(arg0_ma617bd65c7f2921a.yRot - 90.0F));
      arg1_ma617bd65c7f2921a.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(arg0_ma617bd65c7f2921a.xRot + 90.0F));
      VertexConsumer local5_1_ma617bd65c7f2921a = ItemRenderer.getFoilBuffer(
         arg2_ma617bd65c7f2921a, this.model.renderType(TRIDENT_LOCATION), false, arg0_ma617bd65c7f2921a.isFoil
      );
      this.model.renderToBuffer(arg1_ma617bd65c7f2921a, local5_1_ma617bd65c7f2921a, arg3_ma617bd65c7f2921a, OverlayTexture.NO_OVERLAY);
      arg1_ma617bd65c7f2921a.popPose();
      super.render(arg0_ma617bd65c7f2921a, arg1_ma617bd65c7f2921a, arg2_ma617bd65c7f2921a, arg3_ma617bd65c7f2921a);
   }
}
