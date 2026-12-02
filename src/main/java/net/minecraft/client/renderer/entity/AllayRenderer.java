package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.AllayModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.state.AllayRenderState;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.allay.Allay;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class AllayRenderer extends MobRenderer<Allay, AllayRenderState, AllayModel> {
   private static final ResourceLocation ALLAY_TEXTURE = ResourceLocation.withDefaultNamespace("textures/entity/allay/allay.png");

   public AllayRenderState createRenderState() {
      return new AllayRenderState();
   }

   protected int getBlockLightLevel(Allay arg0_mb31be64345d20f8e, BlockPos arg1_mb31be64345d20f8e) {
      return 15;
   }

   public ResourceLocation getTextureLocation(AllayRenderState arg0_m5dc764db43a4c88d) {
      return ALLAY_TEXTURE;
   }

   public AllayRenderer(EntityRendererProvider.Context arg0_m1c3ecc9f5f21a160) {
      super(arg0_m1c3ecc9f5f21a160, new AllayModel(arg0_m1c3ecc9f5f21a160.bakeLayer(ModelLayers.ALLAY)), 0.4F);
      this.addLayer(new ItemInHandLayer<>(this));
   }

   public void extractRenderState(Allay arg0_m241b4bf59f97004c, AllayRenderState arg1_m241b4bf59f97004c, float arg2_m241b4bf59f97004c) {
      super.extractRenderState(arg0_m241b4bf59f97004c, arg1_m241b4bf59f97004c, arg2_m241b4bf59f97004c);
      ArmedEntityRenderState.extractArmedEntityRenderState(arg0_m241b4bf59f97004c, arg1_m241b4bf59f97004c, this.itemModelResolver);
      arg1_m241b4bf59f97004c.isDancing = arg0_m241b4bf59f97004c.isDancing();
      arg1_m241b4bf59f97004c.isSpinning = arg0_m241b4bf59f97004c.isSpinning();
      arg1_m241b4bf59f97004c.spinningProgress = arg0_m241b4bf59f97004c.getSpinningProgress(arg2_m241b4bf59f97004c);
      arg1_m241b4bf59f97004c.holdingAnimationProgress = arg0_m241b4bf59f97004c.getHoldingItemAnimationProgress(arg2_m241b4bf59f97004c);
   }
}
