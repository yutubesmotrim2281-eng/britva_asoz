package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.GoatModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.state.GoatRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.goat.Goat;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class GoatRenderer extends AgeableMobRenderer<Goat, GoatRenderState, GoatModel> {
   private static final ResourceLocation GOAT_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/goat/goat.png");

   public GoatRenderer(EntityRendererProvider.Context arg0_mdb9de385fde69221) {
      super(
         arg0_mdb9de385fde69221,
         new GoatModel(arg0_mdb9de385fde69221.bakeLayer(ModelLayers.GOAT)),
         new GoatModel(arg0_mdb9de385fde69221.bakeLayer(ModelLayers.GOAT_BABY)),
         0.7F
      );
   }

   public void extractRenderState(Goat arg0_m28bb01a5d981665a, GoatRenderState arg1_m28bb01a5d981665a, float arg2_m28bb01a5d981665a) {
      super.extractRenderState(arg0_m28bb01a5d981665a, arg1_m28bb01a5d981665a, arg2_m28bb01a5d981665a);
      arg1_m28bb01a5d981665a.hasLeftHorn = arg0_m28bb01a5d981665a.hasLeftHorn();
      arg1_m28bb01a5d981665a.hasRightHorn = arg0_m28bb01a5d981665a.hasRightHorn();
      arg1_m28bb01a5d981665a.rammingXHeadRot = arg0_m28bb01a5d981665a.getRammingXHeadRot();
   }

   public GoatRenderState createRenderState() {
      return new GoatRenderState();
   }

   public ResourceLocation getTextureLocation(GoatRenderState arg0_m2becfed8cb7e199c) {
      return GOAT_LOCATION;
   }
}
