package net.minecraft.client.renderer.entity;

import net.minecraft.ChatFormatting;
import net.minecraft.client.model.RabbitModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.state.RabbitRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.Rabbit;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class RabbitRenderer extends AgeableMobRenderer<Rabbit, RabbitRenderState, RabbitModel> {
   private static final ResourceLocation RABBIT_BROWN_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/rabbit/brown.png");
   private static final ResourceLocation RABBIT_WHITE_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/rabbit/white.png");
   private static final ResourceLocation RABBIT_BLACK_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/rabbit/black.png");
   private static final ResourceLocation RABBIT_GOLD_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/rabbit/gold.png");
   private static final ResourceLocation RABBIT_SALT_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/rabbit/salt.png");
   private static final ResourceLocation RABBIT_WHITE_SPLOTCHED_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/rabbit/white_splotched.png");
   private static final ResourceLocation RABBIT_TOAST_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/rabbit/toast.png");
   private static final ResourceLocation RABBIT_EVIL_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/rabbit/caerbannog.png");

   public void extractRenderState(Rabbit arg0_mdc56b265701cafc7, RabbitRenderState arg1_mdc56b265701cafc7, float arg2_mdc56b265701cafc7) {
      super.extractRenderState(arg0_mdc56b265701cafc7, arg1_mdc56b265701cafc7, arg2_mdc56b265701cafc7);
      arg1_mdc56b265701cafc7.jumpCompletion = arg0_mdc56b265701cafc7.getJumpCompletion(arg2_mdc56b265701cafc7);
      arg1_mdc56b265701cafc7.isToast = "Toast".equals(ChatFormatting.stripFormatting(arg0_mdc56b265701cafc7.getName().getString()));
      arg1_mdc56b265701cafc7.variant = arg0_mdc56b265701cafc7.getVariant();
   }

   public RabbitRenderState createRenderState() {
      return new RabbitRenderState();
   }

   public ResourceLocation getTextureLocation(RabbitRenderState arg0_ma4c3dc8e69ce329b) {
      if (arg0_ma4c3dc8e69ce329b.isToast) {
         return RABBIT_TOAST_LOCATION;
      }

      return switch (arg0_ma4c3dc8e69ce329b.variant) {
         case BROWN -> RABBIT_BROWN_LOCATION;
         case WHITE -> RABBIT_WHITE_LOCATION;
         case BLACK -> RABBIT_BLACK_LOCATION;
         case GOLD -> RABBIT_GOLD_LOCATION;
         case SALT -> RABBIT_SALT_LOCATION;
         case WHITE_SPLOTCHED -> RABBIT_WHITE_SPLOTCHED_LOCATION;
         case EVIL -> RABBIT_EVIL_LOCATION;
      };
   }

   public RabbitRenderer(EntityRendererProvider.Context arg0_mf7891e9d33180900) {
      super(
         arg0_mf7891e9d33180900,
         new RabbitModel(arg0_mf7891e9d33180900.bakeLayer(ModelLayers.RABBIT)),
         new RabbitModel(arg0_mf7891e9d33180900.bakeLayer(ModelLayers.RABBIT_BABY)),
         0.3F
      );
   }
}
