package net.minecraft.client.renderer.item.properties.conditional;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperty;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public record IsUsingItem() implements ConditionalItemModelProperty {
   public static final MapCodec<net.minecraft.client.renderer.item.properties.conditional.IsUsingItem> MAP_CODEC = MapCodec.unit(new net.minecraft.client.renderer.item.properties.conditional.IsUsingItem());

   @Override
   public boolean get(
      ItemStack arg0_madb1d511eca985b5,
      @Nullable ClientLevel arg1_madb1d511eca985b5,
      @Nullable LivingEntity arg2_madb1d511eca985b5,
      int arg3_madb1d511eca985b5,
      ItemDisplayContext arg4_madb1d511eca985b5
   ) {
      return arg2_madb1d511eca985b5 == null ? false : arg2_madb1d511eca985b5.isUsingItem() && arg2_madb1d511eca985b5.getUseItem() == arg0_madb1d511eca985b5;
   }

   @Override
   public MapCodec<net.minecraft.client.renderer.item.properties.conditional.IsUsingItem> type() {
      return MAP_CODEC;
   }
}
