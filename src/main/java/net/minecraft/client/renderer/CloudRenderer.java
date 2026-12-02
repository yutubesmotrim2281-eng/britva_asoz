package net.minecraft.client.renderer;

import com.mojang.blaze3d.buffers.BufferUsage;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.io.InputStream;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.client.CloudStatus;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Matrix4f;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public class CloudRenderer extends SimplePreparableReloadListener<Optional<CloudRenderer.TextureData>> implements AutoCloseable {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final ResourceLocation TEXTURE_LOCATION = ResourceLocation.withDefaultNamespace("textures/environment/clouds.png");
   private static final float CELL_SIZE_IN_BLOCKS = 12.0F;
   private static final float HEIGHT_IN_BLOCKS = 4.0F;
   private static final float BLOCKS_PER_SECOND = 0.6F;
   private static final long EMPTY_CELL = 0L;
   private static final int COLOR_OFFSET = 4;
   private static final int NORTH_OFFSET = 3;
   private static final int EAST_OFFSET = 2;
   private static final int SOUTH_OFFSET = 1;
   private static final int WEST_OFFSET = 0;
   private boolean needsRebuild = true;
   private int prevCellX = Integer.MIN_VALUE;
   private int prevCellZ = Integer.MIN_VALUE;
   private CloudRenderer.RelativeCameraPos prevRelativeCameraPos = CloudRenderer.RelativeCameraPos.INSIDE_CLOUDS;
   @Nullable
   private CloudStatus prevType;
   @Nullable
   private CloudRenderer.TextureData texture;
   private final VertexBuffer vertexBuffer = new VertexBuffer(BufferUsage.STATIC_WRITE);
   private boolean vertexBufferEmpty;

   private static long packCellData(
      int arg0_mb26964c4829b3c95,
      boolean arg1_mb26964c4829b3c95,
      boolean arg2_mb26964c4829b3c95,
      boolean arg3_mb26964c4829b3c95,
      boolean arg4_mb26964c4829b3c95
   ) {
      return (long)arg0_mb26964c4829b3c95 << 4
         | (arg1_mb26964c4829b3c95 ? 1 : 0) << 3
         | (arg2_mb26964c4829b3c95 ? 1 : 0) << 2
         | (arg3_mb26964c4829b3c95 ? 1 : 0) << 1
         | (arg4_mb26964c4829b3c95 ? 1 : 0) << 0;
   }

   protected void apply(
      Optional<CloudRenderer.TextureData> arg0_mb3c07bf80afdfef1, ResourceManager arg1_mb3c07bf80afdfef1, ProfilerFiller arg2_mb3c07bf80afdfef1
   ) {
      this.texture = arg0_mb3c07bf80afdfef1.orElse(null);
      this.needsRebuild = true;
   }

   private static boolean isSouthEmpty(long arg0_mfbef99bc4aa1c08a) {
      return (arg0_mfbef99bc4aa1c08a >> 1 & 1L) != 0L;
   }

   private void drawWithRenderType(
      RenderType arg0_m80865fd5a0177718,
      Matrix4f arg1_m80865fd5a0177718,
      Matrix4f arg2_m80865fd5a0177718,
      float arg3_m80865fd5a0177718,
      float arg4_m80865fd5a0177718,
      float arg5_m80865fd5a0177718
   ) {
      arg0_m80865fd5a0177718.setupRenderState();
      CompiledShaderProgram local7_1_m80865fd5a0177718 = RenderSystem.getShader();
      if (local7_1_m80865fd5a0177718 != null && local7_1_m80865fd5a0177718.MODEL_OFFSET != null) {
         local7_1_m80865fd5a0177718.MODEL_OFFSET.set(-arg3_m80865fd5a0177718, arg4_m80865fd5a0177718, -arg5_m80865fd5a0177718);
      }

      this.vertexBuffer.drawWithShader(arg1_m80865fd5a0177718, arg2_m80865fd5a0177718, local7_1_m80865fd5a0177718);
      arg0_m80865fd5a0177718.clearRenderState();
   }

   private static boolean isNorthEmpty(long arg0_m7800f1fee5902c27) {
      return (arg0_m7800f1fee5902c27 >> 3 & 1L) != 0L;
   }

   public void render(
      int arg0_mfad86c5b1e45881d,
      CloudStatus arg1_mfad86c5b1e45881d,
      float arg2_mfad86c5b1e45881d,
      Matrix4f arg3_mfad86c5b1e45881d,
      Matrix4f arg4_mfad86c5b1e45881d,
      Vec3 arg5_mfad86c5b1e45881d,
      float arg6_mfad86c5b1e45881d
   ) {
      if (this.texture != null) {
         float local8_1_mfad86c5b1e45881d = (float)(arg2_mfad86c5b1e45881d - arg5_mfad86c5b1e45881d.y);
         float local9_2_mfad86c5b1e45881d = local8_1_mfad86c5b1e45881d + 4.0F;
         CloudRenderer.RelativeCameraPos local10_3_mfad86c5b1e45881d;
         if (local9_2_mfad86c5b1e45881d < 0.0F) {
            local10_3_mfad86c5b1e45881d = CloudRenderer.RelativeCameraPos.ABOVE_CLOUDS;
         } else if (local8_1_mfad86c5b1e45881d > 0.0F) {
            local10_3_mfad86c5b1e45881d = CloudRenderer.RelativeCameraPos.BELOW_CLOUDS;
         } else {
            local10_3_mfad86c5b1e45881d = CloudRenderer.RelativeCameraPos.INSIDE_CLOUDS;
         }

         double local11_8_mfad86c5b1e45881d = arg5_mfad86c5b1e45881d.x + arg6_mfad86c5b1e45881d * 0.030000001F;
         double local13_9_mfad86c5b1e45881d = arg5_mfad86c5b1e45881d.z + 3.96F;
         double local15_10_mfad86c5b1e45881d = this.texture.width * 12.0;
         double local17_11_mfad86c5b1e45881d = this.texture.height * 12.0;
         local11_8_mfad86c5b1e45881d -= Mth.floor(local11_8_mfad86c5b1e45881d / local15_10_mfad86c5b1e45881d) * local15_10_mfad86c5b1e45881d;
         local13_9_mfad86c5b1e45881d -= Mth.floor(local13_9_mfad86c5b1e45881d / local17_11_mfad86c5b1e45881d) * local17_11_mfad86c5b1e45881d;
         int local19_12_mfad86c5b1e45881d = Mth.floor(local11_8_mfad86c5b1e45881d / 12.0);
         int local20_13_mfad86c5b1e45881d = Mth.floor(local13_9_mfad86c5b1e45881d / 12.0);
         float local21_14_mfad86c5b1e45881d = (float)(local11_8_mfad86c5b1e45881d - local19_12_mfad86c5b1e45881d * 12.0F);
         float local22_15_mfad86c5b1e45881d = (float)(local13_9_mfad86c5b1e45881d - local20_13_mfad86c5b1e45881d * 12.0F);
         RenderType local23_18_mfad86c5b1e45881d = arg1_mfad86c5b1e45881d == CloudStatus.FANCY ? RenderType.clouds() : RenderType.flatClouds();
         this.vertexBuffer.bind();
         if (this.needsRebuild
            || local19_12_mfad86c5b1e45881d != this.prevCellX
            || local20_13_mfad86c5b1e45881d != this.prevCellZ
            || local10_3_mfad86c5b1e45881d != this.prevRelativeCameraPos
            || arg1_mfad86c5b1e45881d != this.prevType) {
            this.needsRebuild = false;
            this.prevCellX = local19_12_mfad86c5b1e45881d;
            this.prevCellZ = local20_13_mfad86c5b1e45881d;
            this.prevRelativeCameraPos = local10_3_mfad86c5b1e45881d;
            this.prevType = arg1_mfad86c5b1e45881d;
            MeshData local24_20_mfad86c5b1e45881d = this.buildMesh(
               Tesselator.getInstance(),
               local19_12_mfad86c5b1e45881d,
               local20_13_mfad86c5b1e45881d,
               arg1_mfad86c5b1e45881d,
               local10_3_mfad86c5b1e45881d,
               local23_18_mfad86c5b1e45881d
            );
            if (local24_20_mfad86c5b1e45881d != null) {
               this.vertexBuffer.upload(local24_20_mfad86c5b1e45881d);
               this.vertexBufferEmpty = false;
            } else {
               this.vertexBufferEmpty = true;
            }
         }

         if (!this.vertexBufferEmpty) {
            RenderSystem.setShaderColor(
               ARGB.redFloat(arg0_mfad86c5b1e45881d), ARGB.greenFloat(arg0_mfad86c5b1e45881d), ARGB.blueFloat(arg0_mfad86c5b1e45881d), 1.0F
            );
            if (arg1_mfad86c5b1e45881d == CloudStatus.FANCY) {
               this.drawWithRenderType(
                  RenderType.cloudsDepthOnly(),
                  arg3_mfad86c5b1e45881d,
                  arg4_mfad86c5b1e45881d,
                  local21_14_mfad86c5b1e45881d,
                  local8_1_mfad86c5b1e45881d,
                  local22_15_mfad86c5b1e45881d
               );
            }

            this.drawWithRenderType(
               local23_18_mfad86c5b1e45881d,
               arg3_mfad86c5b1e45881d,
               arg4_mfad86c5b1e45881d,
               local21_14_mfad86c5b1e45881d,
               local8_1_mfad86c5b1e45881d,
               local22_15_mfad86c5b1e45881d
            );
            VertexBuffer.unbind();
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
         }
      }
   }

   private static int getColor(long arg0_md2e5d0a2e87468cd) {
      return (int)(arg0_md2e5d0a2e87468cd >> 4 & 4294967295L);
   }

   private static boolean isCellEmpty(int arg0_m99148ed39401e617) {
      return ARGB.alpha(arg0_m99148ed39401e617) < 10;
   }

   @Override
   public void close() {
      this.vertexBuffer.close();
   }

   @Nullable
   private MeshData buildMesh(
      Tesselator arg0_m1685dfdca91e8d89,
      int arg1_m1685dfdca91e8d89,
      int arg2_m1685dfdca91e8d89,
      CloudStatus arg3_m1685dfdca91e8d89,
      CloudRenderer.RelativeCameraPos arg4_m1685dfdca91e8d89,
      RenderType arg5_m1685dfdca91e8d89
   ) {
      float local7_1_m1685dfdca91e8d89 = 0.8F;
      int local8_2_m1685dfdca91e8d89 = ARGB.colorFromFloat(0.8F, 1.0F, 1.0F, 1.0F);
      int local9_3_m1685dfdca91e8d89 = ARGB.colorFromFloat(0.8F, 0.9F, 0.9F, 0.9F);
      int local10_4_m1685dfdca91e8d89 = ARGB.colorFromFloat(0.8F, 0.7F, 0.7F, 0.7F);
      int local11_5_m1685dfdca91e8d89 = ARGB.colorFromFloat(0.8F, 0.8F, 0.8F, 0.8F);
      BufferBuilder local12_6_m1685dfdca91e8d89 = arg0_m1685dfdca91e8d89.begin(arg5_m1685dfdca91e8d89.mode(), arg5_m1685dfdca91e8d89.format());
      this.buildMesh(
         arg4_m1685dfdca91e8d89,
         local12_6_m1685dfdca91e8d89,
         arg1_m1685dfdca91e8d89,
         arg2_m1685dfdca91e8d89,
         local10_4_m1685dfdca91e8d89,
         local8_2_m1685dfdca91e8d89,
         local9_3_m1685dfdca91e8d89,
         local11_5_m1685dfdca91e8d89,
         arg3_m1685dfdca91e8d89 == CloudStatus.FANCY
      );
      return local12_6_m1685dfdca91e8d89.build();
   }

   protected Optional<CloudRenderer.TextureData> prepare(ResourceManager arg0_mcd973b84ed974c97, ProfilerFiller arg1_mcd973b84ed974c97) {
      try (
         InputStream local4_1_mcd973b84ed974c97 = arg0_mcd973b84ed974c97.open(TEXTURE_LOCATION);
         NativeImage local5_2_mcd973b84ed974c97 = NativeImage.read(local4_1_mcd973b84ed974c97);
      ) {
         int local6_3_mcd973b84ed974c97 = local5_2_mcd973b84ed974c97.getWidth();
         int local7_4_mcd973b84ed974c97 = local5_2_mcd973b84ed974c97.getHeight();
         long[] local8_5_mcd973b84ed974c97 = new long[local6_3_mcd973b84ed974c97 * local7_4_mcd973b84ed974c97];

         for (int local9_6_mcd973b84ed974c97 = 0; local9_6_mcd973b84ed974c97 < local7_4_mcd973b84ed974c97; local9_6_mcd973b84ed974c97++) {
            for (int local10_7_mcd973b84ed974c97 = 0; local10_7_mcd973b84ed974c97 < local6_3_mcd973b84ed974c97; local10_7_mcd973b84ed974c97++) {
               int local11_8_mcd973b84ed974c97 = local5_2_mcd973b84ed974c97.getPixel(local10_7_mcd973b84ed974c97, local9_6_mcd973b84ed974c97);
               if (isCellEmpty(local11_8_mcd973b84ed974c97)) {
                  local8_5_mcd973b84ed974c97[local10_7_mcd973b84ed974c97 + local9_6_mcd973b84ed974c97 * local6_3_mcd973b84ed974c97] = 0L;
               } else {
                  boolean local12_10_mcd973b84ed974c97 = isCellEmpty(
                     local5_2_mcd973b84ed974c97.getPixel(local10_7_mcd973b84ed974c97, Math.floorMod(local9_6_mcd973b84ed974c97 - 1, local7_4_mcd973b84ed974c97))
                  );
                  boolean local13_11_mcd973b84ed974c97 = isCellEmpty(
                     local5_2_mcd973b84ed974c97.getPixel(Math.floorMod(local10_7_mcd973b84ed974c97 + 1, local7_4_mcd973b84ed974c97), local9_6_mcd973b84ed974c97)
                  );
                  boolean local14_12_mcd973b84ed974c97 = isCellEmpty(
                     local5_2_mcd973b84ed974c97.getPixel(local10_7_mcd973b84ed974c97, Math.floorMod(local9_6_mcd973b84ed974c97 + 1, local7_4_mcd973b84ed974c97))
                  );
                  boolean local15_13_mcd973b84ed974c97 = isCellEmpty(
                     local5_2_mcd973b84ed974c97.getPixel(Math.floorMod(local10_7_mcd973b84ed974c97 - 1, local7_4_mcd973b84ed974c97), local9_6_mcd973b84ed974c97)
                  );
                  local8_5_mcd973b84ed974c97[local10_7_mcd973b84ed974c97 + local9_6_mcd973b84ed974c97 * local6_3_mcd973b84ed974c97] = packCellData(
                     local11_8_mcd973b84ed974c97,
                     local12_10_mcd973b84ed974c97,
                     local13_11_mcd973b84ed974c97,
                     local14_12_mcd973b84ed974c97,
                     local15_13_mcd973b84ed974c97
                  );
               }
            }
         }

         return Optional.of(new CloudRenderer.TextureData(local8_5_mcd973b84ed974c97, local6_3_mcd973b84ed974c97, local7_4_mcd973b84ed974c97));
      } catch (IOException local3_32_mcd973b84ed974c97) {
         LOGGER.error("Failed to load cloud texture", local3_32_mcd973b84ed974c97);
         return Optional.empty();
      }
   }

   private void buildMesh(
      CloudRenderer.RelativeCameraPos arg0_mbd03f6945052ed91,
      BufferBuilder arg1_mbd03f6945052ed91,
      int arg2_mbd03f6945052ed91,
      int arg3_mbd03f6945052ed91,
      int arg4_mbd03f6945052ed91,
      int arg5_mbd03f6945052ed91,
      int arg6_mbd03f6945052ed91,
      int arg7_mbd03f6945052ed91,
      boolean arg8_mbd03f6945052ed91
   ) {
      if (this.texture != null) {
         int local10_1_mbd03f6945052ed91 = 32;
         long[] local11_2_mbd03f6945052ed91 = this.texture.cells;
         int local12_3_mbd03f6945052ed91 = this.texture.width;
         int local13_4_mbd03f6945052ed91 = this.texture.height;

         for (int local14_5_mbd03f6945052ed91 = -32; local14_5_mbd03f6945052ed91 <= 32; local14_5_mbd03f6945052ed91++) {
            for (int local15_6_mbd03f6945052ed91 = -32; local15_6_mbd03f6945052ed91 <= 32; local15_6_mbd03f6945052ed91++) {
               int local16_7_mbd03f6945052ed91 = Math.floorMod(arg2_mbd03f6945052ed91 + local15_6_mbd03f6945052ed91, local12_3_mbd03f6945052ed91);
               int local17_8_mbd03f6945052ed91 = Math.floorMod(arg3_mbd03f6945052ed91 + local14_5_mbd03f6945052ed91, local13_4_mbd03f6945052ed91);
               long local18_9_mbd03f6945052ed91 = local11_2_mbd03f6945052ed91[local16_7_mbd03f6945052ed91
                  + local17_8_mbd03f6945052ed91 * local12_3_mbd03f6945052ed91];
               if (local18_9_mbd03f6945052ed91 != 0L) {
                  int local20_10_mbd03f6945052ed91 = getColor(local18_9_mbd03f6945052ed91);
                  if (arg8_mbd03f6945052ed91) {
                     this.buildExtrudedCell(
                        arg0_mbd03f6945052ed91,
                        arg1_mbd03f6945052ed91,
                        ARGB.multiply(arg4_mbd03f6945052ed91, local20_10_mbd03f6945052ed91),
                        ARGB.multiply(arg5_mbd03f6945052ed91, local20_10_mbd03f6945052ed91),
                        ARGB.multiply(arg6_mbd03f6945052ed91, local20_10_mbd03f6945052ed91),
                        ARGB.multiply(arg7_mbd03f6945052ed91, local20_10_mbd03f6945052ed91),
                        local15_6_mbd03f6945052ed91,
                        local14_5_mbd03f6945052ed91,
                        local18_9_mbd03f6945052ed91
                     );
                  } else {
                     this.buildFlatCell(
                        arg1_mbd03f6945052ed91,
                        ARGB.multiply(arg5_mbd03f6945052ed91, local20_10_mbd03f6945052ed91),
                        local15_6_mbd03f6945052ed91,
                        local14_5_mbd03f6945052ed91
                     );
                  }
               }
            }
         }
      }
   }

   private void buildFlatCell(BufferBuilder arg0_m235677c64c824339, int arg1_m235677c64c824339, int arg2_m235677c64c824339, int arg3_m235677c64c824339) {
      float local5_1_m235677c64c824339 = arg2_m235677c64c824339 * 12.0F;
      float local6_2_m235677c64c824339 = local5_1_m235677c64c824339 + 12.0F;
      float local7_3_m235677c64c824339 = arg3_m235677c64c824339 * 12.0F;
      float local8_4_m235677c64c824339 = local7_3_m235677c64c824339 + 12.0F;
      arg0_m235677c64c824339.addVertex(local5_1_m235677c64c824339, 0.0F, local7_3_m235677c64c824339).setColor(arg1_m235677c64c824339);
      arg0_m235677c64c824339.addVertex(local5_1_m235677c64c824339, 0.0F, local8_4_m235677c64c824339).setColor(arg1_m235677c64c824339);
      arg0_m235677c64c824339.addVertex(local6_2_m235677c64c824339, 0.0F, local8_4_m235677c64c824339).setColor(arg1_m235677c64c824339);
      arg0_m235677c64c824339.addVertex(local6_2_m235677c64c824339, 0.0F, local7_3_m235677c64c824339).setColor(arg1_m235677c64c824339);
   }

   private static boolean isWestEmpty(long arg0_mad0e9331c13bd2e6) {
      return (arg0_mad0e9331c13bd2e6 >> 0 & 1L) != 0L;
   }

   private void buildExtrudedCell(
      CloudRenderer.RelativeCameraPos arg0_m2ba671fc5acfd0e8,
      BufferBuilder arg1_m2ba671fc5acfd0e8,
      int arg2_m2ba671fc5acfd0e8,
      int arg3_m2ba671fc5acfd0e8,
      int arg4_m2ba671fc5acfd0e8,
      int arg5_m2ba671fc5acfd0e8,
      int arg6_m2ba671fc5acfd0e8,
      int arg7_m2ba671fc5acfd0e8,
      long arg8_m2ba671fc5acfd0e8
   ) {
      float local11_1_m2ba671fc5acfd0e8 = arg6_m2ba671fc5acfd0e8 * 12.0F;
      float local12_2_m2ba671fc5acfd0e8 = local11_1_m2ba671fc5acfd0e8 + 12.0F;
      float local13_3_m2ba671fc5acfd0e8 = 0.0F;
      float local14_4_m2ba671fc5acfd0e8 = 4.0F;
      float local15_5_m2ba671fc5acfd0e8 = arg7_m2ba671fc5acfd0e8 * 12.0F;
      float local16_6_m2ba671fc5acfd0e8 = local15_5_m2ba671fc5acfd0e8 + 12.0F;
      if (arg0_m2ba671fc5acfd0e8 != CloudRenderer.RelativeCameraPos.BELOW_CLOUDS) {
         arg1_m2ba671fc5acfd0e8.addVertex(local11_1_m2ba671fc5acfd0e8, 4.0F, local15_5_m2ba671fc5acfd0e8).setColor(arg3_m2ba671fc5acfd0e8);
         arg1_m2ba671fc5acfd0e8.addVertex(local11_1_m2ba671fc5acfd0e8, 4.0F, local16_6_m2ba671fc5acfd0e8).setColor(arg3_m2ba671fc5acfd0e8);
         arg1_m2ba671fc5acfd0e8.addVertex(local12_2_m2ba671fc5acfd0e8, 4.0F, local16_6_m2ba671fc5acfd0e8).setColor(arg3_m2ba671fc5acfd0e8);
         arg1_m2ba671fc5acfd0e8.addVertex(local12_2_m2ba671fc5acfd0e8, 4.0F, local15_5_m2ba671fc5acfd0e8).setColor(arg3_m2ba671fc5acfd0e8);
      }

      if (arg0_m2ba671fc5acfd0e8 != CloudRenderer.RelativeCameraPos.ABOVE_CLOUDS) {
         arg1_m2ba671fc5acfd0e8.addVertex(local12_2_m2ba671fc5acfd0e8, 0.0F, local15_5_m2ba671fc5acfd0e8).setColor(arg2_m2ba671fc5acfd0e8);
         arg1_m2ba671fc5acfd0e8.addVertex(local12_2_m2ba671fc5acfd0e8, 0.0F, local16_6_m2ba671fc5acfd0e8).setColor(arg2_m2ba671fc5acfd0e8);
         arg1_m2ba671fc5acfd0e8.addVertex(local11_1_m2ba671fc5acfd0e8, 0.0F, local16_6_m2ba671fc5acfd0e8).setColor(arg2_m2ba671fc5acfd0e8);
         arg1_m2ba671fc5acfd0e8.addVertex(local11_1_m2ba671fc5acfd0e8, 0.0F, local15_5_m2ba671fc5acfd0e8).setColor(arg2_m2ba671fc5acfd0e8);
      }

      if (isNorthEmpty(arg8_m2ba671fc5acfd0e8) && arg7_m2ba671fc5acfd0e8 > 0) {
         arg1_m2ba671fc5acfd0e8.addVertex(local11_1_m2ba671fc5acfd0e8, 0.0F, local15_5_m2ba671fc5acfd0e8).setColor(arg5_m2ba671fc5acfd0e8);
         arg1_m2ba671fc5acfd0e8.addVertex(local11_1_m2ba671fc5acfd0e8, 4.0F, local15_5_m2ba671fc5acfd0e8).setColor(arg5_m2ba671fc5acfd0e8);
         arg1_m2ba671fc5acfd0e8.addVertex(local12_2_m2ba671fc5acfd0e8, 4.0F, local15_5_m2ba671fc5acfd0e8).setColor(arg5_m2ba671fc5acfd0e8);
         arg1_m2ba671fc5acfd0e8.addVertex(local12_2_m2ba671fc5acfd0e8, 0.0F, local15_5_m2ba671fc5acfd0e8).setColor(arg5_m2ba671fc5acfd0e8);
      }

      if (isSouthEmpty(arg8_m2ba671fc5acfd0e8) && arg7_m2ba671fc5acfd0e8 < 0) {
         arg1_m2ba671fc5acfd0e8.addVertex(local12_2_m2ba671fc5acfd0e8, 0.0F, local16_6_m2ba671fc5acfd0e8).setColor(arg5_m2ba671fc5acfd0e8);
         arg1_m2ba671fc5acfd0e8.addVertex(local12_2_m2ba671fc5acfd0e8, 4.0F, local16_6_m2ba671fc5acfd0e8).setColor(arg5_m2ba671fc5acfd0e8);
         arg1_m2ba671fc5acfd0e8.addVertex(local11_1_m2ba671fc5acfd0e8, 4.0F, local16_6_m2ba671fc5acfd0e8).setColor(arg5_m2ba671fc5acfd0e8);
         arg1_m2ba671fc5acfd0e8.addVertex(local11_1_m2ba671fc5acfd0e8, 0.0F, local16_6_m2ba671fc5acfd0e8).setColor(arg5_m2ba671fc5acfd0e8);
      }

      if (isWestEmpty(arg8_m2ba671fc5acfd0e8) && arg6_m2ba671fc5acfd0e8 > 0) {
         arg1_m2ba671fc5acfd0e8.addVertex(local11_1_m2ba671fc5acfd0e8, 0.0F, local16_6_m2ba671fc5acfd0e8).setColor(arg4_m2ba671fc5acfd0e8);
         arg1_m2ba671fc5acfd0e8.addVertex(local11_1_m2ba671fc5acfd0e8, 4.0F, local16_6_m2ba671fc5acfd0e8).setColor(arg4_m2ba671fc5acfd0e8);
         arg1_m2ba671fc5acfd0e8.addVertex(local11_1_m2ba671fc5acfd0e8, 4.0F, local15_5_m2ba671fc5acfd0e8).setColor(arg4_m2ba671fc5acfd0e8);
         arg1_m2ba671fc5acfd0e8.addVertex(local11_1_m2ba671fc5acfd0e8, 0.0F, local15_5_m2ba671fc5acfd0e8).setColor(arg4_m2ba671fc5acfd0e8);
      }

      if (isEastEmpty(arg8_m2ba671fc5acfd0e8) && arg6_m2ba671fc5acfd0e8 < 0) {
         arg1_m2ba671fc5acfd0e8.addVertex(local12_2_m2ba671fc5acfd0e8, 0.0F, local15_5_m2ba671fc5acfd0e8).setColor(arg4_m2ba671fc5acfd0e8);
         arg1_m2ba671fc5acfd0e8.addVertex(local12_2_m2ba671fc5acfd0e8, 4.0F, local15_5_m2ba671fc5acfd0e8).setColor(arg4_m2ba671fc5acfd0e8);
         arg1_m2ba671fc5acfd0e8.addVertex(local12_2_m2ba671fc5acfd0e8, 4.0F, local16_6_m2ba671fc5acfd0e8).setColor(arg4_m2ba671fc5acfd0e8);
         arg1_m2ba671fc5acfd0e8.addVertex(local12_2_m2ba671fc5acfd0e8, 0.0F, local16_6_m2ba671fc5acfd0e8).setColor(arg4_m2ba671fc5acfd0e8);
      }

      boolean local17_15_m2ba671fc5acfd0e8 = Math.abs(arg6_m2ba671fc5acfd0e8) <= 1 && Math.abs(arg7_m2ba671fc5acfd0e8) <= 1;
      if (local17_15_m2ba671fc5acfd0e8) {
         arg1_m2ba671fc5acfd0e8.addVertex(local12_2_m2ba671fc5acfd0e8, 4.0F, local15_5_m2ba671fc5acfd0e8).setColor(arg3_m2ba671fc5acfd0e8);
         arg1_m2ba671fc5acfd0e8.addVertex(local12_2_m2ba671fc5acfd0e8, 4.0F, local16_6_m2ba671fc5acfd0e8).setColor(arg3_m2ba671fc5acfd0e8);
         arg1_m2ba671fc5acfd0e8.addVertex(local11_1_m2ba671fc5acfd0e8, 4.0F, local16_6_m2ba671fc5acfd0e8).setColor(arg3_m2ba671fc5acfd0e8);
         arg1_m2ba671fc5acfd0e8.addVertex(local11_1_m2ba671fc5acfd0e8, 4.0F, local15_5_m2ba671fc5acfd0e8).setColor(arg3_m2ba671fc5acfd0e8);
         arg1_m2ba671fc5acfd0e8.addVertex(local11_1_m2ba671fc5acfd0e8, 0.0F, local15_5_m2ba671fc5acfd0e8).setColor(arg2_m2ba671fc5acfd0e8);
         arg1_m2ba671fc5acfd0e8.addVertex(local11_1_m2ba671fc5acfd0e8, 0.0F, local16_6_m2ba671fc5acfd0e8).setColor(arg2_m2ba671fc5acfd0e8);
         arg1_m2ba671fc5acfd0e8.addVertex(local12_2_m2ba671fc5acfd0e8, 0.0F, local16_6_m2ba671fc5acfd0e8).setColor(arg2_m2ba671fc5acfd0e8);
         arg1_m2ba671fc5acfd0e8.addVertex(local12_2_m2ba671fc5acfd0e8, 0.0F, local15_5_m2ba671fc5acfd0e8).setColor(arg2_m2ba671fc5acfd0e8);
         arg1_m2ba671fc5acfd0e8.addVertex(local12_2_m2ba671fc5acfd0e8, 0.0F, local15_5_m2ba671fc5acfd0e8).setColor(arg5_m2ba671fc5acfd0e8);
         arg1_m2ba671fc5acfd0e8.addVertex(local12_2_m2ba671fc5acfd0e8, 4.0F, local15_5_m2ba671fc5acfd0e8).setColor(arg5_m2ba671fc5acfd0e8);
         arg1_m2ba671fc5acfd0e8.addVertex(local11_1_m2ba671fc5acfd0e8, 4.0F, local15_5_m2ba671fc5acfd0e8).setColor(arg5_m2ba671fc5acfd0e8);
         arg1_m2ba671fc5acfd0e8.addVertex(local11_1_m2ba671fc5acfd0e8, 0.0F, local15_5_m2ba671fc5acfd0e8).setColor(arg5_m2ba671fc5acfd0e8);
         arg1_m2ba671fc5acfd0e8.addVertex(local11_1_m2ba671fc5acfd0e8, 0.0F, local16_6_m2ba671fc5acfd0e8).setColor(arg5_m2ba671fc5acfd0e8);
         arg1_m2ba671fc5acfd0e8.addVertex(local11_1_m2ba671fc5acfd0e8, 4.0F, local16_6_m2ba671fc5acfd0e8).setColor(arg5_m2ba671fc5acfd0e8);
         arg1_m2ba671fc5acfd0e8.addVertex(local12_2_m2ba671fc5acfd0e8, 4.0F, local16_6_m2ba671fc5acfd0e8).setColor(arg5_m2ba671fc5acfd0e8);
         arg1_m2ba671fc5acfd0e8.addVertex(local12_2_m2ba671fc5acfd0e8, 0.0F, local16_6_m2ba671fc5acfd0e8).setColor(arg5_m2ba671fc5acfd0e8);
         arg1_m2ba671fc5acfd0e8.addVertex(local11_1_m2ba671fc5acfd0e8, 0.0F, local15_5_m2ba671fc5acfd0e8).setColor(arg4_m2ba671fc5acfd0e8);
         arg1_m2ba671fc5acfd0e8.addVertex(local11_1_m2ba671fc5acfd0e8, 4.0F, local15_5_m2ba671fc5acfd0e8).setColor(arg4_m2ba671fc5acfd0e8);
         arg1_m2ba671fc5acfd0e8.addVertex(local11_1_m2ba671fc5acfd0e8, 4.0F, local16_6_m2ba671fc5acfd0e8).setColor(arg4_m2ba671fc5acfd0e8);
         arg1_m2ba671fc5acfd0e8.addVertex(local11_1_m2ba671fc5acfd0e8, 0.0F, local16_6_m2ba671fc5acfd0e8).setColor(arg4_m2ba671fc5acfd0e8);
         arg1_m2ba671fc5acfd0e8.addVertex(local12_2_m2ba671fc5acfd0e8, 0.0F, local16_6_m2ba671fc5acfd0e8).setColor(arg4_m2ba671fc5acfd0e8);
         arg1_m2ba671fc5acfd0e8.addVertex(local12_2_m2ba671fc5acfd0e8, 4.0F, local16_6_m2ba671fc5acfd0e8).setColor(arg4_m2ba671fc5acfd0e8);
         arg1_m2ba671fc5acfd0e8.addVertex(local12_2_m2ba671fc5acfd0e8, 4.0F, local15_5_m2ba671fc5acfd0e8).setColor(arg4_m2ba671fc5acfd0e8);
         arg1_m2ba671fc5acfd0e8.addVertex(local12_2_m2ba671fc5acfd0e8, 0.0F, local15_5_m2ba671fc5acfd0e8).setColor(arg4_m2ba671fc5acfd0e8);
      }
   }

   private static boolean isEastEmpty(long arg0_m528524ba92c74300) {
      return (arg0_m528524ba92c74300 >> 2 & 1L) != 0L;
   }

   public void markForRebuild() {
      this.needsRebuild = true;
   }

   @OnlyIn(Dist.CLIENT)
   enum RelativeCameraPos {
      ABOVE_CLOUDS,
      INSIDE_CLOUDS,
      BELOW_CLOUDS;
   }

   @OnlyIn(Dist.CLIENT)
   public record TextureData(long[] cells, int width, int height) {
   }
}
