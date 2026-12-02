package net.minecraft.client.renderer.entity.layers;

import net.minecraft.client.model.CreeperModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.CreeperRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class CreeperPowerLayer extends EnergySwirlLayer<CreeperRenderState, CreeperModel> {
   private static final ResourceLocation POWER_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/creeper/creeper_armor.png");
   private final CreeperModel model;

   public CreeperPowerLayer(RenderLayerParent<CreeperRenderState, CreeperModel> arg0_m39afeb947431efaf, EntityModelSet arg1_m39afeb947431efaf) {
      super(arg0_m39afeb947431efaf);
      this.model = new CreeperModel(arg1_m39afeb947431efaf.bakeLayer(ModelLayers.CREEPER_ARMOR));
   }

   @Override
   protected ResourceLocation getTextureLocation() {
      return POWER_LOCATION;
   }

   @Override
   protected float xOffset(float arg0_m665a045e11a2beed) {
      return arg0_m665a045e11a2beed * 0.01F;
   }

   protected CreeperModel model() {
      return this.model;
   }

   protected boolean isPowered(CreeperRenderState arg0_m43482c7d11670dae) {
      return arg0_m43482c7d11670dae.isPowered;
   }
}
