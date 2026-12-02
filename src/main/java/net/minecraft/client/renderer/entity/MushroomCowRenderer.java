package net.minecraft.client.renderer.entity;

import com.google.common.collect.Maps;
import java.util.Map;
import net.minecraft.Util;
import net.minecraft.client.model.CowModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.layers.MushroomCowMushroomLayer;
import net.minecraft.client.renderer.entity.state.MushroomCowRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.MushroomCow;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class MushroomCowRenderer extends AgeableMobRenderer<MushroomCow, MushroomCowRenderState, CowModel> {
   private static final Map<MushroomCow.Variant, ResourceLocation> TEXTURES = Util.make(Maps.newHashMap(), arg0_m4c310544089de857 -> {
      arg0_m4c310544089de857.put(MushroomCow.Variant.BROWN, ResourceLocation.withDefaultNamespace("textures/entity/cow/brown_mooshroom.png"));
      arg0_m4c310544089de857.put(MushroomCow.Variant.RED, ResourceLocation.withDefaultNamespace("textures/entity/cow/red_mooshroom.png"));
   });

   public MushroomCowRenderer(EntityRendererProvider.Context arg0_mc9a9a7cea9c22b28) {
      super(
         arg0_mc9a9a7cea9c22b28,
         new CowModel(arg0_mc9a9a7cea9c22b28.bakeLayer(ModelLayers.MOOSHROOM)),
         new CowModel(arg0_mc9a9a7cea9c22b28.bakeLayer(ModelLayers.MOOSHROOM_BABY)),
         0.7F
      );
      this.addLayer(new MushroomCowMushroomLayer(this, arg0_mc9a9a7cea9c22b28.getBlockRenderDispatcher()));
   }

   public ResourceLocation getTextureLocation(MushroomCowRenderState arg0_m4b9b9b2d46db6027) {
      return TEXTURES.get(arg0_m4b9b9b2d46db6027.variant);
   }

   public MushroomCowRenderState createRenderState() {
      return new MushroomCowRenderState();
   }

   public void extractRenderState(MushroomCow arg0_m25eba2f37d744927, MushroomCowRenderState arg1_m25eba2f37d744927, float arg2_m25eba2f37d744927) {
      super.extractRenderState(arg0_m25eba2f37d744927, arg1_m25eba2f37d744927, arg2_m25eba2f37d744927);
      arg1_m25eba2f37d744927.variant = arg0_m25eba2f37d744927.getVariant();
   }
}
