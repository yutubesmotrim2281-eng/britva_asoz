package net.minecraft.client.renderer.entity;

import com.google.common.collect.Maps;
import java.util.Locale;
import java.util.Map;
import net.minecraft.Util;
import net.minecraft.client.model.AxolotlModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.state.AxolotlRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class AxolotlRenderer extends AgeableMobRenderer<Axolotl, AxolotlRenderState, AxolotlModel> {
   private static final Map<Axolotl.Variant, ResourceLocation> TEXTURE_BY_TYPE = Util.make(
      Maps.newHashMap(),
      arg0_m03ecf30ff9acb1ea -> {
         for (Axolotl.Variant local4_2_m03ecf30ff9acb1ea : Axolotl.Variant.values()) {
            arg0_m03ecf30ff9acb1ea.put(
               local4_2_m03ecf30ff9acb1ea,
               ResourceLocation.withDefaultNamespace(String.format(Locale.ROOT, "textures/entity/axolotl/axolotl_%s.png", local4_2_m03ecf30ff9acb1ea.getName()))
            );
         }
      }
   );

   public void extractRenderState(Axolotl arg0_m9c5ec441cf5a65a3, AxolotlRenderState arg1_m9c5ec441cf5a65a3, float arg2_m9c5ec441cf5a65a3) {
      super.extractRenderState(arg0_m9c5ec441cf5a65a3, arg1_m9c5ec441cf5a65a3, arg2_m9c5ec441cf5a65a3);
      arg1_m9c5ec441cf5a65a3.variant = arg0_m9c5ec441cf5a65a3.getVariant();
      arg1_m9c5ec441cf5a65a3.playingDeadFactor = arg0_m9c5ec441cf5a65a3.playingDeadAnimator.getFactor(arg2_m9c5ec441cf5a65a3);
      arg1_m9c5ec441cf5a65a3.inWaterFactor = arg0_m9c5ec441cf5a65a3.inWaterAnimator.getFactor(arg2_m9c5ec441cf5a65a3);
      arg1_m9c5ec441cf5a65a3.onGroundFactor = arg0_m9c5ec441cf5a65a3.onGroundAnimator.getFactor(arg2_m9c5ec441cf5a65a3);
      arg1_m9c5ec441cf5a65a3.movingFactor = arg0_m9c5ec441cf5a65a3.movingAnimator.getFactor(arg2_m9c5ec441cf5a65a3);
   }

   public ResourceLocation getTextureLocation(AxolotlRenderState arg0_m2b7ac058bca2b1bd) {
      return TEXTURE_BY_TYPE.get(arg0_m2b7ac058bca2b1bd.variant);
   }

   public AxolotlRenderer(EntityRendererProvider.Context arg0_mbff07ab05300e5de) {
      super(
         arg0_mbff07ab05300e5de,
         new AxolotlModel(arg0_mbff07ab05300e5de.bakeLayer(ModelLayers.AXOLOTL)),
         new AxolotlModel(arg0_mbff07ab05300e5de.bakeLayer(ModelLayers.AXOLOTL_BABY)),
         0.5F
      );
   }

   public AxolotlRenderState createRenderState() {
      return new AxolotlRenderState();
   }
}
