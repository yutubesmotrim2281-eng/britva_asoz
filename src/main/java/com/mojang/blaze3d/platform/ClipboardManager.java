package com.mojang.blaze3d.platform;

import com.google.common.base.Charsets;
import java.nio.ByteBuffer;
import net.minecraft.util.StringDecomposer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.lwjgl.BufferUtils;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWErrorCallback;
import org.lwjgl.glfw.GLFWErrorCallbackI;
import org.lwjgl.system.MemoryUtil;

@OnlyIn(Dist.CLIENT)
public class ClipboardManager {
   public static final int FORMAT_UNAVAILABLE = 65545;
   private final ByteBuffer clipboardScratchBuffer = BufferUtils.createByteBuffer(8192);

   private static void pushClipboard(long arg0_mf5d4fdbc9bf252e4, ByteBuffer arg1_mf5d4fdbc9bf252e4, byte[] arg2_mf5d4fdbc9bf252e4) {
      arg1_mf5d4fdbc9bf252e4.clear();
      arg1_mf5d4fdbc9bf252e4.put(arg2_mf5d4fdbc9bf252e4);
      arg1_mf5d4fdbc9bf252e4.put((byte)0);
      arg1_mf5d4fdbc9bf252e4.flip();
      GLFW.glfwSetClipboardString(arg0_mf5d4fdbc9bf252e4, arg1_mf5d4fdbc9bf252e4);
   }

   public String getClipboard(long arg0_ma0b567b1f85f9494, GLFWErrorCallbackI arg1_ma0b567b1f85f9494) {
      GLFWErrorCallback local4_1_ma0b567b1f85f9494 = GLFW.glfwSetErrorCallback(arg1_ma0b567b1f85f9494);
      String local5_2_ma0b567b1f85f9494 = GLFW.glfwGetClipboardString(arg0_ma0b567b1f85f9494);
      local5_2_ma0b567b1f85f9494 = local5_2_ma0b567b1f85f9494 != null ? StringDecomposer.filterBrokenSurrogates(local5_2_ma0b567b1f85f9494) : "";
      GLFWErrorCallback local6_5_ma0b567b1f85f9494 = GLFW.glfwSetErrorCallback(local4_1_ma0b567b1f85f9494);
      if (local6_5_ma0b567b1f85f9494 != null) {
         local6_5_ma0b567b1f85f9494.free();
      }

      return local5_2_ma0b567b1f85f9494;
   }

   public void setClipboard(long arg0_m7fda7b26c7b7d41e, String arg1_m7fda7b26c7b7d41e) {
      byte[] local4_1_m7fda7b26c7b7d41e = arg1_m7fda7b26c7b7d41e.getBytes(Charsets.UTF_8);
      int local5_2_m7fda7b26c7b7d41e = local4_1_m7fda7b26c7b7d41e.length + 1;
      if (local5_2_m7fda7b26c7b7d41e < this.clipboardScratchBuffer.capacity()) {
         pushClipboard(arg0_m7fda7b26c7b7d41e, this.clipboardScratchBuffer, local4_1_m7fda7b26c7b7d41e);
      } else {
         ByteBuffer local6_4_m7fda7b26c7b7d41e = MemoryUtil.memAlloc(local5_2_m7fda7b26c7b7d41e);

         try {
            pushClipboard(arg0_m7fda7b26c7b7d41e, local6_4_m7fda7b26c7b7d41e, local4_1_m7fda7b26c7b7d41e);
         } finally {
            MemoryUtil.memFree(local6_4_m7fda7b26c7b7d41e);
         }
      }
   }
}
