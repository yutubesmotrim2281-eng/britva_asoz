package net.minecraft.client.renderer;

import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public record ShaderProgram(ResourceLocation configId, VertexFormat vertexFormat, ShaderDefines defines) {
   @Override
   public String toString() {
      String var1 = this.configId + " (" + this.vertexFormat + ")";
      return !this.defines.isEmpty() ? var1 + " with " + this.defines : var1;
   }
}
