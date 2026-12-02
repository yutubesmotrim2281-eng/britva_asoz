package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.IllagerModel;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.client.renderer.entity.state.IllagerRenderState;
import net.minecraft.world.entity.monster.AbstractIllager;
import net.minecraft.world.item.CrossbowItem;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public abstract class IllagerRenderer<T extends AbstractIllager, S extends IllagerRenderState> extends MobRenderer<T, S, IllagerModel<S>> {
   public void extractRenderState(T arg0_mcddd3b8118bfcc92, S arg1_mcddd3b8118bfcc92, float arg2_mcddd3b8118bfcc92) {
      super.extractRenderState(arg0_mcddd3b8118bfcc92, arg1_mcddd3b8118bfcc92, arg2_mcddd3b8118bfcc92);
      ArmedEntityRenderState.extractArmedEntityRenderState(arg0_mcddd3b8118bfcc92, arg1_mcddd3b8118bfcc92, this.itemModelResolver);
      arg1_mcddd3b8118bfcc92.isRiding = arg0_mcddd3b8118bfcc92.isPassenger();
      arg1_mcddd3b8118bfcc92.mainArm = arg0_mcddd3b8118bfcc92.getMainArm();
      arg1_mcddd3b8118bfcc92.armPose = arg0_mcddd3b8118bfcc92.getArmPose();
      arg1_mcddd3b8118bfcc92.maxCrossbowChargeDuration = arg1_mcddd3b8118bfcc92.armPose == AbstractIllager.IllagerArmPose.CROSSBOW_CHARGE
         ? CrossbowItem.getChargeDuration(arg0_mcddd3b8118bfcc92.getUseItem(), arg0_mcddd3b8118bfcc92)
         : 0;
      arg1_mcddd3b8118bfcc92.ticksUsingItem = arg0_mcddd3b8118bfcc92.getTicksUsingItem();
      arg1_mcddd3b8118bfcc92.attackAnim = arg0_mcddd3b8118bfcc92.getAttackAnim(arg2_mcddd3b8118bfcc92);
      arg1_mcddd3b8118bfcc92.isAggressive = arg0_mcddd3b8118bfcc92.isAggressive();
   }

   protected IllagerRenderer(EntityRendererProvider.Context arg0_md6328efaed5ef5b6, IllagerModel<S> arg1_md6328efaed5ef5b6, float arg2_md6328efaed5ef5b6) {
      super(arg0_md6328efaed5ef5b6, arg1_md6328efaed5ef5b6, arg2_md6328efaed5ef5b6);
      this.addLayer(new CustomHeadLayer<>(this, arg0_md6328efaed5ef5b6.getModelSet()));
   }
}
