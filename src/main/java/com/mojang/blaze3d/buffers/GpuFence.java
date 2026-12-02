package com.mojang.blaze3d.buffers;

import com.mojang.blaze3d.platform.GlStateManager;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class GpuFence implements AutoCloseable {
   private long handle = GlStateManager._glFenceSync(37143, 0);

   @Override
   public void close() {
      if (this.handle != 0L) {
         GlStateManager._glDeleteSync(this.handle);
         this.handle = 0L;
      }
   }

   public boolean awaitCompletion(long arg0_m465b206af5e4bf3a) {
      if (this.handle == 0L) {
         return true;
      } else {
         int local3_2_m465b206af5e4bf3a = GlStateManager._glClientWaitSync(this.handle, 0, arg0_m465b206af5e4bf3a);
         if (local3_2_m465b206af5e4bf3a == 37147) {
            return false;
         } else if (local3_2_m465b206af5e4bf3a == 37149) {
            throw new IllegalStateException("Failed to complete gpu fence");
         } else {
            return true;
         }
      }
   }
}
