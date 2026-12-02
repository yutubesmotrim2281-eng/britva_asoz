package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.WolfModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.layers.WolfArmorLayer;
import net.minecraft.client.renderer.entity.layers.WolfCollarLayer;
import net.minecraft.client.renderer.entity.state.WolfRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class WolfRenderer extends AgeableMobRenderer<Wolf, WolfRenderState, WolfModel> {
   protected int getModelTint(WolfRenderState arg0_mf36603a0adf80edf) {
      float local2_1_mf36603a0adf80edf = arg0_mf36603a0adf80edf.wetShade;
      return local2_1_mf36603a0adf80edf == 1.0F
         ? -1
         : ARGB.colorFromFloat(1.0F, local2_1_mf36603a0adf80edf, local2_1_mf36603a0adf80edf, local2_1_mf36603a0adf80edf);
   }

   public WolfRenderState createRenderState() {
      return new WolfRenderState();
   }

   public void extractRenderState(Wolf arg0_m8dad6354a5e56afa, WolfRenderState arg1_m8dad6354a5e56afa, float arg2_m8dad6354a5e56afa) {
      super.extractRenderState(arg0_m8dad6354a5e56afa, arg1_m8dad6354a5e56afa, arg2_m8dad6354a5e56afa);
      arg1_m8dad6354a5e56afa.isAngry = arg0_m8dad6354a5e56afa.isAngry();
      arg1_m8dad6354a5e56afa.isSitting = arg0_m8dad6354a5e56afa.isInSittingPose();
      arg1_m8dad6354a5e56afa.tailAngle = arg0_m8dad6354a5e56afa.getTailAngle();
      arg1_m8dad6354a5e56afa.headRollAngle = arg0_m8dad6354a5e56afa.getHeadRollAngle(arg2_m8dad6354a5e56afa);
      arg1_m8dad6354a5e56afa.shakeAnim = arg0_m8dad6354a5e56afa.getShakeAnim(arg2_m8dad6354a5e56afa);
      arg1_m8dad6354a5e56afa.texture = arg0_m8dad6354a5e56afa.getTexture();
      arg1_m8dad6354a5e56afa.wetShade = arg0_m8dad6354a5e56afa.getWetShade(arg2_m8dad6354a5e56afa);
      arg1_m8dad6354a5e56afa.collarColor = arg0_m8dad6354a5e56afa.isTame() ? arg0_m8dad6354a5e56afa.getCollarColor() : null;
      arg1_m8dad6354a5e56afa.bodyArmorItem = arg0_m8dad6354a5e56afa.getBodyArmorItem().copy();
   }

   public WolfRenderer(EntityRendererProvider.Context arg0_m426dc5e09ba9615e) {
      super(
         arg0_m426dc5e09ba9615e,
         new WolfModel(arg0_m426dc5e09ba9615e.bakeLayer(ModelLayers.WOLF)),
         new WolfModel(arg0_m426dc5e09ba9615e.bakeLayer(ModelLayers.WOLF_BABY)),
         0.5F
      );
      this.addLayer(new WolfArmorLayer(this, arg0_m426dc5e09ba9615e.getModelSet(), arg0_m426dc5e09ba9615e.getEquipmentRenderer()));
      this.addLayer(new WolfCollarLayer(this));
   }

   public ResourceLocation getTextureLocation(WolfRenderState arg0_ma1b9cc330324bd66) {
      return arg0_ma1b9cc330324bd66.texture;
   }
}
