package net.minecraft.client.renderer.special;

import com.mojang.blaze3d.vertex.PoseStack;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public interface NoDataSpecialModelRenderer extends SpecialModelRenderer<Void> {
   default void render(
      @Nullable Void arg0_m190d41ed82378cf8,
      ItemDisplayContext arg1_m190d41ed82378cf8,
      PoseStack arg2_m190d41ed82378cf8,
      MultiBufferSource arg3_m190d41ed82378cf8,
      int arg4_m190d41ed82378cf8,
      int arg5_m190d41ed82378cf8,
      boolean arg6_m190d41ed82378cf8
   ) {
      this.render(
         arg1_m190d41ed82378cf8, arg2_m190d41ed82378cf8, arg3_m190d41ed82378cf8, arg4_m190d41ed82378cf8, arg5_m190d41ed82378cf8, arg6_m190d41ed82378cf8
      );
   }

   @Nullable
   default Void extractArgument(ItemStack arg0_m4631cbaff6cbb194) {
      return null;
   }

   void render(ItemDisplayContext var1, PoseStack var2, MultiBufferSource var3, int var4, int var5, boolean var6);
}
