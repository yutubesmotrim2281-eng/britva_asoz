package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.BoatModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.state.BoatRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class BoatRenderer extends AbstractBoatRenderer {
   private final Model waterPatchModel;
   private final ResourceLocation texture;
   private final EntityModel<BoatRenderState> model;

   @Override
   protected EntityModel<BoatRenderState> model() {
      return this.model;
   }

   @Override
   protected void renderTypeAdditions(
      BoatRenderState arg0_m6eb3f458614b9d13, PoseStack arg1_m6eb3f458614b9d13, MultiBufferSource arg2_m6eb3f458614b9d13, int arg3_m6eb3f458614b9d13
   ) {
      if (!arg0_m6eb3f458614b9d13.isUnderWater) {
         this.waterPatchModel
            .renderToBuffer(
               arg1_m6eb3f458614b9d13,
               arg2_m6eb3f458614b9d13.getBuffer(this.waterPatchModel.renderType(this.texture)),
               arg3_m6eb3f458614b9d13,
               OverlayTexture.NO_OVERLAY
            );
      }
   }

   public BoatRenderer(EntityRendererProvider.Context arg0_m56b1a459892b223f, ModelLayerLocation arg1_m56b1a459892b223f) {
      super(arg0_m56b1a459892b223f);
      this.texture = arg1_m56b1a459892b223f.model().withPath(arg0_m50667bf0bc392cd8 -> "textures/entity/" + arg0_m50667bf0bc392cd8 + ".png");
      this.waterPatchModel = new Model.Simple(arg0_m56b1a459892b223f.bakeLayer(ModelLayers.BOAT_WATER_PATCH), arg0_m388dfc427415ae5f -> RenderType.waterMask());
      this.model = new BoatModel(arg0_m56b1a459892b223f.bakeLayer(arg1_m56b1a459892b223f));
   }

   @Override
   protected RenderType renderType() {
      return this.model.renderType(this.texture);
   }
}
