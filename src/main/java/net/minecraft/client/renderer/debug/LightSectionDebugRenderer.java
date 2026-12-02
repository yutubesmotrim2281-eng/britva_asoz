package net.minecraft.client.renderer.debug;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.time.Duration;
import java.time.Instant;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShapeRenderer;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.lighting.LayerLightSectionStorage;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.phys.shapes.BitSetDiscreteVoxelShape;
import net.minecraft.world.phys.shapes.DiscreteVoxelShape;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Matrix4f;
import org.joml.Vector4f;

@OnlyIn(Dist.CLIENT)
public class LightSectionDebugRenderer implements DebugRenderer.SimpleDebugRenderer {
   private static final Duration REFRESH_INTERVAL = Duration.ofMillis(500L);
   private static final int RADIUS = 10;
   private static final Vector4f LIGHT_AND_BLOCKS_COLOR = new Vector4f(1.0F, 1.0F, 0.0F, 0.25F);
   private static final Vector4f LIGHT_ONLY_COLOR = new Vector4f(0.25F, 0.125F, 0.0F, 0.125F);
   private final Minecraft minecraft;
   private final LightLayer lightLayer;
   private Instant lastUpdateTime = Instant.now();
   @Nullable
   private LightSectionDebugRenderer.SectionData data;

   @Override
   public void render(
      PoseStack arg0_me54862e8c1ecc08f,
      MultiBufferSource arg1_me54862e8c1ecc08f,
      double arg2_me54862e8c1ecc08f,
      double arg3_me54862e8c1ecc08f,
      double arg4_me54862e8c1ecc08f
   ) {
      Instant local9_1_me54862e8c1ecc08f = Instant.now();
      if (this.data == null || Duration.between(this.lastUpdateTime, local9_1_me54862e8c1ecc08f).compareTo(REFRESH_INTERVAL) > 0) {
         this.lastUpdateTime = local9_1_me54862e8c1ecc08f;
         this.data = new LightSectionDebugRenderer.SectionData(
            this.minecraft.level.getLightEngine(), SectionPos.of(this.minecraft.player.blockPosition()), 10, this.lightLayer
         );
      }

      renderEdges(
         arg0_me54862e8c1ecc08f,
         this.data.lightAndBlocksShape,
         this.data.minPos,
         arg1_me54862e8c1ecc08f,
         arg2_me54862e8c1ecc08f,
         arg3_me54862e8c1ecc08f,
         arg4_me54862e8c1ecc08f,
         LIGHT_AND_BLOCKS_COLOR
      );
      renderEdges(
         arg0_me54862e8c1ecc08f,
         this.data.lightShape,
         this.data.minPos,
         arg1_me54862e8c1ecc08f,
         arg2_me54862e8c1ecc08f,
         arg3_me54862e8c1ecc08f,
         arg4_me54862e8c1ecc08f,
         LIGHT_ONLY_COLOR
      );
      VertexConsumer local10_4_me54862e8c1ecc08f = arg1_me54862e8c1ecc08f.getBuffer(RenderType.debugSectionQuads());
      renderFaces(
         arg0_me54862e8c1ecc08f,
         this.data.lightAndBlocksShape,
         this.data.minPos,
         local10_4_me54862e8c1ecc08f,
         arg2_me54862e8c1ecc08f,
         arg3_me54862e8c1ecc08f,
         arg4_me54862e8c1ecc08f,
         LIGHT_AND_BLOCKS_COLOR
      );
      renderFaces(
         arg0_me54862e8c1ecc08f,
         this.data.lightShape,
         this.data.minPos,
         local10_4_me54862e8c1ecc08f,
         arg2_me54862e8c1ecc08f,
         arg3_me54862e8c1ecc08f,
         arg4_me54862e8c1ecc08f,
         LIGHT_ONLY_COLOR
      );
   }

   private static void renderEdge(
      PoseStack arg0_m4db8772da98d0a9c,
      VertexConsumer arg1_m4db8772da98d0a9c,
      double arg2_m4db8772da98d0a9c,
      double arg3_m4db8772da98d0a9c,
      double arg4_m4db8772da98d0a9c,
      int arg5_m4db8772da98d0a9c,
      int arg6_m4db8772da98d0a9c,
      int arg7_m4db8772da98d0a9c,
      int arg8_m4db8772da98d0a9c,
      int arg9_m4db8772da98d0a9c,
      int arg10_m4db8772da98d0a9c,
      Vector4f arg11_m4db8772da98d0a9c
   ) {
      float local15_1_m4db8772da98d0a9c = (float)(SectionPos.sectionToBlockCoord(arg5_m4db8772da98d0a9c) - arg2_m4db8772da98d0a9c);
      float local16_2_m4db8772da98d0a9c = (float)(SectionPos.sectionToBlockCoord(arg6_m4db8772da98d0a9c) - arg3_m4db8772da98d0a9c);
      float local17_3_m4db8772da98d0a9c = (float)(SectionPos.sectionToBlockCoord(arg7_m4db8772da98d0a9c) - arg4_m4db8772da98d0a9c);
      float local18_4_m4db8772da98d0a9c = (float)(SectionPos.sectionToBlockCoord(arg8_m4db8772da98d0a9c) - arg2_m4db8772da98d0a9c);
      float local19_5_m4db8772da98d0a9c = (float)(SectionPos.sectionToBlockCoord(arg9_m4db8772da98d0a9c) - arg3_m4db8772da98d0a9c);
      float local20_6_m4db8772da98d0a9c = (float)(SectionPos.sectionToBlockCoord(arg10_m4db8772da98d0a9c) - arg4_m4db8772da98d0a9c);
      Matrix4f local21_7_m4db8772da98d0a9c = arg0_m4db8772da98d0a9c.last().pose();
      arg1_m4db8772da98d0a9c.addVertex(local21_7_m4db8772da98d0a9c, local15_1_m4db8772da98d0a9c, local16_2_m4db8772da98d0a9c, local17_3_m4db8772da98d0a9c)
         .setColor(arg11_m4db8772da98d0a9c.x(), arg11_m4db8772da98d0a9c.y(), arg11_m4db8772da98d0a9c.z(), 1.0F);
      arg1_m4db8772da98d0a9c.addVertex(local21_7_m4db8772da98d0a9c, local18_4_m4db8772da98d0a9c, local19_5_m4db8772da98d0a9c, local20_6_m4db8772da98d0a9c)
         .setColor(arg11_m4db8772da98d0a9c.x(), arg11_m4db8772da98d0a9c.y(), arg11_m4db8772da98d0a9c.z(), 1.0F);
   }

   private static void renderFaces(
      PoseStack arg0_m1bef76c24e8bc15b,
      DiscreteVoxelShape arg1_m1bef76c24e8bc15b,
      SectionPos arg2_m1bef76c24e8bc15b,
      VertexConsumer arg3_m1bef76c24e8bc15b,
      double arg4_m1bef76c24e8bc15b,
      double arg5_m1bef76c24e8bc15b,
      double arg6_m1bef76c24e8bc15b,
      Vector4f arg7_m1bef76c24e8bc15b
   ) {
      arg1_m1bef76c24e8bc15b.forAllFaces(
         (arg7_m05530f44fe7c95d5, arg8_m05530f44fe7c95d5, arg9_m05530f44fe7c95d5, arg10_m05530f44fe7c95d5) -> {
            int local14_1_m05530f44fe7c95d5 = arg8_m05530f44fe7c95d5 + arg2_m1bef76c24e8bc15b.getX();
            int local15_2_m05530f44fe7c95d5 = arg9_m05530f44fe7c95d5 + arg2_m1bef76c24e8bc15b.getY();
            int local16_3_m05530f44fe7c95d5 = arg10_m05530f44fe7c95d5 + arg2_m1bef76c24e8bc15b.getZ();
            renderFace(
               arg0_m1bef76c24e8bc15b,
               arg3_m1bef76c24e8bc15b,
               arg7_m05530f44fe7c95d5,
               arg4_m1bef76c24e8bc15b,
               arg5_m1bef76c24e8bc15b,
               arg6_m1bef76c24e8bc15b,
               local14_1_m05530f44fe7c95d5,
               local15_2_m05530f44fe7c95d5,
               local16_3_m05530f44fe7c95d5,
               arg7_m1bef76c24e8bc15b
            );
         }
      );
   }

   private static void renderFace(
      PoseStack arg0_m64aa5b77456dcf01,
      VertexConsumer arg1_m64aa5b77456dcf01,
      Direction arg2_m64aa5b77456dcf01,
      double arg3_m64aa5b77456dcf01,
      double arg4_m64aa5b77456dcf01,
      double arg5_m64aa5b77456dcf01,
      int arg6_m64aa5b77456dcf01,
      int arg7_m64aa5b77456dcf01,
      int arg8_m64aa5b77456dcf01,
      Vector4f arg9_m64aa5b77456dcf01
   ) {
      float local13_1_m64aa5b77456dcf01 = (float)(SectionPos.sectionToBlockCoord(arg6_m64aa5b77456dcf01) - arg3_m64aa5b77456dcf01);
      float local14_2_m64aa5b77456dcf01 = (float)(SectionPos.sectionToBlockCoord(arg7_m64aa5b77456dcf01) - arg4_m64aa5b77456dcf01);
      float local15_3_m64aa5b77456dcf01 = (float)(SectionPos.sectionToBlockCoord(arg8_m64aa5b77456dcf01) - arg5_m64aa5b77456dcf01);
      ShapeRenderer.renderFace(
         arg0_m64aa5b77456dcf01,
         arg1_m64aa5b77456dcf01,
         arg2_m64aa5b77456dcf01,
         local13_1_m64aa5b77456dcf01,
         local14_2_m64aa5b77456dcf01,
         local15_3_m64aa5b77456dcf01,
         local13_1_m64aa5b77456dcf01 + 16.0F,
         local14_2_m64aa5b77456dcf01 + 16.0F,
         local15_3_m64aa5b77456dcf01 + 16.0F,
         arg9_m64aa5b77456dcf01.x(),
         arg9_m64aa5b77456dcf01.y(),
         arg9_m64aa5b77456dcf01.z(),
         arg9_m64aa5b77456dcf01.w()
      );
   }

   public LightSectionDebugRenderer(Minecraft arg0_m4adcc73405ca2cc3, LightLayer arg1_m4adcc73405ca2cc3) {
      this.minecraft = arg0_m4adcc73405ca2cc3;
      this.lightLayer = arg1_m4adcc73405ca2cc3;
   }

   private static void renderEdges(
      PoseStack arg0_mba5b1e4551eeea49,
      DiscreteVoxelShape arg1_mba5b1e4551eeea49,
      SectionPos arg2_mba5b1e4551eeea49,
      MultiBufferSource arg3_mba5b1e4551eeea49,
      double arg4_mba5b1e4551eeea49,
      double arg5_mba5b1e4551eeea49,
      double arg6_mba5b1e4551eeea49,
      Vector4f arg7_mba5b1e4551eeea49
   ) {
      arg1_mba5b1e4551eeea49.forAllEdges(
         (arg7_mb8c941d3ae8e11d9, arg8_mb8c941d3ae8e11d9, arg9_mb8c941d3ae8e11d9, arg10_mb8c941d3ae8e11d9, arg11_mb8c941d3ae8e11d9, arg12_mb8c941d3ae8e11d9) -> {
            int local16_1_mb8c941d3ae8e11d9 = arg7_mb8c941d3ae8e11d9 + arg2_mba5b1e4551eeea49.getX();
            int local17_2_mb8c941d3ae8e11d9 = arg8_mb8c941d3ae8e11d9 + arg2_mba5b1e4551eeea49.getY();
            int local18_3_mb8c941d3ae8e11d9 = arg9_mb8c941d3ae8e11d9 + arg2_mba5b1e4551eeea49.getZ();
            int local19_4_mb8c941d3ae8e11d9 = arg10_mb8c941d3ae8e11d9 + arg2_mba5b1e4551eeea49.getX();
            int local20_5_mb8c941d3ae8e11d9 = arg11_mb8c941d3ae8e11d9 + arg2_mba5b1e4551eeea49.getY();
            int local21_6_mb8c941d3ae8e11d9 = arg12_mb8c941d3ae8e11d9 + arg2_mba5b1e4551eeea49.getZ();
            VertexConsumer local22_7_mb8c941d3ae8e11d9 = arg3_mba5b1e4551eeea49.getBuffer(RenderType.debugLineStrip(1.0));
            renderEdge(
               arg0_mba5b1e4551eeea49,
               local22_7_mb8c941d3ae8e11d9,
               arg4_mba5b1e4551eeea49,
               arg5_mba5b1e4551eeea49,
               arg6_mba5b1e4551eeea49,
               local16_1_mb8c941d3ae8e11d9,
               local17_2_mb8c941d3ae8e11d9,
               local18_3_mb8c941d3ae8e11d9,
               local19_4_mb8c941d3ae8e11d9,
               local20_5_mb8c941d3ae8e11d9,
               local21_6_mb8c941d3ae8e11d9,
               arg7_mba5b1e4551eeea49
            );
         },
         true
      );
   }

   @OnlyIn(Dist.CLIENT)
   static final class SectionData {
      final DiscreteVoxelShape lightAndBlocksShape;
      final DiscreteVoxelShape lightShape;
      final SectionPos minPos;

      SectionData(LevelLightEngine arg0_m2eefe0e7d3e71394, SectionPos arg1_m2eefe0e7d3e71394, int arg2_m2eefe0e7d3e71394, LightLayer arg3_m2eefe0e7d3e71394) {
         int local5_1_m2eefe0e7d3e71394 = arg2_m2eefe0e7d3e71394 * 2 + 1;
         this.lightAndBlocksShape = new BitSetDiscreteVoxelShape(local5_1_m2eefe0e7d3e71394, local5_1_m2eefe0e7d3e71394, local5_1_m2eefe0e7d3e71394);
         this.lightShape = new BitSetDiscreteVoxelShape(local5_1_m2eefe0e7d3e71394, local5_1_m2eefe0e7d3e71394, local5_1_m2eefe0e7d3e71394);

         for (int local6_2_m2eefe0e7d3e71394 = 0; local6_2_m2eefe0e7d3e71394 < local5_1_m2eefe0e7d3e71394; local6_2_m2eefe0e7d3e71394++) {
            for (int local7_3_m2eefe0e7d3e71394 = 0; local7_3_m2eefe0e7d3e71394 < local5_1_m2eefe0e7d3e71394; local7_3_m2eefe0e7d3e71394++) {
               for (int local8_4_m2eefe0e7d3e71394 = 0; local8_4_m2eefe0e7d3e71394 < local5_1_m2eefe0e7d3e71394; local8_4_m2eefe0e7d3e71394++) {
                  SectionPos local9_5_m2eefe0e7d3e71394 = SectionPos.of(
                     arg1_m2eefe0e7d3e71394.x() + local8_4_m2eefe0e7d3e71394 - arg2_m2eefe0e7d3e71394,
                     arg1_m2eefe0e7d3e71394.y() + local7_3_m2eefe0e7d3e71394 - arg2_m2eefe0e7d3e71394,
                     arg1_m2eefe0e7d3e71394.z() + local6_2_m2eefe0e7d3e71394 - arg2_m2eefe0e7d3e71394
                  );
                  LayerLightSectionStorage.SectionType local10_6_m2eefe0e7d3e71394 = arg0_m2eefe0e7d3e71394.getDebugSectionType(
                     arg3_m2eefe0e7d3e71394, local9_5_m2eefe0e7d3e71394
                  );
                  if (local10_6_m2eefe0e7d3e71394 == LayerLightSectionStorage.SectionType.LIGHT_AND_DATA) {
                     this.lightAndBlocksShape.fill(local8_4_m2eefe0e7d3e71394, local7_3_m2eefe0e7d3e71394, local6_2_m2eefe0e7d3e71394);
                     this.lightShape.fill(local8_4_m2eefe0e7d3e71394, local7_3_m2eefe0e7d3e71394, local6_2_m2eefe0e7d3e71394);
                  } else if (local10_6_m2eefe0e7d3e71394 == LayerLightSectionStorage.SectionType.LIGHT_ONLY) {
                     this.lightShape.fill(local8_4_m2eefe0e7d3e71394, local7_3_m2eefe0e7d3e71394, local6_2_m2eefe0e7d3e71394);
                  }
               }
            }
         }

         this.minPos = SectionPos.of(
            arg1_m2eefe0e7d3e71394.x() - arg2_m2eefe0e7d3e71394,
            arg1_m2eefe0e7d3e71394.y() - arg2_m2eefe0e7d3e71394,
            arg1_m2eefe0e7d3e71394.z() - arg2_m2eefe0e7d3e71394
         );
      }
   }
}
