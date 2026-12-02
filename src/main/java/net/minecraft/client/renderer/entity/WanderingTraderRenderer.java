package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.VillagerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.layers.CrossedArmsItemLayer;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.state.HoldingEntityRenderState;
import net.minecraft.client.renderer.entity.state.VillagerRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.npc.WanderingTrader;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class WanderingTraderRenderer extends MobRenderer<WanderingTrader, VillagerRenderState, VillagerModel> {
   private static final ResourceLocation VILLAGER_BASE_SKIN = ResourceLocation.withDefaultNamespace("textures/entity/wandering_trader.png");

   public void extractRenderState(WanderingTrader arg0_m66ce6f2e92bc7fcc, VillagerRenderState arg1_m66ce6f2e92bc7fcc, float arg2_m66ce6f2e92bc7fcc) {
      super.extractRenderState(arg0_m66ce6f2e92bc7fcc, arg1_m66ce6f2e92bc7fcc, arg2_m66ce6f2e92bc7fcc);
      HoldingEntityRenderState.extractHoldingEntityRenderState(arg0_m66ce6f2e92bc7fcc, arg1_m66ce6f2e92bc7fcc, this.itemModelResolver);
      arg1_m66ce6f2e92bc7fcc.isUnhappy = arg0_m66ce6f2e92bc7fcc.getUnhappyCounter() > 0;
   }

   public VillagerRenderState createRenderState() {
      return new VillagerRenderState();
   }

   public ResourceLocation getTextureLocation(VillagerRenderState arg0_med94dc7604a07f5f) {
      return VILLAGER_BASE_SKIN;
   }

   public WanderingTraderRenderer(EntityRendererProvider.Context arg0_m01dc7d98aa26e0ae) {
      super(arg0_m01dc7d98aa26e0ae, new VillagerModel(arg0_m01dc7d98aa26e0ae.bakeLayer(ModelLayers.WANDERING_TRADER)), 0.5F);
      this.addLayer(new CustomHeadLayer<>(this, arg0_m01dc7d98aa26e0ae.getModelSet()));
      this.addLayer(new CrossedArmsItemLayer<>(this));
   }
}
