package net.minecraft.client.renderer.entity.layers;

import net.minecraft.client.model.WitherBossModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.WitherRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class WitherArmorLayer extends EnergySwirlLayer<WitherRenderState, WitherBossModel> {
   private static final ResourceLocation WITHER_ARMOR_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/wither/wither_armor.png");
   private final WitherBossModel model;

   public WitherArmorLayer(RenderLayerParent<WitherRenderState, WitherBossModel> arg0_m86495d2a59424d41, EntityModelSet arg1_m86495d2a59424d41) {
      super(arg0_m86495d2a59424d41);
      this.model = new WitherBossModel(arg1_m86495d2a59424d41.bakeLayer(ModelLayers.WITHER_ARMOR));
   }

   protected WitherBossModel model() {
      return this.model;
   }

   @Override
   protected float xOffset(float arg0_m5245dc4ce1142dd8) {
      return Mth.cos(arg0_m5245dc4ce1142dd8 * 0.02F) * 3.0F;
   }

   @Override
   protected ResourceLocation getTextureLocation() {
      return WITHER_ARMOR_LOCATION;
   }

   protected boolean isPowered(WitherRenderState arg0_m5d24b9c0a1ca20b7) {
      return arg0_m5d24b9c0a1ca20b7.isPowered;
   }
}
