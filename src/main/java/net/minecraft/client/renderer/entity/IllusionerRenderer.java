package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Arrays;
import net.minecraft.client.model.IllagerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.state.IllusionerRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.monster.Illusioner;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class IllusionerRenderer extends IllagerRenderer<Illusioner, IllusionerRenderState> {
   private static final ResourceLocation ILLUSIONER = ResourceLocation.withDefaultNamespace("textures/entity/illager/illusioner.png");

   protected boolean isBodyVisible(IllusionerRenderState arg0_m7c61e5c00182c131) {
      return true;
   }

   public IllusionerRenderer(EntityRendererProvider.Context arg0_m0157698ec2c429bf) {
      super(arg0_m0157698ec2c429bf, new IllagerModel<>(arg0_m0157698ec2c429bf.bakeLayer(ModelLayers.ILLUSIONER)), 0.5F);
      this.addLayer(
         new ItemInHandLayer<IllusionerRenderState, IllagerModel<IllusionerRenderState>>(this) {
            public void render(
               PoseStack arg0_m28d9b42fca8c1e59,
               MultiBufferSource arg1_m28d9b42fca8c1e59,
               int arg2_m28d9b42fca8c1e59,
               IllusionerRenderState arg3_m28d9b42fca8c1e59,
               float arg4_m28d9b42fca8c1e59,
               float arg5_m28d9b42fca8c1e59
            ) {
               if (arg3_m28d9b42fca8c1e59.isCastingSpell || arg3_m28d9b42fca8c1e59.isAggressive) {
                  super.render(
                     arg0_m28d9b42fca8c1e59,
                     arg1_m28d9b42fca8c1e59,
                     arg2_m28d9b42fca8c1e59,
                     arg3_m28d9b42fca8c1e59,
                     arg4_m28d9b42fca8c1e59,
                     arg5_m28d9b42fca8c1e59
                  );
               }
            }
         }
      );
      this.model.getHat().visible = true;
   }

   public ResourceLocation getTextureLocation(IllusionerRenderState arg0_mf921b8658a333b5d) {
      return ILLUSIONER;
   }

   public void render(
      IllusionerRenderState arg0_m1aa6d3150cefc628, PoseStack arg1_m1aa6d3150cefc628, MultiBufferSource arg2_m1aa6d3150cefc628, int arg3_m1aa6d3150cefc628
   ) {
      if (arg0_m1aa6d3150cefc628.isInvisible) {
         Vec3[] local5_1_m1aa6d3150cefc628 = arg0_m1aa6d3150cefc628.illusionOffsets;

         for (int local6_2_m1aa6d3150cefc628 = 0; local6_2_m1aa6d3150cefc628 < local5_1_m1aa6d3150cefc628.length; local6_2_m1aa6d3150cefc628++) {
            arg1_m1aa6d3150cefc628.pushPose();
            arg1_m1aa6d3150cefc628.translate(
               local5_1_m1aa6d3150cefc628[local6_2_m1aa6d3150cefc628].x
                  + Mth.cos(local6_2_m1aa6d3150cefc628 + arg0_m1aa6d3150cefc628.ageInTicks * 0.5F) * 0.025,
               local5_1_m1aa6d3150cefc628[local6_2_m1aa6d3150cefc628].y
                  + Mth.cos(local6_2_m1aa6d3150cefc628 + arg0_m1aa6d3150cefc628.ageInTicks * 0.75F) * 0.0125,
               local5_1_m1aa6d3150cefc628[local6_2_m1aa6d3150cefc628].z
                  + Mth.cos(local6_2_m1aa6d3150cefc628 + arg0_m1aa6d3150cefc628.ageInTicks * 0.7F) * 0.025
            );
            super.render(arg0_m1aa6d3150cefc628, arg1_m1aa6d3150cefc628, arg2_m1aa6d3150cefc628, arg3_m1aa6d3150cefc628);
            arg1_m1aa6d3150cefc628.popPose();
         }
      } else {
         super.render(arg0_m1aa6d3150cefc628, arg1_m1aa6d3150cefc628, arg2_m1aa6d3150cefc628, arg3_m1aa6d3150cefc628);
      }
   }

   protected AABB getBoundingBoxForCulling(Illusioner arg0_m28d9f9e53d7de164) {
      return super.getBoundingBoxForCulling(arg0_m28d9f9e53d7de164).inflate(3.0, 0.0, 3.0);
   }

   public void extractRenderState(Illusioner arg0_mfe9c35efce2b1abd, IllusionerRenderState arg1_mfe9c35efce2b1abd, float arg2_mfe9c35efce2b1abd) {
      super.extractRenderState(arg0_mfe9c35efce2b1abd, arg1_mfe9c35efce2b1abd, arg2_mfe9c35efce2b1abd);
      Vec3[] local4_1_mfe9c35efce2b1abd = arg0_mfe9c35efce2b1abd.getIllusionOffsets(arg2_mfe9c35efce2b1abd);
      arg1_mfe9c35efce2b1abd.illusionOffsets = Arrays.copyOf(local4_1_mfe9c35efce2b1abd, local4_1_mfe9c35efce2b1abd.length);
      arg1_mfe9c35efce2b1abd.isCastingSpell = arg0_mfe9c35efce2b1abd.isCastingSpell();
   }

   public IllusionerRenderState createRenderState() {
      return new IllusionerRenderState();
   }
}
