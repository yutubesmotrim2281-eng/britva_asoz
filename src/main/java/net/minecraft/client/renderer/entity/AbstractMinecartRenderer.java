package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Objects;
import net.minecraft.client.model.MinecartModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.state.MinecartRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.entity.vehicle.NewMinecartBehavior;
import net.minecraft.world.entity.vehicle.OldMinecartBehavior;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.mojang.math.Axis;

@OnlyIn(Dist.CLIENT)
public abstract class AbstractMinecartRenderer<T extends AbstractMinecart, S extends MinecartRenderState> extends EntityRenderer<T, S> {
   private static final ResourceLocation MINECART_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/minecart.png");
   protected final MinecartModel model;
   private final BlockRenderDispatcher blockRenderer;

   public Vec3 getRenderOffset(S arg0_m5f0697d494973496) {
      Vec3 local2_1_m5f0697d494973496 = super.getRenderOffset(arg0_m5f0697d494973496);
      return arg0_m5f0697d494973496.isNewRender && arg0_m5f0697d494973496.renderPos != null
         ? local2_1_m5f0697d494973496.add(
            arg0_m5f0697d494973496.renderPos.x - arg0_m5f0697d494973496.x,
            arg0_m5f0697d494973496.renderPos.y - arg0_m5f0697d494973496.y,
            arg0_m5f0697d494973496.renderPos.z - arg0_m5f0697d494973496.z
         )
         : local2_1_m5f0697d494973496;
   }

   public void render(S arg0_medc9912ce0af769a, PoseStack arg1_medc9912ce0af769a, MultiBufferSource arg2_medc9912ce0af769a, int arg3_medc9912ce0af769a) {
      super.render(arg0_medc9912ce0af769a, arg1_medc9912ce0af769a, arg2_medc9912ce0af769a, arg3_medc9912ce0af769a);
      arg1_medc9912ce0af769a.pushPose();
      long local5_1_medc9912ce0af769a = arg0_medc9912ce0af769a.offsetSeed;
      float local7_2_medc9912ce0af769a = (((float)(local5_1_medc9912ce0af769a >> 16 & 7L) + 0.5F) / 8.0F - 0.5F) * 0.004F;
      float local8_3_medc9912ce0af769a = (((float)(local5_1_medc9912ce0af769a >> 20 & 7L) + 0.5F) / 8.0F - 0.5F) * 0.004F;
      float local9_4_medc9912ce0af769a = (((float)(local5_1_medc9912ce0af769a >> 24 & 7L) + 0.5F) / 8.0F - 0.5F) * 0.004F;
      arg1_medc9912ce0af769a.translate(local7_2_medc9912ce0af769a, local8_3_medc9912ce0af769a, local9_4_medc9912ce0af769a);
      if (arg0_medc9912ce0af769a.isNewRender) {
         newRender(arg0_medc9912ce0af769a, arg1_medc9912ce0af769a);
      } else {
         oldRender(arg0_medc9912ce0af769a, arg1_medc9912ce0af769a);
      }

      float local10_7_medc9912ce0af769a = arg0_medc9912ce0af769a.hurtTime;
      if (local10_7_medc9912ce0af769a > 0.0F) {
         arg1_medc9912ce0af769a.mulPose(
            com.mojang.math.Axis.XP
               .rotationDegrees(
                  Mth.sin(local10_7_medc9912ce0af769a)
                     * local10_7_medc9912ce0af769a
                     * arg0_medc9912ce0af769a.damageTime
                     / 10.0F
                     * arg0_medc9912ce0af769a.hurtDir
               )
         );
      }

      BlockState local11_9_medc9912ce0af769a = arg0_medc9912ce0af769a.displayBlockState;
      if (local11_9_medc9912ce0af769a.getRenderShape() != RenderShape.INVISIBLE) {
         arg1_medc9912ce0af769a.pushPose();
         float local12_10_medc9912ce0af769a = 0.75F;
         arg1_medc9912ce0af769a.scale(0.75F, 0.75F, 0.75F);
         arg1_medc9912ce0af769a.translate(-0.5F, (arg0_medc9912ce0af769a.displayOffset - 8) / 16.0F, 0.5F);
         arg1_medc9912ce0af769a.mulPose(com.mojang.math.Axis.YP.rotationDegrees(90.0F));
         this.renderMinecartContents(
            arg0_medc9912ce0af769a, local11_9_medc9912ce0af769a, arg1_medc9912ce0af769a, arg2_medc9912ce0af769a, arg3_medc9912ce0af769a
         );
         arg1_medc9912ce0af769a.popPose();
      }

      arg1_medc9912ce0af769a.scale(-1.0F, -1.0F, 1.0F);
      this.model.setupAnim(arg0_medc9912ce0af769a);
      VertexConsumer local12_12_medc9912ce0af769a = arg2_medc9912ce0af769a.getBuffer(this.model.renderType(MINECART_LOCATION));
      this.model.renderToBuffer(arg1_medc9912ce0af769a, local12_12_medc9912ce0af769a, arg3_medc9912ce0af769a, OverlayTexture.NO_OVERLAY);
      arg1_medc9912ce0af769a.popPose();
   }

   private static <S extends MinecartRenderState> void newRender(S arg0_m307b51724a3296b9, PoseStack arg1_m307b51724a3296b9) {
      arg1_m307b51724a3296b9.mulPose(com.mojang.math.Axis.YP.rotationDegrees(arg0_m307b51724a3296b9.yRot));
      arg1_m307b51724a3296b9.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(-arg0_m307b51724a3296b9.xRot));
      arg1_m307b51724a3296b9.translate(0.0F, 0.375F, 0.0F);
   }

   protected void renderMinecartContents(
      S arg0_md3db6fb96dafa842,
      BlockState arg1_md3db6fb96dafa842,
      PoseStack arg2_md3db6fb96dafa842,
      MultiBufferSource arg3_md3db6fb96dafa842,
      int arg4_md3db6fb96dafa842
   ) {
      this.blockRenderer
         .renderSingleBlock(arg1_md3db6fb96dafa842, arg2_md3db6fb96dafa842, arg3_md3db6fb96dafa842, arg4_md3db6fb96dafa842, OverlayTexture.NO_OVERLAY);
   }

   private static <S extends MinecartRenderState> void oldRender(S arg0_me928d819f732b2ae, PoseStack arg1_me928d819f732b2ae) {
      double local2_1_me928d819f732b2ae = arg0_me928d819f732b2ae.x;
      double local4_2_me928d819f732b2ae = arg0_me928d819f732b2ae.y;
      double local6_3_me928d819f732b2ae = arg0_me928d819f732b2ae.z;
      float local8_4_me928d819f732b2ae = arg0_me928d819f732b2ae.xRot;
      float local9_5_me928d819f732b2ae = arg0_me928d819f732b2ae.yRot;
      if (arg0_me928d819f732b2ae.posOnRail != null && arg0_me928d819f732b2ae.frontPos != null && arg0_me928d819f732b2ae.backPos != null) {
         Vec3 local10_6_me928d819f732b2ae = arg0_me928d819f732b2ae.frontPos;
         Vec3 local11_7_me928d819f732b2ae = arg0_me928d819f732b2ae.backPos;
         arg1_me928d819f732b2ae.translate(
            arg0_me928d819f732b2ae.posOnRail.x - local2_1_me928d819f732b2ae,
            (local10_6_me928d819f732b2ae.y + local11_7_me928d819f732b2ae.y) / 2.0 - local4_2_me928d819f732b2ae,
            arg0_me928d819f732b2ae.posOnRail.z - local6_3_me928d819f732b2ae
         );
         Vec3 local12_8_me928d819f732b2ae = local11_7_me928d819f732b2ae.add(
            -local10_6_me928d819f732b2ae.x, -local10_6_me928d819f732b2ae.y, -local10_6_me928d819f732b2ae.z
         );
         if (local12_8_me928d819f732b2ae.length() != 0.0) {
            local12_8_me928d819f732b2ae = local12_8_me928d819f732b2ae.normalize();
            local9_5_me928d819f732b2ae = (float)(Math.atan2(local12_8_me928d819f732b2ae.z, local12_8_me928d819f732b2ae.x) * 180.0 / Math.PI);
            local8_4_me928d819f732b2ae = (float)(Math.atan(local12_8_me928d819f732b2ae.y) * 73.0);
         }
      }

      arg1_me928d819f732b2ae.translate(0.0F, 0.375F, 0.0F);
      arg1_me928d819f732b2ae.mulPose(com.mojang.math.Axis.YP.rotationDegrees(180.0F - local9_5_me928d819f732b2ae));
      arg1_me928d819f732b2ae.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(-local8_4_me928d819f732b2ae));
   }

   private static <T extends AbstractMinecart, S extends MinecartRenderState> void newExtractState(
      T arg0_m932c350fbc3cf060, NewMinecartBehavior arg1_m932c350fbc3cf060, S arg2_m932c350fbc3cf060, float arg3_m932c350fbc3cf060
   ) {
      if (arg1_m932c350fbc3cf060.cartHasPosRotLerp()) {
         arg2_m932c350fbc3cf060.renderPos = arg1_m932c350fbc3cf060.getCartLerpPosition(arg3_m932c350fbc3cf060);
         arg2_m932c350fbc3cf060.xRot = arg1_m932c350fbc3cf060.getCartLerpXRot(arg3_m932c350fbc3cf060);
         arg2_m932c350fbc3cf060.yRot = arg1_m932c350fbc3cf060.getCartLerpYRot(arg3_m932c350fbc3cf060);
      } else {
         arg2_m932c350fbc3cf060.renderPos = null;
         arg2_m932c350fbc3cf060.xRot = arg0_m932c350fbc3cf060.getXRot();
         arg2_m932c350fbc3cf060.yRot = arg0_m932c350fbc3cf060.getYRot();
      }
   }

   public AbstractMinecartRenderer(EntityRendererProvider.Context arg0_m7d77d0e5c25c4042, ModelLayerLocation arg1_m7d77d0e5c25c4042) {
      super(arg0_m7d77d0e5c25c4042);
      this.shadowRadius = 0.7F;
      this.model = new MinecartModel(arg0_m7d77d0e5c25c4042.bakeLayer(arg1_m7d77d0e5c25c4042));
      this.blockRenderer = arg0_m7d77d0e5c25c4042.getBlockRenderDispatcher();
   }

   public void extractRenderState(T arg0_m9c059cae83f07a66, S arg1_m9c059cae83f07a66, float arg2_m9c059cae83f07a66) {
      super.extractRenderState(arg0_m9c059cae83f07a66, arg1_m9c059cae83f07a66, arg2_m9c059cae83f07a66);
      if (arg0_m9c059cae83f07a66.getBehavior() instanceof NewMinecartBehavior local4_1_m9c059cae83f07a66) {
         newExtractState(arg0_m9c059cae83f07a66, local4_1_m9c059cae83f07a66, arg1_m9c059cae83f07a66, arg2_m9c059cae83f07a66);
         arg1_m9c059cae83f07a66.isNewRender = true;
      } else if (arg0_m9c059cae83f07a66.getBehavior() instanceof OldMinecartBehavior local5_3_m9c059cae83f07a66) {
         oldExtractState(arg0_m9c059cae83f07a66, local5_3_m9c059cae83f07a66, arg1_m9c059cae83f07a66, arg2_m9c059cae83f07a66);
         arg1_m9c059cae83f07a66.isNewRender = false;
      }

      long local4_5_m9c059cae83f07a66 = arg0_m9c059cae83f07a66.getId() * 493286711L;
      arg1_m9c059cae83f07a66.offsetSeed = local4_5_m9c059cae83f07a66 * local4_5_m9c059cae83f07a66 * 4392167121L + local4_5_m9c059cae83f07a66 * 98761L;
      arg1_m9c059cae83f07a66.hurtTime = arg0_m9c059cae83f07a66.getHurtTime() - arg2_m9c059cae83f07a66;
      arg1_m9c059cae83f07a66.hurtDir = arg0_m9c059cae83f07a66.getHurtDir();
      arg1_m9c059cae83f07a66.damageTime = Math.max(arg0_m9c059cae83f07a66.getDamage() - arg2_m9c059cae83f07a66, 0.0F);
      arg1_m9c059cae83f07a66.displayOffset = arg0_m9c059cae83f07a66.getDisplayOffset();
      arg1_m9c059cae83f07a66.displayBlockState = arg0_m9c059cae83f07a66.getDisplayBlockState();
   }

   protected AABB getBoundingBoxForCulling(T arg0_mb1d0ad59bfa515f9) {
      AABB local2_1_mb1d0ad59bfa515f9 = super.getBoundingBoxForCulling(arg0_mb1d0ad59bfa515f9);
      return arg0_mb1d0ad59bfa515f9.hasCustomDisplay()
         ? local2_1_mb1d0ad59bfa515f9.inflate(Math.abs(arg0_mb1d0ad59bfa515f9.getDisplayOffset()) / 16.0)
         : local2_1_mb1d0ad59bfa515f9;
   }

   private static <T extends AbstractMinecart, S extends MinecartRenderState> void oldExtractState(
      T arg0_mbc836a46cf8406a1, OldMinecartBehavior arg1_mbc836a46cf8406a1, S arg2_mbc836a46cf8406a1, float arg3_mbc836a46cf8406a1
   ) {
      float local4_1_mbc836a46cf8406a1 = 0.3F;
      arg2_mbc836a46cf8406a1.xRot = arg0_mbc836a46cf8406a1.getXRot(arg3_mbc836a46cf8406a1);
      arg2_mbc836a46cf8406a1.yRot = arg0_mbc836a46cf8406a1.getYRot(arg3_mbc836a46cf8406a1);
      double local5_2_mbc836a46cf8406a1 = arg2_mbc836a46cf8406a1.x;
      double local7_3_mbc836a46cf8406a1 = arg2_mbc836a46cf8406a1.y;
      double local9_4_mbc836a46cf8406a1 = arg2_mbc836a46cf8406a1.z;
      Vec3 local11_5_mbc836a46cf8406a1 = arg1_mbc836a46cf8406a1.getPos(local5_2_mbc836a46cf8406a1, local7_3_mbc836a46cf8406a1, local9_4_mbc836a46cf8406a1);
      if (local11_5_mbc836a46cf8406a1 != null) {
         arg2_mbc836a46cf8406a1.posOnRail = local11_5_mbc836a46cf8406a1;
         Vec3 local12_6_mbc836a46cf8406a1 = arg1_mbc836a46cf8406a1.getPosOffs(
            local5_2_mbc836a46cf8406a1, local7_3_mbc836a46cf8406a1, local9_4_mbc836a46cf8406a1, 0.3F
         );
         Vec3 local13_7_mbc836a46cf8406a1 = arg1_mbc836a46cf8406a1.getPosOffs(
            local5_2_mbc836a46cf8406a1, local7_3_mbc836a46cf8406a1, local9_4_mbc836a46cf8406a1, -0.3F
         );
         arg2_mbc836a46cf8406a1.frontPos = Objects.requireNonNullElse(local12_6_mbc836a46cf8406a1, local11_5_mbc836a46cf8406a1);
         arg2_mbc836a46cf8406a1.backPos = Objects.requireNonNullElse(local13_7_mbc836a46cf8406a1, local11_5_mbc836a46cf8406a1);
      } else {
         arg2_mbc836a46cf8406a1.posOnRail = null;
         arg2_mbc836a46cf8406a1.frontPos = null;
         arg2_mbc836a46cf8406a1.backPos = null;
      }
   }
}
