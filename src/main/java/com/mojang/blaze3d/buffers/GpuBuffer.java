package com.mojang.blaze3d.buffers;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.jtracy.MemoryPool;
import com.mojang.jtracy.TracyClient;
import java.nio.ByteBuffer;
import javax.annotation.Nullable;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class GpuBuffer implements AutoCloseable {
   private static final MemoryPool MEMORY_POOl = TracyClient.createMemoryPool("GPU Buffers");
   private final BufferType type;
   private final BufferUsage usage;
   private boolean closed;
   private boolean initialized = false;
   public final int handle;
   public int size;

   public void resize(int arg0_md040a081e3d7f23d) {
      if (this.closed) {
         throw new IllegalStateException("Buffer already closed");
      }

      if (this.initialized) {
         MEMORY_POOl.free(this.handle);
      }

      this.size = arg0_md040a081e3d7f23d;
      if (this.usage.writable) {
         this.initialized = false;
      } else {
         this.bind();
         GlStateManager._glBufferData(this.type.id, arg0_md040a081e3d7f23d, this.usage.id);
         MEMORY_POOl.malloc(this.handle, arg0_md040a081e3d7f23d);
         this.initialized = true;
      }
   }

   public GpuBuffer(BufferType arg0_m208224666135dc63, BufferUsage arg1_m208224666135dc63, ByteBuffer arg2_m208224666135dc63) {
      this(arg0_m208224666135dc63, arg1_m208224666135dc63, arg2_m208224666135dc63.remaining());
      this.write(arg2_m208224666135dc63, 0);
   }

   @Override
   public void close() {
      if (!this.closed) {
         this.closed = true;
         GlStateManager._glDeleteBuffers(this.handle);
         if (this.initialized) {
            MEMORY_POOl.free(this.handle);
         }
      }
   }

   public GpuBuffer(BufferType arg0_m6fb8f2009504286c, BufferUsage arg1_m6fb8f2009504286c, int arg2_m6fb8f2009504286c) {
      this.type = arg0_m6fb8f2009504286c;
      this.size = arg2_m6fb8f2009504286c;
      this.usage = arg1_m6fb8f2009504286c;
      this.handle = GlStateManager._glGenBuffers();
   }

   @Nullable
   public GpuBuffer.ReadView read(int arg0_m7e29b74670c21215, int arg1_m7e29b74670c21215) {
      if (this.closed) {
         throw new IllegalStateException("Buffer already closed");
      }

      if (!this.usage.readable) {
         throw new IllegalStateException("Buffer is not readable");
      }

      if (arg0_m7e29b74670c21215 + arg1_m7e29b74670c21215 > this.size) {
         throw new IllegalArgumentException(
            "Cannot read more data than this buffer can hold (attempting to read "
               + arg1_m7e29b74670c21215
               + " bytes at offset "
               + arg0_m7e29b74670c21215
               + " from "
               + this.size
               + " size buffer)"
         );
      }

      this.bind();
      ByteBuffer local3_4_m7e29b74670c21215 = GlStateManager._glMapBufferRange(this.type.id, arg0_m7e29b74670c21215, arg1_m7e29b74670c21215, 1);
      return local3_4_m7e29b74670c21215 == null ? null : new GpuBuffer.ReadView(this.type.id, local3_4_m7e29b74670c21215);
   }

   @Nullable
   public GpuBuffer.ReadView read() {
      return this.read(0, this.size);
   }

   public void bind() {
      GlStateManager._glBindBuffer(this.type.id, this.handle);
   }

   public void write(ByteBuffer arg0_mf2e2fb4754ba7fd2, int arg1_mf2e2fb4754ba7fd2) {
      if (this.closed) {
         throw new IllegalStateException("Buffer already closed");
      }

      if (!this.usage.writable) {
         throw new IllegalStateException("Buffer is not writable");
      }

      int local3_3_mf2e2fb4754ba7fd2 = arg0_mf2e2fb4754ba7fd2.remaining();
      if (local3_3_mf2e2fb4754ba7fd2 + arg1_mf2e2fb4754ba7fd2 > this.size) {
         throw new IllegalArgumentException(
            "Cannot write more data than this buffer can hold (attempting to write "
               + local3_3_mf2e2fb4754ba7fd2
               + " bytes at offset "
               + arg1_mf2e2fb4754ba7fd2
               + " to "
               + this.size
               + " size buffer)"
         );
      }

      this.bind();
      if (this.initialized) {
         GlStateManager._glBufferSubData(this.type.id, arg1_mf2e2fb4754ba7fd2, arg0_mf2e2fb4754ba7fd2);
      } else if (arg1_mf2e2fb4754ba7fd2 == 0 && local3_3_mf2e2fb4754ba7fd2 == this.size) {
         GlStateManager._glBufferData(this.type.id, arg0_mf2e2fb4754ba7fd2, this.usage.id);
         MEMORY_POOl.malloc(this.handle, this.size);
         this.initialized = true;
      } else {
         GlStateManager._glBufferData(this.type.id, this.size, this.usage.id);
         GlStateManager._glBufferSubData(this.type.id, arg1_mf2e2fb4754ba7fd2, arg0_mf2e2fb4754ba7fd2);
         MEMORY_POOl.malloc(this.handle, this.size);
         this.initialized = true;
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class ReadView implements AutoCloseable {
      private final int target;
      private final ByteBuffer data;

      @Override
      public void close() {
         GlStateManager._glUnmapBuffer(this.target);
      }

      protected ReadView(int arg0_m3c2275517f4c15e8, ByteBuffer arg1_m3c2275517f4c15e8) {
         this.target = arg0_m3c2275517f4c15e8;
         this.data = arg1_m3c2275517f4c15e8;
      }

      public ByteBuffer data() {
         return this.data;
      }
   }
}
