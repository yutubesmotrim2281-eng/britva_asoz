package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ParrotModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.state.ParrotRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.Parrot;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ParrotRenderer extends MobRenderer<Parrot, ParrotRenderState, ParrotModel> {
   private static final ResourceLocation RED_BLUE = ResourceLocation.withDefaultNamespace("textures/entity/parrot/parrot_red_blue.png");
   private static final ResourceLocation BLUE = ResourceLocation.withDefaultNamespace("textures/entity/parrot/parrot_blue.png");
   private static final ResourceLocation GREEN = ResourceLocation.withDefaultNamespace("textures/entity/parrot/parrot_green.png");
   private static final ResourceLocation YELLOW_BLUE = ResourceLocation.withDefaultNamespace("textures/entity/parrot/parrot_yellow_blue.png");
   private static final ResourceLocation GREY = ResourceLocation.withDefaultNamespace("textures/entity/parrot/parrot_grey.png");

   public ResourceLocation getTextureLocation(ParrotRenderState arg0_ma235f9d243dddf39) {
      return getVariantTexture(arg0_ma235f9d243dddf39.variant);
   }

   public ParrotRenderer(EntityRendererProvider.Context arg0_m94a7b18e2e940452) {
      super(arg0_m94a7b18e2e940452, new ParrotModel(arg0_m94a7b18e2e940452.bakeLayer(ModelLayers.PARROT)), 0.3F);
   }

   public ParrotRenderState createRenderState() {
      return new ParrotRenderState();
   }

   public void extractRenderState(Parrot arg0_mdd811cab918f9699, ParrotRenderState arg1_mdd811cab918f9699, float arg2_mdd811cab918f9699) {
      super.extractRenderState(arg0_mdd811cab918f9699, arg1_mdd811cab918f9699, arg2_mdd811cab918f9699);
      arg1_mdd811cab918f9699.variant = arg0_mdd811cab918f9699.getVariant();
      float local4_1_mdd811cab918f9699 = Mth.lerp(arg2_mdd811cab918f9699, arg0_mdd811cab918f9699.oFlap, arg0_mdd811cab918f9699.flap);
      float local5_2_mdd811cab918f9699 = Mth.lerp(arg2_mdd811cab918f9699, arg0_mdd811cab918f9699.oFlapSpeed, arg0_mdd811cab918f9699.flapSpeed);
      arg1_mdd811cab918f9699.flapAngle = (Mth.sin(local4_1_mdd811cab918f9699) + 1.0F) * local5_2_mdd811cab918f9699;
      arg1_mdd811cab918f9699.pose = ParrotModel.getPose(arg0_mdd811cab918f9699);
   }

   public static ResourceLocation getVariantTexture(Parrot.Variant arg0_m0ea8bc5321862993) {
      return switch (arg0_m0ea8bc5321862993) {
         case RED_BLUE -> RED_BLUE;
         case BLUE -> BLUE;
         case GREEN -> GREEN;
         case YELLOW_BLUE -> YELLOW_BLUE;
         case GRAY -> GREY;
      };
   }
}
