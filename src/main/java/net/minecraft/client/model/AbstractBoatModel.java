package net.minecraft.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.BoatRenderState;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public abstract class AbstractBoatModel extends EntityModel<BoatRenderState> {
   private final ModelPart leftPaddle;
   private final ModelPart rightPaddle;

   public void setupAnim(BoatRenderState arg0_m997d5a4c514c063a) {
      super.setupAnim(arg0_m997d5a4c514c063a);
      animatePaddle(arg0_m997d5a4c514c063a.rowingTimeLeft, 0, this.leftPaddle);
      animatePaddle(arg0_m997d5a4c514c063a.rowingTimeRight, 1, this.rightPaddle);
   }

   public AbstractBoatModel(ModelPart arg0_m0ea66ea3bd5b17e2) {
      super(arg0_m0ea66ea3bd5b17e2);
      this.leftPaddle = arg0_m0ea66ea3bd5b17e2.getChild("left_paddle");
      this.rightPaddle = arg0_m0ea66ea3bd5b17e2.getChild("right_paddle");
   }

   private static void animatePaddle(float arg0_m7b9a01af6a5a7eb1, int arg1_m7b9a01af6a5a7eb1, ModelPart arg2_m7b9a01af6a5a7eb1) {
      arg2_m7b9a01af6a5a7eb1.xRot = Mth.clampedLerp((float) (-Math.PI / 3), (float) (-Math.PI / 12), (Mth.sin(-arg0_m7b9a01af6a5a7eb1) + 1.0F) / 2.0F);
      arg2_m7b9a01af6a5a7eb1.yRot = Mth.clampedLerp((float) (-Math.PI / 4), (float) (Math.PI / 4), (Mth.sin(-arg0_m7b9a01af6a5a7eb1 + 1.0F) + 1.0F) / 2.0F);
      if (arg1_m7b9a01af6a5a7eb1 == 1) {
         arg2_m7b9a01af6a5a7eb1.yRot = (float) Math.PI - arg2_m7b9a01af6a5a7eb1.yRot;
      }
   }
}
