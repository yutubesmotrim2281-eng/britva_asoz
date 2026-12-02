package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.LeashKnotModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.decoration.LeashFenceKnotEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class LeashKnotRenderer extends EntityRenderer<LeashFenceKnotEntity, EntityRenderState> {
   private static final ResourceLocation KNOT_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/lead_knot.png");
   private final LeashKnotModel model;

   @Override
   public EntityRenderState createRenderState() {
      return new EntityRenderState();
   }

   public LeashKnotRenderer(EntityRendererProvider.Context arg0_m95854fddec00ed54) {
      super(arg0_m95854fddec00ed54);
      this.model = new LeashKnotModel(arg0_m95854fddec00ed54.bakeLayer(ModelLayers.LEASH_KNOT));
   }

   @Override
   public void render(
      EntityRenderState arg0_mb896e6d4b0421cf1, PoseStack arg1_mb896e6d4b0421cf1, MultiBufferSource arg2_mb896e6d4b0421cf1, int arg3_mb896e6d4b0421cf1
   ) {
      arg1_mb896e6d4b0421cf1.pushPose();
      arg1_mb896e6d4b0421cf1.scale(-1.0F, -1.0F, 1.0F);
      this.model.setupAnim(arg0_mb896e6d4b0421cf1);
      VertexConsumer local5_1_mb896e6d4b0421cf1 = arg2_mb896e6d4b0421cf1.getBuffer(this.model.renderType(KNOT_LOCATION));
      this.model.renderToBuffer(arg1_mb896e6d4b0421cf1, local5_1_mb896e6d4b0421cf1, arg3_mb896e6d4b0421cf1, OverlayTexture.NO_OVERLAY);
      arg1_mb896e6d4b0421cf1.popPose();
      super.render(arg0_mb896e6d4b0421cf1, arg1_mb896e6d4b0421cf1, arg2_mb896e6d4b0421cf1, arg3_mb896e6d4b0421cf1);
   }
}
