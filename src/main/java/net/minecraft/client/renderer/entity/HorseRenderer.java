package net.minecraft.client.renderer.entity;

import com.google.common.collect.Maps;
import java.util.Map;
import net.minecraft.Util;
import net.minecraft.client.model.HorseModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.layers.HorseArmorLayer;
import net.minecraft.client.renderer.entity.layers.HorseMarkingLayer;
import net.minecraft.client.renderer.entity.state.HorseRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.entity.animal.horse.Variant;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public final class HorseRenderer extends AbstractHorseRenderer<Horse, HorseRenderState, HorseModel> {
   private static final Map<Variant, ResourceLocation> LOCATION_BY_VARIANT = Util.make(Maps.newEnumMap(Variant.class), arg0_mfc67584756eba559 -> {
      arg0_mfc67584756eba559.put(Variant.WHITE, ResourceLocation.withDefaultNamespace("textures/entity/horse/horse_white.png"));
      arg0_mfc67584756eba559.put(Variant.CREAMY, ResourceLocation.withDefaultNamespace("textures/entity/horse/horse_creamy.png"));
      arg0_mfc67584756eba559.put(Variant.CHESTNUT, ResourceLocation.withDefaultNamespace("textures/entity/horse/horse_chestnut.png"));
      arg0_mfc67584756eba559.put(Variant.BROWN, ResourceLocation.withDefaultNamespace("textures/entity/horse/horse_brown.png"));
      arg0_mfc67584756eba559.put(Variant.BLACK, ResourceLocation.withDefaultNamespace("textures/entity/horse/horse_black.png"));
      arg0_mfc67584756eba559.put(Variant.GRAY, ResourceLocation.withDefaultNamespace("textures/entity/horse/horse_gray.png"));
      arg0_mfc67584756eba559.put(Variant.DARK_BROWN, ResourceLocation.withDefaultNamespace("textures/entity/horse/horse_darkbrown.png"));
   });

   public HorseRenderer(EntityRendererProvider.Context arg0_mfd5636e67c282405) {
      super(
         arg0_mfd5636e67c282405,
         new HorseModel(arg0_mfd5636e67c282405.bakeLayer(ModelLayers.HORSE)),
         new HorseModel(arg0_mfd5636e67c282405.bakeLayer(ModelLayers.HORSE_BABY))
      );
      this.addLayer(new HorseMarkingLayer(this));
      this.addLayer(new HorseArmorLayer(this, arg0_mfd5636e67c282405.getModelSet(), arg0_mfd5636e67c282405.getEquipmentRenderer()));
   }

   public ResourceLocation getTextureLocation(HorseRenderState arg0_ma9bef99a803ebd62) {
      return LOCATION_BY_VARIANT.get(arg0_ma9bef99a803ebd62.variant);
   }

   public HorseRenderState createRenderState() {
      return new HorseRenderState();
   }

   public void extractRenderState(Horse arg0_m09017d6dc6270f82, HorseRenderState arg1_m09017d6dc6270f82, float arg2_m09017d6dc6270f82) {
      super.extractRenderState(arg0_m09017d6dc6270f82, arg1_m09017d6dc6270f82, arg2_m09017d6dc6270f82);
      arg1_m09017d6dc6270f82.variant = arg0_m09017d6dc6270f82.getVariant();
      arg1_m09017d6dc6270f82.markings = arg0_m09017d6dc6270f82.getMarkings();
      arg1_m09017d6dc6270f82.bodyArmorItem = arg0_m09017d6dc6270f82.getBodyArmorItem().copy();
   }
}
