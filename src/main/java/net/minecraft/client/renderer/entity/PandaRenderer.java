package net.minecraft.client.renderer.entity;

import com.google.common.collect.Maps;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Map;
import net.minecraft.Util;
import net.minecraft.client.model.PandaModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.layers.PandaHoldsItemLayer;
import net.minecraft.client.renderer.entity.state.HoldingEntityRenderState;
import net.minecraft.client.renderer.entity.state.PandaRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.Panda;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.mojang.math.Axis;

@OnlyIn(Dist.CLIENT)
public class PandaRenderer extends AgeableMobRenderer<Panda, PandaRenderState, PandaModel> {
   private static final Map<Panda.Gene, ResourceLocation> TEXTURES = Util.make(Maps.newEnumMap(Panda.Gene.class), arg0_m710472e8ed4a3c70 -> {
      arg0_m710472e8ed4a3c70.put(Panda.Gene.NORMAL, ResourceLocation.withDefaultNamespace("textures/entity/panda/panda.png"));
      arg0_m710472e8ed4a3c70.put(Panda.Gene.LAZY, ResourceLocation.withDefaultNamespace("textures/entity/panda/lazy_panda.png"));
      arg0_m710472e8ed4a3c70.put(Panda.Gene.WORRIED, ResourceLocation.withDefaultNamespace("textures/entity/panda/worried_panda.png"));
      arg0_m710472e8ed4a3c70.put(Panda.Gene.PLAYFUL, ResourceLocation.withDefaultNamespace("textures/entity/panda/playful_panda.png"));
      arg0_m710472e8ed4a3c70.put(Panda.Gene.BROWN, ResourceLocation.withDefaultNamespace("textures/entity/panda/brown_panda.png"));
      arg0_m710472e8ed4a3c70.put(Panda.Gene.WEAK, ResourceLocation.withDefaultNamespace("textures/entity/panda/weak_panda.png"));
      arg0_m710472e8ed4a3c70.put(Panda.Gene.AGGRESSIVE, ResourceLocation.withDefaultNamespace("textures/entity/panda/aggressive_panda.png"));
   });

   public PandaRenderState createRenderState() {
      return new PandaRenderState();
   }

   public void extractRenderState(Panda arg0_m1519f0bf7b483666, PandaRenderState arg1_m1519f0bf7b483666, float arg2_m1519f0bf7b483666) {
      super.extractRenderState(arg0_m1519f0bf7b483666, arg1_m1519f0bf7b483666, arg2_m1519f0bf7b483666);
      HoldingEntityRenderState.extractHoldingEntityRenderState(arg0_m1519f0bf7b483666, arg1_m1519f0bf7b483666, this.itemModelResolver);
      arg1_m1519f0bf7b483666.variant = arg0_m1519f0bf7b483666.getVariant();
      arg1_m1519f0bf7b483666.isUnhappy = arg0_m1519f0bf7b483666.getUnhappyCounter() > 0;
      arg1_m1519f0bf7b483666.isSneezing = arg0_m1519f0bf7b483666.isSneezing();
      arg1_m1519f0bf7b483666.sneezeTime = arg0_m1519f0bf7b483666.getSneezeCounter();
      arg1_m1519f0bf7b483666.isEating = arg0_m1519f0bf7b483666.isEating();
      arg1_m1519f0bf7b483666.isScared = arg0_m1519f0bf7b483666.isScared();
      arg1_m1519f0bf7b483666.isSitting = arg0_m1519f0bf7b483666.isSitting();
      arg1_m1519f0bf7b483666.sitAmount = arg0_m1519f0bf7b483666.getSitAmount(arg2_m1519f0bf7b483666);
      arg1_m1519f0bf7b483666.lieOnBackAmount = arg0_m1519f0bf7b483666.getLieOnBackAmount(arg2_m1519f0bf7b483666);
      arg1_m1519f0bf7b483666.rollAmount = arg0_m1519f0bf7b483666.isBaby() ? 0.0F : arg0_m1519f0bf7b483666.getRollAmount(arg2_m1519f0bf7b483666);
      arg1_m1519f0bf7b483666.rollTime = arg0_m1519f0bf7b483666.rollCounter > 0 ? arg0_m1519f0bf7b483666.rollCounter + arg2_m1519f0bf7b483666 : 0.0F;
   }

   public ResourceLocation getTextureLocation(PandaRenderState arg0_md5622c2f2223b659) {
      return TEXTURES.getOrDefault(arg0_md5622c2f2223b659.variant, TEXTURES.get(Panda.Gene.NORMAL));
   }

   private float getAngle(
      float arg0_m7be8fea921c65a57, float arg1_m7be8fea921c65a57, int arg2_m7be8fea921c65a57, float arg3_m7be8fea921c65a57, float arg4_m7be8fea921c65a57
   ) {
      return arg2_m7be8fea921c65a57 < arg4_m7be8fea921c65a57
         ? Mth.lerp(arg3_m7be8fea921c65a57, arg0_m7be8fea921c65a57, arg1_m7be8fea921c65a57)
         : arg0_m7be8fea921c65a57;
   }

   public PandaRenderer(EntityRendererProvider.Context arg0_m7edc4a794ab7e77a) {
      super(
         arg0_m7edc4a794ab7e77a,
         new PandaModel(arg0_m7edc4a794ab7e77a.bakeLayer(ModelLayers.PANDA)),
         new PandaModel(arg0_m7edc4a794ab7e77a.bakeLayer(ModelLayers.PANDA_BABY)),
         0.9F
      );
      this.addLayer(new PandaHoldsItemLayer(this));
   }

   protected void setupRotations(
      PandaRenderState arg0_m778ece8ceb20a9d4, PoseStack arg1_m778ece8ceb20a9d4, float arg2_m778ece8ceb20a9d4, float arg3_m778ece8ceb20a9d4
   ) {
      super.setupRotations(arg0_m778ece8ceb20a9d4, arg1_m778ece8ceb20a9d4, arg2_m778ece8ceb20a9d4, arg3_m778ece8ceb20a9d4);
      if (arg0_m778ece8ceb20a9d4.rollTime > 0.0F) {
         float local5_1_m778ece8ceb20a9d4 = Mth.frac(arg0_m778ece8ceb20a9d4.rollTime);
         int local6_2_m778ece8ceb20a9d4 = Mth.floor(arg0_m778ece8ceb20a9d4.rollTime);
         int local7_3_m778ece8ceb20a9d4 = local6_2_m778ece8ceb20a9d4 + 1;
         float local8_4_m778ece8ceb20a9d4 = 7.0F;
         float local9_7_m778ece8ceb20a9d4 = arg0_m778ece8ceb20a9d4.isBaby ? 0.3F : 0.8F;
         if (local6_2_m778ece8ceb20a9d4 < 8.0F) {
            float local10_8_m778ece8ceb20a9d4 = 90.0F * local6_2_m778ece8ceb20a9d4 / 7.0F;
            float local11_9_m778ece8ceb20a9d4 = 90.0F * local7_3_m778ece8ceb20a9d4 / 7.0F;
            float local12_10_m778ece8ceb20a9d4 = this.getAngle(
               local10_8_m778ece8ceb20a9d4, local11_9_m778ece8ceb20a9d4, local7_3_m778ece8ceb20a9d4, local5_1_m778ece8ceb20a9d4, 8.0F
            );
            arg1_m778ece8ceb20a9d4.translate(0.0F, (local9_7_m778ece8ceb20a9d4 + 0.2F) * (local12_10_m778ece8ceb20a9d4 / 90.0F), 0.0F);
            arg1_m778ece8ceb20a9d4.mulPose(com.mojang.math.Axis.XP.rotationDegrees(-local12_10_m778ece8ceb20a9d4));
         } else if (local6_2_m778ece8ceb20a9d4 < 16.0F) {
            float local10_13_m778ece8ceb20a9d4 = (local6_2_m778ece8ceb20a9d4 - 8.0F) / 7.0F;
            float local11_14_m778ece8ceb20a9d4 = 90.0F + 90.0F * local10_13_m778ece8ceb20a9d4;
            float local12_15_m778ece8ceb20a9d4 = 90.0F + 90.0F * (local7_3_m778ece8ceb20a9d4 - 8.0F) / 7.0F;
            float local13_16_m778ece8ceb20a9d4 = this.getAngle(
               local11_14_m778ece8ceb20a9d4, local12_15_m778ece8ceb20a9d4, local7_3_m778ece8ceb20a9d4, local5_1_m778ece8ceb20a9d4, 16.0F
            );
            arg1_m778ece8ceb20a9d4.translate(
               0.0F, local9_7_m778ece8ceb20a9d4 + 0.2F + (local9_7_m778ece8ceb20a9d4 - 0.2F) * (local13_16_m778ece8ceb20a9d4 - 90.0F) / 90.0F, 0.0F
            );
            arg1_m778ece8ceb20a9d4.mulPose(com.mojang.math.Axis.XP.rotationDegrees(-local13_16_m778ece8ceb20a9d4));
         } else if (local6_2_m778ece8ceb20a9d4 < 24.0F) {
            float local10_19_m778ece8ceb20a9d4 = (local6_2_m778ece8ceb20a9d4 - 16.0F) / 7.0F;
            float local11_20_m778ece8ceb20a9d4 = 180.0F + 90.0F * local10_19_m778ece8ceb20a9d4;
            float local12_21_m778ece8ceb20a9d4 = 180.0F + 90.0F * (local7_3_m778ece8ceb20a9d4 - 16.0F) / 7.0F;
            float local13_22_m778ece8ceb20a9d4 = this.getAngle(
               local11_20_m778ece8ceb20a9d4, local12_21_m778ece8ceb20a9d4, local7_3_m778ece8ceb20a9d4, local5_1_m778ece8ceb20a9d4, 24.0F
            );
            arg1_m778ece8ceb20a9d4.translate(
               0.0F, local9_7_m778ece8ceb20a9d4 + local9_7_m778ece8ceb20a9d4 * (270.0F - local13_22_m778ece8ceb20a9d4) / 90.0F, 0.0F
            );
            arg1_m778ece8ceb20a9d4.mulPose(com.mojang.math.Axis.XP.rotationDegrees(-local13_22_m778ece8ceb20a9d4));
         } else if (local6_2_m778ece8ceb20a9d4 < 32) {
            float local10_25_m778ece8ceb20a9d4 = (local6_2_m778ece8ceb20a9d4 - 24.0F) / 7.0F;
            float local11_26_m778ece8ceb20a9d4 = 270.0F + 90.0F * local10_25_m778ece8ceb20a9d4;
            float local12_27_m778ece8ceb20a9d4 = 270.0F + 90.0F * (local7_3_m778ece8ceb20a9d4 - 24.0F) / 7.0F;
            float local13_28_m778ece8ceb20a9d4 = this.getAngle(
               local11_26_m778ece8ceb20a9d4, local12_27_m778ece8ceb20a9d4, local7_3_m778ece8ceb20a9d4, local5_1_m778ece8ceb20a9d4, 32.0F
            );
            arg1_m778ece8ceb20a9d4.translate(0.0F, local9_7_m778ece8ceb20a9d4 * ((360.0F - local13_28_m778ece8ceb20a9d4) / 90.0F), 0.0F);
            arg1_m778ece8ceb20a9d4.mulPose(com.mojang.math.Axis.XP.rotationDegrees(-local13_28_m778ece8ceb20a9d4));
         }
      }

      float local5_30_m778ece8ceb20a9d4 = arg0_m778ece8ceb20a9d4.sitAmount;
      if (local5_30_m778ece8ceb20a9d4 > 0.0F) {
         arg1_m778ece8ceb20a9d4.translate(0.0F, 0.8F * local5_30_m778ece8ceb20a9d4, 0.0F);
         arg1_m778ece8ceb20a9d4.mulPose(
            com.mojang.math.Axis.XP.rotationDegrees(Mth.lerp(local5_30_m778ece8ceb20a9d4, arg0_m778ece8ceb20a9d4.xRot, arg0_m778ece8ceb20a9d4.xRot + 90.0F))
         );
         arg1_m778ece8ceb20a9d4.translate(0.0F, -1.0F * local5_30_m778ece8ceb20a9d4, 0.0F);
         if (arg0_m778ece8ceb20a9d4.isScared) {
            float local6_31_m778ece8ceb20a9d4 = (float)(Math.cos(arg0_m778ece8ceb20a9d4.ageInTicks * 1.25F) * Math.PI * 0.05F);
            arg1_m778ece8ceb20a9d4.mulPose(com.mojang.math.Axis.YP.rotationDegrees(local6_31_m778ece8ceb20a9d4));
            if (arg0_m778ece8ceb20a9d4.isBaby) {
               arg1_m778ece8ceb20a9d4.translate(0.0F, 0.8F, 0.55F);
            }
         }
      }

      float local6_33_m778ece8ceb20a9d4 = arg0_m778ece8ceb20a9d4.lieOnBackAmount;
      if (local6_33_m778ece8ceb20a9d4 > 0.0F) {
         float local7_36_m778ece8ceb20a9d4 = arg0_m778ece8ceb20a9d4.isBaby ? 0.5F : 1.3F;
         arg1_m778ece8ceb20a9d4.translate(0.0F, local7_36_m778ece8ceb20a9d4 * local6_33_m778ece8ceb20a9d4, 0.0F);
         arg1_m778ece8ceb20a9d4.mulPose(
            com.mojang.math.Axis.XP.rotationDegrees(Mth.lerp(local6_33_m778ece8ceb20a9d4, arg0_m778ece8ceb20a9d4.xRot, arg0_m778ece8ceb20a9d4.xRot + 180.0F))
         );
      }
   }
}
