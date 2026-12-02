package net.minecraft.client.resources.model;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.util.VisibleForDebug;

@OnlyIn(Dist.CLIENT)
public interface ModelBaker {
   BakedModel bake(ResourceLocation var1, ModelState var2);

   SpriteGetter sprites();

   @net.minecraft.util.VisibleForDebug
   ModelDebugName rootName();
}
