package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.LlamaModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.layers.LlamaDecorLayer;
import net.minecraft.client.renderer.entity.state.LlamaRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.horse.Llama;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class LlamaRenderer extends AgeableMobRenderer<Llama, LlamaRenderState, LlamaModel> {
   private static final ResourceLocation CREAMY = ResourceLocation.withDefaultNamespace("textures/entity/llama/creamy.png");
   private static final ResourceLocation WHITE = ResourceLocation.withDefaultNamespace("textures/entity/llama/white.png");
   private static final ResourceLocation BROWN = ResourceLocation.withDefaultNamespace("textures/entity/llama/brown.png");
   private static final ResourceLocation GRAY = ResourceLocation.withDefaultNamespace("textures/entity/llama/gray.png");

   public LlamaRenderState createRenderState() {
      return new LlamaRenderState();
   }

   public void extractRenderState(Llama arg0_m6ac36bedbb980d36, LlamaRenderState arg1_m6ac36bedbb980d36, float arg2_m6ac36bedbb980d36) {
      super.extractRenderState(arg0_m6ac36bedbb980d36, arg1_m6ac36bedbb980d36, arg2_m6ac36bedbb980d36);
      arg1_m6ac36bedbb980d36.variant = arg0_m6ac36bedbb980d36.getVariant();
      arg1_m6ac36bedbb980d36.hasChest = !arg0_m6ac36bedbb980d36.isBaby() && arg0_m6ac36bedbb980d36.hasChest();
      arg1_m6ac36bedbb980d36.bodyItem = arg0_m6ac36bedbb980d36.getBodyArmorItem();
      arg1_m6ac36bedbb980d36.isTraderLlama = arg0_m6ac36bedbb980d36.isTraderLlama();
   }

   public ResourceLocation getTextureLocation(LlamaRenderState arg0_md37cf702f5b9fbc7) {
      return switch (arg0_md37cf702f5b9fbc7.variant) {
         case CREAMY -> CREAMY;
         case WHITE -> WHITE;
         case BROWN -> BROWN;
         case GRAY -> GRAY;
      };
   }

   public LlamaRenderer(
      EntityRendererProvider.Context arg0_m826350f164ce2e3e, ModelLayerLocation arg1_m826350f164ce2e3e, ModelLayerLocation arg2_m826350f164ce2e3e
   ) {
      super(
         arg0_m826350f164ce2e3e,
         new LlamaModel(arg0_m826350f164ce2e3e.bakeLayer(arg1_m826350f164ce2e3e)),
         new LlamaModel(arg0_m826350f164ce2e3e.bakeLayer(arg2_m826350f164ce2e3e)),
         0.7F
      );
      this.addLayer(new LlamaDecorLayer(this, arg0_m826350f164ce2e3e.getModelSet(), arg0_m826350f164ce2e3e.getEquipmentRenderer()));
   }
}
