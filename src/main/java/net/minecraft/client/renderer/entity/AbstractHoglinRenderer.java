package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.HoglinModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.state.HoglinRenderState;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.hoglin.HoglinBase;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public abstract class AbstractHoglinRenderer<T extends Mob & HoglinBase> extends AgeableMobRenderer<T, HoglinRenderState, HoglinModel> {
   public HoglinRenderState createRenderState() {
      return new HoglinRenderState();
   }

   public AbstractHoglinRenderer(
      EntityRendererProvider.Context arg0_mfe07e48e9d90c454,
      ModelLayerLocation arg1_mfe07e48e9d90c454,
      ModelLayerLocation arg2_mfe07e48e9d90c454,
      float arg3_mfe07e48e9d90c454
   ) {
      super(
         arg0_mfe07e48e9d90c454,
         new HoglinModel(arg0_mfe07e48e9d90c454.bakeLayer(arg1_mfe07e48e9d90c454)),
         new HoglinModel(arg0_mfe07e48e9d90c454.bakeLayer(arg2_mfe07e48e9d90c454)),
         arg3_mfe07e48e9d90c454
      );
   }

   public void extractRenderState(T arg0_m727053984e49f4f0, HoglinRenderState arg1_m727053984e49f4f0, float arg2_m727053984e49f4f0) {
      super.extractRenderState(arg0_m727053984e49f4f0, arg1_m727053984e49f4f0, arg2_m727053984e49f4f0);
      arg1_m727053984e49f4f0.attackAnimationRemainingTicks = arg0_m727053984e49f4f0.getAttackAnimationRemainingTicks();
   }
}
