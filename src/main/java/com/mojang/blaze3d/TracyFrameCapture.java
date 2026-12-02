package com.mojang.blaze3d;

import com.mojang.blaze3d.buffers.BufferType;
import com.mojang.blaze3d.buffers.BufferUsage;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.RenderTarget;
import javax.annotation.Nullable;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class TracyFrameCapture implements AutoCloseable {
   private static final int MAX_WIDTH = 320;
   private static final int MAX_HEIGHT = 180;
   private static final int BYTES_PER_PIXEL = 4;
   private int ъМ;
   private int ъб;
   private int ъГ;
   private int ъЕ;
   private final RenderTarget frameBuffer = new com.mojang.blaze3d.pipeline.TextureTarget(320, 180, false);
   private final GpuBuffer pixelbuffer = new GpuBuffer(BufferType.PIXEL_PACK, BufferUsage.STREAM_READ, 0);
   @Nullable
   private com.mojang.blaze3d.buffers.GpuFence fence;
   private int ъю;
   private boolean Фя;

   @Override
   public void close() {
      if (this.fence != null) {
         this.fence.close();
         this.fence = null;
      }

      this.pixelbuffer.close();
      this.frameBuffer.destroyBuffers();
   }

   public void capture(RenderTarget var1) {
   }

   private void resize(int var1, int var2) {
   }

   public void endFrame() {
   }

   public void upload() {
   }
}
