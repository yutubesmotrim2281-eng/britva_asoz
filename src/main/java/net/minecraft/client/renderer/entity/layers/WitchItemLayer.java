package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.WitchModel;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.WitchRenderState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.mojang.math.Axis;

@OnlyIn(Dist.CLIENT)
public class WitchItemLayer extends CrossedArmsItemLayer<WitchRenderState, WitchModel> {
   protected void applyTranslation(WitchRenderState var1, PoseStack var2) {
      if (var1.isHoldingPotion) {
         this.getParentModel().root().translateAndRotate(var2);
         this.getParentModel().getHead().translateAndRotate(var2);
         this.getParentModel().getNose().translateAndRotate(var2);
         var2.translate(0.0625F, 0.25F, 0.0F);
         var2.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(180.0F));
         var2.mulPose(com.mojang.math.Axis.XP.rotationDegrees(140.0F));
         var2.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(10.0F));
         var2.mulPose(com.mojang.math.Axis.XP.rotationDegrees(180.0F));
      } else {
         super.applyTranslation(var1, var2);
      }
   }

   public WitchItemLayer(RenderLayerParent<WitchRenderState, WitchModel> var1) {
      super(var1);
   }
}
