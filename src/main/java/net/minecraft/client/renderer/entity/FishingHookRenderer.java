package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.state.FishingHookRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.world.item.FishingRodItem;

@OnlyIn(Dist.CLIENT)
public class FishingHookRenderer extends EntityRenderer<FishingHook, FishingHookRenderState> {
   private static final ResourceLocation TEXTURE_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/fishing_hook.png");
   private static final RenderType RENDER_TYPE = RenderType.entityCutout(TEXTURE_LOCATION);
   private static final double VIEW_BOBBING_SCALE = 960.0;

   public void render(
      FishingHookRenderState arg0_me01e4284fb7e0539, PoseStack arg1_me01e4284fb7e0539, MultiBufferSource arg2_me01e4284fb7e0539, int arg3_me01e4284fb7e0539
   ) {
      arg1_me01e4284fb7e0539.pushPose();
      arg1_me01e4284fb7e0539.pushPose();
      arg1_me01e4284fb7e0539.scale(0.5F, 0.5F, 0.5F);
      arg1_me01e4284fb7e0539.mulPose(this.entityRenderDispatcher.cameraOrientation());
      PoseStack.Pose local5_1_me01e4284fb7e0539 = arg1_me01e4284fb7e0539.last();
      VertexConsumer local6_2_me01e4284fb7e0539 = arg2_me01e4284fb7e0539.getBuffer(RENDER_TYPE);
      vertex(local6_2_me01e4284fb7e0539, local5_1_me01e4284fb7e0539, arg3_me01e4284fb7e0539, 0.0F, 0, 0, 1);
      vertex(local6_2_me01e4284fb7e0539, local5_1_me01e4284fb7e0539, arg3_me01e4284fb7e0539, 1.0F, 0, 1, 1);
      vertex(local6_2_me01e4284fb7e0539, local5_1_me01e4284fb7e0539, arg3_me01e4284fb7e0539, 1.0F, 1, 1, 0);
      vertex(local6_2_me01e4284fb7e0539, local5_1_me01e4284fb7e0539, arg3_me01e4284fb7e0539, 0.0F, 1, 0, 0);
      arg1_me01e4284fb7e0539.popPose();
      float local7_3_me01e4284fb7e0539 = (float)arg0_me01e4284fb7e0539.lineOriginOffset.x;
      float local8_4_me01e4284fb7e0539 = (float)arg0_me01e4284fb7e0539.lineOriginOffset.y;
      float local9_5_me01e4284fb7e0539 = (float)arg0_me01e4284fb7e0539.lineOriginOffset.z;
      VertexConsumer local10_6_me01e4284fb7e0539 = arg2_me01e4284fb7e0539.getBuffer(RenderType.lineStrip());
      PoseStack.Pose local11_7_me01e4284fb7e0539 = arg1_me01e4284fb7e0539.last();
      int local12_8_me01e4284fb7e0539 = 16;

      for (int local13_9_me01e4284fb7e0539 = 0; local13_9_me01e4284fb7e0539 <= 16; local13_9_me01e4284fb7e0539++) {
         stringVertex(
            local7_3_me01e4284fb7e0539,
            local8_4_me01e4284fb7e0539,
            local9_5_me01e4284fb7e0539,
            local10_6_me01e4284fb7e0539,
            local11_7_me01e4284fb7e0539,
            fraction(local13_9_me01e4284fb7e0539, 16),
            fraction(local13_9_me01e4284fb7e0539 + 1, 16)
         );
      }

      arg1_me01e4284fb7e0539.popPose();
      super.render(arg0_me01e4284fb7e0539, arg1_me01e4284fb7e0539, arg2_me01e4284fb7e0539, arg3_me01e4284fb7e0539);
   }

   public void extractRenderState(FishingHook arg0_m2ef8223049dbbcb8, FishingHookRenderState arg1_m2ef8223049dbbcb8, float arg2_m2ef8223049dbbcb8) {
      super.extractRenderState(arg0_m2ef8223049dbbcb8, arg1_m2ef8223049dbbcb8, arg2_m2ef8223049dbbcb8);
      Player local4_1_m2ef8223049dbbcb8 = arg0_m2ef8223049dbbcb8.getPlayerOwner();
      if (local4_1_m2ef8223049dbbcb8 == null) {
         arg1_m2ef8223049dbbcb8.lineOriginOffset = Vec3.ZERO;
      } else {
         float local5_3_m2ef8223049dbbcb8 = local4_1_m2ef8223049dbbcb8.getAttackAnim(arg2_m2ef8223049dbbcb8);
         float local6_4_m2ef8223049dbbcb8 = Mth.sin(Mth.sqrt(local5_3_m2ef8223049dbbcb8) * (float) Math.PI);
         Vec3 local7_5_m2ef8223049dbbcb8 = this.getPlayerHandPos(local4_1_m2ef8223049dbbcb8, local6_4_m2ef8223049dbbcb8, arg2_m2ef8223049dbbcb8);
         Vec3 local8_6_m2ef8223049dbbcb8 = arg0_m2ef8223049dbbcb8.getPosition(arg2_m2ef8223049dbbcb8).add(0.0, 0.25, 0.0);
         arg1_m2ef8223049dbbcb8.lineOriginOffset = local7_5_m2ef8223049dbbcb8.subtract(local8_6_m2ef8223049dbbcb8);
      }
   }

   public FishingHookRenderState createRenderState() {
      return new FishingHookRenderState();
   }

   public FishingHookRenderer(EntityRendererProvider.Context arg0_m5a317c997dca72ea) {
      super(arg0_m5a317c997dca72ea);
   }

   private Vec3 getPlayerHandPos(Player arg0_mbaf7c37b5f69d913, float arg1_mbaf7c37b5f69d913, float arg2_mbaf7c37b5f69d913) {
      int local4_3_mbaf7c37b5f69d913 = getHoldingArm(arg0_mbaf7c37b5f69d913) == HumanoidArm.RIGHT ? 1 : -1;
      if (this.entityRenderDispatcher.options.getCameraType().isFirstPerson() && arg0_mbaf7c37b5f69d913 == Minecraft.getInstance().player) {
         double local5_4_mbaf7c37b5f69d913 = 960.0 / this.entityRenderDispatcher.options.fov().get().intValue();
         Vec3 local7_5_mbaf7c37b5f69d913 = this.entityRenderDispatcher
            .camera
            .getNearPlane()
            .getPointOnPlane(local4_3_mbaf7c37b5f69d913 * 0.525F, -0.1F)
            .scale(local5_4_mbaf7c37b5f69d913)
            .yRot(arg1_mbaf7c37b5f69d913 * 0.5F)
            .xRot(-arg1_mbaf7c37b5f69d913 * 0.7F);
         return arg0_mbaf7c37b5f69d913.getEyePosition(arg2_mbaf7c37b5f69d913).add(local7_5_mbaf7c37b5f69d913);
      } else {
         float local5_7_mbaf7c37b5f69d913 = Mth.lerp(arg2_mbaf7c37b5f69d913, arg0_mbaf7c37b5f69d913.yBodyRotO, arg0_mbaf7c37b5f69d913.yBodyRot)
            * (float) (Math.PI / 180.0);
         double local6_8_mbaf7c37b5f69d913 = Mth.sin(local5_7_mbaf7c37b5f69d913);
         double local8_9_mbaf7c37b5f69d913 = Mth.cos(local5_7_mbaf7c37b5f69d913);
         float local10_10_mbaf7c37b5f69d913 = arg0_mbaf7c37b5f69d913.getScale();
         double local11_11_mbaf7c37b5f69d913 = local4_3_mbaf7c37b5f69d913 * 0.35 * local10_10_mbaf7c37b5f69d913;
         double local13_12_mbaf7c37b5f69d913 = 0.8 * local10_10_mbaf7c37b5f69d913;
         float local15_15_mbaf7c37b5f69d913 = arg0_mbaf7c37b5f69d913.isCrouching() ? -0.1875F : 0.0F;
         return arg0_mbaf7c37b5f69d913.getEyePosition(arg2_mbaf7c37b5f69d913)
            .add(
               -local8_9_mbaf7c37b5f69d913 * local11_11_mbaf7c37b5f69d913 - local6_8_mbaf7c37b5f69d913 * local13_12_mbaf7c37b5f69d913,
               local15_15_mbaf7c37b5f69d913 - 0.45 * local10_10_mbaf7c37b5f69d913,
               -local6_8_mbaf7c37b5f69d913 * local11_11_mbaf7c37b5f69d913 + local8_9_mbaf7c37b5f69d913 * local13_12_mbaf7c37b5f69d913
            );
      }
   }

   private static void stringVertex(
      float arg0_m7420cbe305c2a9b7,
      float arg1_m7420cbe305c2a9b7,
      float arg2_m7420cbe305c2a9b7,
      VertexConsumer arg3_m7420cbe305c2a9b7,
      PoseStack.Pose arg4_m7420cbe305c2a9b7,
      float arg5_m7420cbe305c2a9b7,
      float arg6_m7420cbe305c2a9b7
   ) {
      float local7_1_m7420cbe305c2a9b7 = arg0_m7420cbe305c2a9b7 * arg5_m7420cbe305c2a9b7;
      float local8_2_m7420cbe305c2a9b7 = arg1_m7420cbe305c2a9b7 * (arg5_m7420cbe305c2a9b7 * arg5_m7420cbe305c2a9b7 + arg5_m7420cbe305c2a9b7) * 0.5F + 0.25F;
      float local9_3_m7420cbe305c2a9b7 = arg2_m7420cbe305c2a9b7 * arg5_m7420cbe305c2a9b7;
      float local10_4_m7420cbe305c2a9b7 = arg0_m7420cbe305c2a9b7 * arg6_m7420cbe305c2a9b7 - local7_1_m7420cbe305c2a9b7;
      float local11_5_m7420cbe305c2a9b7 = arg1_m7420cbe305c2a9b7 * (arg6_m7420cbe305c2a9b7 * arg6_m7420cbe305c2a9b7 + arg6_m7420cbe305c2a9b7) * 0.5F
         + 0.25F
         - local8_2_m7420cbe305c2a9b7;
      float local12_6_m7420cbe305c2a9b7 = arg2_m7420cbe305c2a9b7 * arg6_m7420cbe305c2a9b7 - local9_3_m7420cbe305c2a9b7;
      float local13_7_m7420cbe305c2a9b7 = Mth.sqrt(
         local10_4_m7420cbe305c2a9b7 * local10_4_m7420cbe305c2a9b7
            + local11_5_m7420cbe305c2a9b7 * local11_5_m7420cbe305c2a9b7
            + local12_6_m7420cbe305c2a9b7 * local12_6_m7420cbe305c2a9b7
      );
      local10_4_m7420cbe305c2a9b7 /= local13_7_m7420cbe305c2a9b7;
      local11_5_m7420cbe305c2a9b7 /= local13_7_m7420cbe305c2a9b7;
      local12_6_m7420cbe305c2a9b7 /= local13_7_m7420cbe305c2a9b7;
      arg3_m7420cbe305c2a9b7.addVertex(arg4_m7420cbe305c2a9b7, local7_1_m7420cbe305c2a9b7, local8_2_m7420cbe305c2a9b7, local9_3_m7420cbe305c2a9b7)
         .setColor(-16777216)
         .setNormal(arg4_m7420cbe305c2a9b7, local10_4_m7420cbe305c2a9b7, local11_5_m7420cbe305c2a9b7, local12_6_m7420cbe305c2a9b7);
   }

   private static void vertex(
      VertexConsumer arg0_mc734a2a179261271,
      PoseStack.Pose arg1_mc734a2a179261271,
      int arg2_mc734a2a179261271,
      float arg3_mc734a2a179261271,
      int arg4_mc734a2a179261271,
      int arg5_mc734a2a179261271,
      int arg6_mc734a2a179261271
   ) {
      arg0_mc734a2a179261271.addVertex(arg1_mc734a2a179261271, arg3_mc734a2a179261271 - 0.5F, arg4_mc734a2a179261271 - 0.5F, 0.0F)
         .setColor(-1)
         .setUv(arg5_mc734a2a179261271, arg6_mc734a2a179261271)
         .setOverlay(OverlayTexture.NO_OVERLAY)
         .setLight(arg2_mc734a2a179261271)
         .setNormal(arg1_mc734a2a179261271, 0.0F, 1.0F, 0.0F);
   }

   public static HumanoidArm getHoldingArm(Player arg0_m2a8b73531a55520f) {
      return arg0_m2a8b73531a55520f.getMainHandItem().getItem() instanceof net.minecraft.world.item.FishingRodItem
         ? arg0_m2a8b73531a55520f.getMainArm()
         : arg0_m2a8b73531a55520f.getMainArm().getOpposite();
   }

   private static float fraction(int arg0_m91f3f06610cf4d1b, int arg1_m91f3f06610cf4d1b) {
      return (float)arg0_m91f3f06610cf4d1b / arg1_m91f3f06610cf4d1b;
   }

   protected boolean affectedByCulling(FishingHook arg0_mad03390f583515a7) {
      return false;
   }

   public boolean shouldRender(
      FishingHook arg0_mfad9b9ffdf59f72c,
      Frustum arg1_mfad9b9ffdf59f72c,
      double arg2_mfad9b9ffdf59f72c,
      double arg3_mfad9b9ffdf59f72c,
      double arg4_mfad9b9ffdf59f72c
   ) {
      return super.shouldRender(arg0_mfad9b9ffdf59f72c, arg1_mfad9b9ffdf59f72c, arg2_mfad9b9ffdf59f72c, arg3_mfad9b9ffdf59f72c, arg4_mfad9b9ffdf59f72c)
         && arg0_mfad9b9ffdf59f72c.getPlayerOwner() != null;
   }
}
