package net.minecraft.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.ZombieRenderState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public abstract class AbstractZombieModel<S extends ZombieRenderState> extends HumanoidModel<S> {
   public void setupAnim(S arg0_mb6bb012a10e9289a) {
      super.setupAnim(arg0_mb6bb012a10e9289a);
      float local2_1_mb6bb012a10e9289a = arg0_mb6bb012a10e9289a.attackTime;
      AnimationUtils.animateZombieArms(
         this.leftArm, this.rightArm, arg0_mb6bb012a10e9289a.isAggressive, local2_1_mb6bb012a10e9289a, arg0_mb6bb012a10e9289a.ageInTicks
      );
   }

   protected AbstractZombieModel(ModelPart arg0_me352082abdfbcfe6) {
      super(arg0_me352082abdfbcfe6);
   }
}
