package net.minecraft.client.renderer.item.properties.select;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public record DisplayContext() implements SelectItemModelProperty<ItemDisplayContext> {
   public static final SelectItemModelProperty.Type<DisplayContext, ItemDisplayContext> TYPE = SelectItemModelProperty.Type.create(
      MapCodec.unit(new DisplayContext()), ItemDisplayContext.CODEC
   );

   @Override
   public SelectItemModelProperty.Type<DisplayContext, ItemDisplayContext> type() {
      return TYPE;
   }

   public ItemDisplayContext get(
      ItemStack arg0_m0c5ff0d55b8f4d0d,
      @Nullable ClientLevel arg1_m0c5ff0d55b8f4d0d,
      @Nullable LivingEntity arg2_m0c5ff0d55b8f4d0d,
      int arg3_m0c5ff0d55b8f4d0d,
      ItemDisplayContext arg4_m0c5ff0d55b8f4d0d
   ) {
      return arg4_m0c5ff0d55b8f4d0d;
   }
}
