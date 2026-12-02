package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.dragon.EnderDragonModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.state.EnderDragonRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.enderdragon.phases.DragonPhaseInstance;
import net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.EndPodiumFeature;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import com.mojang.math.Axis;

@OnlyIn(Dist.CLIENT)
public class EnderDragonRenderer extends EntityRenderer<EnderDragon, EnderDragonRenderState> {
   public static final ResourceLocation CRYSTAL_BEAM_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/end_crystal/end_crystal_beam.png");
   private static final ResourceLocation DRAGON_EXPLODING_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/enderdragon/dragon_exploding.png");
   private static final ResourceLocation DRAGON_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/enderdragon/dragon.png");
   private static final ResourceLocation DRAGON_EYES_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/enderdragon/dragon_eyes.png");
   private static final RenderType RENDER_TYPE = RenderType.entityCutoutNoCull(DRAGON_LOCATION);
   private static final RenderType DECAL = RenderType.entityDecal(DRAGON_LOCATION);
   private static final RenderType EYES = RenderType.eyes(DRAGON_EYES_LOCATION);
   private static final RenderType BEAM = RenderType.entitySmoothCutout(CRYSTAL_BEAM_LOCATION);
   private static final float HALF_SQRT_3 = (float)(Math.sqrt(3.0) / 2.0);
   private final EnderDragonModel model;

   public void extractRenderState(EnderDragon arg0_mc941c0575664bdf4, EnderDragonRenderState arg1_mc941c0575664bdf4, float arg2_mc941c0575664bdf4) {
      super.extractRenderState(arg0_mc941c0575664bdf4, arg1_mc941c0575664bdf4, arg2_mc941c0575664bdf4);
      arg1_mc941c0575664bdf4.flapTime = Mth.lerp(arg2_mc941c0575664bdf4, arg0_mc941c0575664bdf4.oFlapTime, arg0_mc941c0575664bdf4.flapTime);
      arg1_mc941c0575664bdf4.deathTime = arg0_mc941c0575664bdf4.dragonDeathTime > 0 ? arg0_mc941c0575664bdf4.dragonDeathTime + arg2_mc941c0575664bdf4 : 0.0F;
      arg1_mc941c0575664bdf4.hasRedOverlay = arg0_mc941c0575664bdf4.hurtTime > 0;
      EndCrystal local4_5_mc941c0575664bdf4 = arg0_mc941c0575664bdf4.nearestCrystal;
      if (local4_5_mc941c0575664bdf4 != null) {
         Vec3 local5_6_mc941c0575664bdf4 = local4_5_mc941c0575664bdf4.getPosition(arg2_mc941c0575664bdf4)
            .add(0.0, EndCrystalRenderer.getY(local4_5_mc941c0575664bdf4.time + arg2_mc941c0575664bdf4), 0.0);
         arg1_mc941c0575664bdf4.beamOffset = local5_6_mc941c0575664bdf4.subtract(arg0_mc941c0575664bdf4.getPosition(arg2_mc941c0575664bdf4));
      } else {
         arg1_mc941c0575664bdf4.beamOffset = null;
      }

      DragonPhaseInstance local5_10_mc941c0575664bdf4 = arg0_mc941c0575664bdf4.getPhaseManager().getCurrentPhase();
      arg1_mc941c0575664bdf4.isLandingOrTakingOff = local5_10_mc941c0575664bdf4 == EnderDragonPhase.LANDING
         || local5_10_mc941c0575664bdf4 == EnderDragonPhase.TAKEOFF;
      arg1_mc941c0575664bdf4.isSitting = local5_10_mc941c0575664bdf4.isSitting();
      BlockPos local6_14_mc941c0575664bdf4 = arg0_mc941c0575664bdf4.level()
         .getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, EndPodiumFeature.getLocation(arg0_mc941c0575664bdf4.getFightOrigin()));
      arg1_mc941c0575664bdf4.distanceToEgg = local6_14_mc941c0575664bdf4.distToCenterSqr(arg0_mc941c0575664bdf4.position());
      arg1_mc941c0575664bdf4.partialTicks = arg0_mc941c0575664bdf4.isDeadOrDying() ? 0.0F : arg2_mc941c0575664bdf4;
      arg1_mc941c0575664bdf4.flightHistory.copyFrom(arg0_mc941c0575664bdf4.flightHistory);
   }

   public static void renderCrystalBeams(
      float arg0_m39677ebd6769534c,
      float arg1_m39677ebd6769534c,
      float arg2_m39677ebd6769534c,
      float arg3_m39677ebd6769534c,
      PoseStack arg4_m39677ebd6769534c,
      MultiBufferSource arg5_m39677ebd6769534c,
      int arg6_m39677ebd6769534c
   ) {
      float local7_1_m39677ebd6769534c = Mth.sqrt(arg0_m39677ebd6769534c * arg0_m39677ebd6769534c + arg2_m39677ebd6769534c * arg2_m39677ebd6769534c);
      float local8_2_m39677ebd6769534c = Mth.sqrt(
         arg0_m39677ebd6769534c * arg0_m39677ebd6769534c + arg1_m39677ebd6769534c * arg1_m39677ebd6769534c + arg2_m39677ebd6769534c * arg2_m39677ebd6769534c
      );
      arg4_m39677ebd6769534c.pushPose();
      arg4_m39677ebd6769534c.translate(0.0F, 2.0F, 0.0F);
      arg4_m39677ebd6769534c.mulPose(com.mojang.math.Axis.YP.rotation((float)(-Math.atan2(arg2_m39677ebd6769534c, arg0_m39677ebd6769534c)) - (float) (Math.PI / 2)));
      arg4_m39677ebd6769534c.mulPose(com.mojang.math.Axis.XP.rotation((float)(-Math.atan2(local7_1_m39677ebd6769534c, arg1_m39677ebd6769534c)) - (float) (Math.PI / 2)));
      VertexConsumer local9_3_m39677ebd6769534c = arg5_m39677ebd6769534c.getBuffer(BEAM);
      float local10_4_m39677ebd6769534c = 0.0F - arg3_m39677ebd6769534c * 0.01F;
      float local11_5_m39677ebd6769534c = local8_2_m39677ebd6769534c / 32.0F - arg3_m39677ebd6769534c * 0.01F;
      int local12_6_m39677ebd6769534c = 8;
      float local13_7_m39677ebd6769534c = 0.0F;
      float local14_8_m39677ebd6769534c = 0.75F;
      float local15_9_m39677ebd6769534c = 0.0F;
      PoseStack.Pose local16_10_m39677ebd6769534c = arg4_m39677ebd6769534c.last();

      for (int local17_11_m39677ebd6769534c = 1; local17_11_m39677ebd6769534c <= 8; local17_11_m39677ebd6769534c++) {
         float local18_12_m39677ebd6769534c = Mth.sin(local17_11_m39677ebd6769534c * (float) (Math.PI * 2) / 8.0F) * 0.75F;
         float local19_13_m39677ebd6769534c = Mth.cos(local17_11_m39677ebd6769534c * (float) (Math.PI * 2) / 8.0F) * 0.75F;
         float local20_14_m39677ebd6769534c = local17_11_m39677ebd6769534c / 8.0F;
         local9_3_m39677ebd6769534c.addVertex(local16_10_m39677ebd6769534c, local13_7_m39677ebd6769534c * 0.2F, local14_8_m39677ebd6769534c * 0.2F, 0.0F)
            .setColor(-16777216)
            .setUv(local15_9_m39677ebd6769534c, local10_4_m39677ebd6769534c)
            .setOverlay(OverlayTexture.NO_OVERLAY)
            .setLight(arg6_m39677ebd6769534c)
            .setNormal(local16_10_m39677ebd6769534c, 0.0F, -1.0F, 0.0F);
         local9_3_m39677ebd6769534c.addVertex(
               local16_10_m39677ebd6769534c, local13_7_m39677ebd6769534c, local14_8_m39677ebd6769534c, local8_2_m39677ebd6769534c
            )
            .setColor(-1)
            .setUv(local15_9_m39677ebd6769534c, local11_5_m39677ebd6769534c)
            .setOverlay(OverlayTexture.NO_OVERLAY)
            .setLight(arg6_m39677ebd6769534c)
            .setNormal(local16_10_m39677ebd6769534c, 0.0F, -1.0F, 0.0F);
         local9_3_m39677ebd6769534c.addVertex(
               local16_10_m39677ebd6769534c, local18_12_m39677ebd6769534c, local19_13_m39677ebd6769534c, local8_2_m39677ebd6769534c
            )
            .setColor(-1)
            .setUv(local20_14_m39677ebd6769534c, local11_5_m39677ebd6769534c)
            .setOverlay(OverlayTexture.NO_OVERLAY)
            .setLight(arg6_m39677ebd6769534c)
            .setNormal(local16_10_m39677ebd6769534c, 0.0F, -1.0F, 0.0F);
         local9_3_m39677ebd6769534c.addVertex(local16_10_m39677ebd6769534c, local18_12_m39677ebd6769534c * 0.2F, local19_13_m39677ebd6769534c * 0.2F, 0.0F)
            .setColor(-16777216)
            .setUv(local20_14_m39677ebd6769534c, local10_4_m39677ebd6769534c)
            .setOverlay(OverlayTexture.NO_OVERLAY)
            .setLight(arg6_m39677ebd6769534c)
            .setNormal(local16_10_m39677ebd6769534c, 0.0F, -1.0F, 0.0F);
         local13_7_m39677ebd6769534c = local18_12_m39677ebd6769534c;
         local14_8_m39677ebd6769534c = local19_13_m39677ebd6769534c;
         local15_9_m39677ebd6769534c = local20_14_m39677ebd6769534c;
      }

      arg4_m39677ebd6769534c.popPose();
   }

   public void render(
      EnderDragonRenderState arg0_mfa8fe0514b2e629d, PoseStack arg1_mfa8fe0514b2e629d, MultiBufferSource arg2_mfa8fe0514b2e629d, int arg3_mfa8fe0514b2e629d
   ) {
      arg1_mfa8fe0514b2e629d.pushPose();
      float local5_1_mfa8fe0514b2e629d = arg0_mfa8fe0514b2e629d.getHistoricalPos(7).yRot();
      float local6_2_mfa8fe0514b2e629d = (float)(arg0_mfa8fe0514b2e629d.getHistoricalPos(5).y() - arg0_mfa8fe0514b2e629d.getHistoricalPos(10).y());
      arg1_mfa8fe0514b2e629d.mulPose(com.mojang.math.Axis.YP.rotationDegrees(-local5_1_mfa8fe0514b2e629d));
      arg1_mfa8fe0514b2e629d.mulPose(com.mojang.math.Axis.XP.rotationDegrees(local6_2_mfa8fe0514b2e629d * 10.0F));
      arg1_mfa8fe0514b2e629d.translate(0.0F, 0.0F, 1.0F);
      arg1_mfa8fe0514b2e629d.scale(-1.0F, -1.0F, 1.0F);
      arg1_mfa8fe0514b2e629d.translate(0.0F, -1.501F, 0.0F);
      this.model.setupAnim(arg0_mfa8fe0514b2e629d);
      if (arg0_mfa8fe0514b2e629d.deathTime > 0.0F) {
         float local7_3_mfa8fe0514b2e629d = arg0_mfa8fe0514b2e629d.deathTime / 200.0F;
         int local8_4_mfa8fe0514b2e629d = ARGB.color(Mth.floor(local7_3_mfa8fe0514b2e629d * 255.0F), -1);
         VertexConsumer local9_5_mfa8fe0514b2e629d = arg2_mfa8fe0514b2e629d.getBuffer(RenderType.dragonExplosionAlpha(DRAGON_EXPLODING_LOCATION));
         this.model
            .renderToBuffer(arg1_mfa8fe0514b2e629d, local9_5_mfa8fe0514b2e629d, arg3_mfa8fe0514b2e629d, OverlayTexture.NO_OVERLAY, local8_4_mfa8fe0514b2e629d);
         VertexConsumer local10_6_mfa8fe0514b2e629d = arg2_mfa8fe0514b2e629d.getBuffer(DECAL);
         this.model
            .renderToBuffer(
               arg1_mfa8fe0514b2e629d, local10_6_mfa8fe0514b2e629d, arg3_mfa8fe0514b2e629d, OverlayTexture.pack(0.0F, arg0_mfa8fe0514b2e629d.hasRedOverlay)
            );
      } else {
         VertexConsumer local7_9_mfa8fe0514b2e629d = arg2_mfa8fe0514b2e629d.getBuffer(RENDER_TYPE);
         this.model
            .renderToBuffer(
               arg1_mfa8fe0514b2e629d, local7_9_mfa8fe0514b2e629d, arg3_mfa8fe0514b2e629d, OverlayTexture.pack(0.0F, arg0_mfa8fe0514b2e629d.hasRedOverlay)
            );
      }

      VertexConsumer local7_11_mfa8fe0514b2e629d = arg2_mfa8fe0514b2e629d.getBuffer(EYES);
      this.model.renderToBuffer(arg1_mfa8fe0514b2e629d, local7_11_mfa8fe0514b2e629d, arg3_mfa8fe0514b2e629d, OverlayTexture.NO_OVERLAY);
      if (arg0_mfa8fe0514b2e629d.deathTime > 0.0F) {
         float local8_12_mfa8fe0514b2e629d = arg0_mfa8fe0514b2e629d.deathTime / 200.0F;
         arg1_mfa8fe0514b2e629d.pushPose();
         arg1_mfa8fe0514b2e629d.translate(0.0F, -1.0F, -2.0F);
         renderRays(arg1_mfa8fe0514b2e629d, local8_12_mfa8fe0514b2e629d, arg2_mfa8fe0514b2e629d.getBuffer(RenderType.dragonRays()));
         renderRays(arg1_mfa8fe0514b2e629d, local8_12_mfa8fe0514b2e629d, arg2_mfa8fe0514b2e629d.getBuffer(RenderType.dragonRaysDepth()));
         arg1_mfa8fe0514b2e629d.popPose();
      }

      arg1_mfa8fe0514b2e629d.popPose();
      if (arg0_mfa8fe0514b2e629d.beamOffset != null) {
         renderCrystalBeams(
            (float)arg0_mfa8fe0514b2e629d.beamOffset.x,
            (float)arg0_mfa8fe0514b2e629d.beamOffset.y,
            (float)arg0_mfa8fe0514b2e629d.beamOffset.z,
            arg0_mfa8fe0514b2e629d.ageInTicks,
            arg1_mfa8fe0514b2e629d,
            arg2_mfa8fe0514b2e629d,
            arg3_mfa8fe0514b2e629d
         );
      }

      super.render(arg0_mfa8fe0514b2e629d, arg1_mfa8fe0514b2e629d, arg2_mfa8fe0514b2e629d, arg3_mfa8fe0514b2e629d);
   }

   public EnderDragonRenderState createRenderState() {
      return new EnderDragonRenderState();
   }

   private static void renderRays(PoseStack arg0_m5803aa7ef0a9205c, float arg1_m5803aa7ef0a9205c, VertexConsumer arg2_m5803aa7ef0a9205c) {
      arg0_m5803aa7ef0a9205c.pushPose();
      float local3_3_m5803aa7ef0a9205c = Math.min(arg1_m5803aa7ef0a9205c > 0.8F ? (arg1_m5803aa7ef0a9205c - 0.8F) / 0.2F : 0.0F, 1.0F);
      int local4_4_m5803aa7ef0a9205c = ARGB.colorFromFloat(1.0F - local3_3_m5803aa7ef0a9205c, 1.0F, 1.0F, 1.0F);
      int local5_5_m5803aa7ef0a9205c = 16711935;
      RandomSource local6_6_m5803aa7ef0a9205c = RandomSource.create(432L);
      Vector3f local7_7_m5803aa7ef0a9205c = new Vector3f();
      Vector3f local8_8_m5803aa7ef0a9205c = new Vector3f();
      Vector3f local9_9_m5803aa7ef0a9205c = new Vector3f();
      Vector3f local10_10_m5803aa7ef0a9205c = new Vector3f();
      Quaternionf local11_11_m5803aa7ef0a9205c = new Quaternionf();
      int local12_12_m5803aa7ef0a9205c = Mth.floor((arg1_m5803aa7ef0a9205c + arg1_m5803aa7ef0a9205c * arg1_m5803aa7ef0a9205c) / 2.0F * 60.0F);

      for (int local13_13_m5803aa7ef0a9205c = 0; local13_13_m5803aa7ef0a9205c < local12_12_m5803aa7ef0a9205c; local13_13_m5803aa7ef0a9205c++) {
         local11_11_m5803aa7ef0a9205c.rotationXYZ(
               local6_6_m5803aa7ef0a9205c.nextFloat() * (float) (Math.PI * 2),
               local6_6_m5803aa7ef0a9205c.nextFloat() * (float) (Math.PI * 2),
               local6_6_m5803aa7ef0a9205c.nextFloat() * (float) (Math.PI * 2)
            )
            .rotateXYZ(
               local6_6_m5803aa7ef0a9205c.nextFloat() * (float) (Math.PI * 2),
               local6_6_m5803aa7ef0a9205c.nextFloat() * (float) (Math.PI * 2),
               local6_6_m5803aa7ef0a9205c.nextFloat() * (float) (Math.PI * 2) + arg1_m5803aa7ef0a9205c * (float) (Math.PI / 2)
            );
         arg0_m5803aa7ef0a9205c.mulPose(local11_11_m5803aa7ef0a9205c);
         float local14_14_m5803aa7ef0a9205c = local6_6_m5803aa7ef0a9205c.nextFloat() * 20.0F + 5.0F + local3_3_m5803aa7ef0a9205c * 10.0F;
         float local15_15_m5803aa7ef0a9205c = local6_6_m5803aa7ef0a9205c.nextFloat() * 2.0F + 1.0F + local3_3_m5803aa7ef0a9205c * 2.0F;
         local8_8_m5803aa7ef0a9205c.set(-HALF_SQRT_3 * local15_15_m5803aa7ef0a9205c, local14_14_m5803aa7ef0a9205c, -0.5F * local15_15_m5803aa7ef0a9205c);
         local9_9_m5803aa7ef0a9205c.set(HALF_SQRT_3 * local15_15_m5803aa7ef0a9205c, local14_14_m5803aa7ef0a9205c, -0.5F * local15_15_m5803aa7ef0a9205c);
         local10_10_m5803aa7ef0a9205c.set(0.0F, local14_14_m5803aa7ef0a9205c, local15_15_m5803aa7ef0a9205c);
         PoseStack.Pose local16_16_m5803aa7ef0a9205c = arg0_m5803aa7ef0a9205c.last();
         arg2_m5803aa7ef0a9205c.addVertex(local16_16_m5803aa7ef0a9205c, local7_7_m5803aa7ef0a9205c).setColor(local4_4_m5803aa7ef0a9205c);
         arg2_m5803aa7ef0a9205c.addVertex(local16_16_m5803aa7ef0a9205c, local8_8_m5803aa7ef0a9205c).setColor(16711935);
         arg2_m5803aa7ef0a9205c.addVertex(local16_16_m5803aa7ef0a9205c, local9_9_m5803aa7ef0a9205c).setColor(16711935);
         arg2_m5803aa7ef0a9205c.addVertex(local16_16_m5803aa7ef0a9205c, local7_7_m5803aa7ef0a9205c).setColor(local4_4_m5803aa7ef0a9205c);
         arg2_m5803aa7ef0a9205c.addVertex(local16_16_m5803aa7ef0a9205c, local9_9_m5803aa7ef0a9205c).setColor(16711935);
         arg2_m5803aa7ef0a9205c.addVertex(local16_16_m5803aa7ef0a9205c, local10_10_m5803aa7ef0a9205c).setColor(16711935);
         arg2_m5803aa7ef0a9205c.addVertex(local16_16_m5803aa7ef0a9205c, local7_7_m5803aa7ef0a9205c).setColor(local4_4_m5803aa7ef0a9205c);
         arg2_m5803aa7ef0a9205c.addVertex(local16_16_m5803aa7ef0a9205c, local10_10_m5803aa7ef0a9205c).setColor(16711935);
         arg2_m5803aa7ef0a9205c.addVertex(local16_16_m5803aa7ef0a9205c, local8_8_m5803aa7ef0a9205c).setColor(16711935);
      }

      arg0_m5803aa7ef0a9205c.popPose();
   }

   public EnderDragonRenderer(EntityRendererProvider.Context arg0_m629e5eb8eed4887a) {
      super(arg0_m629e5eb8eed4887a);
      this.shadowRadius = 0.5F;
      this.model = new EnderDragonModel(arg0_m629e5eb8eed4887a.bakeLayer(ModelLayers.ENDER_DRAGON));
   }

   protected boolean affectedByCulling(EnderDragon arg0_m9c8a32e380fdea5c) {
      return false;
   }
}
