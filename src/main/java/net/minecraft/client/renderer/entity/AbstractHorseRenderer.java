package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.state.EquineRenderState;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public abstract class AbstractHorseRenderer<T extends AbstractHorse, S extends EquineRenderState, M extends EntityModel<? super S>>
   extends AgeableMobRenderer<T, S, M> {
   public void extractRenderState(T arg0_mac8871a2e7d76353, S arg1_mac8871a2e7d76353, float arg2_mac8871a2e7d76353) {
      super.extractRenderState(arg0_mac8871a2e7d76353, arg1_mac8871a2e7d76353, arg2_mac8871a2e7d76353);
      arg1_mac8871a2e7d76353.isSaddled = arg0_mac8871a2e7d76353.isSaddled();
      arg1_mac8871a2e7d76353.isRidden = arg0_mac8871a2e7d76353.isVehicle();
      arg1_mac8871a2e7d76353.eatAnimation = arg0_mac8871a2e7d76353.getEatAnim(arg2_mac8871a2e7d76353);
      arg1_mac8871a2e7d76353.standAnimation = arg0_mac8871a2e7d76353.getStandAnim(arg2_mac8871a2e7d76353);
      arg1_mac8871a2e7d76353.feedingAnimation = arg0_mac8871a2e7d76353.getMouthAnim(arg2_mac8871a2e7d76353);
      arg1_mac8871a2e7d76353.animateTail = arg0_mac8871a2e7d76353.tailCounter > 0;
   }

   public AbstractHorseRenderer(EntityRendererProvider.Context arg0_ma16720871ebd6d71, M arg1_ma16720871ebd6d71, M arg2_ma16720871ebd6d71) {
      super(arg0_ma16720871ebd6d71, arg1_ma16720871ebd6d71, arg2_ma16720871ebd6d71, 0.75F);
   }
}
