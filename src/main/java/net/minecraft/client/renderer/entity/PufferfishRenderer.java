package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.PufferfishBigModel;
import net.minecraft.client.model.PufferfishMidModel;
import net.minecraft.client.model.PufferfishSmallModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.PufferfishRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.Pufferfish;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class PufferfishRenderer extends MobRenderer<Pufferfish, PufferfishRenderState, EntityModel<EntityRenderState>> {
   private static final ResourceLocation PUFFER_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/fish/pufferfish.png");
   private final EntityModel<EntityRenderState> small;
   private final EntityModel<EntityRenderState> mid;
   private final EntityModel<EntityRenderState> big = this.getModel();

   public void render(
      PufferfishRenderState arg0_me9cf4fca31d0370b, PoseStack arg1_me9cf4fca31d0370b, MultiBufferSource arg2_me9cf4fca31d0370b, int arg3_me9cf4fca31d0370b
   ) {
      this.model = switch (arg0_me9cf4fca31d0370b.puffState) {
         case 0 -> this.small;
         case 1 -> this.mid;
         default -> this.big;
      };
      super.render(arg0_me9cf4fca31d0370b, arg1_me9cf4fca31d0370b, arg2_me9cf4fca31d0370b, arg3_me9cf4fca31d0370b);
   }

   public ResourceLocation getTextureLocation(PufferfishRenderState arg0_m6f99a642a1b1703f) {
      return PUFFER_LOCATION;
   }

   public PufferfishRenderer(EntityRendererProvider.Context arg0_ma72930dea71670ea) {
      super(arg0_ma72930dea71670ea, new PufferfishBigModel(arg0_ma72930dea71670ea.bakeLayer(ModelLayers.PUFFERFISH_BIG)), 0.2F);
      this.mid = new PufferfishMidModel(arg0_ma72930dea71670ea.bakeLayer(ModelLayers.PUFFERFISH_MEDIUM));
      this.small = new PufferfishSmallModel(arg0_ma72930dea71670ea.bakeLayer(ModelLayers.PUFFERFISH_SMALL));
   }

   public PufferfishRenderState createRenderState() {
      return new PufferfishRenderState();
   }

   protected void setupRotations(
      PufferfishRenderState arg0_mb7a21b5e202903a5, PoseStack arg1_mb7a21b5e202903a5, float arg2_mb7a21b5e202903a5, float arg3_mb7a21b5e202903a5
   ) {
      arg1_mb7a21b5e202903a5.translate(0.0F, Mth.cos(arg0_mb7a21b5e202903a5.ageInTicks * 0.05F) * 0.08F, 0.0F);
      super.setupRotations(arg0_mb7a21b5e202903a5, arg1_mb7a21b5e202903a5, arg2_mb7a21b5e202903a5, arg3_mb7a21b5e202903a5);
   }

   protected float getShadowRadius(PufferfishRenderState arg0_madb822dd7ea33fad) {
      return 0.1F + 0.1F * arg0_madb822dd7ea33fad.puffState;
   }

   public void extractRenderState(Pufferfish arg0_mc64c402eac46677a, PufferfishRenderState arg1_mc64c402eac46677a, float arg2_mc64c402eac46677a) {
      super.extractRenderState(arg0_mc64c402eac46677a, arg1_mc64c402eac46677a, arg2_mc64c402eac46677a);
      arg1_mc64c402eac46677a.puffState = arg0_mc64c402eac46677a.getPuffState();
   }
}
