package baritone.utils;

import baritone.api.BaritoneAPI;
import baritone.api.Settings;
import baritone.utils.accessor.IEntityRenderManager;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.awt.Color;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.CoreShaders;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.BufferUploader;

public interface IRenderer {
   Tesselator tessellator = Tesselator.getInstance();
   IEntityRenderManager renderManager = Minecraft.getInstance().getEntityRenderDispatcher();
   TextureManager textureManager = Minecraft.getInstance().getTextureManager();
   Settings settings = BaritoneAPI.getSettings();
   float[] color = new float[]{1.0F, 1.0F, 1.0F, 255.0F};

   static void emitLine(
      BufferBuilder arg0_m120177aea4b3bf51,
      PoseStack arg1_m120177aea4b3bf51,
      double arg2_m120177aea4b3bf51,
      double arg3_m120177aea4b3bf51,
      double arg4_m120177aea4b3bf51,
      double arg5_m120177aea4b3bf51,
      double arg6_m120177aea4b3bf51,
      double arg7_m120177aea4b3bf51
   ) {
      double local14_1_m120177aea4b3bf51 = arg5_m120177aea4b3bf51 - arg2_m120177aea4b3bf51;
      double local16_2_m120177aea4b3bf51 = arg6_m120177aea4b3bf51 - arg3_m120177aea4b3bf51;
      double local18_3_m120177aea4b3bf51 = arg7_m120177aea4b3bf51 - arg4_m120177aea4b3bf51;
      double local20_4_m120177aea4b3bf51 = 1.0
         / Math.sqrt(
            local14_1_m120177aea4b3bf51 * local14_1_m120177aea4b3bf51
               + local16_2_m120177aea4b3bf51 * local16_2_m120177aea4b3bf51
               + local18_3_m120177aea4b3bf51 * local18_3_m120177aea4b3bf51
         );
      float local22_5_m120177aea4b3bf51 = (float)(local14_1_m120177aea4b3bf51 * local20_4_m120177aea4b3bf51);
      float local23_6_m120177aea4b3bf51 = (float)(local16_2_m120177aea4b3bf51 * local20_4_m120177aea4b3bf51);
      float local24_7_m120177aea4b3bf51 = (float)(local18_3_m120177aea4b3bf51 * local20_4_m120177aea4b3bf51);
      emitLine(
         arg0_m120177aea4b3bf51,
         arg1_m120177aea4b3bf51,
         arg2_m120177aea4b3bf51,
         arg3_m120177aea4b3bf51,
         arg4_m120177aea4b3bf51,
         arg5_m120177aea4b3bf51,
         arg6_m120177aea4b3bf51,
         arg7_m120177aea4b3bf51,
         local22_5_m120177aea4b3bf51,
         local23_6_m120177aea4b3bf51,
         local24_7_m120177aea4b3bf51
      );
   }

   static BufferBuilder startLines(Color arg0_mbc77c11e21a0d1ca, float arg1_mbc77c11e21a0d1ca, boolean arg2_mbc77c11e21a0d1ca) {
      return startLines(arg0_mbc77c11e21a0d1ca, 0.4F, arg1_mbc77c11e21a0d1ca, arg2_mbc77c11e21a0d1ca);
   }

   static void emitLine(
      BufferBuilder arg0_ma8a7b56d698a220d,
      PoseStack arg1_ma8a7b56d698a220d,
      double arg2_ma8a7b56d698a220d,
      double arg3_ma8a7b56d698a220d,
      double arg4_ma8a7b56d698a220d,
      double arg5_ma8a7b56d698a220d,
      double arg6_ma8a7b56d698a220d,
      double arg7_ma8a7b56d698a220d,
      double arg8_ma8a7b56d698a220d,
      double arg9_ma8a7b56d698a220d,
      double arg10_ma8a7b56d698a220d
   ) {
      emitLine(
         arg0_ma8a7b56d698a220d,
         arg1_ma8a7b56d698a220d,
         (float)arg2_ma8a7b56d698a220d,
         (float)arg3_ma8a7b56d698a220d,
         (float)arg4_ma8a7b56d698a220d,
         (float)arg5_ma8a7b56d698a220d,
         (float)arg6_ma8a7b56d698a220d,
         (float)arg7_ma8a7b56d698a220d,
         (float)arg8_ma8a7b56d698a220d,
         (float)arg9_ma8a7b56d698a220d,
         (float)arg10_ma8a7b56d698a220d
      );
   }

   static void emitLine(
      BufferBuilder arg0_me70e8b7099b2536b,
      PoseStack arg1_me70e8b7099b2536b,
      float arg2_me70e8b7099b2536b,
      float arg3_me70e8b7099b2536b,
      float arg4_me70e8b7099b2536b,
      float arg5_me70e8b7099b2536b,
      float arg6_me70e8b7099b2536b,
      float arg7_me70e8b7099b2536b,
      float arg8_me70e8b7099b2536b,
      float arg9_me70e8b7099b2536b,
      float arg10_me70e8b7099b2536b
   ) {
      PoseStack.Pose local11_1_me70e8b7099b2536b = arg1_me70e8b7099b2536b.last();
      arg0_me70e8b7099b2536b.addVertex(local11_1_me70e8b7099b2536b, arg2_me70e8b7099b2536b, arg3_me70e8b7099b2536b, arg4_me70e8b7099b2536b)
         .setColor(color[0], color[1], color[2], color[3])
         .setNormal(local11_1_me70e8b7099b2536b, arg8_me70e8b7099b2536b, arg9_me70e8b7099b2536b, arg10_me70e8b7099b2536b);
      arg0_me70e8b7099b2536b.addVertex(local11_1_me70e8b7099b2536b, arg5_me70e8b7099b2536b, arg6_me70e8b7099b2536b, arg7_me70e8b7099b2536b)
         .setColor(color[0], color[1], color[2], color[3])
         .setNormal(local11_1_me70e8b7099b2536b, arg8_me70e8b7099b2536b, arg9_me70e8b7099b2536b, arg10_me70e8b7099b2536b);
   }

   static void emitAABB(BufferBuilder arg0_m80c9b55ee5a93263, PoseStack arg1_m80c9b55ee5a93263, AABB arg2_m80c9b55ee5a93263) {
      AABB local3_1_m80c9b55ee5a93263 = arg2_m80c9b55ee5a93263.move(-renderManager.renderPosX(), -renderManager.renderPosY(), -renderManager.renderPosZ());
      emitLine(
         arg0_m80c9b55ee5a93263,
         arg1_m80c9b55ee5a93263,
         local3_1_m80c9b55ee5a93263.minX,
         local3_1_m80c9b55ee5a93263.minY,
         local3_1_m80c9b55ee5a93263.minZ,
         local3_1_m80c9b55ee5a93263.maxX,
         local3_1_m80c9b55ee5a93263.minY,
         local3_1_m80c9b55ee5a93263.minZ,
         1.0,
         0.0,
         0.0
      );
      emitLine(
         arg0_m80c9b55ee5a93263,
         arg1_m80c9b55ee5a93263,
         local3_1_m80c9b55ee5a93263.maxX,
         local3_1_m80c9b55ee5a93263.minY,
         local3_1_m80c9b55ee5a93263.minZ,
         local3_1_m80c9b55ee5a93263.maxX,
         local3_1_m80c9b55ee5a93263.minY,
         local3_1_m80c9b55ee5a93263.maxZ,
         0.0,
         0.0,
         1.0
      );
      emitLine(
         arg0_m80c9b55ee5a93263,
         arg1_m80c9b55ee5a93263,
         local3_1_m80c9b55ee5a93263.maxX,
         local3_1_m80c9b55ee5a93263.minY,
         local3_1_m80c9b55ee5a93263.maxZ,
         local3_1_m80c9b55ee5a93263.minX,
         local3_1_m80c9b55ee5a93263.minY,
         local3_1_m80c9b55ee5a93263.maxZ,
         -1.0,
         0.0,
         0.0
      );
      emitLine(
         arg0_m80c9b55ee5a93263,
         arg1_m80c9b55ee5a93263,
         local3_1_m80c9b55ee5a93263.minX,
         local3_1_m80c9b55ee5a93263.minY,
         local3_1_m80c9b55ee5a93263.maxZ,
         local3_1_m80c9b55ee5a93263.minX,
         local3_1_m80c9b55ee5a93263.minY,
         local3_1_m80c9b55ee5a93263.minZ,
         0.0,
         0.0,
         -1.0
      );
      emitLine(
         arg0_m80c9b55ee5a93263,
         arg1_m80c9b55ee5a93263,
         local3_1_m80c9b55ee5a93263.minX,
         local3_1_m80c9b55ee5a93263.maxY,
         local3_1_m80c9b55ee5a93263.minZ,
         local3_1_m80c9b55ee5a93263.maxX,
         local3_1_m80c9b55ee5a93263.maxY,
         local3_1_m80c9b55ee5a93263.minZ,
         1.0,
         0.0,
         0.0
      );
      emitLine(
         arg0_m80c9b55ee5a93263,
         arg1_m80c9b55ee5a93263,
         local3_1_m80c9b55ee5a93263.maxX,
         local3_1_m80c9b55ee5a93263.maxY,
         local3_1_m80c9b55ee5a93263.minZ,
         local3_1_m80c9b55ee5a93263.maxX,
         local3_1_m80c9b55ee5a93263.maxY,
         local3_1_m80c9b55ee5a93263.maxZ,
         0.0,
         0.0,
         1.0
      );
      emitLine(
         arg0_m80c9b55ee5a93263,
         arg1_m80c9b55ee5a93263,
         local3_1_m80c9b55ee5a93263.maxX,
         local3_1_m80c9b55ee5a93263.maxY,
         local3_1_m80c9b55ee5a93263.maxZ,
         local3_1_m80c9b55ee5a93263.minX,
         local3_1_m80c9b55ee5a93263.maxY,
         local3_1_m80c9b55ee5a93263.maxZ,
         -1.0,
         0.0,
         0.0
      );
      emitLine(
         arg0_m80c9b55ee5a93263,
         arg1_m80c9b55ee5a93263,
         local3_1_m80c9b55ee5a93263.minX,
         local3_1_m80c9b55ee5a93263.maxY,
         local3_1_m80c9b55ee5a93263.maxZ,
         local3_1_m80c9b55ee5a93263.minX,
         local3_1_m80c9b55ee5a93263.maxY,
         local3_1_m80c9b55ee5a93263.minZ,
         0.0,
         0.0,
         -1.0
      );
      emitLine(
         arg0_m80c9b55ee5a93263,
         arg1_m80c9b55ee5a93263,
         local3_1_m80c9b55ee5a93263.minX,
         local3_1_m80c9b55ee5a93263.minY,
         local3_1_m80c9b55ee5a93263.minZ,
         local3_1_m80c9b55ee5a93263.minX,
         local3_1_m80c9b55ee5a93263.maxY,
         local3_1_m80c9b55ee5a93263.minZ,
         0.0,
         1.0,
         0.0
      );
      emitLine(
         arg0_m80c9b55ee5a93263,
         arg1_m80c9b55ee5a93263,
         local3_1_m80c9b55ee5a93263.maxX,
         local3_1_m80c9b55ee5a93263.minY,
         local3_1_m80c9b55ee5a93263.minZ,
         local3_1_m80c9b55ee5a93263.maxX,
         local3_1_m80c9b55ee5a93263.maxY,
         local3_1_m80c9b55ee5a93263.minZ,
         0.0,
         1.0,
         0.0
      );
      emitLine(
         arg0_m80c9b55ee5a93263,
         arg1_m80c9b55ee5a93263,
         local3_1_m80c9b55ee5a93263.maxX,
         local3_1_m80c9b55ee5a93263.minY,
         local3_1_m80c9b55ee5a93263.maxZ,
         local3_1_m80c9b55ee5a93263.maxX,
         local3_1_m80c9b55ee5a93263.maxY,
         local3_1_m80c9b55ee5a93263.maxZ,
         0.0,
         1.0,
         0.0
      );
      emitLine(
         arg0_m80c9b55ee5a93263,
         arg1_m80c9b55ee5a93263,
         local3_1_m80c9b55ee5a93263.minX,
         local3_1_m80c9b55ee5a93263.minY,
         local3_1_m80c9b55ee5a93263.maxZ,
         local3_1_m80c9b55ee5a93263.minX,
         local3_1_m80c9b55ee5a93263.maxY,
         local3_1_m80c9b55ee5a93263.maxZ,
         0.0,
         1.0,
         0.0
      );
   }

   static void emitLine(BufferBuilder arg0_m398192c85f335891, PoseStack arg1_m398192c85f335891, Vec3 arg2_m398192c85f335891, Vec3 arg3_m398192c85f335891) {
      double local4_1_m398192c85f335891 = renderManager.renderPosX();
      double local6_2_m398192c85f335891 = renderManager.renderPosY();
      double local8_3_m398192c85f335891 = renderManager.renderPosZ();
      emitLine(
         arg0_m398192c85f335891,
         arg1_m398192c85f335891,
         arg2_m398192c85f335891.x - local4_1_m398192c85f335891,
         arg2_m398192c85f335891.y - local6_2_m398192c85f335891,
         arg2_m398192c85f335891.z - local8_3_m398192c85f335891,
         arg3_m398192c85f335891.x - local4_1_m398192c85f335891,
         arg3_m398192c85f335891.y - local6_2_m398192c85f335891,
         arg3_m398192c85f335891.z - local8_3_m398192c85f335891
      );
   }

   static void endLines(BufferBuilder arg0_mae772ac56aa17587, boolean arg1_mae772ac56aa17587) {
      MeshData local2_1_mae772ac56aa17587 = arg0_mae772ac56aa17587.build();
      if (local2_1_mae772ac56aa17587 != null) {
         com.mojang.blaze3d.vertex.BufferUploader.drawWithShader(local2_1_mae772ac56aa17587);
      }

      if (arg1_mae772ac56aa17587) {
         RenderSystem.enableDepthTest();
      }

      RenderSystem.enableCull();
      RenderSystem.depthMask(true);
      RenderSystem.disableBlend();
   }

   static void emitAABB(BufferBuilder arg0_m5c74bccb23ef5c73, PoseStack arg1_m5c74bccb23ef5c73, AABB arg2_m5c74bccb23ef5c73, double arg3_m5c74bccb23ef5c73) {
      emitAABB(
         arg0_m5c74bccb23ef5c73, arg1_m5c74bccb23ef5c73, arg2_m5c74bccb23ef5c73.inflate(arg3_m5c74bccb23ef5c73, arg3_m5c74bccb23ef5c73, arg3_m5c74bccb23ef5c73)
      );
   }

   static BufferBuilder startLines(Color arg0_m046ea43f2fe97ec5, float arg1_m046ea43f2fe97ec5, float arg2_m046ea43f2fe97ec5, boolean arg3_m046ea43f2fe97ec5) {
      RenderSystem.enableBlend();
      RenderSystem.setShader(CoreShaders.POSITION_COLOR);
      RenderSystem.blendFuncSeparate(
         GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO
      );
      glColor(arg0_m046ea43f2fe97ec5, arg1_m046ea43f2fe97ec5);
      RenderSystem.lineWidth(arg2_m046ea43f2fe97ec5);
      RenderSystem.depthMask(false);
      RenderSystem.disableCull();
      if (arg3_m046ea43f2fe97ec5) {
         RenderSystem.disableDepthTest();
      }

      RenderSystem.setShader(CoreShaders.RENDERTYPE_LINES);
      return tessellator.begin(VertexFormat.Mode.LINES, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR_NORMAL);
   }

   static void glColor(Color arg0_m02fef84584aae1d6, float arg1_m02fef84584aae1d6) {
      float[] local2_1_m02fef84584aae1d6 = arg0_m02fef84584aae1d6.getColorComponents(null);
      color[0] = local2_1_m02fef84584aae1d6[0];
      color[1] = local2_1_m02fef84584aae1d6[1];
      color[2] = local2_1_m02fef84584aae1d6[2];
      color[3] = arg1_m02fef84584aae1d6;
   }
}
