package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.IllagerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.state.IllagerRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Vindicator;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class VindicatorRenderer extends IllagerRenderer<Vindicator, IllagerRenderState> {
   private static final ResourceLocation VINDICATOR = ResourceLocation.withDefaultNamespace("textures/entity/illager/vindicator.png");

   public IllagerRenderState createRenderState() {
      return new IllagerRenderState();
   }

   public ResourceLocation getTextureLocation(IllagerRenderState var1) {
      return VINDICATOR;
   }

   public VindicatorRenderer(EntityRendererProvider.Context var1) {
      super(var1, new IllagerModel<>(var1.bakeLayer(ModelLayers.VINDICATOR)), 0.5F);
      this.addLayer(
         new ItemInHandLayer<IllagerRenderState, IllagerModel<IllagerRenderState>>(this) {
            public void render(
               PoseStack arg0_m4345501c8ce6f138,
               MultiBufferSource arg1_m4345501c8ce6f138,
               int arg2_m4345501c8ce6f138,
               IllagerRenderState arg3_m4345501c8ce6f138,
               float arg4_m4345501c8ce6f138,
               float arg5_m4345501c8ce6f138
            ) {
               if (arg3_m4345501c8ce6f138.isAggressive) {
                  super.render(
                     arg0_m4345501c8ce6f138,
                     arg1_m4345501c8ce6f138,
                     arg2_m4345501c8ce6f138,
                     arg3_m4345501c8ce6f138,
                     arg4_m4345501c8ce6f138,
                     arg5_m4345501c8ce6f138
                  );
               }
            }
         }
      );
   }
}
