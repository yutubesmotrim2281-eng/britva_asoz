package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public abstract class MobRenderer<T extends Mob, S extends LivingEntityRenderState, M extends EntityModel<? super S>> extends LivingEntityRenderer<T, S, M> {
   protected boolean shouldShowName(T arg0_mc2f7c6381d7526fc, double arg1_mc2f7c6381d7526fc) {
      return super.shouldShowName(arg0_mc2f7c6381d7526fc, arg1_mc2f7c6381d7526fc)
         && (
            arg0_mc2f7c6381d7526fc.shouldShowName()
               || arg0_mc2f7c6381d7526fc.hasCustomName() && arg0_mc2f7c6381d7526fc == this.entityRenderDispatcher.crosshairPickEntity
         );
   }

   public MobRenderer(EntityRendererProvider.Context arg0_m6e2d01aecb012a6e, M arg1_m6e2d01aecb012a6e, float arg2_m6e2d01aecb012a6e) {
      super(arg0_m6e2d01aecb012a6e, arg1_m6e2d01aecb012a6e, arg2_m6e2d01aecb012a6e);
   }

   @Override
   protected float getShadowRadius(S arg0_m59f261ef1d96620e) {
      return super.getShadowRadius(arg0_m59f261ef1d96620e) * arg0_m59f261ef1d96620e.ageScale;
   }
}
