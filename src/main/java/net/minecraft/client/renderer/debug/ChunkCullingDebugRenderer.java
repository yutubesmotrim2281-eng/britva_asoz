package net.minecraft.client.renderer.debug;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SectionOcclusionGraph;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Matrix4f;
import org.joml.Vector4f;

@OnlyIn(Dist.CLIENT)
public class ChunkCullingDebugRenderer implements DebugRenderer.SimpleDebugRenderer {
   public static final Direction[] DIRECTIONS = Direction.values();
   private final Minecraft minecraft;

   private void addFrustumVertex(VertexConsumer arg0_mff104bddc39fd0c3, Matrix4f arg1_mff104bddc39fd0c3, Vector4f arg2_mff104bddc39fd0c3) {
      arg0_mff104bddc39fd0c3.addVertex(arg1_mff104bddc39fd0c3, arg2_mff104bddc39fd0c3.x(), arg2_mff104bddc39fd0c3.y(), arg2_mff104bddc39fd0c3.z())
         .setColor(-16777216)
         .setNormal(0.0F, 0.0F, -1.0F);
   }

   @Override
   public void render(
      PoseStack arg0_mc432483c868e0d10,
      MultiBufferSource arg1_mc432483c868e0d10,
      double arg2_mc432483c868e0d10,
      double arg3_mc432483c868e0d10,
      double arg4_mc432483c868e0d10
   ) {
      LevelRenderer local9_1_mc432483c868e0d10 = this.minecraft.levelRenderer;
      if (this.minecraft.sectionPath || this.minecraft.sectionVisibility) {
         SectionOcclusionGraph local10_3_mc432483c868e0d10 = local9_1_mc432483c868e0d10.getSectionOcclusionGraph();

         for (SectionRenderDispatcher.RenderSection local12_5_mc432483c868e0d10 : local9_1_mc432483c868e0d10.getVisibleSections()) {
            SectionOcclusionGraph.Node local13_6_mc432483c868e0d10 = local10_3_mc432483c868e0d10.getNode(local12_5_mc432483c868e0d10);
            if (local13_6_mc432483c868e0d10 != null) {
               BlockPos local14_7_mc432483c868e0d10 = local12_5_mc432483c868e0d10.getOrigin();
               arg0_mc432483c868e0d10.pushPose();
               arg0_mc432483c868e0d10.translate(
                  local14_7_mc432483c868e0d10.getX() - arg2_mc432483c868e0d10,
                  local14_7_mc432483c868e0d10.getY() - arg3_mc432483c868e0d10,
                  local14_7_mc432483c868e0d10.getZ() - arg4_mc432483c868e0d10
               );
               Matrix4f local15_8_mc432483c868e0d10 = arg0_mc432483c868e0d10.last().pose();
               if (this.minecraft.sectionPath) {
                  VertexConsumer local16_9_mc432483c868e0d10 = arg1_mc432483c868e0d10.getBuffer(RenderType.lines());
                  int local17_12_mc432483c868e0d10 = local13_6_mc432483c868e0d10.step == 0
                     ? 0
                     : Mth.hsvToRgb(local13_6_mc432483c868e0d10.step / 50.0F, 0.9F, 0.9F);
                  int local18_13_mc432483c868e0d10 = local17_12_mc432483c868e0d10 >> 16 & 0xFF;
                  int local19_14_mc432483c868e0d10 = local17_12_mc432483c868e0d10 >> 8 & 0xFF;
                  int local20_15_mc432483c868e0d10 = local17_12_mc432483c868e0d10 & 0xFF;

                  for (int local21_16_mc432483c868e0d10 = 0; local21_16_mc432483c868e0d10 < DIRECTIONS.length; local21_16_mc432483c868e0d10++) {
                     if (local13_6_mc432483c868e0d10.hasSourceDirection(local21_16_mc432483c868e0d10)) {
                        Direction local22_17_mc432483c868e0d10 = DIRECTIONS[local21_16_mc432483c868e0d10];
                        local16_9_mc432483c868e0d10.addVertex(local15_8_mc432483c868e0d10, 8.0F, 8.0F, 8.0F)
                           .setColor(local18_13_mc432483c868e0d10, local19_14_mc432483c868e0d10, local20_15_mc432483c868e0d10, 255)
                           .setNormal(local22_17_mc432483c868e0d10.getStepX(), local22_17_mc432483c868e0d10.getStepY(), local22_17_mc432483c868e0d10.getStepZ());
                        local16_9_mc432483c868e0d10.addVertex(
                              local15_8_mc432483c868e0d10,
                              8 - 16 * local22_17_mc432483c868e0d10.getStepX(),
                              8 - 16 * local22_17_mc432483c868e0d10.getStepY(),
                              8 - 16 * local22_17_mc432483c868e0d10.getStepZ()
                           )
                           .setColor(local18_13_mc432483c868e0d10, local19_14_mc432483c868e0d10, local20_15_mc432483c868e0d10, 255)
                           .setNormal(local22_17_mc432483c868e0d10.getStepX(), local22_17_mc432483c868e0d10.getStepY(), local22_17_mc432483c868e0d10.getStepZ());
                     }
                  }
               }

               if (this.minecraft.sectionVisibility && local12_5_mc432483c868e0d10.getCompiled().hasRenderableLayers()) {
                  VertexConsumer local16_20_mc432483c868e0d10 = arg1_mc432483c868e0d10.getBuffer(RenderType.lines());
                  int local17_21_mc432483c868e0d10 = 0;

                  for (Direction local21_23_mc432483c868e0d10 : DIRECTIONS) {
                     for (Direction local25_25_mc432483c868e0d10 : DIRECTIONS) {
                        boolean local26_26_mc432483c868e0d10 = local12_5_mc432483c868e0d10.getCompiled()
                           .facesCanSeeEachother(local21_23_mc432483c868e0d10, local25_25_mc432483c868e0d10);
                        if (!local26_26_mc432483c868e0d10) {
                           local17_21_mc432483c868e0d10++;
                           local16_20_mc432483c868e0d10.addVertex(
                                 local15_8_mc432483c868e0d10,
                                 8 + 8 * local21_23_mc432483c868e0d10.getStepX(),
                                 8 + 8 * local21_23_mc432483c868e0d10.getStepY(),
                                 8 + 8 * local21_23_mc432483c868e0d10.getStepZ()
                              )
                              .setColor(255, 0, 0, 255)
                              .setNormal(
                                 local21_23_mc432483c868e0d10.getStepX(), local21_23_mc432483c868e0d10.getStepY(), local21_23_mc432483c868e0d10.getStepZ()
                              );
                           local16_20_mc432483c868e0d10.addVertex(
                                 local15_8_mc432483c868e0d10,
                                 8 + 8 * local25_25_mc432483c868e0d10.getStepX(),
                                 8 + 8 * local25_25_mc432483c868e0d10.getStepY(),
                                 8 + 8 * local25_25_mc432483c868e0d10.getStepZ()
                              )
                              .setColor(255, 0, 0, 255)
                              .setNormal(
                                 local25_25_mc432483c868e0d10.getStepX(), local25_25_mc432483c868e0d10.getStepY(), local25_25_mc432483c868e0d10.getStepZ()
                              );
                        }
                     }
                  }

                  if (local17_21_mc432483c868e0d10 > 0) {
                     VertexConsumer local18_30_mc432483c868e0d10 = arg1_mc432483c868e0d10.getBuffer(RenderType.debugQuads());
                     float local19_31_mc432483c868e0d10 = 0.5F;
                     float local20_32_mc432483c868e0d10 = 0.2F;
                     local18_30_mc432483c868e0d10.addVertex(local15_8_mc432483c868e0d10, 0.5F, 15.5F, 0.5F).setColor(0.9F, 0.9F, 0.0F, 0.2F);
                     local18_30_mc432483c868e0d10.addVertex(local15_8_mc432483c868e0d10, 15.5F, 15.5F, 0.5F).setColor(0.9F, 0.9F, 0.0F, 0.2F);
                     local18_30_mc432483c868e0d10.addVertex(local15_8_mc432483c868e0d10, 15.5F, 15.5F, 15.5F).setColor(0.9F, 0.9F, 0.0F, 0.2F);
                     local18_30_mc432483c868e0d10.addVertex(local15_8_mc432483c868e0d10, 0.5F, 15.5F, 15.5F).setColor(0.9F, 0.9F, 0.0F, 0.2F);
                     local18_30_mc432483c868e0d10.addVertex(local15_8_mc432483c868e0d10, 0.5F, 0.5F, 15.5F).setColor(0.9F, 0.9F, 0.0F, 0.2F);
                     local18_30_mc432483c868e0d10.addVertex(local15_8_mc432483c868e0d10, 15.5F, 0.5F, 15.5F).setColor(0.9F, 0.9F, 0.0F, 0.2F);
                     local18_30_mc432483c868e0d10.addVertex(local15_8_mc432483c868e0d10, 15.5F, 0.5F, 0.5F).setColor(0.9F, 0.9F, 0.0F, 0.2F);
                     local18_30_mc432483c868e0d10.addVertex(local15_8_mc432483c868e0d10, 0.5F, 0.5F, 0.5F).setColor(0.9F, 0.9F, 0.0F, 0.2F);
                     local18_30_mc432483c868e0d10.addVertex(local15_8_mc432483c868e0d10, 0.5F, 15.5F, 0.5F).setColor(0.9F, 0.9F, 0.0F, 0.2F);
                     local18_30_mc432483c868e0d10.addVertex(local15_8_mc432483c868e0d10, 0.5F, 15.5F, 15.5F).setColor(0.9F, 0.9F, 0.0F, 0.2F);
                     local18_30_mc432483c868e0d10.addVertex(local15_8_mc432483c868e0d10, 0.5F, 0.5F, 15.5F).setColor(0.9F, 0.9F, 0.0F, 0.2F);
                     local18_30_mc432483c868e0d10.addVertex(local15_8_mc432483c868e0d10, 0.5F, 0.5F, 0.5F).setColor(0.9F, 0.9F, 0.0F, 0.2F);
                     local18_30_mc432483c868e0d10.addVertex(local15_8_mc432483c868e0d10, 15.5F, 0.5F, 0.5F).setColor(0.9F, 0.9F, 0.0F, 0.2F);
                     local18_30_mc432483c868e0d10.addVertex(local15_8_mc432483c868e0d10, 15.5F, 0.5F, 15.5F).setColor(0.9F, 0.9F, 0.0F, 0.2F);
                     local18_30_mc432483c868e0d10.addVertex(local15_8_mc432483c868e0d10, 15.5F, 15.5F, 15.5F).setColor(0.9F, 0.9F, 0.0F, 0.2F);
                     local18_30_mc432483c868e0d10.addVertex(local15_8_mc432483c868e0d10, 15.5F, 15.5F, 0.5F).setColor(0.9F, 0.9F, 0.0F, 0.2F);
                     local18_30_mc432483c868e0d10.addVertex(local15_8_mc432483c868e0d10, 0.5F, 0.5F, 0.5F).setColor(0.9F, 0.9F, 0.0F, 0.2F);
                     local18_30_mc432483c868e0d10.addVertex(local15_8_mc432483c868e0d10, 15.5F, 0.5F, 0.5F).setColor(0.9F, 0.9F, 0.0F, 0.2F);
                     local18_30_mc432483c868e0d10.addVertex(local15_8_mc432483c868e0d10, 15.5F, 15.5F, 0.5F).setColor(0.9F, 0.9F, 0.0F, 0.2F);
                     local18_30_mc432483c868e0d10.addVertex(local15_8_mc432483c868e0d10, 0.5F, 15.5F, 0.5F).setColor(0.9F, 0.9F, 0.0F, 0.2F);
                     local18_30_mc432483c868e0d10.addVertex(local15_8_mc432483c868e0d10, 0.5F, 15.5F, 15.5F).setColor(0.9F, 0.9F, 0.0F, 0.2F);
                     local18_30_mc432483c868e0d10.addVertex(local15_8_mc432483c868e0d10, 15.5F, 15.5F, 15.5F).setColor(0.9F, 0.9F, 0.0F, 0.2F);
                     local18_30_mc432483c868e0d10.addVertex(local15_8_mc432483c868e0d10, 15.5F, 0.5F, 15.5F).setColor(0.9F, 0.9F, 0.0F, 0.2F);
                     local18_30_mc432483c868e0d10.addVertex(local15_8_mc432483c868e0d10, 0.5F, 0.5F, 15.5F).setColor(0.9F, 0.9F, 0.0F, 0.2F);
                  }
               }

               arg0_mc432483c868e0d10.popPose();
            }
         }
      }

      Frustum local10_36_mc432483c868e0d10 = local9_1_mc432483c868e0d10.getCapturedFrustum();
      if (local10_36_mc432483c868e0d10 != null) {
         arg0_mc432483c868e0d10.pushPose();
         arg0_mc432483c868e0d10.translate(
            (float)(local10_36_mc432483c868e0d10.getCamX() - arg2_mc432483c868e0d10),
            (float)(local10_36_mc432483c868e0d10.getCamY() - arg3_mc432483c868e0d10),
            (float)(local10_36_mc432483c868e0d10.getCamZ() - arg4_mc432483c868e0d10)
         );
         Matrix4f local11_37_mc432483c868e0d10 = arg0_mc432483c868e0d10.last().pose();
         Vector4f[] local12_38_mc432483c868e0d10 = local10_36_mc432483c868e0d10.getFrustumPoints();
         VertexConsumer local13_39_mc432483c868e0d10 = arg1_mc432483c868e0d10.getBuffer(RenderType.debugQuads());
         this.addFrustumQuad(local13_39_mc432483c868e0d10, local11_37_mc432483c868e0d10, local12_38_mc432483c868e0d10, 0, 1, 2, 3, 0, 1, 1);
         this.addFrustumQuad(local13_39_mc432483c868e0d10, local11_37_mc432483c868e0d10, local12_38_mc432483c868e0d10, 4, 5, 6, 7, 1, 0, 0);
         this.addFrustumQuad(local13_39_mc432483c868e0d10, local11_37_mc432483c868e0d10, local12_38_mc432483c868e0d10, 0, 1, 5, 4, 1, 1, 0);
         this.addFrustumQuad(local13_39_mc432483c868e0d10, local11_37_mc432483c868e0d10, local12_38_mc432483c868e0d10, 2, 3, 7, 6, 0, 0, 1);
         this.addFrustumQuad(local13_39_mc432483c868e0d10, local11_37_mc432483c868e0d10, local12_38_mc432483c868e0d10, 0, 4, 7, 3, 0, 1, 0);
         this.addFrustumQuad(local13_39_mc432483c868e0d10, local11_37_mc432483c868e0d10, local12_38_mc432483c868e0d10, 1, 5, 6, 2, 1, 0, 1);
         VertexConsumer local14_40_mc432483c868e0d10 = arg1_mc432483c868e0d10.getBuffer(RenderType.lines());
         this.addFrustumVertex(local14_40_mc432483c868e0d10, local11_37_mc432483c868e0d10, local12_38_mc432483c868e0d10[0]);
         this.addFrustumVertex(local14_40_mc432483c868e0d10, local11_37_mc432483c868e0d10, local12_38_mc432483c868e0d10[1]);
         this.addFrustumVertex(local14_40_mc432483c868e0d10, local11_37_mc432483c868e0d10, local12_38_mc432483c868e0d10[1]);
         this.addFrustumVertex(local14_40_mc432483c868e0d10, local11_37_mc432483c868e0d10, local12_38_mc432483c868e0d10[2]);
         this.addFrustumVertex(local14_40_mc432483c868e0d10, local11_37_mc432483c868e0d10, local12_38_mc432483c868e0d10[2]);
         this.addFrustumVertex(local14_40_mc432483c868e0d10, local11_37_mc432483c868e0d10, local12_38_mc432483c868e0d10[3]);
         this.addFrustumVertex(local14_40_mc432483c868e0d10, local11_37_mc432483c868e0d10, local12_38_mc432483c868e0d10[3]);
         this.addFrustumVertex(local14_40_mc432483c868e0d10, local11_37_mc432483c868e0d10, local12_38_mc432483c868e0d10[0]);
         this.addFrustumVertex(local14_40_mc432483c868e0d10, local11_37_mc432483c868e0d10, local12_38_mc432483c868e0d10[4]);
         this.addFrustumVertex(local14_40_mc432483c868e0d10, local11_37_mc432483c868e0d10, local12_38_mc432483c868e0d10[5]);
         this.addFrustumVertex(local14_40_mc432483c868e0d10, local11_37_mc432483c868e0d10, local12_38_mc432483c868e0d10[5]);
         this.addFrustumVertex(local14_40_mc432483c868e0d10, local11_37_mc432483c868e0d10, local12_38_mc432483c868e0d10[6]);
         this.addFrustumVertex(local14_40_mc432483c868e0d10, local11_37_mc432483c868e0d10, local12_38_mc432483c868e0d10[6]);
         this.addFrustumVertex(local14_40_mc432483c868e0d10, local11_37_mc432483c868e0d10, local12_38_mc432483c868e0d10[7]);
         this.addFrustumVertex(local14_40_mc432483c868e0d10, local11_37_mc432483c868e0d10, local12_38_mc432483c868e0d10[7]);
         this.addFrustumVertex(local14_40_mc432483c868e0d10, local11_37_mc432483c868e0d10, local12_38_mc432483c868e0d10[4]);
         this.addFrustumVertex(local14_40_mc432483c868e0d10, local11_37_mc432483c868e0d10, local12_38_mc432483c868e0d10[0]);
         this.addFrustumVertex(local14_40_mc432483c868e0d10, local11_37_mc432483c868e0d10, local12_38_mc432483c868e0d10[4]);
         this.addFrustumVertex(local14_40_mc432483c868e0d10, local11_37_mc432483c868e0d10, local12_38_mc432483c868e0d10[1]);
         this.addFrustumVertex(local14_40_mc432483c868e0d10, local11_37_mc432483c868e0d10, local12_38_mc432483c868e0d10[5]);
         this.addFrustumVertex(local14_40_mc432483c868e0d10, local11_37_mc432483c868e0d10, local12_38_mc432483c868e0d10[2]);
         this.addFrustumVertex(local14_40_mc432483c868e0d10, local11_37_mc432483c868e0d10, local12_38_mc432483c868e0d10[6]);
         this.addFrustumVertex(local14_40_mc432483c868e0d10, local11_37_mc432483c868e0d10, local12_38_mc432483c868e0d10[3]);
         this.addFrustumVertex(local14_40_mc432483c868e0d10, local11_37_mc432483c868e0d10, local12_38_mc432483c868e0d10[7]);
         arg0_mc432483c868e0d10.popPose();
      }
   }

   private void addFrustumQuad(
      VertexConsumer arg0_m1e3bef8fe51bdebc,
      Matrix4f arg1_m1e3bef8fe51bdebc,
      Vector4f[] arg2_m1e3bef8fe51bdebc,
      int arg3_m1e3bef8fe51bdebc,
      int arg4_m1e3bef8fe51bdebc,
      int arg5_m1e3bef8fe51bdebc,
      int arg6_m1e3bef8fe51bdebc,
      int arg7_m1e3bef8fe51bdebc,
      int arg8_m1e3bef8fe51bdebc,
      int arg9_m1e3bef8fe51bdebc
   ) {
      float local11_1_m1e3bef8fe51bdebc = 0.25F;
      arg0_m1e3bef8fe51bdebc.addVertex(
            arg1_m1e3bef8fe51bdebc,
            arg2_m1e3bef8fe51bdebc[arg3_m1e3bef8fe51bdebc].x(),
            arg2_m1e3bef8fe51bdebc[arg3_m1e3bef8fe51bdebc].y(),
            arg2_m1e3bef8fe51bdebc[arg3_m1e3bef8fe51bdebc].z()
         )
         .setColor(arg7_m1e3bef8fe51bdebc, arg8_m1e3bef8fe51bdebc, arg9_m1e3bef8fe51bdebc, 0.25F);
      arg0_m1e3bef8fe51bdebc.addVertex(
            arg1_m1e3bef8fe51bdebc,
            arg2_m1e3bef8fe51bdebc[arg4_m1e3bef8fe51bdebc].x(),
            arg2_m1e3bef8fe51bdebc[arg4_m1e3bef8fe51bdebc].y(),
            arg2_m1e3bef8fe51bdebc[arg4_m1e3bef8fe51bdebc].z()
         )
         .setColor(arg7_m1e3bef8fe51bdebc, arg8_m1e3bef8fe51bdebc, arg9_m1e3bef8fe51bdebc, 0.25F);
      arg0_m1e3bef8fe51bdebc.addVertex(
            arg1_m1e3bef8fe51bdebc,
            arg2_m1e3bef8fe51bdebc[arg5_m1e3bef8fe51bdebc].x(),
            arg2_m1e3bef8fe51bdebc[arg5_m1e3bef8fe51bdebc].y(),
            arg2_m1e3bef8fe51bdebc[arg5_m1e3bef8fe51bdebc].z()
         )
         .setColor(arg7_m1e3bef8fe51bdebc, arg8_m1e3bef8fe51bdebc, arg9_m1e3bef8fe51bdebc, 0.25F);
      arg0_m1e3bef8fe51bdebc.addVertex(
            arg1_m1e3bef8fe51bdebc,
            arg2_m1e3bef8fe51bdebc[arg6_m1e3bef8fe51bdebc].x(),
            arg2_m1e3bef8fe51bdebc[arg6_m1e3bef8fe51bdebc].y(),
            arg2_m1e3bef8fe51bdebc[arg6_m1e3bef8fe51bdebc].z()
         )
         .setColor(arg7_m1e3bef8fe51bdebc, arg8_m1e3bef8fe51bdebc, arg9_m1e3bef8fe51bdebc, 0.25F);
   }

   public ChunkCullingDebugRenderer(Minecraft arg0_m2a36dd0e91d5be28) {
      this.minecraft = arg0_m2a36dd0e91d5be28;
   }
}
