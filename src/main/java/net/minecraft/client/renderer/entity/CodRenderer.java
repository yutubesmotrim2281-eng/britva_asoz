package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.CodModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.Cod;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.mojang.math.Axis;

@OnlyIn(Dist.CLIENT)
public class CodRenderer extends MobRenderer<Cod, LivingEntityRenderState, CodModel> {
   private static final ResourceLocation COD_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/fish/cod.png");

   public CodRenderer(EntityRendererProvider.Context arg0_m5df3ea8be64a8a2d) {
      super(arg0_m5df3ea8be64a8a2d, new CodModel(arg0_m5df3ea8be64a8a2d.bakeLayer(ModelLayers.COD)), 0.3F);
   }

   public LivingEntityRenderState createRenderState() {
      return new LivingEntityRenderState();
   }

   @Override
   public ResourceLocation getTextureLocation(LivingEntityRenderState arg0_m13024ff52459e181) {
      return COD_LOCATION;
   }

   @Override
   protected void setupRotations(
      LivingEntityRenderState arg0_m25b2b9d3ea769712, PoseStack arg1_m25b2b9d3ea769712, float arg2_m25b2b9d3ea769712, float arg3_m25b2b9d3ea769712
   ) {
      super.setupRotations(arg0_m25b2b9d3ea769712, arg1_m25b2b9d3ea769712, arg2_m25b2b9d3ea769712, arg3_m25b2b9d3ea769712);
      float local5_1_m25b2b9d3ea769712 = 4.3F * Mth.sin(0.6F * arg0_m25b2b9d3ea769712.ageInTicks);
      arg1_m25b2b9d3ea769712.mulPose(com.mojang.math.Axis.YP.rotationDegrees(local5_1_m25b2b9d3ea769712));
      if (!arg0_m25b2b9d3ea769712.isInWater) {
         arg1_m25b2b9d3ea769712.translate(0.1F, 0.1F, -0.1F);
         arg1_m25b2b9d3ea769712.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(90.0F));
      }
   }
}
