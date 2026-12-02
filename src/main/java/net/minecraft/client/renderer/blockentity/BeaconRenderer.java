package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.mojang.math.Axis;

@OnlyIn(Dist.CLIENT)
public class BeaconRenderer implements BlockEntityRenderer<BeaconBlockEntity> {
   public static final ResourceLocation BEAM_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/beacon_beam.png");
   public static final int MAX_RENDER_Y = 1024;

   public static void renderBeaconBeam(
      PoseStack arg0_m47a375afd477d12c,
      MultiBufferSource arg1_m47a375afd477d12c,
      ResourceLocation arg2_m47a375afd477d12c,
      float arg3_m47a375afd477d12c,
      float arg4_m47a375afd477d12c,
      long arg5_m47a375afd477d12c,
      int arg6_m47a375afd477d12c,
      int arg7_m47a375afd477d12c,
      int arg8_m47a375afd477d12c,
      float arg9_m47a375afd477d12c,
      float arg10_m47a375afd477d12c
   ) {
      int local12_1_m47a375afd477d12c = arg6_m47a375afd477d12c + arg7_m47a375afd477d12c;
      arg0_m47a375afd477d12c.pushPose();
      arg0_m47a375afd477d12c.translate(0.5, 0.0, 0.5);
      float local13_2_m47a375afd477d12c = Math.floorMod(arg5_m47a375afd477d12c, 40) + arg3_m47a375afd477d12c;
      float local14_5_m47a375afd477d12c = arg7_m47a375afd477d12c < 0 ? local13_2_m47a375afd477d12c : -local13_2_m47a375afd477d12c;
      float local15_6_m47a375afd477d12c = Mth.frac(local14_5_m47a375afd477d12c * 0.2F - Mth.floor(local14_5_m47a375afd477d12c * 0.1F));
      arg0_m47a375afd477d12c.pushPose();
      arg0_m47a375afd477d12c.mulPose(com.mojang.math.Axis.YP.rotationDegrees(local13_2_m47a375afd477d12c * 2.25F - 45.0F));
      float local16_7_m47a375afd477d12c = 0.0F;
      float local17_8_m47a375afd477d12c = 0.0F;
      float local18_9_m47a375afd477d12c = -arg9_m47a375afd477d12c;
      float local19_10_m47a375afd477d12c = 0.0F;
      float local20_11_m47a375afd477d12c = 0.0F;
      float local21_12_m47a375afd477d12c = -arg9_m47a375afd477d12c;
      float local22_13_m47a375afd477d12c = 0.0F;
      float local23_14_m47a375afd477d12c = 1.0F;
      float local24_15_m47a375afd477d12c = -1.0F + local15_6_m47a375afd477d12c;
      float local25_16_m47a375afd477d12c = arg7_m47a375afd477d12c * arg4_m47a375afd477d12c * (0.5F / arg9_m47a375afd477d12c) + local24_15_m47a375afd477d12c;
      renderPart(
         arg0_m47a375afd477d12c,
         arg1_m47a375afd477d12c.getBuffer(RenderType.beaconBeam(arg2_m47a375afd477d12c, false)),
         arg8_m47a375afd477d12c,
         arg6_m47a375afd477d12c,
         local12_1_m47a375afd477d12c,
         0.0F,
         arg9_m47a375afd477d12c,
         arg9_m47a375afd477d12c,
         0.0F,
         local18_9_m47a375afd477d12c,
         0.0F,
         0.0F,
         local21_12_m47a375afd477d12c,
         0.0F,
         1.0F,
         local25_16_m47a375afd477d12c,
         local24_15_m47a375afd477d12c
      );
      arg0_m47a375afd477d12c.popPose();
      local16_7_m47a375afd477d12c = -arg10_m47a375afd477d12c;
      float local26_17_m47a375afd477d12c = -arg10_m47a375afd477d12c;
      local17_8_m47a375afd477d12c = -arg10_m47a375afd477d12c;
      local18_9_m47a375afd477d12c = -arg10_m47a375afd477d12c;
      local22_13_m47a375afd477d12c = 0.0F;
      local23_14_m47a375afd477d12c = 1.0F;
      local24_15_m47a375afd477d12c = -1.0F + local15_6_m47a375afd477d12c;
      local25_16_m47a375afd477d12c = arg7_m47a375afd477d12c * arg4_m47a375afd477d12c + local24_15_m47a375afd477d12c;
      renderPart(
         arg0_m47a375afd477d12c,
         arg1_m47a375afd477d12c.getBuffer(RenderType.beaconBeam(arg2_m47a375afd477d12c, true)),
         ARGB.color(32, arg8_m47a375afd477d12c),
         arg6_m47a375afd477d12c,
         local12_1_m47a375afd477d12c,
         local16_7_m47a375afd477d12c,
         local26_17_m47a375afd477d12c,
         arg10_m47a375afd477d12c,
         local17_8_m47a375afd477d12c,
         local18_9_m47a375afd477d12c,
         arg10_m47a375afd477d12c,
         arg10_m47a375afd477d12c,
         arg10_m47a375afd477d12c,
         0.0F,
         1.0F,
         local25_16_m47a375afd477d12c,
         local24_15_m47a375afd477d12c
      );
      arg0_m47a375afd477d12c.popPose();
   }

   public BeaconRenderer(BlockEntityRendererProvider.Context arg0_m5a0370b88da15e0a) {
   }

   private static void renderQuad(
      PoseStack.Pose arg0_m4263013b7d4b6383,
      VertexConsumer arg1_m4263013b7d4b6383,
      int arg2_m4263013b7d4b6383,
      int arg3_m4263013b7d4b6383,
      int arg4_m4263013b7d4b6383,
      float arg5_m4263013b7d4b6383,
      float arg6_m4263013b7d4b6383,
      float arg7_m4263013b7d4b6383,
      float arg8_m4263013b7d4b6383,
      float arg9_m4263013b7d4b6383,
      float arg10_m4263013b7d4b6383,
      float arg11_m4263013b7d4b6383,
      float arg12_m4263013b7d4b6383
   ) {
      addVertex(
         arg0_m4263013b7d4b6383,
         arg1_m4263013b7d4b6383,
         arg2_m4263013b7d4b6383,
         arg4_m4263013b7d4b6383,
         arg5_m4263013b7d4b6383,
         arg6_m4263013b7d4b6383,
         arg10_m4263013b7d4b6383,
         arg11_m4263013b7d4b6383
      );
      addVertex(
         arg0_m4263013b7d4b6383,
         arg1_m4263013b7d4b6383,
         arg2_m4263013b7d4b6383,
         arg3_m4263013b7d4b6383,
         arg5_m4263013b7d4b6383,
         arg6_m4263013b7d4b6383,
         arg10_m4263013b7d4b6383,
         arg12_m4263013b7d4b6383
      );
      addVertex(
         arg0_m4263013b7d4b6383,
         arg1_m4263013b7d4b6383,
         arg2_m4263013b7d4b6383,
         arg3_m4263013b7d4b6383,
         arg7_m4263013b7d4b6383,
         arg8_m4263013b7d4b6383,
         arg9_m4263013b7d4b6383,
         arg12_m4263013b7d4b6383
      );
      addVertex(
         arg0_m4263013b7d4b6383,
         arg1_m4263013b7d4b6383,
         arg2_m4263013b7d4b6383,
         arg4_m4263013b7d4b6383,
         arg7_m4263013b7d4b6383,
         arg8_m4263013b7d4b6383,
         arg9_m4263013b7d4b6383,
         arg11_m4263013b7d4b6383
      );
   }

   public boolean shouldRenderOffScreen(BeaconBlockEntity arg0_m2526e2ed3d8ae7bc) {
      return true;
   }

   private static void renderPart(
      PoseStack arg0_mbd80ffa8c2f128aa,
      VertexConsumer arg1_mbd80ffa8c2f128aa,
      int arg2_mbd80ffa8c2f128aa,
      int arg3_mbd80ffa8c2f128aa,
      int arg4_mbd80ffa8c2f128aa,
      float arg5_mbd80ffa8c2f128aa,
      float arg6_mbd80ffa8c2f128aa,
      float arg7_mbd80ffa8c2f128aa,
      float arg8_mbd80ffa8c2f128aa,
      float arg9_mbd80ffa8c2f128aa,
      float arg10_mbd80ffa8c2f128aa,
      float arg11_mbd80ffa8c2f128aa,
      float arg12_mbd80ffa8c2f128aa,
      float arg13_mbd80ffa8c2f128aa,
      float arg14_mbd80ffa8c2f128aa,
      float arg15_mbd80ffa8c2f128aa,
      float arg16_mbd80ffa8c2f128aa
   ) {
      PoseStack.Pose local17_1_mbd80ffa8c2f128aa = arg0_mbd80ffa8c2f128aa.last();
      renderQuad(
         local17_1_mbd80ffa8c2f128aa,
         arg1_mbd80ffa8c2f128aa,
         arg2_mbd80ffa8c2f128aa,
         arg3_mbd80ffa8c2f128aa,
         arg4_mbd80ffa8c2f128aa,
         arg5_mbd80ffa8c2f128aa,
         arg6_mbd80ffa8c2f128aa,
         arg7_mbd80ffa8c2f128aa,
         arg8_mbd80ffa8c2f128aa,
         arg13_mbd80ffa8c2f128aa,
         arg14_mbd80ffa8c2f128aa,
         arg15_mbd80ffa8c2f128aa,
         arg16_mbd80ffa8c2f128aa
      );
      renderQuad(
         local17_1_mbd80ffa8c2f128aa,
         arg1_mbd80ffa8c2f128aa,
         arg2_mbd80ffa8c2f128aa,
         arg3_mbd80ffa8c2f128aa,
         arg4_mbd80ffa8c2f128aa,
         arg11_mbd80ffa8c2f128aa,
         arg12_mbd80ffa8c2f128aa,
         arg9_mbd80ffa8c2f128aa,
         arg10_mbd80ffa8c2f128aa,
         arg13_mbd80ffa8c2f128aa,
         arg14_mbd80ffa8c2f128aa,
         arg15_mbd80ffa8c2f128aa,
         arg16_mbd80ffa8c2f128aa
      );
      renderQuad(
         local17_1_mbd80ffa8c2f128aa,
         arg1_mbd80ffa8c2f128aa,
         arg2_mbd80ffa8c2f128aa,
         arg3_mbd80ffa8c2f128aa,
         arg4_mbd80ffa8c2f128aa,
         arg7_mbd80ffa8c2f128aa,
         arg8_mbd80ffa8c2f128aa,
         arg11_mbd80ffa8c2f128aa,
         arg12_mbd80ffa8c2f128aa,
         arg13_mbd80ffa8c2f128aa,
         arg14_mbd80ffa8c2f128aa,
         arg15_mbd80ffa8c2f128aa,
         arg16_mbd80ffa8c2f128aa
      );
      renderQuad(
         local17_1_mbd80ffa8c2f128aa,
         arg1_mbd80ffa8c2f128aa,
         arg2_mbd80ffa8c2f128aa,
         arg3_mbd80ffa8c2f128aa,
         arg4_mbd80ffa8c2f128aa,
         arg9_mbd80ffa8c2f128aa,
         arg10_mbd80ffa8c2f128aa,
         arg5_mbd80ffa8c2f128aa,
         arg6_mbd80ffa8c2f128aa,
         arg13_mbd80ffa8c2f128aa,
         arg14_mbd80ffa8c2f128aa,
         arg15_mbd80ffa8c2f128aa,
         arg16_mbd80ffa8c2f128aa
      );
   }

   public boolean shouldRender(BeaconBlockEntity arg0_m05354b8d689e2382, Vec3 arg1_m05354b8d689e2382) {
      return Vec3.atCenterOf(arg0_m05354b8d689e2382.getBlockPos())
         .multiply(1.0, 0.0, 1.0)
         .closerThan(arg1_m05354b8d689e2382.multiply(1.0, 0.0, 1.0), this.getViewDistance());
   }

   public void render(
      BeaconBlockEntity arg0_md9d24e6344e83e4b,
      float arg1_md9d24e6344e83e4b,
      PoseStack arg2_md9d24e6344e83e4b,
      MultiBufferSource arg3_md9d24e6344e83e4b,
      int arg4_md9d24e6344e83e4b,
      int arg5_md9d24e6344e83e4b
   ) {
      long local7_1_md9d24e6344e83e4b = arg0_md9d24e6344e83e4b.getLevel().getGameTime();
      List<BeaconBlockEntity.BeaconBeamSection> local9_2_md9d24e6344e83e4b = arg0_md9d24e6344e83e4b.getBeamSections();
      int local10_3_md9d24e6344e83e4b = 0;

      for (int local11_4_md9d24e6344e83e4b = 0; local11_4_md9d24e6344e83e4b < local9_2_md9d24e6344e83e4b.size(); local11_4_md9d24e6344e83e4b++) {
         BeaconBlockEntity.BeaconBeamSection local12_5_md9d24e6344e83e4b = local9_2_md9d24e6344e83e4b.get(local11_4_md9d24e6344e83e4b);
         renderBeaconBeam(
            arg2_md9d24e6344e83e4b,
            arg3_md9d24e6344e83e4b,
            arg1_md9d24e6344e83e4b,
            local7_1_md9d24e6344e83e4b,
            local10_3_md9d24e6344e83e4b,
            local11_4_md9d24e6344e83e4b == local9_2_md9d24e6344e83e4b.size() - 1 ? 1024 : local12_5_md9d24e6344e83e4b.getHeight(),
            local12_5_md9d24e6344e83e4b.getColor()
         );
         local10_3_md9d24e6344e83e4b += local12_5_md9d24e6344e83e4b.getHeight();
      }
   }

   private static void renderBeaconBeam(
      PoseStack arg0_ma2ed45e92794630a,
      MultiBufferSource arg1_ma2ed45e92794630a,
      float arg2_ma2ed45e92794630a,
      long arg3_ma2ed45e92794630a,
      int arg4_ma2ed45e92794630a,
      int arg5_ma2ed45e92794630a,
      int arg6_ma2ed45e92794630a
   ) {
      renderBeaconBeam(
         arg0_ma2ed45e92794630a,
         arg1_ma2ed45e92794630a,
         BEAM_LOCATION,
         arg2_ma2ed45e92794630a,
         1.0F,
         arg3_ma2ed45e92794630a,
         arg4_ma2ed45e92794630a,
         arg5_ma2ed45e92794630a,
         arg6_ma2ed45e92794630a,
         0.2F,
         0.25F
      );
   }

   private static void addVertex(
      PoseStack.Pose arg0_m1807800325e42339,
      VertexConsumer arg1_m1807800325e42339,
      int arg2_m1807800325e42339,
      int arg3_m1807800325e42339,
      float arg4_m1807800325e42339,
      float arg5_m1807800325e42339,
      float arg6_m1807800325e42339,
      float arg7_m1807800325e42339
   ) {
      arg1_m1807800325e42339.addVertex(arg0_m1807800325e42339, arg4_m1807800325e42339, arg3_m1807800325e42339, arg5_m1807800325e42339)
         .setColor(arg2_m1807800325e42339)
         .setUv(arg6_m1807800325e42339, arg7_m1807800325e42339)
         .setOverlay(OverlayTexture.NO_OVERLAY)
         .setLight(15728880)
         .setNormal(arg0_m1807800325e42339, 0.0F, 1.0F, 0.0F);
   }

   @Override
   public int getViewDistance() {
      return 256;
   }
}
