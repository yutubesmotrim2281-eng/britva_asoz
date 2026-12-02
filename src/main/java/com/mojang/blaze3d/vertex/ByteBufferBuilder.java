package com.mojang.blaze3d.vertex;

import com.mojang.jtracy.MemoryPool;
import com.mojang.jtracy.TracyClient;
import com.mojang.logging.LogUtils;
import java.nio.ByteBuffer;
import javax.annotation.Nullable;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.lwjgl.system.MemoryUtil;
import org.lwjgl.system.MemoryUtil.MemoryAllocator;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public class ByteBufferBuilder implements AutoCloseable {
   private static final MemoryPool MEMORY_POOL = TracyClient.createMemoryPool("ByteBufferBuilder");
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final MemoryAllocator ALLOCATOR = MemoryUtil.getAllocator(false);
   private static final int MAX_GROWTH_SIZE = 2097152;
   private static final int BUFFER_FREED_GENERATION = -1;
   long pointer;
   private int capacity;
   private int writeOffset;
   private int nextResultOffset;
   private int resultCount;
   private int generation;

   @Nullable
   public ByteBufferBuilder.Result build() {
      this.checkOpen();
      int local1_1_m508afa1f3456be93 = this.nextResultOffset;
      int local2_2_m508afa1f3456be93 = this.writeOffset - local1_1_m508afa1f3456be93;
      if (local2_2_m508afa1f3456be93 == 0) {
         return null;
      }

      this.nextResultOffset = this.writeOffset;
      this.resultCount++;
      return new ByteBufferBuilder.Result(local1_1_m508afa1f3456be93, local2_2_m508afa1f3456be93, this.generation);
   }

   private void discardResults() {
      int local1_1_m2651779d7362ea8c = this.writeOffset - this.nextResultOffset;
      if (local1_1_m2651779d7362ea8c > 0) {
         MemoryUtil.memCopy(this.pointer + this.nextResultOffset, this.pointer, local1_1_m2651779d7362ea8c);
      }

      this.writeOffset = local1_1_m2651779d7362ea8c;
      this.nextResultOffset = 0;
      this.generation++;
   }

   boolean isValid(int arg0_m535339642b66a82b) {
      return arg0_m535339642b66a82b == this.generation;
   }

   public void discard() {
      this.checkOpen();
      if (this.resultCount > 0) {
         this.discardResults();
         this.resultCount = 0;
      }
   }

   @Override
   public void close() {
      if (this.pointer != 0L) {
         MEMORY_POOL.free(this.pointer);
         ALLOCATOR.free(this.pointer);
         this.pointer = 0L;
         this.generation = -1;
      }
   }

   private void ensureCapacity(int arg0_mad9582511e712aa0) {
      if (arg0_mad9582511e712aa0 > this.capacity) {
         int local2_1_mad9582511e712aa0 = Math.min(this.capacity, 2097152);
         int local3_2_mad9582511e712aa0 = Math.max(this.capacity + local2_1_mad9582511e712aa0, arg0_mad9582511e712aa0);
         this.resize(local3_2_mad9582511e712aa0);
      }
   }

   public void clear() {
      if (this.resultCount > 0) {
         LOGGER.warn("Clearing BufferBuilder with unused batches");
      }

      this.discard();
   }

   void freeResult() {
      if (--this.resultCount <= 0) {
         this.discardResults();
      }
   }

   public long reserve(int arg0_mced93a7f75b33c23) {
      int local2_1_mced93a7f75b33c23 = this.writeOffset;
      int local3_2_mced93a7f75b33c23 = local2_1_mced93a7f75b33c23 + arg0_mced93a7f75b33c23;
      this.ensureCapacity(local3_2_mced93a7f75b33c23);
      this.writeOffset = local3_2_mced93a7f75b33c23;
      return this.pointer + local2_1_mced93a7f75b33c23;
   }

   private void checkOpen() {
      if (this.pointer == 0L) {
         throw new IllegalStateException("Buffer has been freed");
      }
   }

   private void resize(int arg0_mbdec3ff3379e16bd) {
      MEMORY_POOL.free(this.pointer);
      this.pointer = ALLOCATOR.realloc(this.pointer, arg0_mbdec3ff3379e16bd);
      MEMORY_POOL.malloc(this.pointer, arg0_mbdec3ff3379e16bd);
      LOGGER.debug("Needed to grow BufferBuilder buffer: Old size {} bytes, new size {} bytes.", this.capacity, arg0_mbdec3ff3379e16bd);
      if (this.pointer == 0L) {
         throw new OutOfMemoryError("Failed to resize buffer from " + this.capacity + " bytes to " + arg0_mbdec3ff3379e16bd + " bytes");
      }

      this.capacity = arg0_mbdec3ff3379e16bd;
   }

   public ByteBufferBuilder(int arg0_m7d07b41870364da9) {
      this.capacity = arg0_m7d07b41870364da9;
      this.pointer = ALLOCATOR.malloc(arg0_m7d07b41870364da9);
      MEMORY_POOL.malloc(this.pointer, arg0_m7d07b41870364da9);
      if (this.pointer == 0L) {
         throw new OutOfMemoryError("Failed to allocate " + arg0_m7d07b41870364da9 + " bytes");
      }
   }

   @OnlyIn(Dist.CLIENT)
   public class Result implements AutoCloseable {
      private final int offset;
      private final int capacity;
      private final int generation;
      private boolean closed;

      @Override
      public void close() {
         if (!this.closed) {
            this.closed = true;
            if (ByteBufferBuilder.this.isValid(this.generation)) {
               ByteBufferBuilder.this.freeResult();
            }
         }
      }

      Result(int arg1_me5f732432e9c3486, int arg2_me5f732432e9c3486, int arg3_me5f732432e9c3486) {
         this.offset = arg1_me5f732432e9c3486;
         this.capacity = arg2_me5f732432e9c3486;
         this.generation = arg3_me5f732432e9c3486;
      }

      public ByteBuffer byteBuffer() {
         if (!ByteBufferBuilder.this.isValid(this.generation)) {
            throw new IllegalStateException("Buffer is no longer valid");
         } else {
            return MemoryUtil.memByteBuffer(ByteBufferBuilder.this.pointer + this.offset, this.capacity);
         }
      }
   }
}
