package com.mojang.blaze3d.framegraph;

import com.mojang.blaze3d.resource.ResourceHandle;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.mojang.blaze3d.resource.ResourceDescriptor;

@OnlyIn(Dist.CLIENT)
public interface FramePass {
   void executes(Runnable var1);

   <T> void reads(ResourceHandle<T> var1);

   <T> ResourceHandle<T> createsInternal(String var1, com.mojang.blaze3d.resource.ResourceDescriptor<T> var2);

   <T> ResourceHandle<T> readsAndWrites(ResourceHandle<T> var1);

   void disableCulling();

   void requires(FramePass var1);
}
