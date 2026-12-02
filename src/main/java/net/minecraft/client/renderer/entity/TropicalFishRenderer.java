package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.TropicalFishModelA;
import net.minecraft.client.model.TropicalFishModelB;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.TropicalFishPatternLayer;
import net.minecraft.client.renderer.entity.state.TropicalFishRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.TropicalFish;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.mojang.math.Axis;

@OnlyIn(Dist.CLIENT)
public class TropicalFishRenderer extends MobRenderer<TropicalFish, TropicalFishRenderState, EntityModel<TropicalFishRenderState>> {
   private final EntityModel<TropicalFishRenderState> modelA = this.getModel();
   private final EntityModel<TropicalFishRenderState> modelB;
   private static final ResourceLocation MODEL_A_TEXTURE = ResourceLocation.withDefaultNamespace("textures/entity/fish/tropical_a.png");
   private static final ResourceLocation MODEL_B_TEXTURE = ResourceLocation.withDefaultNamespace("textures/entity/fish/tropical_b.png");

   public void extractRenderState(TropicalFish arg0_m3b8817c442842b4b, TropicalFishRenderState arg1_m3b8817c442842b4b, float arg2_m3b8817c442842b4b) {
      super.extractRenderState(arg0_m3b8817c442842b4b, arg1_m3b8817c442842b4b, arg2_m3b8817c442842b4b);
      arg1_m3b8817c442842b4b.variant = arg0_m3b8817c442842b4b.getVariant();
      arg1_m3b8817c442842b4b.baseColor = arg0_m3b8817c442842b4b.getBaseColor().getTextureDiffuseColor();
      arg1_m3b8817c442842b4b.patternColor = arg0_m3b8817c442842b4b.getPatternColor().getTextureDiffuseColor();
   }

   public void render(
      TropicalFishRenderState arg0_m6c4cf0e51ee5f589, PoseStack arg1_m6c4cf0e51ee5f589, MultiBufferSource arg2_m6c4cf0e51ee5f589, int arg3_m6c4cf0e51ee5f589
   ) {
      this.model = switch (arg0_m6c4cf0e51ee5f589.variant.base()) {
         case SMALL -> this.modelA;
         case LARGE -> this.modelB;
      };
      super.render(arg0_m6c4cf0e51ee5f589, arg1_m6c4cf0e51ee5f589, arg2_m6c4cf0e51ee5f589, arg3_m6c4cf0e51ee5f589);
   }

   public TropicalFishRenderState createRenderState() {
      return new TropicalFishRenderState();
   }

   public ResourceLocation getTextureLocation(TropicalFishRenderState arg0_m320523a61cdaa17f) {
      return switch (arg0_m320523a61cdaa17f.variant.base()) {
         case SMALL -> MODEL_A_TEXTURE;
         case LARGE -> MODEL_B_TEXTURE;
      };
   }

   protected void setupRotations(
      TropicalFishRenderState arg0_mfd447855d7597698, PoseStack arg1_mfd447855d7597698, float arg2_mfd447855d7597698, float arg3_mfd447855d7597698
   ) {
      super.setupRotations(arg0_mfd447855d7597698, arg1_mfd447855d7597698, arg2_mfd447855d7597698, arg3_mfd447855d7597698);
      float local5_1_mfd447855d7597698 = 4.3F * Mth.sin(0.6F * arg0_mfd447855d7597698.ageInTicks);
      arg1_mfd447855d7597698.mulPose(com.mojang.math.Axis.YP.rotationDegrees(local5_1_mfd447855d7597698));
      if (!arg0_mfd447855d7597698.isInWater) {
         arg1_mfd447855d7597698.translate(0.2F, 0.1F, 0.0F);
         arg1_mfd447855d7597698.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(90.0F));
      }
   }

   public TropicalFishRenderer(EntityRendererProvider.Context arg0_m0e3d73560ecc874d) {
      super(arg0_m0e3d73560ecc874d, new TropicalFishModelA(arg0_m0e3d73560ecc874d.bakeLayer(ModelLayers.TROPICAL_FISH_SMALL)), 0.15F);
      this.modelB = new TropicalFishModelB(arg0_m0e3d73560ecc874d.bakeLayer(ModelLayers.TROPICAL_FISH_LARGE));
      this.addLayer(new TropicalFishPatternLayer(this, arg0_m0e3d73560ecc874d.getModelSet()));
   }

   protected int getModelTint(TropicalFishRenderState arg0_m8c746b1bf525bac3) {
      return arg0_m8c746b1bf525bac3.baseColor;
   }
}
