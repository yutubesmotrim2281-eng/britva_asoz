package com.mojang.blaze3d.vertex;

import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.core.Vec3i;
import net.minecraft.util.ARGB;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.system.MemoryStack;
import sg.ShaderPackVertexWriter;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;

@OnlyIn(Dist.CLIENT)
public interface VertexConsumer {
   default VertexConsumer addVertex(Matrix4f arg0_m0c32c9bcacfa2097, float arg1_m0c32c9bcacfa2097, float arg2_m0c32c9bcacfa2097, float arg3_m0c32c9bcacfa2097) {
      Vector3f local5_1_m0c32c9bcacfa2097 = arg0_m0c32c9bcacfa2097.transformPosition(
         arg1_m0c32c9bcacfa2097, arg2_m0c32c9bcacfa2097, arg3_m0c32c9bcacfa2097, VertexConsumerScratch.current().vertexPosition
      );
      return this.addVertex(local5_1_m0c32c9bcacfa2097.x(), local5_1_m0c32c9bcacfa2097.y(), local5_1_m0c32c9bcacfa2097.z());
   }

   default VertexConsumer setColor(int arg0_m8a1dd83d10cb85ea) {
      return this.setColor(
         ARGB.red(arg0_m8a1dd83d10cb85ea), ARGB.green(arg0_m8a1dd83d10cb85ea), ARGB.blue(arg0_m8a1dd83d10cb85ea), ARGB.alpha(arg0_m8a1dd83d10cb85ea)
      );
   }

   default VertexConsumer addVertex(
      PoseStack.Pose arg0_m0fca6183497366b5, float arg1_m0fca6183497366b5, float arg2_m0fca6183497366b5, float arg3_m0fca6183497366b5
   ) {
      return this.addVertex(arg0_m0fca6183497366b5.pose(), arg1_m0fca6183497366b5, arg2_m0fca6183497366b5, arg3_m0fca6183497366b5);
   }

   default VertexConsumer setNormal(PoseStack.Pose arg0_me2778046f7e0ab4b, Vector3f arg1_me2778046f7e0ab4b) {
      return this.setNormal(arg0_me2778046f7e0ab4b, arg1_me2778046f7e0ab4b.x(), arg1_me2778046f7e0ab4b.y(), arg1_me2778046f7e0ab4b.z());
   }

   default VertexConsumer setWhiteAlpha(int arg0_mcef6f0baadea779f) {
      return this.setColor(ARGB.color(arg0_mcef6f0baadea779f, -1));
   }

   VertexConsumer setUv(float var1, float var2);

   default void putBulkData(
      PoseStack.Pose arg0_m73727a1fd2bbe1fd,
      BakedQuad arg1_m73727a1fd2bbe1fd,
      float arg2_m73727a1fd2bbe1fd,
      float arg3_m73727a1fd2bbe1fd,
      float arg4_m73727a1fd2bbe1fd,
      float arg5_m73727a1fd2bbe1fd,
      int arg6_m73727a1fd2bbe1fd,
      int arg7_m73727a1fd2bbe1fd
   ) {
      this.putBulkDataFast(
         arg0_m73727a1fd2bbe1fd,
         arg1_m73727a1fd2bbe1fd,
         null,
         arg2_m73727a1fd2bbe1fd,
         arg3_m73727a1fd2bbe1fd,
         arg4_m73727a1fd2bbe1fd,
         arg5_m73727a1fd2bbe1fd,
         null,
         arg6_m73727a1fd2bbe1fd,
         arg7_m73727a1fd2bbe1fd,
         false
      );
   }

   default void putBulkData(
      PoseStack.Pose arg0_m0d9b73751fbb1c10,
      BakedQuad arg1_m0d9b73751fbb1c10,
      float[] arg2_m0d9b73751fbb1c10,
      float arg3_m0d9b73751fbb1c10,
      float arg4_m0d9b73751fbb1c10,
      float arg5_m0d9b73751fbb1c10,
      float arg6_m0d9b73751fbb1c10,
      int[] arg7_m0d9b73751fbb1c10,
      int arg8_m0d9b73751fbb1c10,
      boolean arg9_m0d9b73751fbb1c10
   ) {
      this.putBulkDataFast(
         arg0_m0d9b73751fbb1c10,
         arg1_m0d9b73751fbb1c10,
         arg2_m0d9b73751fbb1c10,
         arg3_m0d9b73751fbb1c10,
         arg4_m0d9b73751fbb1c10,
         arg5_m0d9b73751fbb1c10,
         arg6_m0d9b73751fbb1c10,
         arg7_m0d9b73751fbb1c10,
         0,
         arg8_m0d9b73751fbb1c10,
         arg9_m0d9b73751fbb1c10
      );
   }

   default VertexConsumer setLight(int arg0_m3be6fc61e7b0d5f2) {
      return this.setUv2(arg0_m3be6fc61e7b0d5f2 & 65535, arg0_m3be6fc61e7b0d5f2 >> 16 & 65535);
   }

   default VertexConsumer setColor(float arg0_m370b0e0c1d2911b1, float arg1_m370b0e0c1d2911b1, float arg2_m370b0e0c1d2911b1, float arg3_m370b0e0c1d2911b1) {
      return this.setColor(
         (int)(arg0_m370b0e0c1d2911b1 * 255.0F),
         (int)(arg1_m370b0e0c1d2911b1 * 255.0F),
         (int)(arg2_m370b0e0c1d2911b1 * 255.0F),
         (int)(arg3_m370b0e0c1d2911b1 * 255.0F)
      );
   }

   private void putBulkDataFallback(
      PoseStack.Pose arg0_m79a00f961eac6d22,
      BakedQuad arg1_m79a00f961eac6d22,
      float[] arg2_m79a00f961eac6d22,
      float arg3_m79a00f961eac6d22,
      float arg4_m79a00f961eac6d22,
      float arg5_m79a00f961eac6d22,
      float arg6_m79a00f961eac6d22,
      int[] arg7_m79a00f961eac6d22,
      int arg8_m79a00f961eac6d22,
      boolean arg9_m79a00f961eac6d22
   ) {
      int[] local11_1_m79a00f961eac6d22 = arg1_m79a00f961eac6d22.getVertices();
      Vec3i local12_2_m79a00f961eac6d22 = arg1_m79a00f961eac6d22.getDirection().getUnitVec3i();
      Matrix4f local13_3_m79a00f961eac6d22 = arg0_m79a00f961eac6d22.pose();
      Vector3f local14_4_m79a00f961eac6d22 = arg0_m79a00f961eac6d22.transformNormal(
         local12_2_m79a00f961eac6d22.getX(), local12_2_m79a00f961eac6d22.getY(), local12_2_m79a00f961eac6d22.getZ(), new Vector3f()
      );
      int local15_5_m79a00f961eac6d22 = 8;
      int local16_6_m79a00f961eac6d22 = local11_1_m79a00f961eac6d22.length / 8;
      int local17_7_m79a00f961eac6d22 = (int)(arg6_m79a00f961eac6d22 * 255.0F);
      int local18_8_m79a00f961eac6d22 = arg1_m79a00f961eac6d22.getLightEmission();

      try (MemoryStack local19_9_m79a00f961eac6d22 = MemoryStack.stackPush()) {
         ByteBuffer local20_10_m79a00f961eac6d22 = local19_9_m79a00f961eac6d22.malloc(com.mojang.blaze3d.vertex.DefaultVertexFormat.BLOCK.getVertexSize());
         IntBuffer local21_11_m79a00f961eac6d22 = local20_10_m79a00f961eac6d22.asIntBuffer();

         for (int local22_12_m79a00f961eac6d22 = 0; local22_12_m79a00f961eac6d22 < local16_6_m79a00f961eac6d22; local22_12_m79a00f961eac6d22++) {
            local21_11_m79a00f961eac6d22.clear();
            local21_11_m79a00f961eac6d22.put(local11_1_m79a00f961eac6d22, local22_12_m79a00f961eac6d22 * 8, 8);
            float local23_13_m79a00f961eac6d22 = local20_10_m79a00f961eac6d22.getFloat(0);
            float local24_14_m79a00f961eac6d22 = local20_10_m79a00f961eac6d22.getFloat(4);
            float local25_15_m79a00f961eac6d22 = local20_10_m79a00f961eac6d22.getFloat(8);
            boolean local29_16_m79a00f961eac6d22 = sg.ShaderPackVertexWriter.useSeparateAmbientOcclusion();
            float local30_19_m79a00f961eac6d22 = local29_16_m79a00f961eac6d22 ? 1.0F : arg2_m79a00f961eac6d22[local22_12_m79a00f961eac6d22];
            float local26_23_m79a00f961eac6d22;
            float local27_24_m79a00f961eac6d22;
            float local28_25_m79a00f961eac6d22;
            if (arg9_m79a00f961eac6d22) {
               float local31_20_m79a00f961eac6d22 = local20_10_m79a00f961eac6d22.get(12) & 0xFF;
               float local32_21_m79a00f961eac6d22 = local20_10_m79a00f961eac6d22.get(13) & 0xFF;
               float local33_22_m79a00f961eac6d22 = local20_10_m79a00f961eac6d22.get(14) & 0xFF;
               local26_23_m79a00f961eac6d22 = local31_20_m79a00f961eac6d22 * local30_19_m79a00f961eac6d22 * arg3_m79a00f961eac6d22;
               local27_24_m79a00f961eac6d22 = local32_21_m79a00f961eac6d22 * local30_19_m79a00f961eac6d22 * arg4_m79a00f961eac6d22;
               local28_25_m79a00f961eac6d22 = local33_22_m79a00f961eac6d22 * local30_19_m79a00f961eac6d22 * arg5_m79a00f961eac6d22;
            } else {
               local26_23_m79a00f961eac6d22 = local30_19_m79a00f961eac6d22 * arg3_m79a00f961eac6d22 * 255.0F;
               local27_24_m79a00f961eac6d22 = local30_19_m79a00f961eac6d22 * arg4_m79a00f961eac6d22 * 255.0F;
               local28_25_m79a00f961eac6d22 = local30_19_m79a00f961eac6d22 * arg5_m79a00f961eac6d22 * 255.0F;
            }

            int local31_32_m79a00f961eac6d22 = ARGB.color(
               local29_16_m79a00f961eac6d22 ? (int)(arg2_m79a00f961eac6d22[local22_12_m79a00f961eac6d22] * 255.0F) : local17_7_m79a00f961eac6d22,
               (int)local26_23_m79a00f961eac6d22,
               (int)local27_24_m79a00f961eac6d22,
               (int)local28_25_m79a00f961eac6d22
            );
            int local32_33_m79a00f961eac6d22 = LightTexture.lightCoordsWithEmission(
               arg7_m79a00f961eac6d22[local22_12_m79a00f961eac6d22], local18_8_m79a00f961eac6d22
            );
            float local33_34_m79a00f961eac6d22 = local20_10_m79a00f961eac6d22.getFloat(16);
            float local34_35_m79a00f961eac6d22 = local20_10_m79a00f961eac6d22.getFloat(20);
            Vector3f local35_36_m79a00f961eac6d22 = local13_3_m79a00f961eac6d22.transformPosition(
               local23_13_m79a00f961eac6d22, local24_14_m79a00f961eac6d22, local25_15_m79a00f961eac6d22, new Vector3f()
            );
            this.addVertex(
               local35_36_m79a00f961eac6d22.x(),
               local35_36_m79a00f961eac6d22.y(),
               local35_36_m79a00f961eac6d22.z(),
               local31_32_m79a00f961eac6d22,
               local33_34_m79a00f961eac6d22,
               local34_35_m79a00f961eac6d22,
               arg8_m79a00f961eac6d22,
               local32_33_m79a00f961eac6d22,
               local14_4_m79a00f961eac6d22.x(),
               local14_4_m79a00f961eac6d22.y(),
               local14_4_m79a00f961eac6d22.z()
            );
         }
      }
   }

   default VertexConsumer setOverlay(int arg0_m4540ae75ad9d7873) {
      return this.setUv1(arg0_m4540ae75ad9d7873 & 65535, arg0_m4540ae75ad9d7873 >> 16 & 65535);
   }

   VertexConsumer setNormal(float var1, float var2, float var3);

   VertexConsumer setUv2(int var1, int var2);

   default VertexConsumer addVertex(Vector3f arg0_mf89f7e0c0de64c66) {
      return this.addVertex(arg0_mf89f7e0c0de64c66.x(), arg0_mf89f7e0c0de64c66.y(), arg0_mf89f7e0c0de64c66.z());
   }

   private void putBulkDataFast(
      PoseStack.Pose arg0_ma47dea98e9206ab1,
      BakedQuad arg1_ma47dea98e9206ab1,
      float[] arg2_ma47dea98e9206ab1,
      float arg3_ma47dea98e9206ab1,
      float arg4_ma47dea98e9206ab1,
      float arg5_ma47dea98e9206ab1,
      float arg6_ma47dea98e9206ab1,
      int[] arg7_ma47dea98e9206ab1,
      int arg8_ma47dea98e9206ab1,
      int arg9_ma47dea98e9206ab1,
      boolean arg10_ma47dea98e9206ab1
   ) {
      if (!VertexConsumerScratch.LITTLE_ENDIAN) {
         this.putBulkDataFallback(
            arg0_ma47dea98e9206ab1,
            arg1_ma47dea98e9206ab1,
            arg2_ma47dea98e9206ab1 == null ? VertexConsumerScratch.DEFAULT_BRIGHTNESS : arg2_ma47dea98e9206ab1,
            arg3_ma47dea98e9206ab1,
            arg4_ma47dea98e9206ab1,
            arg5_ma47dea98e9206ab1,
            arg6_ma47dea98e9206ab1,
            arg7_ma47dea98e9206ab1 == null
               ? new int[]{arg8_ma47dea98e9206ab1, arg8_ma47dea98e9206ab1, arg8_ma47dea98e9206ab1, arg8_ma47dea98e9206ab1}
               : arg7_ma47dea98e9206ab1,
            arg9_ma47dea98e9206ab1,
            arg10_ma47dea98e9206ab1
         );
      } else {
         VertexConsumerScratch local12_6_ma47dea98e9206ab1 = VertexConsumerScratch.current();
         int[] local13_7_ma47dea98e9206ab1 = arg1_ma47dea98e9206ab1.getVertices();
         Vec3i local14_8_ma47dea98e9206ab1 = arg1_ma47dea98e9206ab1.getDirection().getUnitVec3i();
         Matrix4f local15_9_ma47dea98e9206ab1 = arg0_ma47dea98e9206ab1.pose();
         Vector3f local16_10_ma47dea98e9206ab1 = arg0_ma47dea98e9206ab1.transformNormal(
            local14_8_ma47dea98e9206ab1.getX(), local14_8_ma47dea98e9206ab1.getY(), local14_8_ma47dea98e9206ab1.getZ(), local12_6_ma47dea98e9206ab1.bulkNormal
         );
         float local17_11_ma47dea98e9206ab1 = local16_10_ma47dea98e9206ab1.x();
         float local18_12_ma47dea98e9206ab1 = local16_10_ma47dea98e9206ab1.y();
         float local19_13_ma47dea98e9206ab1 = local16_10_ma47dea98e9206ab1.z();
         int local20_14_ma47dea98e9206ab1 = local13_7_ma47dea98e9206ab1.length / 8;
         int local21_15_ma47dea98e9206ab1 = (int)(arg6_ma47dea98e9206ab1 * 255.0F);
         int local22_16_ma47dea98e9206ab1 = arg1_ma47dea98e9206ab1.getLightEmission();
         Vector3f local23_17_ma47dea98e9206ab1 = local12_6_ma47dea98e9206ab1.bulkPosition;
         boolean local24_18_ma47dea98e9206ab1 = sg.ShaderPackVertexWriter.useSeparateAmbientOcclusion();

         for (int local25_19_ma47dea98e9206ab1 = 0; local25_19_ma47dea98e9206ab1 < local20_14_ma47dea98e9206ab1; local25_19_ma47dea98e9206ab1++) {
            int local26_20_ma47dea98e9206ab1 = local25_19_ma47dea98e9206ab1 * 8;
            float local27_21_ma47dea98e9206ab1 = Float.intBitsToFloat(local13_7_ma47dea98e9206ab1[local26_20_ma47dea98e9206ab1]);
            float local28_22_ma47dea98e9206ab1 = Float.intBitsToFloat(local13_7_ma47dea98e9206ab1[local26_20_ma47dea98e9206ab1 + 1]);
            float local29_23_ma47dea98e9206ab1 = Float.intBitsToFloat(local13_7_ma47dea98e9206ab1[local26_20_ma47dea98e9206ab1 + 2]);
            float local33_26_ma47dea98e9206ab1 = arg2_ma47dea98e9206ab1 == null ? 1.0F : arg2_ma47dea98e9206ab1[local25_19_ma47dea98e9206ab1];
            float local34_29_ma47dea98e9206ab1 = local24_18_ma47dea98e9206ab1 ? 1.0F : local33_26_ma47dea98e9206ab1;
            float local30_34_ma47dea98e9206ab1;
            float local31_35_ma47dea98e9206ab1;
            float local32_36_ma47dea98e9206ab1;
            if (arg10_ma47dea98e9206ab1) {
               int local35_30_ma47dea98e9206ab1 = local13_7_ma47dea98e9206ab1[local26_20_ma47dea98e9206ab1 + 3];
               float local36_31_ma47dea98e9206ab1 = local35_30_ma47dea98e9206ab1 & 0xFF;
               float local37_32_ma47dea98e9206ab1 = local35_30_ma47dea98e9206ab1 >> 8 & 0xFF;
               float local38_33_ma47dea98e9206ab1 = local35_30_ma47dea98e9206ab1 >> 16 & 0xFF;
               local30_34_ma47dea98e9206ab1 = local36_31_ma47dea98e9206ab1 * local34_29_ma47dea98e9206ab1 * arg3_ma47dea98e9206ab1;
               local31_35_ma47dea98e9206ab1 = local37_32_ma47dea98e9206ab1 * local34_29_ma47dea98e9206ab1 * arg4_ma47dea98e9206ab1;
               local32_36_ma47dea98e9206ab1 = local38_33_ma47dea98e9206ab1 * local34_29_ma47dea98e9206ab1 * arg5_ma47dea98e9206ab1;
            } else {
               local30_34_ma47dea98e9206ab1 = local34_29_ma47dea98e9206ab1 * arg3_ma47dea98e9206ab1 * 255.0F;
               local31_35_ma47dea98e9206ab1 = local34_29_ma47dea98e9206ab1 * arg4_ma47dea98e9206ab1 * 255.0F;
               local32_36_ma47dea98e9206ab1 = local34_29_ma47dea98e9206ab1 * arg5_ma47dea98e9206ab1 * 255.0F;
            }

            int local35_43_ma47dea98e9206ab1 = ARGB.color(
               local24_18_ma47dea98e9206ab1 ? (int)(local33_26_ma47dea98e9206ab1 * 255.0F) : local21_15_ma47dea98e9206ab1,
               (int)local30_34_ma47dea98e9206ab1,
               (int)local31_35_ma47dea98e9206ab1,
               (int)local32_36_ma47dea98e9206ab1
            );
            int local36_46_ma47dea98e9206ab1 = LightTexture.lightCoordsWithEmission(
               arg7_ma47dea98e9206ab1 == null ? arg8_ma47dea98e9206ab1 : arg7_ma47dea98e9206ab1[local25_19_ma47dea98e9206ab1], local22_16_ma47dea98e9206ab1
            );
            float local37_47_ma47dea98e9206ab1 = Float.intBitsToFloat(local13_7_ma47dea98e9206ab1[local26_20_ma47dea98e9206ab1 + 4]);
            float local38_48_ma47dea98e9206ab1 = Float.intBitsToFloat(local13_7_ma47dea98e9206ab1[local26_20_ma47dea98e9206ab1 + 5]);
            local15_9_ma47dea98e9206ab1.transformPosition(
               local27_21_ma47dea98e9206ab1, local28_22_ma47dea98e9206ab1, local29_23_ma47dea98e9206ab1, local23_17_ma47dea98e9206ab1
            );
            float local39_49_ma47dea98e9206ab1 = local23_17_ma47dea98e9206ab1.x();
            float local40_50_ma47dea98e9206ab1 = local23_17_ma47dea98e9206ab1.y();
            float local41_51_ma47dea98e9206ab1 = local23_17_ma47dea98e9206ab1.z();
            this.addVertex(
               local39_49_ma47dea98e9206ab1,
               local40_50_ma47dea98e9206ab1,
               local41_51_ma47dea98e9206ab1,
               local35_43_ma47dea98e9206ab1,
               local37_47_ma47dea98e9206ab1,
               local38_48_ma47dea98e9206ab1,
               arg9_ma47dea98e9206ab1,
               local36_46_ma47dea98e9206ab1,
               local17_11_ma47dea98e9206ab1,
               local18_12_ma47dea98e9206ab1,
               local19_13_ma47dea98e9206ab1
            );
         }
      }
   }

   VertexConsumer setUv1(int var1, int var2);

   VertexConsumer setColor(int var1, int var2, int var3, int var4);

   default void addVertex(
      float arg0_m216fddb1f4d8433c,
      float arg1_m216fddb1f4d8433c,
      float arg2_m216fddb1f4d8433c,
      int arg3_m216fddb1f4d8433c,
      float arg4_m216fddb1f4d8433c,
      float arg5_m216fddb1f4d8433c,
      int arg6_m216fddb1f4d8433c,
      int arg7_m216fddb1f4d8433c,
      float arg8_m216fddb1f4d8433c,
      float arg9_m216fddb1f4d8433c,
      float arg10_m216fddb1f4d8433c
   ) {
      this.addVertex(arg0_m216fddb1f4d8433c, arg1_m216fddb1f4d8433c, arg2_m216fddb1f4d8433c);
      this.setColor(arg3_m216fddb1f4d8433c);
      this.setUv(arg4_m216fddb1f4d8433c, arg5_m216fddb1f4d8433c);
      this.setOverlay(arg6_m216fddb1f4d8433c);
      this.setLight(arg7_m216fddb1f4d8433c);
      this.setNormal(arg8_m216fddb1f4d8433c, arg9_m216fddb1f4d8433c, arg10_m216fddb1f4d8433c);
   }

   default VertexConsumer setNormal(PoseStack.Pose arg0_m8f5380355de10596, float arg1_m8f5380355de10596, float arg2_m8f5380355de10596, float arg3_m8f5380355de10596) {
      Vector3f local5_1_m8f5380355de10596 = arg0_m8f5380355de10596.transformNormal(
         arg1_m8f5380355de10596, arg2_m8f5380355de10596, arg3_m8f5380355de10596, VertexConsumerScratch.current().vertexNormal
      );
      return this.setNormal(local5_1_m8f5380355de10596.x(), local5_1_m8f5380355de10596.y(), local5_1_m8f5380355de10596.z());
   }

   VertexConsumer addVertex(float var1, float var2, float var3);

   default VertexConsumer addVertex(PoseStack.Pose arg0_m56848756756404cf, Vector3f arg1_m56848756756404cf) {
      return this.addVertex(arg0_m56848756756404cf, arg1_m56848756756404cf.x(), arg1_m56848756756404cf.y(), arg1_m56848756756404cf.z());
   }
}
