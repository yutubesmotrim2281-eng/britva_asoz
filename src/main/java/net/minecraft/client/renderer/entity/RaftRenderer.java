package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.RaftModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.state.BoatRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class RaftRenderer extends AbstractBoatRenderer {
   private final EntityModel<BoatRenderState> model;
   private final ResourceLocation texture;

   @Override
   protected EntityModel<BoatRenderState> model() {
      return this.model;
   }

   public RaftRenderer(EntityRendererProvider.Context var1, ModelLayerLocation var2) {
      super(var1);
      this.texture = var2.model().withPath(var0 -> "textures/entity/" + var0 + ".png");
      this.model = new RaftModel(var1.bakeLayer(var2));
   }

   @Override
   protected RenderType renderType() {
      return this.model.renderType(this.texture);
   }
}
