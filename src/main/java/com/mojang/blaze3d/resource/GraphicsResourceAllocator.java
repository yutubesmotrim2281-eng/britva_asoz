package com.mojang.blaze3d.resource;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.mojang.blaze3d.resource.ResourceDescriptor;

@OnlyIn(Dist.CLIENT)
public interface GraphicsResourceAllocator {
   GraphicsResourceAllocator UNPOOLED = new GraphicsResourceAllocator() {
      @Override
      public <T> void release(com.mojang.blaze3d.resource.ResourceDescriptor<T> descriptor, T resource) {
         descriptor.free(resource);
      }

      @Override
      public <T> T acquire(com.mojang.blaze3d.resource.ResourceDescriptor<T> descriptor) {
         return descriptor.allocate();
      }
   };

   <T> T acquire(com.mojang.blaze3d.resource.ResourceDescriptor<T> descriptor);

   <T> void release(com.mojang.blaze3d.resource.ResourceDescriptor<T> descriptor, T resource);
}
