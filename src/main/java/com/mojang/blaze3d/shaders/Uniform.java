package com.mojang.blaze3d.shaders;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.renderer.ShaderProgramConfig;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.system.MemoryUtil;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public class Uniform extends AbstractUniform implements AutoCloseable {
   private static final Logger LOGGER = LogUtils.getLogger();
   public static final int UT_INT1 = 0;
   public static final int UT_INT2 = 1;
   public static final int UT_INT3 = 2;
   public static final int UT_INT4 = 3;
   public static final int UT_FLOAT1 = 4;
   public static final int UT_FLOAT2 = 5;
   public static final int UT_FLOAT3 = 6;
   public static final int UT_FLOAT4 = 7;
   public static final int UT_MAT2 = 8;
   public static final int UT_MAT3 = 9;
   public static final int UT_MAT4 = 10;
   private static final boolean TRANSPOSE_MATRICIES = false;
   private int location;
   private final int count;
   private final int type;
   private final IntBuffer intValues;
   private final FloatBuffer floatValues;
   private final String name;

   public static int glGetUniformLocation(int arg0_mc47b4338fe1cd4a0, CharSequence arg1_mc47b4338fe1cd4a0) {
      return GlStateManager._glGetUniformLocation(arg0_mc47b4338fe1cd4a0, arg1_mc47b4338fe1cd4a0);
   }

   @Override
   public final void set(int arg0_m457318f964a918b5, int arg1_m457318f964a918b5, int arg2_m457318f964a918b5, int arg3_m457318f964a918b5) {
      this.intValues.position(0);
      this.intValues.put(0, arg0_m457318f964a918b5);
      this.intValues.put(1, arg1_m457318f964a918b5);
      this.intValues.put(2, arg2_m457318f964a918b5);
      this.intValues.put(3, arg3_m457318f964a918b5);
      this.markDirty();
   }

   @Override
   public final void set(Vector4f arg0_m5203a24d31e04e10) {
      this.floatValues.position(0);
      arg0_m5203a24d31e04e10.get(this.floatValues);
      this.markDirty();
   }

   @Override
   public final void setMat3x3(
      float arg0_md9dbcdd32a3e5922,
      float arg1_md9dbcdd32a3e5922,
      float arg2_md9dbcdd32a3e5922,
      float arg3_md9dbcdd32a3e5922,
      float arg4_md9dbcdd32a3e5922,
      float arg5_md9dbcdd32a3e5922,
      float arg6_md9dbcdd32a3e5922,
      float arg7_md9dbcdd32a3e5922,
      float arg8_md9dbcdd32a3e5922
   ) {
      this.floatValues.position(0);
      this.floatValues.put(0, arg0_md9dbcdd32a3e5922);
      this.floatValues.put(1, arg1_md9dbcdd32a3e5922);
      this.floatValues.put(2, arg2_md9dbcdd32a3e5922);
      this.floatValues.put(3, arg3_md9dbcdd32a3e5922);
      this.floatValues.put(4, arg4_md9dbcdd32a3e5922);
      this.floatValues.put(5, arg5_md9dbcdd32a3e5922);
      this.floatValues.put(6, arg6_md9dbcdd32a3e5922);
      this.floatValues.put(7, arg7_md9dbcdd32a3e5922);
      this.floatValues.put(8, arg8_md9dbcdd32a3e5922);
      this.markDirty();
   }

   @Override
   public final void set(float arg0_m08e1cc0122ae4d0f) {
      this.floatValues.position(0);
      this.floatValues.put(0, arg0_m08e1cc0122ae4d0f);
      this.markDirty();
   }

   public void setFromConfig(List<Float> arg0_mb637c5e71e9997c0, int arg1_mb637c5e71e9997c0) {
      float[] local3_1_mb637c5e71e9997c0 = new float[Math.max(arg1_mb637c5e71e9997c0, 16)];
      if (arg0_mb637c5e71e9997c0.size() == 1) {
         Arrays.fill(local3_1_mb637c5e71e9997c0, arg0_mb637c5e71e9997c0.getFirst().floatValue());
      } else {
         for (int local4_3_mb637c5e71e9997c0 = 0; local4_3_mb637c5e71e9997c0 < arg0_mb637c5e71e9997c0.size(); local4_3_mb637c5e71e9997c0++) {
            local3_1_mb637c5e71e9997c0[local4_3_mb637c5e71e9997c0] = arg0_mb637c5e71e9997c0.get(local4_3_mb637c5e71e9997c0);
         }
      }

      if (this.type <= 3) {
         this.setSafe((int)local3_1_mb637c5e71e9997c0[0], (int)local3_1_mb637c5e71e9997c0[1], (int)local3_1_mb637c5e71e9997c0[2], (int)local3_1_mb637c5e71e9997c0[3]);
      } else if (this.type <= 7) {
         this.setSafe(local3_1_mb637c5e71e9997c0[0], local3_1_mb637c5e71e9997c0[1], local3_1_mb637c5e71e9997c0[2], local3_1_mb637c5e71e9997c0[3]);
      } else {
         this.set(Arrays.copyOfRange(local3_1_mb637c5e71e9997c0, 0, arg1_mb637c5e71e9997c0));
      }
   }

   @Override
   public final void set(int arg0_m5e454a0dca184bb0) {
      this.intValues.position(0);
      this.intValues.put(0, arg0_m5e454a0dca184bb0);
      this.markDirty();
   }

   @Override
   public final void method_d701fddea3(
      float arg0_mb49a0baf7c057965,
      float arg1_mb49a0baf7c057965,
      float arg2_mb49a0baf7c057965,
      float arg3_mb49a0baf7c057965,
      float arg4_mb49a0baf7c057965,
      float arg5_mb49a0baf7c057965,
      float arg6_mb49a0baf7c057965,
      float arg7_mb49a0baf7c057965
   ) {
      this.floatValues.position(0);
      this.floatValues.put(0, arg0_mb49a0baf7c057965);
      this.floatValues.put(1, arg1_mb49a0baf7c057965);
      this.floatValues.put(2, arg2_mb49a0baf7c057965);
      this.floatValues.put(3, arg3_mb49a0baf7c057965);
      this.floatValues.put(4, arg4_mb49a0baf7c057965);
      this.floatValues.put(5, arg5_mb49a0baf7c057965);
      this.floatValues.put(6, arg6_mb49a0baf7c057965);
      this.floatValues.put(7, arg7_mb49a0baf7c057965);
      this.markDirty();
   }

   @Override
   public final void Р(
      float arg0_m7a80150d79a3a291,
      float arg1_m7a80150d79a3a291,
      float arg2_m7a80150d79a3a291,
      float arg3_m7a80150d79a3a291,
      float arg4_m7a80150d79a3a291,
      float arg5_m7a80150d79a3a291,
      float arg6_m7a80150d79a3a291,
      float arg7_m7a80150d79a3a291,
      float arg8_m7a80150d79a3a291,
      float arg9_m7a80150d79a3a291,
      float arg10_m7a80150d79a3a291,
      float arg11_m7a80150d79a3a291
   ) {
      this.floatValues.position(0);
      this.floatValues.put(0, arg0_m7a80150d79a3a291);
      this.floatValues.put(1, arg1_m7a80150d79a3a291);
      this.floatValues.put(2, arg2_m7a80150d79a3a291);
      this.floatValues.put(3, arg3_m7a80150d79a3a291);
      this.floatValues.put(4, arg4_m7a80150d79a3a291);
      this.floatValues.put(5, arg5_m7a80150d79a3a291);
      this.floatValues.put(6, arg6_m7a80150d79a3a291);
      this.floatValues.put(7, arg7_m7a80150d79a3a291);
      this.floatValues.put(8, arg8_m7a80150d79a3a291);
      this.floatValues.put(9, arg9_m7a80150d79a3a291);
      this.floatValues.put(10, arg10_m7a80150d79a3a291);
      this.floatValues.put(11, arg11_m7a80150d79a3a291);
      this.markDirty();
   }

   public int getCount() {
      return this.count;
   }

   @Override
   public final void set(float arg0_m135939eacdf92800, float arg1_m135939eacdf92800, float arg2_m135939eacdf92800) {
      this.floatValues.position(0);
      this.floatValues.put(0, arg0_m135939eacdf92800);
      this.floatValues.put(1, arg1_m135939eacdf92800);
      this.floatValues.put(2, arg2_m135939eacdf92800);
      this.markDirty();
   }

   @Override
   public final void set(float arg0_mcba3787801d4add9, float arg1_mcba3787801d4add9, float arg2_mcba3787801d4add9, float arg3_mcba3787801d4add9) {
      this.floatValues.position(0);
      this.floatValues.put(arg0_mcba3787801d4add9);
      this.floatValues.put(arg1_mcba3787801d4add9);
      this.floatValues.put(arg2_mcba3787801d4add9);
      this.floatValues.put(arg3_mcba3787801d4add9);
      this.floatValues.flip();
      this.markDirty();
   }

   public void upload() {
      if (this.type <= 3) {
         this.uploadAsInteger();
      } else if (this.type <= 7) {
         this.uploadAsFloat();
      } else {
         if (this.type > 10) {
            LOGGER.warn("Uniform.upload called, but type value ({}) is not a valid type. Ignoring.", this.type);
            return;
         }

         this.uploadAsMatrix();
      }
   }

   public IntBuffer getIntBuffer() {
      return this.intValues;
   }

   public void setLocation(int arg0_mc4434ecaa4044895) {
      this.location = arg0_mc4434ecaa4044895;
   }

   public final void set(int arg0_mc5dd5d41719c0dec, float arg1_mc5dd5d41719c0dec) {
      this.floatValues.position(0);
      this.floatValues.put(arg0_mc5dd5d41719c0dec, arg1_mc5dd5d41719c0dec);
      this.markDirty();
   }

   @Override
   public final void set(Matrix4f arg0_m7065741319388431) {
      this.floatValues.position(0);
      arg0_m7065741319388431.get(this.floatValues);
      this.markDirty();
   }

   @Override
   public final void ч(
      float arg0_mbd62ccffbba28624,
      float arg1_mbd62ccffbba28624,
      float arg2_mbd62ccffbba28624,
      float arg3_mbd62ccffbba28624,
      float arg4_mbd62ccffbba28624,
      float arg5_mbd62ccffbba28624,
      float arg6_mbd62ccffbba28624,
      float arg7_mbd62ccffbba28624
   ) {
      this.floatValues.position(0);
      this.floatValues.put(0, arg0_mbd62ccffbba28624);
      this.floatValues.put(1, arg1_mbd62ccffbba28624);
      this.floatValues.put(2, arg2_mbd62ccffbba28624);
      this.floatValues.put(3, arg3_mbd62ccffbba28624);
      this.floatValues.put(4, arg4_mbd62ccffbba28624);
      this.floatValues.put(5, arg5_mbd62ccffbba28624);
      this.floatValues.put(6, arg6_mbd62ccffbba28624);
      this.floatValues.put(7, arg7_mbd62ccffbba28624);
      this.markDirty();
   }

   @Override
   public final void set(Matrix3f arg0_m8d967182d9a6eb5a) {
      this.floatValues.position(0);
      arg0_m8d967182d9a6eb5a.get(this.floatValues);
      this.markDirty();
   }

   public String getName() {
      return this.name;
   }

   @Override
   public final void 必(
      float arg0_m6c1d7646bd6bc21f,
      float arg1_m6c1d7646bd6bc21f,
      float arg2_m6c1d7646bd6bc21f,
      float arg3_m6c1d7646bd6bc21f,
      float arg4_m6c1d7646bd6bc21f,
      float arg5_m6c1d7646bd6bc21f
   ) {
      this.floatValues.position(0);
      this.floatValues.put(0, arg0_m6c1d7646bd6bc21f);
      this.floatValues.put(1, arg1_m6c1d7646bd6bc21f);
      this.floatValues.put(2, arg2_m6c1d7646bd6bc21f);
      this.floatValues.put(3, arg3_m6c1d7646bd6bc21f);
      this.floatValues.put(4, arg4_m6c1d7646bd6bc21f);
      this.floatValues.put(5, arg5_m6c1d7646bd6bc21f);
      this.markDirty();
   }

   public static int getTypeFromString(String arg0_m0761c30c9060623d) {
      int local1_1_m0761c30c9060623d = -1;
      if ("int".equals(arg0_m0761c30c9060623d)) {
         local1_1_m0761c30c9060623d = 0;
      } else if ("float".equals(arg0_m0761c30c9060623d)) {
         local1_1_m0761c30c9060623d = 4;
      } else if (arg0_m0761c30c9060623d.startsWith("matrix")) {
         if (arg0_m0761c30c9060623d.endsWith("2x2")) {
            local1_1_m0761c30c9060623d = 8;
         } else if (arg0_m0761c30c9060623d.endsWith("3x3")) {
            local1_1_m0761c30c9060623d = 9;
         } else if (arg0_m0761c30c9060623d.endsWith("4x4")) {
            local1_1_m0761c30c9060623d = 10;
         }
      }

      return local1_1_m0761c30c9060623d;
   }

   @Override
   public final void set(Vector3f arg0_macdbc5c2212062fc) {
      this.floatValues.position(0);
      arg0_macdbc5c2212062fc.get(this.floatValues);
      this.markDirty();
   }

   public Uniform(String arg0_m4543917c8c36812e, int arg1_m4543917c8c36812e, int arg2_m4543917c8c36812e) {
      this.name = arg0_m4543917c8c36812e;
      this.count = arg2_m4543917c8c36812e;
      this.type = arg1_m4543917c8c36812e;
      if (arg1_m4543917c8c36812e <= 3) {
         this.intValues = MemoryUtil.memAllocInt(arg2_m4543917c8c36812e);
         this.floatValues = null;
      } else {
         this.intValues = null;
         this.floatValues = MemoryUtil.memAllocFloat(arg2_m4543917c8c36812e);
      }

      this.location = -1;
      this.markDirty();
   }

   private void uploadAsMatrix() {
      this.floatValues.clear();
      switch (this.type) {
         case 8:
            RenderSystem.glUniformMatrix2(this.location, false, this.floatValues);
            break;
         case 9:
            RenderSystem.glUniformMatrix3(this.location, false, this.floatValues);
            break;
         case 10:
            RenderSystem.glUniformMatrix4(this.location, false, this.floatValues);
      }
   }

   public int getLocation() {
      return this.location;
   }

   public FloatBuffer getFloatBuffer() {
      return this.floatValues;
   }

   @Override
   public final void setSafe(float arg0_m8264adfaad75ad3a, float arg1_m8264adfaad75ad3a, float arg2_m8264adfaad75ad3a, float arg3_m8264adfaad75ad3a) {
      this.floatValues.position(0);
      if (this.type >= 4) {
         this.floatValues.put(0, arg0_m8264adfaad75ad3a);
      }

      if (this.type >= 5) {
         this.floatValues.put(1, arg1_m8264adfaad75ad3a);
      }

      if (this.type >= 6) {
         this.floatValues.put(2, arg2_m8264adfaad75ad3a);
      }

      if (this.type >= 7) {
         this.floatValues.put(3, arg3_m8264adfaad75ad3a);
      }

      this.markDirty();
   }

   @Override
   public final void set(float arg0_m856ce1411f767222, float arg1_m856ce1411f767222) {
      this.floatValues.position(0);
      this.floatValues.put(0, arg0_m856ce1411f767222);
      this.floatValues.put(1, arg1_m856ce1411f767222);
      this.markDirty();
   }

   @Override
   public final void setMat4x4(
      float arg0_m496374a746177260,
      float arg1_m496374a746177260,
      float arg2_m496374a746177260,
      float arg3_m496374a746177260,
      float arg4_m496374a746177260,
      float arg5_m496374a746177260,
      float arg6_m496374a746177260,
      float arg7_m496374a746177260,
      float arg8_m496374a746177260,
      float arg9_m496374a746177260,
      float arg10_m496374a746177260,
      float arg11_m496374a746177260,
      float arg12_m496374a746177260,
      float arg13_m496374a746177260,
      float arg14_m496374a746177260,
      float arg15_m496374a746177260
   ) {
      this.floatValues.position(0);
      this.floatValues.put(0, arg0_m496374a746177260);
      this.floatValues.put(1, arg1_m496374a746177260);
      this.floatValues.put(2, arg2_m496374a746177260);
      this.floatValues.put(3, arg3_m496374a746177260);
      this.floatValues.put(4, arg4_m496374a746177260);
      this.floatValues.put(5, arg5_m496374a746177260);
      this.floatValues.put(6, arg6_m496374a746177260);
      this.floatValues.put(7, arg7_m496374a746177260);
      this.floatValues.put(8, arg8_m496374a746177260);
      this.floatValues.put(9, arg9_m496374a746177260);
      this.floatValues.put(10, arg10_m496374a746177260);
      this.floatValues.put(11, arg11_m496374a746177260);
      this.floatValues.put(12, arg12_m496374a746177260);
      this.floatValues.put(13, arg13_m496374a746177260);
      this.floatValues.put(14, arg14_m496374a746177260);
      this.floatValues.put(15, arg15_m496374a746177260);
      this.markDirty();
   }

   private void uploadAsFloat() {
      this.floatValues.rewind();
      switch (this.type) {
         case 4:
            RenderSystem.glUniform1(this.location, this.floatValues);
            break;
         case 5:
            RenderSystem.glUniform2(this.location, this.floatValues);
            break;
         case 6:
            RenderSystem.glUniform3(this.location, this.floatValues);
            break;
         case 7:
            RenderSystem.glUniform4(this.location, this.floatValues);
            break;
         default:
            LOGGER.warn("Uniform.upload called, but count value ({}) is not in the range of 1 to 4. Ignoring.", this.count);
      }
   }

   @Override
   public void close() {
      if (this.intValues != null) {
         MemoryUtil.memFree(this.intValues);
      }

      if (this.floatValues != null) {
         MemoryUtil.memFree(this.floatValues);
      }
   }

   @Override
   public final void ч(
      float arg0_m4243a6be8ba1e8ba,
      float arg1_m4243a6be8ba1e8ba,
      float arg2_m4243a6be8ba1e8ba,
      float arg3_m4243a6be8ba1e8ba,
      float arg4_m4243a6be8ba1e8ba,
      float arg5_m4243a6be8ba1e8ba,
      float arg6_m4243a6be8ba1e8ba,
      float arg7_m4243a6be8ba1e8ba,
      float arg8_m4243a6be8ba1e8ba,
      float arg9_m4243a6be8ba1e8ba,
      float arg10_m4243a6be8ba1e8ba,
      float arg11_m4243a6be8ba1e8ba
   ) {
      this.floatValues.position(0);
      this.floatValues.put(0, arg0_m4243a6be8ba1e8ba);
      this.floatValues.put(1, arg1_m4243a6be8ba1e8ba);
      this.floatValues.put(2, arg2_m4243a6be8ba1e8ba);
      this.floatValues.put(3, arg3_m4243a6be8ba1e8ba);
      this.floatValues.put(4, arg4_m4243a6be8ba1e8ba);
      this.floatValues.put(5, arg5_m4243a6be8ba1e8ba);
      this.floatValues.put(6, arg6_m4243a6be8ba1e8ba);
      this.floatValues.put(7, arg7_m4243a6be8ba1e8ba);
      this.floatValues.put(8, arg8_m4243a6be8ba1e8ba);
      this.floatValues.put(9, arg9_m4243a6be8ba1e8ba);
      this.floatValues.put(10, arg10_m4243a6be8ba1e8ba);
      this.floatValues.put(11, arg11_m4243a6be8ba1e8ba);
      this.markDirty();
   }

   @Override
   public final void setSafe(int arg0_m2a48f868be0faba9, int arg1_m2a48f868be0faba9, int arg2_m2a48f868be0faba9, int arg3_m2a48f868be0faba9) {
      this.intValues.position(0);
      if (this.type >= 0) {
         this.intValues.put(0, arg0_m2a48f868be0faba9);
      }

      if (this.type >= 1) {
         this.intValues.put(1, arg1_m2a48f868be0faba9);
      }

      if (this.type >= 2) {
         this.intValues.put(2, arg2_m2a48f868be0faba9);
      }

      if (this.type >= 3) {
         this.intValues.put(3, arg3_m2a48f868be0faba9);
      }

      this.markDirty();
   }

   @Override
   public final void set(float[] arg0_m5a70dae842c20e07) {
      if (arg0_m5a70dae842c20e07.length < this.count) {
         LOGGER.warn("Uniform.set called with a too-small value array (expected {}, got {}). Ignoring.", this.count, arg0_m5a70dae842c20e07.length);
      } else {
         this.floatValues.position(0);
         this.floatValues.put(arg0_m5a70dae842c20e07);
         this.floatValues.position(0);
         this.markDirty();
      }
   }

   @Override
   public final void м(
      float arg0_ma898eff723d13b06,
      float arg1_ma898eff723d13b06,
      float arg2_ma898eff723d13b06,
      float arg3_ma898eff723d13b06,
      float arg4_ma898eff723d13b06,
      float arg5_ma898eff723d13b06
   ) {
      this.floatValues.position(0);
      this.floatValues.put(0, arg0_ma898eff723d13b06);
      this.floatValues.put(1, arg1_ma898eff723d13b06);
      this.floatValues.put(2, arg2_ma898eff723d13b06);
      this.floatValues.put(3, arg3_ma898eff723d13b06);
      this.floatValues.put(4, arg4_ma898eff723d13b06);
      this.floatValues.put(5, arg5_ma898eff723d13b06);
      this.markDirty();
   }

   private void markDirty() {
   }

   @Override
   public final void set(int arg0_m35f28434fd1d3fd8, int arg1_m35f28434fd1d3fd8, int arg2_m35f28434fd1d3fd8) {
      this.intValues.position(0);
      this.intValues.put(0, arg0_m35f28434fd1d3fd8);
      this.intValues.put(1, arg1_m35f28434fd1d3fd8);
      this.intValues.put(2, arg2_m35f28434fd1d3fd8);
      this.markDirty();
   }

   public void setFromConfig(ShaderProgramConfig.Uniform arg0_mb206a978f4ec631a) {
      this.setFromConfig(arg0_mb206a978f4ec631a.values(), arg0_mb206a978f4ec631a.count());
   }

   @Override
   public final void setMat2x2(float arg0_m7d46208ece67e9c6, float arg1_m7d46208ece67e9c6, float arg2_m7d46208ece67e9c6, float arg3_m7d46208ece67e9c6) {
      this.floatValues.position(0);
      this.floatValues.put(0, arg0_m7d46208ece67e9c6);
      this.floatValues.put(1, arg1_m7d46208ece67e9c6);
      this.floatValues.put(2, arg2_m7d46208ece67e9c6);
      this.floatValues.put(3, arg3_m7d46208ece67e9c6);
      this.markDirty();
   }

   public int getType() {
      return this.type;
   }

   public static void uploadInteger(int arg0_ma5a61fc5e48d09e6, int arg1_ma5a61fc5e48d09e6) {
      RenderSystem.glUniform1i(arg0_ma5a61fc5e48d09e6, arg1_ma5a61fc5e48d09e6);
   }

   @Override
   public final void set(int arg0_m480316b762b77d22, int arg1_m480316b762b77d22) {
      this.intValues.position(0);
      this.intValues.put(0, arg0_m480316b762b77d22);
      this.intValues.put(1, arg1_m480316b762b77d22);
      this.markDirty();
   }

   private void uploadAsInteger() {
      this.intValues.rewind();
      switch (this.type) {
         case 0:
            RenderSystem.glUniform1(this.location, this.intValues);
            break;
         case 1:
            RenderSystem.glUniform2(this.location, this.intValues);
            break;
         case 2:
            RenderSystem.glUniform3(this.location, this.intValues);
            break;
         case 3:
            RenderSystem.glUniform4(this.location, this.intValues);
            break;
         default:
            LOGGER.warn("Uniform.upload called, but count value ({}) is  not in the range of 1 to 4. Ignoring.", this.count);
      }
   }
}
