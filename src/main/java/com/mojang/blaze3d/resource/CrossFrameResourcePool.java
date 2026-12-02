package com.mojang.blaze3d.resource;

import com.google.common.annotations.VisibleForTesting;
import com.mojang.blaze3d.resource.GraphicsResourceAllocator;
import java.util.ArrayDeque;
import java.util.Collection;
import java.util.Deque;
import java.util.Iterator;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class CrossFrameResourcePool implements AutoCloseable, GraphicsResourceAllocator {
   private final int framesToKeepResource;
   private final Deque<com.mojang.blaze3d.resource.CrossFrameResourcePool.ResourceEntry<?>> pool = new ArrayDeque<>();

   @VisibleForTesting
   protected Collection<com.mojang.blaze3d.resource.CrossFrameResourcePool.ResourceEntry<?>> entries() {
      return this.pool;
   }

   @Override
   public void close() {
      this.clear();
   }

   public void endFrame() {
      Iterator<? extends com.mojang.blaze3d.resource.CrossFrameResourcePool.ResourceEntry<?>> entries = this.pool.iterator();

      while (entries.hasNext()) {
         com.mojang.blaze3d.resource.CrossFrameResourcePool.ResourceEntry<?> entry = (com.mojang.blaze3d.resource.CrossFrameResourcePool.ResourceEntry<?>)entries.next();
         if (entry.framesToLive-- == 0) {
            entry.close();
            entries.remove();
         }
      }
   }

   public CrossFrameResourcePool(int framesToKeepResource) {
      this.framesToKeepResource = framesToKeepResource;
   }

   @Override
   public <T> T acquire(com.mojang.blaze3d.resource.ResourceDescriptor<T> descriptor) {
      Iterator<? extends com.mojang.blaze3d.resource.CrossFrameResourcePool.ResourceEntry<?>> entries = this.pool.iterator();

      while (entries.hasNext()) {
         com.mojang.blaze3d.resource.CrossFrameResourcePool.ResourceEntry<?> entry = (com.mojang.blaze3d.resource.CrossFrameResourcePool.ResourceEntry<?>)entries.next();
         if (entry.descriptor.equals(descriptor)) {
            entries.remove();
            return (T)entry.value;
         }
      }

      return descriptor.allocate();
   }

   @Override
   public <T> void release(com.mojang.blaze3d.resource.ResourceDescriptor<T> descriptor, T resource) {
      this.pool.addFirst(new com.mojang.blaze3d.resource.CrossFrameResourcePool.ResourceEntry<>(descriptor, resource, this.framesToKeepResource));
   }

   public void clear() {
      this.pool.forEach(com.mojang.blaze3d.resource.CrossFrameResourcePool.ResourceEntry::close);
      this.pool.clear();
   }

   @OnlyIn(Dist.CLIENT)
   @VisibleForTesting
   protected static final class ResourceEntry<T> implements AutoCloseable {
      final com.mojang.blaze3d.resource.ResourceDescriptor<T> descriptor;
      final T value;
      int framesToLive;

      @Override
      public void close() {
         this.descriptor.free(this.value);
      }

      ResourceEntry(com.mojang.blaze3d.resource.ResourceDescriptor<T> descriptor, T resource, int framesToLive) {
         this.descriptor = descriptor;
         this.value = resource;
         this.framesToLive = framesToLive;
      }
   }
}
