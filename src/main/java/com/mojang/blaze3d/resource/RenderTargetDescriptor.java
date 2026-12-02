package com.mojang.blaze3d.resource;

import com.mojang.blaze3d.pipeline.RenderTarget;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public record RenderTargetDescriptor(int width, int height, boolean useDepth) implements com.mojang.blaze3d.resource.ResourceDescriptor<RenderTarget> {
   public RenderTarget allocate() {
      return new com.mojang.blaze3d.pipeline.TextureTarget(this.width, this.height, this.useDepth);
   }

   public void free(RenderTarget resource) {
      resource.destroyBuffers();
   }
}
