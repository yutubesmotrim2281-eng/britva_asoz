package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ZombieModel;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.state.ZombieRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public abstract class AbstractZombieRenderer<T extends Zombie, S extends ZombieRenderState, M extends ZombieModel<S>> extends HumanoidMobRenderer<T, S, M> {
   private static final ResourceLocation ZOMBIE_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/zombie/zombie.png");

   public ResourceLocation getTextureLocation(S arg0_mf4c08920c41c8fea) {
      return ZOMBIE_LOCATION;
   }

   public void extractRenderState(T arg0_m55aed911cbaa1ac3, S arg1_m55aed911cbaa1ac3, float arg2_m55aed911cbaa1ac3) {
      super.extractRenderState(arg0_m55aed911cbaa1ac3, arg1_m55aed911cbaa1ac3, arg2_m55aed911cbaa1ac3);
      arg1_m55aed911cbaa1ac3.isAggressive = arg0_m55aed911cbaa1ac3.isAggressive();
      arg1_m55aed911cbaa1ac3.isConverting = arg0_m55aed911cbaa1ac3.isUnderWaterConverting();
   }

   protected AbstractZombieRenderer(
      EntityRendererProvider.Context arg0_m0e889284c8ac111c,
      M arg1_m0e889284c8ac111c,
      M arg2_m0e889284c8ac111c,
      M arg3_m0e889284c8ac111c,
      M arg4_m0e889284c8ac111c,
      M arg5_m0e889284c8ac111c,
      M arg6_m0e889284c8ac111c
   ) {
      super(arg0_m0e889284c8ac111c, arg1_m0e889284c8ac111c, arg2_m0e889284c8ac111c, 0.5F);
      this.addLayer(
         new HumanoidArmorLayer<>(
            this, arg3_m0e889284c8ac111c, arg4_m0e889284c8ac111c, arg5_m0e889284c8ac111c, arg6_m0e889284c8ac111c, arg0_m0e889284c8ac111c.getEquipmentRenderer()
         )
      );
   }

   protected boolean isShaking(S arg0_mc85a7bcd19942772) {
      return super.isShaking(arg0_mc85a7bcd19942772) || arg0_mc85a7bcd19942772.isConverting;
   }
}
