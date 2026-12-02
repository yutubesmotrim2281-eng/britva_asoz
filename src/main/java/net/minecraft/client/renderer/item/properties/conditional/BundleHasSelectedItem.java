package net.minecraft.client.renderer.item.properties.conditional;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperty;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BundleItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public record BundleHasSelectedItem() implements ConditionalItemModelProperty {
   public static final MapCodec<net.minecraft.client.renderer.item.properties.conditional.BundleHasSelectedItem> MAP_CODEC = MapCodec.unit(new net.minecraft.client.renderer.item.properties.conditional.BundleHasSelectedItem());

   @Override
   public MapCodec<net.minecraft.client.renderer.item.properties.conditional.BundleHasSelectedItem> type() {
      return MAP_CODEC;
   }

   @Override
   public boolean get(
      ItemStack arg0_m31bdc12c7a3130de,
      @Nullable ClientLevel arg1_m31bdc12c7a3130de,
      @Nullable LivingEntity arg2_m31bdc12c7a3130de,
      int arg3_m31bdc12c7a3130de,
      ItemDisplayContext arg4_m31bdc12c7a3130de
   ) {
      return BundleItem.hasSelectedItem(arg0_m31bdc12c7a3130de);
   }
}
