package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.GuardianModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.state.GuardianRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.mojang.math.Axis;

@OnlyIn(Dist.CLIENT)
public class GuardianRenderer extends MobRenderer<Guardian, GuardianRenderState, GuardianModel> {
   private static final ResourceLocation GUARDIAN_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/guardian.png");
   private static final ResourceLocation GUARDIAN_BEAM_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/guardian_beam.png");
   private static final RenderType BEAM_RENDER_TYPE = RenderType.entityCutoutNoCull(GUARDIAN_BEAM_LOCATION);

   public GuardianRenderer(EntityRendererProvider.Context arg0_m93ccbd7a3902e852) {
      this(arg0_m93ccbd7a3902e852, 0.5F, ModelLayers.GUARDIAN);
   }

   @Nullable
   private static Entity getEntityToLookAt(Guardian arg0_mb25013cc1087d813) {
      Entity local1_1_mb25013cc1087d813 = Minecraft.getInstance().getCameraEntity();
      return arg0_mb25013cc1087d813.hasActiveAttackTarget() ? arg0_mb25013cc1087d813.getActiveAttackTarget() : local1_1_mb25013cc1087d813;
   }

   public GuardianRenderState createRenderState() {
      return new GuardianRenderState();
   }

   protected GuardianRenderer(EntityRendererProvider.Context arg0_md17cdaba736d1e82, float arg1_md17cdaba736d1e82, ModelLayerLocation arg2_md17cdaba736d1e82) {
      super(arg0_md17cdaba736d1e82, new GuardianModel(arg0_md17cdaba736d1e82.bakeLayer(arg2_md17cdaba736d1e82)), arg1_md17cdaba736d1e82);
   }

   public boolean shouldRender(
      Guardian arg0_m97043c48e9e291c1,
      Frustum arg1_m97043c48e9e291c1,
      double arg2_m97043c48e9e291c1,
      double arg3_m97043c48e9e291c1,
      double arg4_m97043c48e9e291c1
   ) {
      if (super.shouldRender(arg0_m97043c48e9e291c1, arg1_m97043c48e9e291c1, arg2_m97043c48e9e291c1, arg3_m97043c48e9e291c1, arg4_m97043c48e9e291c1)) {
         return true;
      }

      if (arg0_m97043c48e9e291c1.hasActiveAttackTarget()) {
         LivingEntity local9_2_m97043c48e9e291c1 = arg0_m97043c48e9e291c1.getActiveAttackTarget();
         if (local9_2_m97043c48e9e291c1 != null) {
            Vec3 local10_3_m97043c48e9e291c1 = this.getPosition(local9_2_m97043c48e9e291c1, local9_2_m97043c48e9e291c1.getBbHeight() * 0.5, 1.0F);
            Vec3 local11_4_m97043c48e9e291c1 = this.getPosition(arg0_m97043c48e9e291c1, arg0_m97043c48e9e291c1.getEyeHeight(), 1.0F);
            return arg1_m97043c48e9e291c1.isVisible(
               new AABB(
                  local11_4_m97043c48e9e291c1.x,
                  local11_4_m97043c48e9e291c1.y,
                  local11_4_m97043c48e9e291c1.z,
                  local10_3_m97043c48e9e291c1.x,
                  local10_3_m97043c48e9e291c1.y,
                  local10_3_m97043c48e9e291c1.z
               )
            );
         }
      }

      return false;
   }

   private static void renderBeam(
      PoseStack arg0_mbaa3a70ffbf1465a,
      VertexConsumer arg1_mbaa3a70ffbf1465a,
      Vec3 arg2_mbaa3a70ffbf1465a,
      float arg3_mbaa3a70ffbf1465a,
      float arg4_mbaa3a70ffbf1465a,
      float arg5_mbaa3a70ffbf1465a
   ) {
      float local6_1_mbaa3a70ffbf1465a = (float)(arg2_mbaa3a70ffbf1465a.length() + 1.0);
      arg2_mbaa3a70ffbf1465a = arg2_mbaa3a70ffbf1465a.normalize();
      float local7_2_mbaa3a70ffbf1465a = (float)Math.acos(arg2_mbaa3a70ffbf1465a.y);
      float local8_3_mbaa3a70ffbf1465a = (float) (Math.PI / 2) - (float)Math.atan2(arg2_mbaa3a70ffbf1465a.z, arg2_mbaa3a70ffbf1465a.x);
      arg0_mbaa3a70ffbf1465a.mulPose(com.mojang.math.Axis.YP.rotationDegrees(local8_3_mbaa3a70ffbf1465a * (180.0F / (float)Math.PI)));
      arg0_mbaa3a70ffbf1465a.mulPose(com.mojang.math.Axis.XP.rotationDegrees(local7_2_mbaa3a70ffbf1465a * (180.0F / (float)Math.PI)));
      float local9_4_mbaa3a70ffbf1465a = arg3_mbaa3a70ffbf1465a * 0.05F * -1.5F;
      float local10_5_mbaa3a70ffbf1465a = arg4_mbaa3a70ffbf1465a * arg4_mbaa3a70ffbf1465a;
      int local11_6_mbaa3a70ffbf1465a = 64 + (int)(local10_5_mbaa3a70ffbf1465a * 191.0F);
      int local12_7_mbaa3a70ffbf1465a = 32 + (int)(local10_5_mbaa3a70ffbf1465a * 191.0F);
      int local13_8_mbaa3a70ffbf1465a = 128 - (int)(local10_5_mbaa3a70ffbf1465a * 64.0F);
      float local14_9_mbaa3a70ffbf1465a = 0.2F;
      float local15_10_mbaa3a70ffbf1465a = 0.282F;
      float local16_11_mbaa3a70ffbf1465a = Mth.cos(local9_4_mbaa3a70ffbf1465a + (float) (Math.PI * 3.0 / 4.0)) * 0.282F;
      float local17_12_mbaa3a70ffbf1465a = Mth.sin(local9_4_mbaa3a70ffbf1465a + (float) (Math.PI * 3.0 / 4.0)) * 0.282F;
      float local18_13_mbaa3a70ffbf1465a = Mth.cos(local9_4_mbaa3a70ffbf1465a + (float) (Math.PI / 4)) * 0.282F;
      float local19_14_mbaa3a70ffbf1465a = Mth.sin(local9_4_mbaa3a70ffbf1465a + (float) (Math.PI / 4)) * 0.282F;
      float local20_15_mbaa3a70ffbf1465a = Mth.cos(local9_4_mbaa3a70ffbf1465a + ((float) Math.PI * 5.0F / 4.0F)) * 0.282F;
      float local21_16_mbaa3a70ffbf1465a = Mth.sin(local9_4_mbaa3a70ffbf1465a + ((float) Math.PI * 5.0F / 4.0F)) * 0.282F;
      float local22_17_mbaa3a70ffbf1465a = Mth.cos(local9_4_mbaa3a70ffbf1465a + ((float) Math.PI * 7.0F / 4.0F)) * 0.282F;
      float local23_18_mbaa3a70ffbf1465a = Mth.sin(local9_4_mbaa3a70ffbf1465a + ((float) Math.PI * 7.0F / 4.0F)) * 0.282F;
      float local24_19_mbaa3a70ffbf1465a = Mth.cos(local9_4_mbaa3a70ffbf1465a + (float) Math.PI) * 0.2F;
      float local25_20_mbaa3a70ffbf1465a = Mth.sin(local9_4_mbaa3a70ffbf1465a + (float) Math.PI) * 0.2F;
      float local26_21_mbaa3a70ffbf1465a = Mth.cos(local9_4_mbaa3a70ffbf1465a + 0.0F) * 0.2F;
      float local27_22_mbaa3a70ffbf1465a = Mth.sin(local9_4_mbaa3a70ffbf1465a + 0.0F) * 0.2F;
      float local28_23_mbaa3a70ffbf1465a = Mth.cos(local9_4_mbaa3a70ffbf1465a + (float) (Math.PI / 2)) * 0.2F;
      float local29_24_mbaa3a70ffbf1465a = Mth.sin(local9_4_mbaa3a70ffbf1465a + (float) (Math.PI / 2)) * 0.2F;
      float local30_25_mbaa3a70ffbf1465a = Mth.cos(local9_4_mbaa3a70ffbf1465a + (float) (Math.PI * 3.0 / 2.0)) * 0.2F;
      float local31_26_mbaa3a70ffbf1465a = Mth.sin(local9_4_mbaa3a70ffbf1465a + (float) (Math.PI * 3.0 / 2.0)) * 0.2F;
      float local32_27_mbaa3a70ffbf1465a = 0.0F;
      float local33_28_mbaa3a70ffbf1465a = 0.4999F;
      float local34_29_mbaa3a70ffbf1465a = -1.0F + arg5_mbaa3a70ffbf1465a;
      float local35_30_mbaa3a70ffbf1465a = local34_29_mbaa3a70ffbf1465a + local6_1_mbaa3a70ffbf1465a * 2.5F;
      PoseStack.Pose local36_31_mbaa3a70ffbf1465a = arg0_mbaa3a70ffbf1465a.last();
      vertex(
         arg1_mbaa3a70ffbf1465a,
         local36_31_mbaa3a70ffbf1465a,
         local24_19_mbaa3a70ffbf1465a,
         local6_1_mbaa3a70ffbf1465a,
         local25_20_mbaa3a70ffbf1465a,
         local11_6_mbaa3a70ffbf1465a,
         local12_7_mbaa3a70ffbf1465a,
         local13_8_mbaa3a70ffbf1465a,
         0.4999F,
         local35_30_mbaa3a70ffbf1465a
      );
      vertex(
         arg1_mbaa3a70ffbf1465a,
         local36_31_mbaa3a70ffbf1465a,
         local24_19_mbaa3a70ffbf1465a,
         0.0F,
         local25_20_mbaa3a70ffbf1465a,
         local11_6_mbaa3a70ffbf1465a,
         local12_7_mbaa3a70ffbf1465a,
         local13_8_mbaa3a70ffbf1465a,
         0.4999F,
         local34_29_mbaa3a70ffbf1465a
      );
      vertex(
         arg1_mbaa3a70ffbf1465a,
         local36_31_mbaa3a70ffbf1465a,
         local26_21_mbaa3a70ffbf1465a,
         0.0F,
         local27_22_mbaa3a70ffbf1465a,
         local11_6_mbaa3a70ffbf1465a,
         local12_7_mbaa3a70ffbf1465a,
         local13_8_mbaa3a70ffbf1465a,
         0.0F,
         local34_29_mbaa3a70ffbf1465a
      );
      vertex(
         arg1_mbaa3a70ffbf1465a,
         local36_31_mbaa3a70ffbf1465a,
         local26_21_mbaa3a70ffbf1465a,
         local6_1_mbaa3a70ffbf1465a,
         local27_22_mbaa3a70ffbf1465a,
         local11_6_mbaa3a70ffbf1465a,
         local12_7_mbaa3a70ffbf1465a,
         local13_8_mbaa3a70ffbf1465a,
         0.0F,
         local35_30_mbaa3a70ffbf1465a
      );
      vertex(
         arg1_mbaa3a70ffbf1465a,
         local36_31_mbaa3a70ffbf1465a,
         local28_23_mbaa3a70ffbf1465a,
         local6_1_mbaa3a70ffbf1465a,
         local29_24_mbaa3a70ffbf1465a,
         local11_6_mbaa3a70ffbf1465a,
         local12_7_mbaa3a70ffbf1465a,
         local13_8_mbaa3a70ffbf1465a,
         0.4999F,
         local35_30_mbaa3a70ffbf1465a
      );
      vertex(
         arg1_mbaa3a70ffbf1465a,
         local36_31_mbaa3a70ffbf1465a,
         local28_23_mbaa3a70ffbf1465a,
         0.0F,
         local29_24_mbaa3a70ffbf1465a,
         local11_6_mbaa3a70ffbf1465a,
         local12_7_mbaa3a70ffbf1465a,
         local13_8_mbaa3a70ffbf1465a,
         0.4999F,
         local34_29_mbaa3a70ffbf1465a
      );
      vertex(
         arg1_mbaa3a70ffbf1465a,
         local36_31_mbaa3a70ffbf1465a,
         local30_25_mbaa3a70ffbf1465a,
         0.0F,
         local31_26_mbaa3a70ffbf1465a,
         local11_6_mbaa3a70ffbf1465a,
         local12_7_mbaa3a70ffbf1465a,
         local13_8_mbaa3a70ffbf1465a,
         0.0F,
         local34_29_mbaa3a70ffbf1465a
      );
      vertex(
         arg1_mbaa3a70ffbf1465a,
         local36_31_mbaa3a70ffbf1465a,
         local30_25_mbaa3a70ffbf1465a,
         local6_1_mbaa3a70ffbf1465a,
         local31_26_mbaa3a70ffbf1465a,
         local11_6_mbaa3a70ffbf1465a,
         local12_7_mbaa3a70ffbf1465a,
         local13_8_mbaa3a70ffbf1465a,
         0.0F,
         local35_30_mbaa3a70ffbf1465a
      );
      float local37_34_mbaa3a70ffbf1465a = Mth.floor(arg3_mbaa3a70ffbf1465a) % 2 == 0 ? 0.5F : 0.0F;
      vertex(
         arg1_mbaa3a70ffbf1465a,
         local36_31_mbaa3a70ffbf1465a,
         local16_11_mbaa3a70ffbf1465a,
         local6_1_mbaa3a70ffbf1465a,
         local17_12_mbaa3a70ffbf1465a,
         local11_6_mbaa3a70ffbf1465a,
         local12_7_mbaa3a70ffbf1465a,
         local13_8_mbaa3a70ffbf1465a,
         0.5F,
         local37_34_mbaa3a70ffbf1465a + 0.5F
      );
      vertex(
         arg1_mbaa3a70ffbf1465a,
         local36_31_mbaa3a70ffbf1465a,
         local18_13_mbaa3a70ffbf1465a,
         local6_1_mbaa3a70ffbf1465a,
         local19_14_mbaa3a70ffbf1465a,
         local11_6_mbaa3a70ffbf1465a,
         local12_7_mbaa3a70ffbf1465a,
         local13_8_mbaa3a70ffbf1465a,
         1.0F,
         local37_34_mbaa3a70ffbf1465a + 0.5F
      );
      vertex(
         arg1_mbaa3a70ffbf1465a,
         local36_31_mbaa3a70ffbf1465a,
         local22_17_mbaa3a70ffbf1465a,
         local6_1_mbaa3a70ffbf1465a,
         local23_18_mbaa3a70ffbf1465a,
         local11_6_mbaa3a70ffbf1465a,
         local12_7_mbaa3a70ffbf1465a,
         local13_8_mbaa3a70ffbf1465a,
         1.0F,
         local37_34_mbaa3a70ffbf1465a
      );
      vertex(
         arg1_mbaa3a70ffbf1465a,
         local36_31_mbaa3a70ffbf1465a,
         local20_15_mbaa3a70ffbf1465a,
         local6_1_mbaa3a70ffbf1465a,
         local21_16_mbaa3a70ffbf1465a,
         local11_6_mbaa3a70ffbf1465a,
         local12_7_mbaa3a70ffbf1465a,
         local13_8_mbaa3a70ffbf1465a,
         0.5F,
         local37_34_mbaa3a70ffbf1465a
      );
   }

   public ResourceLocation getTextureLocation(GuardianRenderState arg0_mf8ef3412497d9fe4) {
      return GUARDIAN_LOCATION;
   }

   private static void vertex(
      VertexConsumer arg0_m4be618859475b4f0,
      PoseStack.Pose arg1_m4be618859475b4f0,
      float arg2_m4be618859475b4f0,
      float arg3_m4be618859475b4f0,
      float arg4_m4be618859475b4f0,
      int arg5_m4be618859475b4f0,
      int arg6_m4be618859475b4f0,
      int arg7_m4be618859475b4f0,
      float arg8_m4be618859475b4f0,
      float arg9_m4be618859475b4f0
   ) {
      arg0_m4be618859475b4f0.addVertex(arg1_m4be618859475b4f0, arg2_m4be618859475b4f0, arg3_m4be618859475b4f0, arg4_m4be618859475b4f0)
         .setColor(arg5_m4be618859475b4f0, arg6_m4be618859475b4f0, arg7_m4be618859475b4f0, 255)
         .setUv(arg8_m4be618859475b4f0, arg9_m4be618859475b4f0)
         .setOverlay(OverlayTexture.NO_OVERLAY)
         .setLight(15728880)
         .setNormal(arg1_m4be618859475b4f0, 0.0F, 1.0F, 0.0F);
   }

   public void extractRenderState(Guardian arg0_mfcd472c2e30e0b80, GuardianRenderState arg1_mfcd472c2e30e0b80, float arg2_mfcd472c2e30e0b80) {
      super.extractRenderState(arg0_mfcd472c2e30e0b80, arg1_mfcd472c2e30e0b80, arg2_mfcd472c2e30e0b80);
      arg1_mfcd472c2e30e0b80.spikesAnimation = arg0_mfcd472c2e30e0b80.getSpikesAnimation(arg2_mfcd472c2e30e0b80);
      arg1_mfcd472c2e30e0b80.tailAnimation = arg0_mfcd472c2e30e0b80.getTailAnimation(arg2_mfcd472c2e30e0b80);
      arg1_mfcd472c2e30e0b80.eyePosition = arg0_mfcd472c2e30e0b80.getEyePosition(arg2_mfcd472c2e30e0b80);
      Entity local4_1_mfcd472c2e30e0b80 = getEntityToLookAt(arg0_mfcd472c2e30e0b80);
      if (local4_1_mfcd472c2e30e0b80 != null) {
         arg1_mfcd472c2e30e0b80.lookDirection = arg0_mfcd472c2e30e0b80.getViewVector(arg2_mfcd472c2e30e0b80);
         arg1_mfcd472c2e30e0b80.lookAtPosition = local4_1_mfcd472c2e30e0b80.getEyePosition(arg2_mfcd472c2e30e0b80);
      } else {
         arg1_mfcd472c2e30e0b80.lookDirection = null;
         arg1_mfcd472c2e30e0b80.lookAtPosition = null;
      }

      LivingEntity local5_4_mfcd472c2e30e0b80 = arg0_mfcd472c2e30e0b80.getActiveAttackTarget();
      if (local5_4_mfcd472c2e30e0b80 != null) {
         arg1_mfcd472c2e30e0b80.attackScale = arg0_mfcd472c2e30e0b80.getAttackAnimationScale(arg2_mfcd472c2e30e0b80);
         arg1_mfcd472c2e30e0b80.attackTime = arg0_mfcd472c2e30e0b80.getClientSideAttackTime() + arg2_mfcd472c2e30e0b80;
         arg1_mfcd472c2e30e0b80.attackTargetPosition = this.getPosition(
            local5_4_mfcd472c2e30e0b80, local5_4_mfcd472c2e30e0b80.getBbHeight() * 0.5, arg2_mfcd472c2e30e0b80
         );
      } else {
         arg1_mfcd472c2e30e0b80.attackTargetPosition = null;
      }
   }

   private Vec3 getPosition(LivingEntity arg0_mb6bc5377a40d6f72, double arg1_mb6bc5377a40d6f72, float arg2_mb6bc5377a40d6f72) {
      double local5_1_mb6bc5377a40d6f72 = Mth.lerp(arg2_mb6bc5377a40d6f72, arg0_mb6bc5377a40d6f72.xOld, arg0_mb6bc5377a40d6f72.getX());
      double local7_2_mb6bc5377a40d6f72 = Mth.lerp(arg2_mb6bc5377a40d6f72, arg0_mb6bc5377a40d6f72.yOld, arg0_mb6bc5377a40d6f72.getY()) + arg1_mb6bc5377a40d6f72;
      double local9_3_mb6bc5377a40d6f72 = Mth.lerp(arg2_mb6bc5377a40d6f72, arg0_mb6bc5377a40d6f72.zOld, arg0_mb6bc5377a40d6f72.getZ());
      return new Vec3(local5_1_mb6bc5377a40d6f72, local7_2_mb6bc5377a40d6f72, local9_3_mb6bc5377a40d6f72);
   }

   public void render(
      GuardianRenderState arg0_m5f0ebd950179b137, PoseStack arg1_m5f0ebd950179b137, MultiBufferSource arg2_m5f0ebd950179b137, int arg3_m5f0ebd950179b137
   ) {
      super.render(arg0_m5f0ebd950179b137, arg1_m5f0ebd950179b137, arg2_m5f0ebd950179b137, arg3_m5f0ebd950179b137);
      Vec3 local5_1_m5f0ebd950179b137 = arg0_m5f0ebd950179b137.attackTargetPosition;
      if (local5_1_m5f0ebd950179b137 != null) {
         float local6_2_m5f0ebd950179b137 = arg0_m5f0ebd950179b137.attackTime * 0.5F % 1.0F;
         arg1_m5f0ebd950179b137.pushPose();
         arg1_m5f0ebd950179b137.translate(0.0F, arg0_m5f0ebd950179b137.eyeHeight, 0.0F);
         renderBeam(
            arg1_m5f0ebd950179b137,
            arg2_m5f0ebd950179b137.getBuffer(BEAM_RENDER_TYPE),
            local5_1_m5f0ebd950179b137.subtract(arg0_m5f0ebd950179b137.eyePosition),
            arg0_m5f0ebd950179b137.attackTime,
            arg0_m5f0ebd950179b137.attackScale,
            local6_2_m5f0ebd950179b137
         );
         arg1_m5f0ebd950179b137.popPose();
      }
   }
}
