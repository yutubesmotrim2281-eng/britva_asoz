package net.minecraft.client.renderer;

import britva.client.module.impl.render.CustomWorld;
import britva.client.module.impl.render.SkyShader;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.joml.Vector3f;
import com.mojang.math.Axis;
import sg.ShaderPackManager;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;

@OnlyIn(Dist.CLIENT)
public class SkyRenderer implements AutoCloseable {
   private static final ResourceLocation SUN_LOCATION = ResourceLocation.withDefaultNamespace("textures/environment/sun.png");
   private static final ResourceLocation MOON_LOCATION = ResourceLocation.withDefaultNamespace("textures/environment/moon_phases.png");
   public static final ResourceLocation END_SKY_LOCATION = ResourceLocation.withDefaultNamespace("textures/environment/end_sky.png");
   private static final float SKY_DISC_RADIUS = 512.0F;
   private final VertexBuffer starBuffer = VertexBuffer.uploadStatic(VertexFormat.Mode.QUADS, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION, this::buildStars);
   private final VertexBuffer bottomSkyBuffer = VertexBuffer.uploadStatic(
      VertexFormat.Mode.TRIANGLE_FAN, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION, arg0_m26d4498e72d98944 -> this.buildSkyDisc(arg0_m26d4498e72d98944, -16.0F, -16.0F)
   );
   private static final float SKY_EDGE = -1012.0F;
   private final VertexBuffer topSkyLowered = VertexBuffer.uploadStatic(
      VertexFormat.Mode.TRIANGLE_FAN, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION, arg0_m1a1b640d3b110cb0 -> this.buildSkyDisc(arg0_m1a1b640d3b110cb0, 16.0F, -1012.0F)
   );
   private final VertexBuffer topSkyNormal = VertexBuffer.uploadStatic(
      VertexFormat.Mode.TRIANGLE_FAN, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION, arg0_m5dc10e18f2b69125 -> this.buildSkyDisc(arg0_m5dc10e18f2b69125, 16.0F, 16.0F)
   );
   private final VertexBuffer endSkyBuffer = VertexBuffer.uploadStatic(VertexFormat.Mode.QUADS, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_TEX_COLOR, this::buildEndSky);

   private void buildEndSky(VertexConsumer arg0_m9a9a8fa3de611bd2) {
      for (int local2_1_m9a9a8fa3de611bd2 = 0; local2_1_m9a9a8fa3de611bd2 < 6; local2_1_m9a9a8fa3de611bd2++) {
         Matrix4f local3_2_m9a9a8fa3de611bd2 = new Matrix4f();
         switch (local2_1_m9a9a8fa3de611bd2) {
            case 1:
               local3_2_m9a9a8fa3de611bd2.rotationX((float) (Math.PI / 2));
               break;
            case 2:
               local3_2_m9a9a8fa3de611bd2.rotationX((float) (-Math.PI / 2));
               break;
            case 3:
               local3_2_m9a9a8fa3de611bd2.rotationX((float) Math.PI);
               break;
            case 4:
               local3_2_m9a9a8fa3de611bd2.rotationZ((float) (Math.PI / 2));
               break;
            case 5:
               local3_2_m9a9a8fa3de611bd2.rotationZ((float) (-Math.PI / 2));
         }

         arg0_m9a9a8fa3de611bd2.addVertex(local3_2_m9a9a8fa3de611bd2, -100.0F, -100.0F, -100.0F).setUv(0.0F, 0.0F).setColor(-14145496);
         arg0_m9a9a8fa3de611bd2.addVertex(local3_2_m9a9a8fa3de611bd2, -100.0F, -100.0F, 100.0F).setUv(0.0F, 16.0F).setColor(-14145496);
         arg0_m9a9a8fa3de611bd2.addVertex(local3_2_m9a9a8fa3de611bd2, 100.0F, -100.0F, 100.0F).setUv(16.0F, 16.0F).setColor(-14145496);
         arg0_m9a9a8fa3de611bd2.addVertex(local3_2_m9a9a8fa3de611bd2, 100.0F, -100.0F, -100.0F).setUv(16.0F, 0.0F).setColor(-14145496);
      }
   }

   private void buildFlatDisc(VertexConsumer arg0_m5a96b0e6c70a3cd9, float arg1_m5a96b0e6c70a3cd9) {
      arg0_m5a96b0e6c70a3cd9.addVertex(0.0F, arg1_m5a96b0e6c70a3cd9, 0.0F);

      for (int local3_1_m5a96b0e6c70a3cd9 = 180; local3_1_m5a96b0e6c70a3cd9 >= -180; local3_1_m5a96b0e6c70a3cd9 -= 45) {
         arg0_m5a96b0e6c70a3cd9.addVertex(
            512.0F * Mth.cos(local3_1_m5a96b0e6c70a3cd9 * (float) (Math.PI / 180.0)),
            arg1_m5a96b0e6c70a3cd9,
            512.0F * Mth.sin(local3_1_m5a96b0e6c70a3cd9 * (float) (Math.PI / 180.0))
         );
      }
   }

   public void renderEndSky() {
      this.endSkyBuffer.drawWithRenderType(RenderType.endSky());
   }

   private void buildStars(VertexConsumer arg0_m7fab735820529e1f) {
      RandomSource local2_1_m7fab735820529e1f = RandomSource.create(10842L);
      int local3_2_m7fab735820529e1f = 1500;
      float local4_3_m7fab735820529e1f = 100.0F;

      for (int local5_4_m7fab735820529e1f = 0; local5_4_m7fab735820529e1f < 1500; local5_4_m7fab735820529e1f++) {
         float local6_5_m7fab735820529e1f = local2_1_m7fab735820529e1f.nextFloat() * 2.0F - 1.0F;
         float local7_6_m7fab735820529e1f = local2_1_m7fab735820529e1f.nextFloat() * 2.0F - 1.0F;
         float local8_7_m7fab735820529e1f = local2_1_m7fab735820529e1f.nextFloat() * 2.0F - 1.0F;
         float local9_8_m7fab735820529e1f = 0.15F + local2_1_m7fab735820529e1f.nextFloat() * 0.1F;
         float local10_9_m7fab735820529e1f = Mth.lengthSquared(local6_5_m7fab735820529e1f, local7_6_m7fab735820529e1f, local8_7_m7fab735820529e1f);
         if (!(local10_9_m7fab735820529e1f <= 0.010000001F) && !(local10_9_m7fab735820529e1f >= 1.0F)) {
            Vector3f local11_10_m7fab735820529e1f = new Vector3f(local6_5_m7fab735820529e1f, local7_6_m7fab735820529e1f, local8_7_m7fab735820529e1f)
               .normalize(100.0F);
            float local12_11_m7fab735820529e1f = (float)(local2_1_m7fab735820529e1f.nextDouble() * (float) Math.PI * 2.0);
            Matrix3f local13_12_m7fab735820529e1f = new Matrix3f()
               .rotateTowards(new Vector3f(local11_10_m7fab735820529e1f).negate(), new Vector3f(0.0F, 1.0F, 0.0F))
               .rotateZ(-local12_11_m7fab735820529e1f);
            arg0_m7fab735820529e1f.addVertex(
               new Vector3f(local9_8_m7fab735820529e1f, -local9_8_m7fab735820529e1f, 0.0F).mul(local13_12_m7fab735820529e1f).add(local11_10_m7fab735820529e1f)
            );
            arg0_m7fab735820529e1f.addVertex(
               new Vector3f(local9_8_m7fab735820529e1f, local9_8_m7fab735820529e1f, 0.0F).mul(local13_12_m7fab735820529e1f).add(local11_10_m7fab735820529e1f)
            );
            arg0_m7fab735820529e1f.addVertex(
               new Vector3f(-local9_8_m7fab735820529e1f, local9_8_m7fab735820529e1f, 0.0F).mul(local13_12_m7fab735820529e1f).add(local11_10_m7fab735820529e1f)
            );
            arg0_m7fab735820529e1f.addVertex(
               new Vector3f(-local9_8_m7fab735820529e1f, -local9_8_m7fab735820529e1f, 0.0F).mul(local13_12_m7fab735820529e1f).add(local11_10_m7fab735820529e1f)
            );
         }
      }
   }

   private void renderMoon(int arg0_m4b2473995ed4b455, float arg1_m4b2473995ed4b455, MultiBufferSource arg2_m4b2473995ed4b455, PoseStack arg3_m4b2473995ed4b455) {
      float local5_1_m4b2473995ed4b455 = 20.0F;
      int local6_2_m4b2473995ed4b455 = arg0_m4b2473995ed4b455 % 4;
      int local7_3_m4b2473995ed4b455 = arg0_m4b2473995ed4b455 / 4 % 2;
      float local8_4_m4b2473995ed4b455 = (local6_2_m4b2473995ed4b455 + 0) / 4.0F;
      float local9_5_m4b2473995ed4b455 = (local7_3_m4b2473995ed4b455 + 0) / 2.0F;
      float local10_6_m4b2473995ed4b455 = (local6_2_m4b2473995ed4b455 + 1) / 4.0F;
      float local11_7_m4b2473995ed4b455 = (local7_3_m4b2473995ed4b455 + 1) / 2.0F;
      float local12_8_m4b2473995ed4b455 = 100.0F;
      VertexConsumer local13_9_m4b2473995ed4b455 = arg2_m4b2473995ed4b455.getBuffer(RenderType.celestial(MOON_LOCATION));
      int local14_10_m4b2473995ed4b455 = ARGB.white(arg1_m4b2473995ed4b455);
      Matrix4f local15_11_m4b2473995ed4b455 = arg3_m4b2473995ed4b455.last().pose();
      local13_9_m4b2473995ed4b455.addVertex(local15_11_m4b2473995ed4b455, -20.0F, -100.0F, 20.0F)
         .setUv(local10_6_m4b2473995ed4b455, local11_7_m4b2473995ed4b455)
         .setColor(local14_10_m4b2473995ed4b455);
      local13_9_m4b2473995ed4b455.addVertex(local15_11_m4b2473995ed4b455, 20.0F, -100.0F, 20.0F)
         .setUv(local8_4_m4b2473995ed4b455, local11_7_m4b2473995ed4b455)
         .setColor(local14_10_m4b2473995ed4b455);
      local13_9_m4b2473995ed4b455.addVertex(local15_11_m4b2473995ed4b455, 20.0F, -100.0F, -20.0F)
         .setUv(local8_4_m4b2473995ed4b455, local9_5_m4b2473995ed4b455)
         .setColor(local14_10_m4b2473995ed4b455);
      local13_9_m4b2473995ed4b455.addVertex(local15_11_m4b2473995ed4b455, -20.0F, -100.0F, -20.0F)
         .setUv(local10_6_m4b2473995ed4b455, local9_5_m4b2473995ed4b455)
         .setColor(local14_10_m4b2473995ed4b455);
   }

   public void renderSunMoonAndStars(
      PoseStack arg0_mae3fb46913744bbe,
      MultiBufferSource.BufferSource arg1_mae3fb46913744bbe,
      float arg2_mae3fb46913744bbe,
      int arg3_mae3fb46913744bbe,
      float arg4_mae3fb46913744bbe,
      float arg5_mae3fb46913744bbe,
      FogParameters arg6_mae3fb46913744bbe
   ) {
      arg0_mae3fb46913744bbe.pushPose();
      arg0_mae3fb46913744bbe.mulPose(com.mojang.math.Axis.YP.rotationDegrees(-90.0F));
      arg0_mae3fb46913744bbe.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(sg.ShaderPackManager.sunPathRotation()));
      arg0_mae3fb46913744bbe.mulPose(com.mojang.math.Axis.XP.rotationDegrees(arg2_mae3fb46913744bbe * 360.0F));
      sg.ShaderPackManager.setRenderStage(4);
      if (sg.ShaderPackManager.shouldRenderSun()) {
         this.renderSun(arg4_mae3fb46913744bbe, arg1_mae3fb46913744bbe, arg0_mae3fb46913744bbe);
      }

      arg1_mae3fb46913744bbe.endBatch();
      sg.ShaderPackManager.setRenderStage(5);
      if (sg.ShaderPackManager.shouldRenderMoon()) {
         this.renderMoon(arg3_mae3fb46913744bbe, arg4_mae3fb46913744bbe, arg1_mae3fb46913744bbe, arg0_mae3fb46913744bbe);
      }

      arg1_mae3fb46913744bbe.endBatch();
      if (arg5_mae3fb46913744bbe > 0.0F && sg.ShaderPackManager.shouldRenderStars()) {
         sg.ShaderPackManager.setRenderStage(6);
         this.renderStars(arg6_mae3fb46913744bbe, arg5_mae3fb46913744bbe, arg0_mae3fb46913744bbe);
      }

      arg0_mae3fb46913744bbe.popPose();
   }

   @Override
   public void close() {
      this.starBuffer.close();
      this.bottomSkyBuffer.close();
      this.endSkyBuffer.close();
   }

   public void renderSkyDisc(float arg0_m0330a0b6e2bb7864, float arg1_m0330a0b6e2bb7864, float arg2_m0330a0b6e2bb7864) {
      if (!SkyShader.drawFullscreenSky()) {
         boolean local4_2_m0330a0b6e2bb7864 = CustomWorld.shouldLowerSkyDisc();
         RenderSystem.setShaderColor(arg0_m0330a0b6e2bb7864, arg1_m0330a0b6e2bb7864, arg2_m0330a0b6e2bb7864, 1.0F);
         if (local4_2_m0330a0b6e2bb7864) {
            this.topSkyLowered.drawWithRenderType(RenderType.sky());
         } else {
            this.topSkyNormal.drawWithRenderType(RenderType.sky());
         }

         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
      }
   }

   private void buildSkyDisc(VertexConsumer arg0_m734cb9bd16dbc194, float arg1_m734cb9bd16dbc194, float arg2_m734cb9bd16dbc194) {
      float local4_1_m734cb9bd16dbc194 = Math.signum(arg1_m734cb9bd16dbc194) * 512.0F;
      arg0_m734cb9bd16dbc194.addVertex(0.0F, arg1_m734cb9bd16dbc194, 0.0F);

      for (int local5_2_m734cb9bd16dbc194 = -180; local5_2_m734cb9bd16dbc194 <= 180; local5_2_m734cb9bd16dbc194 += 45) {
         arg0_m734cb9bd16dbc194.addVertex(
            local4_1_m734cb9bd16dbc194 * Mth.cos(local5_2_m734cb9bd16dbc194 * (float) (Math.PI / 180.0)),
            arg2_m734cb9bd16dbc194,
            512.0F * Mth.sin(local5_2_m734cb9bd16dbc194 * (float) (Math.PI / 180.0))
         );
      }
   }

   public void renderSkyDome(float arg0_m850d040f7cef349a, float arg1_m850d040f7cef349a, float arg2_m850d040f7cef349a) {
      RenderSystem.setShaderColor(arg0_m850d040f7cef349a, arg1_m850d040f7cef349a, arg2_m850d040f7cef349a, 1.0F);
      Matrix4fStack local4_1_m850d040f7cef349a = RenderSystem.getModelViewStack();
      local4_1_m850d040f7cef349a.pushMatrix();
      local4_1_m850d040f7cef349a.m30(0.0F).m31(0.0F).m32(0.0F);
      local4_1_m850d040f7cef349a.pushMatrix();
      local4_1_m850d040f7cef349a.translate(0.0F, -15.9F, 0.0F);
      this.topSkyNormal.drawWithRenderType(RenderType.sky());
      local4_1_m850d040f7cef349a.popMatrix();
      local4_1_m850d040f7cef349a.pushMatrix();
      local4_1_m850d040f7cef349a.translate(0.0F, 15.9F, 0.0F);
      this.bottomSkyBuffer.drawWithRenderType(RenderType.sky());
      local4_1_m850d040f7cef349a.popMatrix();
      local4_1_m850d040f7cef349a.popMatrix();
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
   }

   private void renderSun(float arg0_m6cc7092a8d005978, MultiBufferSource arg1_m6cc7092a8d005978, PoseStack arg2_m6cc7092a8d005978) {
      float local4_1_m6cc7092a8d005978 = 30.0F;
      float local5_2_m6cc7092a8d005978 = 100.0F;
      VertexConsumer local6_3_m6cc7092a8d005978 = arg1_m6cc7092a8d005978.getBuffer(RenderType.celestial(SUN_LOCATION));
      int local7_4_m6cc7092a8d005978 = ARGB.white(arg0_m6cc7092a8d005978);
      Matrix4f local8_5_m6cc7092a8d005978 = arg2_m6cc7092a8d005978.last().pose();
      local6_3_m6cc7092a8d005978.addVertex(local8_5_m6cc7092a8d005978, -30.0F, 100.0F, -30.0F).setUv(0.0F, 0.0F).setColor(local7_4_m6cc7092a8d005978);
      local6_3_m6cc7092a8d005978.addVertex(local8_5_m6cc7092a8d005978, 30.0F, 100.0F, -30.0F).setUv(1.0F, 0.0F).setColor(local7_4_m6cc7092a8d005978);
      local6_3_m6cc7092a8d005978.addVertex(local8_5_m6cc7092a8d005978, 30.0F, 100.0F, 30.0F).setUv(1.0F, 1.0F).setColor(local7_4_m6cc7092a8d005978);
      local6_3_m6cc7092a8d005978.addVertex(local8_5_m6cc7092a8d005978, -30.0F, 100.0F, 30.0F).setUv(0.0F, 1.0F).setColor(local7_4_m6cc7092a8d005978);
   }

   public void renderSunriseAndSunset(
      PoseStack arg0_m2f6f824e0e341860, MultiBufferSource.BufferSource arg1_m2f6f824e0e341860, float arg2_m2f6f824e0e341860, int arg3_m2f6f824e0e341860
   ) {
      arg0_m2f6f824e0e341860.pushPose();
      arg0_m2f6f824e0e341860.mulPose(com.mojang.math.Axis.XP.rotationDegrees(90.0F));
      float local5_3_m2f6f824e0e341860 = Mth.sin(arg2_m2f6f824e0e341860) < 0.0F ? 180.0F : 0.0F;
      arg0_m2f6f824e0e341860.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(local5_3_m2f6f824e0e341860));
      arg0_m2f6f824e0e341860.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(90.0F));
      Matrix4f local6_4_m2f6f824e0e341860 = arg0_m2f6f824e0e341860.last().pose();
      VertexConsumer local7_5_m2f6f824e0e341860 = arg1_m2f6f824e0e341860.getBuffer(RenderType.sunriseSunset());
      float local8_6_m2f6f824e0e341860 = ARGB.alphaFloat(arg3_m2f6f824e0e341860);
      local7_5_m2f6f824e0e341860.addVertex(local6_4_m2f6f824e0e341860, 0.0F, 100.0F, 0.0F).setColor(arg3_m2f6f824e0e341860);
      int local9_7_m2f6f824e0e341860 = ARGB.transparent(arg3_m2f6f824e0e341860);
      int local10_8_m2f6f824e0e341860 = 16;

      for (int local11_9_m2f6f824e0e341860 = 0; local11_9_m2f6f824e0e341860 <= 16; local11_9_m2f6f824e0e341860++) {
         float local12_10_m2f6f824e0e341860 = local11_9_m2f6f824e0e341860 * (float) (Math.PI * 2) / 16.0F;
         float local13_11_m2f6f824e0e341860 = Mth.sin(local12_10_m2f6f824e0e341860);
         float local14_12_m2f6f824e0e341860 = Mth.cos(local12_10_m2f6f824e0e341860);
         local7_5_m2f6f824e0e341860.addVertex(
               local6_4_m2f6f824e0e341860,
               local13_11_m2f6f824e0e341860 * 120.0F,
               local14_12_m2f6f824e0e341860 * 120.0F,
               -local14_12_m2f6f824e0e341860 * 40.0F * local8_6_m2f6f824e0e341860
            )
            .setColor(local9_7_m2f6f824e0e341860);
      }

      arg0_m2f6f824e0e341860.popPose();
   }

   public void renderDarkDisc(PoseStack arg0_m99e3bb59f825b0b8) {
      RenderSystem.setShaderColor(0.0F, 0.0F, 0.0F, 1.0F);
      arg0_m99e3bb59f825b0b8.pushPose();
      arg0_m99e3bb59f825b0b8.translate(0.0F, 12.0F, 0.0F);
      this.bottomSkyBuffer.drawWithRenderType(RenderType.sky());
      arg0_m99e3bb59f825b0b8.popPose();
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
   }

   private void renderStars(FogParameters arg0_mce4d5fb8751ab0bb, float arg1_mce4d5fb8751ab0bb, PoseStack arg2_mce4d5fb8751ab0bb) {
      Matrix4fStack local4_1_mce4d5fb8751ab0bb = RenderSystem.getModelViewStack();
      local4_1_mce4d5fb8751ab0bb.pushMatrix();
      local4_1_mce4d5fb8751ab0bb.mul(arg2_mce4d5fb8751ab0bb.last().pose());
      RenderSystem.setShaderColor(arg1_mce4d5fb8751ab0bb, arg1_mce4d5fb8751ab0bb, arg1_mce4d5fb8751ab0bb, arg1_mce4d5fb8751ab0bb);
      RenderSystem.setShaderFog(FogParameters.NO_FOG);
      this.starBuffer.drawWithRenderType(RenderType.stars());
      RenderSystem.setShaderFog(arg0_mce4d5fb8751ab0bb);
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
      local4_1_mce4d5fb8751ab0bb.popMatrix();
   }
}
