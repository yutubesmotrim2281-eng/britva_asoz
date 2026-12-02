package com.mojang.blaze3d.vertex;

import javax.annotation.Nullable;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class Tesselator {
   private static final int MAX_BYTES = 786432;
   private final ByteBufferBuilder buffer;
   @Nullable
   private static Tesselator instance;

   public void clear() {
      this.buffer.clear();
   }

   public static Tesselator getInstance() {
      if (instance == null) {
         throw new IllegalStateException("Tesselator has not been initialized");
      } else {
         return instance;
      }
   }

   public Tesselator(int arg0_mc9bee52a20be29d5) {
      this.buffer = new ByteBufferBuilder(arg0_mc9bee52a20be29d5);
   }

   public static void init() {
      if (instance != null) {
         throw new IllegalStateException("Tesselator has already been initialized");
      }

      instance = new Tesselator();
   }

   public BufferBuilder begin(VertexFormat.Mode arg0_m9d0ed41ec10eab6f, VertexFormat arg1_m9d0ed41ec10eab6f) {
      return new BufferBuilder(this.buffer, arg0_m9d0ed41ec10eab6f, arg1_m9d0ed41ec10eab6f);
   }

   public Tesselator() {
      this(786432);
   }
}
