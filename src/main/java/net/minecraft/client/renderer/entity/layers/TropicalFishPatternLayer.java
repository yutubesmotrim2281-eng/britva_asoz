package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.TropicalFishModelA;
import net.minecraft.client.model.TropicalFishModelB;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.TropicalFishRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.TropicalFish;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class TropicalFishPatternLayer extends RenderLayer<TropicalFishRenderState, EntityModel<TropicalFishRenderState>> {
   private static final ResourceLocation KOB_TEXTURE = ResourceLocation.withDefaultNamespace("textures/entity/fish/tropical_a_pattern_1.png");
   private static final ResourceLocation SUNSTREAK_TEXTURE = ResourceLocation.withDefaultNamespace("textures/entity/fish/tropical_a_pattern_2.png");
   private static final ResourceLocation SNOOPER_TEXTURE = ResourceLocation.withDefaultNamespace("textures/entity/fish/tropical_a_pattern_3.png");
   private static final ResourceLocation DASHER_TEXTURE = ResourceLocation.withDefaultNamespace("textures/entity/fish/tropical_a_pattern_4.png");
   private static final ResourceLocation BRINELY_TEXTURE = ResourceLocation.withDefaultNamespace("textures/entity/fish/tropical_a_pattern_5.png");
   private static final ResourceLocation SPOTTY_TEXTURE = ResourceLocation.withDefaultNamespace("textures/entity/fish/tropical_a_pattern_6.png");
   private static final ResourceLocation FLOPPER_TEXTURE = ResourceLocation.withDefaultNamespace("textures/entity/fish/tropical_b_pattern_1.png");
   private static final ResourceLocation STRIPEY_TEXTURE = ResourceLocation.withDefaultNamespace("textures/entity/fish/tropical_b_pattern_2.png");
   private static final ResourceLocation GLITTER_TEXTURE = ResourceLocation.withDefaultNamespace("textures/entity/fish/tropical_b_pattern_3.png");
   private static final ResourceLocation BLOCKFISH_TEXTURE = ResourceLocation.withDefaultNamespace("textures/entity/fish/tropical_b_pattern_4.png");
   private static final ResourceLocation BETTY_TEXTURE = ResourceLocation.withDefaultNamespace("textures/entity/fish/tropical_b_pattern_5.png");
   private static final ResourceLocation CLAYFISH_TEXTURE = ResourceLocation.withDefaultNamespace("textures/entity/fish/tropical_b_pattern_6.png");
   private final TropicalFishModelA modelA;
   private final TropicalFishModelB modelB;

   public void render(
      PoseStack arg0_m57f09da1ccbb7f55,
      MultiBufferSource arg1_m57f09da1ccbb7f55,
      int arg2_m57f09da1ccbb7f55,
      TropicalFishRenderState arg3_m57f09da1ccbb7f55,
      float arg4_m57f09da1ccbb7f55,
      float arg5_m57f09da1ccbb7f55
   ) {
      TropicalFish.Pattern local7_1_m57f09da1ccbb7f55 = arg3_m57f09da1ccbb7f55.variant;

      EntityModel<TropicalFishRenderState> local8_6_m57f09da1ccbb7f55 = switch (local7_1_m57f09da1ccbb7f55.base()) {
         case SMALL -> this.modelA;
         case LARGE -> this.modelB;
      };

      ResourceLocation local9_21_m57f09da1ccbb7f55 = switch (local7_1_m57f09da1ccbb7f55) {
         case KOB -> KOB_TEXTURE;
         case SUNSTREAK -> SUNSTREAK_TEXTURE;
         case SNOOPER -> SNOOPER_TEXTURE;
         case DASHER -> DASHER_TEXTURE;
         case BRINELY -> BRINELY_TEXTURE;
         case SPOTTY -> SPOTTY_TEXTURE;
         case FLOPPER -> FLOPPER_TEXTURE;
         case STRIPEY -> STRIPEY_TEXTURE;
         case GLITTER -> GLITTER_TEXTURE;
         case BLOCKFISH -> BLOCKFISH_TEXTURE;
         case BETTY -> BETTY_TEXTURE;
         case CLAYFISH -> CLAYFISH_TEXTURE;
      };
      coloredCutoutModelCopyLayerRender(
         local8_6_m57f09da1ccbb7f55,
         local9_21_m57f09da1ccbb7f55,
         arg0_m57f09da1ccbb7f55,
         arg1_m57f09da1ccbb7f55,
         arg2_m57f09da1ccbb7f55,
         arg3_m57f09da1ccbb7f55,
         arg3_m57f09da1ccbb7f55.patternColor
      );
   }

   public TropicalFishPatternLayer(
      RenderLayerParent<TropicalFishRenderState, EntityModel<TropicalFishRenderState>> arg0_m831b8d8aeb52edaf, EntityModelSet arg1_m831b8d8aeb52edaf
   ) {
      super(arg0_m831b8d8aeb52edaf);
      this.modelA = new TropicalFishModelA(arg1_m831b8d8aeb52edaf.bakeLayer(ModelLayers.TROPICAL_FISH_SMALL_PATTERN));
      this.modelB = new TropicalFishModelB(arg1_m831b8d8aeb52edaf.bakeLayer(ModelLayers.TROPICAL_FISH_LARGE_PATTERN));
   }
}
