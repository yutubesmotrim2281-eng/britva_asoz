package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.CatModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.layers.CatCollarLayer;
import net.minecraft.client.renderer.entity.state.CatRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.Cat;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.mojang.math.Axis;

@OnlyIn(Dist.CLIENT)
public class CatRenderer extends AgeableMobRenderer<Cat, CatRenderState, CatModel> {
   public void extractRenderState(Cat arg0_m14e4098b6612c720, CatRenderState arg1_m14e4098b6612c720, float arg2_m14e4098b6612c720) {
      super.extractRenderState(arg0_m14e4098b6612c720, arg1_m14e4098b6612c720, arg2_m14e4098b6612c720);
      arg1_m14e4098b6612c720.texture = arg0_m14e4098b6612c720.getVariant().value().texture();
      arg1_m14e4098b6612c720.isCrouching = arg0_m14e4098b6612c720.isCrouching();
      arg1_m14e4098b6612c720.isSprinting = arg0_m14e4098b6612c720.isSprinting();
      arg1_m14e4098b6612c720.isSitting = arg0_m14e4098b6612c720.isInSittingPose();
      arg1_m14e4098b6612c720.lieDownAmount = arg0_m14e4098b6612c720.getLieDownAmount(arg2_m14e4098b6612c720);
      arg1_m14e4098b6612c720.lieDownAmountTail = arg0_m14e4098b6612c720.getLieDownAmountTail(arg2_m14e4098b6612c720);
      arg1_m14e4098b6612c720.relaxStateOneAmount = arg0_m14e4098b6612c720.getRelaxStateOneAmount(arg2_m14e4098b6612c720);
      arg1_m14e4098b6612c720.isLyingOnTopOfSleepingPlayer = arg0_m14e4098b6612c720.isLyingOnTopOfSleepingPlayer();
      arg1_m14e4098b6612c720.collarColor = arg0_m14e4098b6612c720.isTame() ? arg0_m14e4098b6612c720.getCollarColor() : null;
   }

   public ResourceLocation getTextureLocation(CatRenderState arg0_mba91c9620ced2483) {
      return arg0_mba91c9620ced2483.texture;
   }

   public CatRenderer(EntityRendererProvider.Context arg0_m3f0491995214cacc) {
      super(
         arg0_m3f0491995214cacc,
         new CatModel(arg0_m3f0491995214cacc.bakeLayer(ModelLayers.CAT)),
         new CatModel(arg0_m3f0491995214cacc.bakeLayer(ModelLayers.CAT_BABY)),
         0.4F
      );
      this.addLayer(new CatCollarLayer(this, arg0_m3f0491995214cacc.getModelSet()));
   }

   protected void setupRotations(
      CatRenderState arg0_m9309db5687da104e, PoseStack arg1_m9309db5687da104e, float arg2_m9309db5687da104e, float arg3_m9309db5687da104e
   ) {
      super.setupRotations(arg0_m9309db5687da104e, arg1_m9309db5687da104e, arg2_m9309db5687da104e, arg3_m9309db5687da104e);
      float local5_1_m9309db5687da104e = arg0_m9309db5687da104e.lieDownAmount;
      if (local5_1_m9309db5687da104e > 0.0F) {
         arg1_m9309db5687da104e.translate(0.4F * local5_1_m9309db5687da104e, 0.15F * local5_1_m9309db5687da104e, 0.1F * local5_1_m9309db5687da104e);
         arg1_m9309db5687da104e.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(Mth.rotLerp(local5_1_m9309db5687da104e, 0.0F, 90.0F)));
         if (arg0_m9309db5687da104e.isLyingOnTopOfSleepingPlayer) {
            arg1_m9309db5687da104e.translate(0.15F * local5_1_m9309db5687da104e, 0.0F, 0.0F);
         }
      }
   }

   public CatRenderState createRenderState() {
      return new CatRenderState();
   }
}
