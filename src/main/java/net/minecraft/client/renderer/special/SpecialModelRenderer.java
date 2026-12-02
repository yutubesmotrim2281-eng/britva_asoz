package net.minecraft.client.renderer.special;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public interface SpecialModelRenderer<T> {
   @Nullable
   T extractArgument(ItemStack var1);

   void render(@Nullable T var1, ItemDisplayContext var2, PoseStack var3, MultiBufferSource var4, int var5, int var6, boolean var7);

   @OnlyIn(Dist.CLIENT)
   interface Unbaked {
      MapCodec<? extends SpecialModelRenderer.Unbaked> type();

      @Nullable
      SpecialModelRenderer<?> bake(EntityModelSet var1);
   }
}
