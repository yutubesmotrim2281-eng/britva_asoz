package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.SalmonModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.state.SalmonRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.Salmon;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.mojang.math.Axis;

@OnlyIn(Dist.CLIENT)
public class SalmonRenderer extends MobRenderer<Salmon, SalmonRenderState, SalmonModel> {
   private static final ResourceLocation SALMON_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/fish/salmon.png");
   private final SalmonModel smallSalmonModel;
   private final SalmonModel mediumSalmonModel;
   private final SalmonModel largeSalmonModel;

   public void render(
      SalmonRenderState arg0_mc5d77b1ade05e255, PoseStack arg1_mc5d77b1ade05e255, MultiBufferSource arg2_mc5d77b1ade05e255, int arg3_mc5d77b1ade05e255
   ) {
      if (arg0_mc5d77b1ade05e255.variant == Salmon.Variant.SMALL) {
         this.model = this.smallSalmonModel;
      } else if (arg0_mc5d77b1ade05e255.variant == Salmon.Variant.LARGE) {
         this.model = this.largeSalmonModel;
      } else {
         this.model = this.mediumSalmonModel;
      }

      super.render(arg0_mc5d77b1ade05e255, arg1_mc5d77b1ade05e255, arg2_mc5d77b1ade05e255, arg3_mc5d77b1ade05e255);
   }

   public void extractRenderState(Salmon arg0_m68b68163ffaa5382, SalmonRenderState arg1_m68b68163ffaa5382, float arg2_m68b68163ffaa5382) {
      super.extractRenderState(arg0_m68b68163ffaa5382, arg1_m68b68163ffaa5382, arg2_m68b68163ffaa5382);
      arg1_m68b68163ffaa5382.variant = arg0_m68b68163ffaa5382.getVariant();
   }

   public SalmonRenderer(EntityRendererProvider.Context arg0_m892b6b16a6a7f6b2) {
      super(arg0_m892b6b16a6a7f6b2, new SalmonModel(arg0_m892b6b16a6a7f6b2.bakeLayer(ModelLayers.SALMON)), 0.4F);
      this.smallSalmonModel = new SalmonModel(arg0_m892b6b16a6a7f6b2.bakeLayer(ModelLayers.SALMON_SMALL));
      this.mediumSalmonModel = new SalmonModel(arg0_m892b6b16a6a7f6b2.bakeLayer(ModelLayers.SALMON));
      this.largeSalmonModel = new SalmonModel(arg0_m892b6b16a6a7f6b2.bakeLayer(ModelLayers.SALMON_LARGE));
   }

   public ResourceLocation getTextureLocation(SalmonRenderState arg0_m68568b8385ff75ef) {
      return SALMON_LOCATION;
   }

   public SalmonRenderState createRenderState() {
      return new SalmonRenderState();
   }

   protected void setupRotations(
      SalmonRenderState arg0_m2e701c9c93be4068, PoseStack arg1_m2e701c9c93be4068, float arg2_m2e701c9c93be4068, float arg3_m2e701c9c93be4068
   ) {
      super.setupRotations(arg0_m2e701c9c93be4068, arg1_m2e701c9c93be4068, arg2_m2e701c9c93be4068, arg3_m2e701c9c93be4068);
      float local5_1_m2e701c9c93be4068 = 1.0F;
      float local6_2_m2e701c9c93be4068 = 1.0F;
      if (!arg0_m2e701c9c93be4068.isInWater) {
         local5_1_m2e701c9c93be4068 = 1.3F;
         local6_2_m2e701c9c93be4068 = 1.7F;
      }

      float local7_4_m2e701c9c93be4068 = local5_1_m2e701c9c93be4068 * 4.3F * Mth.sin(local6_2_m2e701c9c93be4068 * 0.6F * arg0_m2e701c9c93be4068.ageInTicks);
      arg1_m2e701c9c93be4068.mulPose(com.mojang.math.Axis.YP.rotationDegrees(local7_4_m2e701c9c93be4068));
      if (!arg0_m2e701c9c93be4068.isInWater) {
         arg1_m2e701c9c93be4068.translate(0.2F, 0.1F, 0.0F);
         arg1_m2e701c9c93be4068.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(90.0F));
      }
   }
}
