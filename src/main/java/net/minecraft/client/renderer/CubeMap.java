package net.minecraft.client.renderer;

import com.mojang.blaze3d.ProjectionType;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.List;
import java.util.stream.IntStream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.BufferUploader;

@OnlyIn(Dist.CLIENT)
public class CubeMap {
   private static final int SIDES = 6;
   private final List<ResourceLocation> sides;

   public CubeMap(ResourceLocation arg0_m49d49e1afd7bcfb1) {
      this.sides = IntStream.range(0, 6)
         .mapToObj(arg1_mb174930b50fb46b5 -> arg0_m49d49e1afd7bcfb1.withPath(arg0_m49d49e1afd7bcfb1.getPath() + "_" + arg1_mb174930b50fb46b5 + ".png"))
         .toList();
   }

   public void registerTextures(TextureManager arg0_m08eb307ba61cf5d3) {
      for (ResourceLocation local3_2_m08eb307ba61cf5d3 : this.sides) {
         arg0_m08eb307ba61cf5d3.registerForNextReload(local3_2_m08eb307ba61cf5d3);
      }
   }

   public void render(Minecraft arg0_m2902b2fb1312a699, float arg1_m2902b2fb1312a699, float arg2_m2902b2fb1312a699, float arg3_m2902b2fb1312a699) {
      Tesselator local5_1_m2902b2fb1312a699 = Tesselator.getInstance();
      Matrix4f local6_2_m2902b2fb1312a699 = new Matrix4f()
         .setPerspective(1.4835298F, (float)arg0_m2902b2fb1312a699.getWindow().getWidth() / arg0_m2902b2fb1312a699.getWindow().getHeight(), 0.05F, 10.0F);
      RenderSystem.backupProjectionMatrix();
      RenderSystem.setProjectionMatrix(local6_2_m2902b2fb1312a699, ProjectionType.PERSPECTIVE);
      Matrix4fStack local7_3_m2902b2fb1312a699 = RenderSystem.getModelViewStack();
      local7_3_m2902b2fb1312a699.pushMatrix();
      local7_3_m2902b2fb1312a699.rotationX((float) Math.PI);
      RenderSystem.setShader(CoreShaders.POSITION_TEX_COLOR);
      RenderSystem.enableBlend();
      RenderSystem.disableCull();
      RenderSystem.depthMask(false);
      int local8_4_m2902b2fb1312a699 = 2;

      for (int local9_5_m2902b2fb1312a699 = 0; local9_5_m2902b2fb1312a699 < 4; local9_5_m2902b2fb1312a699++) {
         local7_3_m2902b2fb1312a699.pushMatrix();
         float local10_6_m2902b2fb1312a699 = (local9_5_m2902b2fb1312a699 % 2 / 2.0F - 0.5F) / 256.0F;
         float local11_7_m2902b2fb1312a699 = (local9_5_m2902b2fb1312a699 / 2 / 2.0F - 0.5F) / 256.0F;
         float local12_8_m2902b2fb1312a699 = 0.0F;
         local7_3_m2902b2fb1312a699.translate(local10_6_m2902b2fb1312a699, local11_7_m2902b2fb1312a699, 0.0F);
         local7_3_m2902b2fb1312a699.rotateX(arg1_m2902b2fb1312a699 * (float) (Math.PI / 180.0));
         local7_3_m2902b2fb1312a699.rotateY(arg2_m2902b2fb1312a699 * (float) (Math.PI / 180.0));

         for (int local13_9_m2902b2fb1312a699 = 0; local13_9_m2902b2fb1312a699 < 6; local13_9_m2902b2fb1312a699++) {
            RenderSystem.setShaderTexture(0, this.sides.get(local13_9_m2902b2fb1312a699));
            BufferBuilder local14_10_m2902b2fb1312a699 = local5_1_m2902b2fb1312a699.begin(VertexFormat.Mode.QUADS, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_TEX_COLOR);
            int local15_11_m2902b2fb1312a699 = Math.round(255.0F * arg3_m2902b2fb1312a699) / (local9_5_m2902b2fb1312a699 + 1);
            if (local13_9_m2902b2fb1312a699 == 0) {
               local14_10_m2902b2fb1312a699.addVertex(-1.0F, -1.0F, 1.0F).setUv(0.0F, 0.0F).setWhiteAlpha(local15_11_m2902b2fb1312a699);
               local14_10_m2902b2fb1312a699.addVertex(-1.0F, 1.0F, 1.0F).setUv(0.0F, 1.0F).setWhiteAlpha(local15_11_m2902b2fb1312a699);
               local14_10_m2902b2fb1312a699.addVertex(1.0F, 1.0F, 1.0F).setUv(1.0F, 1.0F).setWhiteAlpha(local15_11_m2902b2fb1312a699);
               local14_10_m2902b2fb1312a699.addVertex(1.0F, -1.0F, 1.0F).setUv(1.0F, 0.0F).setWhiteAlpha(local15_11_m2902b2fb1312a699);
            }

            if (local13_9_m2902b2fb1312a699 == 1) {
               local14_10_m2902b2fb1312a699.addVertex(1.0F, -1.0F, 1.0F).setUv(0.0F, 0.0F).setWhiteAlpha(local15_11_m2902b2fb1312a699);
               local14_10_m2902b2fb1312a699.addVertex(1.0F, 1.0F, 1.0F).setUv(0.0F, 1.0F).setWhiteAlpha(local15_11_m2902b2fb1312a699);
               local14_10_m2902b2fb1312a699.addVertex(1.0F, 1.0F, -1.0F).setUv(1.0F, 1.0F).setWhiteAlpha(local15_11_m2902b2fb1312a699);
               local14_10_m2902b2fb1312a699.addVertex(1.0F, -1.0F, -1.0F).setUv(1.0F, 0.0F).setWhiteAlpha(local15_11_m2902b2fb1312a699);
            }

            if (local13_9_m2902b2fb1312a699 == 2) {
               local14_10_m2902b2fb1312a699.addVertex(1.0F, -1.0F, -1.0F).setUv(0.0F, 0.0F).setWhiteAlpha(local15_11_m2902b2fb1312a699);
               local14_10_m2902b2fb1312a699.addVertex(1.0F, 1.0F, -1.0F).setUv(0.0F, 1.0F).setWhiteAlpha(local15_11_m2902b2fb1312a699);
               local14_10_m2902b2fb1312a699.addVertex(-1.0F, 1.0F, -1.0F).setUv(1.0F, 1.0F).setWhiteAlpha(local15_11_m2902b2fb1312a699);
               local14_10_m2902b2fb1312a699.addVertex(-1.0F, -1.0F, -1.0F).setUv(1.0F, 0.0F).setWhiteAlpha(local15_11_m2902b2fb1312a699);
            }

            if (local13_9_m2902b2fb1312a699 == 3) {
               local14_10_m2902b2fb1312a699.addVertex(-1.0F, -1.0F, -1.0F).setUv(0.0F, 0.0F).setWhiteAlpha(local15_11_m2902b2fb1312a699);
               local14_10_m2902b2fb1312a699.addVertex(-1.0F, 1.0F, -1.0F).setUv(0.0F, 1.0F).setWhiteAlpha(local15_11_m2902b2fb1312a699);
               local14_10_m2902b2fb1312a699.addVertex(-1.0F, 1.0F, 1.0F).setUv(1.0F, 1.0F).setWhiteAlpha(local15_11_m2902b2fb1312a699);
               local14_10_m2902b2fb1312a699.addVertex(-1.0F, -1.0F, 1.0F).setUv(1.0F, 0.0F).setWhiteAlpha(local15_11_m2902b2fb1312a699);
            }

            if (local13_9_m2902b2fb1312a699 == 4) {
               local14_10_m2902b2fb1312a699.addVertex(-1.0F, -1.0F, -1.0F).setUv(0.0F, 0.0F).setWhiteAlpha(local15_11_m2902b2fb1312a699);
               local14_10_m2902b2fb1312a699.addVertex(-1.0F, -1.0F, 1.0F).setUv(0.0F, 1.0F).setWhiteAlpha(local15_11_m2902b2fb1312a699);
               local14_10_m2902b2fb1312a699.addVertex(1.0F, -1.0F, 1.0F).setUv(1.0F, 1.0F).setWhiteAlpha(local15_11_m2902b2fb1312a699);
               local14_10_m2902b2fb1312a699.addVertex(1.0F, -1.0F, -1.0F).setUv(1.0F, 0.0F).setWhiteAlpha(local15_11_m2902b2fb1312a699);
            }

            if (local13_9_m2902b2fb1312a699 == 5) {
               local14_10_m2902b2fb1312a699.addVertex(-1.0F, 1.0F, 1.0F).setUv(0.0F, 0.0F).setWhiteAlpha(local15_11_m2902b2fb1312a699);
               local14_10_m2902b2fb1312a699.addVertex(-1.0F, 1.0F, -1.0F).setUv(0.0F, 1.0F).setWhiteAlpha(local15_11_m2902b2fb1312a699);
               local14_10_m2902b2fb1312a699.addVertex(1.0F, 1.0F, -1.0F).setUv(1.0F, 1.0F).setWhiteAlpha(local15_11_m2902b2fb1312a699);
               local14_10_m2902b2fb1312a699.addVertex(1.0F, 1.0F, 1.0F).setUv(1.0F, 0.0F).setWhiteAlpha(local15_11_m2902b2fb1312a699);
            }

            com.mojang.blaze3d.vertex.BufferUploader.drawWithShader(local14_10_m2902b2fb1312a699.buildOrThrow());
         }

         local7_3_m2902b2fb1312a699.popMatrix();
         RenderSystem.colorMask(true, true, true, false);
      }

      RenderSystem.colorMask(true, true, true, true);
      RenderSystem.restoreProjectionMatrix();
      local7_3_m2902b2fb1312a699.popMatrix();
      RenderSystem.depthMask(true);
      RenderSystem.enableCull();
      RenderSystem.enableDepthTest();
   }
}
