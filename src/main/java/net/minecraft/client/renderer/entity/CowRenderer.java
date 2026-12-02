package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.CowModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.Cow;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class CowRenderer extends AgeableMobRenderer<Cow, LivingEntityRenderState, CowModel> {
   private static final ResourceLocation COW_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/cow/cow.png");

   public LivingEntityRenderState createRenderState() {
      return new LivingEntityRenderState();
   }

   public CowRenderer(EntityRendererProvider.Context arg0_mbd22827601589d21) {
      super(
         arg0_mbd22827601589d21,
         new CowModel(arg0_mbd22827601589d21.bakeLayer(ModelLayers.COW)),
         new CowModel(arg0_mbd22827601589d21.bakeLayer(ModelLayers.COW_BABY)),
         0.7F
      );
   }

   public void extractRenderState(Cow arg0_m39fefe503d12a2c2, LivingEntityRenderState arg1_m39fefe503d12a2c2, float arg2_m39fefe503d12a2c2) {
      super.extractRenderState(arg0_m39fefe503d12a2c2, arg1_m39fefe503d12a2c2, arg2_m39fefe503d12a2c2);
   }

   @Override
   public ResourceLocation getTextureLocation(LivingEntityRenderState arg0_m41fb6f861c88583d) {
      return COW_LOCATION;
   }
}
