package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.FoxModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.layers.FoxHeldItemLayer;
import net.minecraft.client.renderer.entity.state.FoxRenderState;
import net.minecraft.client.renderer.entity.state.HoldingEntityRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.Fox;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.mojang.math.Axis;

@OnlyIn(Dist.CLIENT)
public class FoxRenderer extends AgeableMobRenderer<Fox, FoxRenderState, FoxModel> {
   private static final ResourceLocation RED_FOX_TEXTURE = ResourceLocation.withDefaultNamespace("textures/entity/fox/fox.png");
   private static final ResourceLocation RED_FOX_SLEEP_TEXTURE = ResourceLocation.withDefaultNamespace("textures/entity/fox/fox_sleep.png");
   private static final ResourceLocation SNOW_FOX_TEXTURE = ResourceLocation.withDefaultNamespace("textures/entity/fox/snow_fox.png");
   private static final ResourceLocation SNOW_FOX_SLEEP_TEXTURE = ResourceLocation.withDefaultNamespace("textures/entity/fox/snow_fox_sleep.png");

   public void extractRenderState(Fox arg0_m442c32bb26f69e38, FoxRenderState arg1_m442c32bb26f69e38, float arg2_m442c32bb26f69e38) {
      super.extractRenderState(arg0_m442c32bb26f69e38, arg1_m442c32bb26f69e38, arg2_m442c32bb26f69e38);
      HoldingEntityRenderState.extractHoldingEntityRenderState(arg0_m442c32bb26f69e38, arg1_m442c32bb26f69e38, this.itemModelResolver);
      arg1_m442c32bb26f69e38.headRollAngle = arg0_m442c32bb26f69e38.getHeadRollAngle(arg2_m442c32bb26f69e38);
      arg1_m442c32bb26f69e38.isCrouching = arg0_m442c32bb26f69e38.isCrouching();
      arg1_m442c32bb26f69e38.crouchAmount = arg0_m442c32bb26f69e38.getCrouchAmount(arg2_m442c32bb26f69e38);
      arg1_m442c32bb26f69e38.isSleeping = arg0_m442c32bb26f69e38.isSleeping();
      arg1_m442c32bb26f69e38.isSitting = arg0_m442c32bb26f69e38.isSitting();
      arg1_m442c32bb26f69e38.isFaceplanted = arg0_m442c32bb26f69e38.isFaceplanted();
      arg1_m442c32bb26f69e38.isPouncing = arg0_m442c32bb26f69e38.isPouncing();
      arg1_m442c32bb26f69e38.variant = arg0_m442c32bb26f69e38.getVariant();
   }

   public FoxRenderer(EntityRendererProvider.Context arg0_mb0aa4e210dfed1f9) {
      super(
         arg0_mb0aa4e210dfed1f9,
         new FoxModel(arg0_mb0aa4e210dfed1f9.bakeLayer(ModelLayers.FOX)),
         new FoxModel(arg0_mb0aa4e210dfed1f9.bakeLayer(ModelLayers.FOX_BABY)),
         0.4F
      );
      this.addLayer(new FoxHeldItemLayer(this));
   }

   protected void setupRotations(
      FoxRenderState arg0_mb1acd24c79d5c112, PoseStack arg1_mb1acd24c79d5c112, float arg2_mb1acd24c79d5c112, float arg3_mb1acd24c79d5c112
   ) {
      super.setupRotations(arg0_mb1acd24c79d5c112, arg1_mb1acd24c79d5c112, arg2_mb1acd24c79d5c112, arg3_mb1acd24c79d5c112);
      if (arg0_mb1acd24c79d5c112.isPouncing || arg0_mb1acd24c79d5c112.isFaceplanted) {
         arg1_mb1acd24c79d5c112.mulPose(com.mojang.math.Axis.XP.rotationDegrees(-arg0_mb1acd24c79d5c112.xRot));
      }
   }

   public FoxRenderState createRenderState() {
      return new FoxRenderState();
   }

   public ResourceLocation getTextureLocation(FoxRenderState arg0_mb36313b469ccba65) {
      if (arg0_mb36313b469ccba65.variant == Fox.Variant.RED) {
         return arg0_mb36313b469ccba65.isSleeping ? RED_FOX_SLEEP_TEXTURE : RED_FOX_TEXTURE;
      } else {
         return arg0_mb36313b469ccba65.isSleeping ? SNOW_FOX_SLEEP_TEXTURE : SNOW_FOX_TEXTURE;
      }
   }
}
