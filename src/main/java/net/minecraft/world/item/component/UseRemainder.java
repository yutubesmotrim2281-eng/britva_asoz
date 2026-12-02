package net.minecraft.world.item.component;

import com.mojang.serialization.Codec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

public record UseRemainder(ItemStack convertInto) {
   public static final Codec<UseRemainder> CODEC = ItemStack.CODEC.xmap(UseRemainder::new, UseRemainder::convertInto);
   public static final StreamCodec<RegistryFriendlyByteBuf, UseRemainder> STREAM_CODEC = StreamCodec.composite(
      ItemStack.STREAM_CODEC, UseRemainder::convertInto, UseRemainder::new
   );

   @Override
   public boolean equals(Object arg0_m982f2d04218bd156) {
      if (this == arg0_m982f2d04218bd156) {
         return true;
      } else if (arg0_m982f2d04218bd156 != null && this.getClass() == arg0_m982f2d04218bd156.getClass()) {
         UseRemainder local2_2_m982f2d04218bd156 = (UseRemainder)arg0_m982f2d04218bd156;
         return ItemStack.matches(this.convertInto, local2_2_m982f2d04218bd156.convertInto);
      } else {
         return false;
      }
   }

   @Override
   public int hashCode() {
      return ItemStack.hashItemAndComponents(this.convertInto);
   }

   public ItemStack convertIntoRemainder(
      ItemStack arg0_m1d02bfcd34bffaf8, int arg1_m1d02bfcd34bffaf8, boolean arg2_m1d02bfcd34bffaf8, UseRemainder.OnExtraCreatedRemainder arg3_m1d02bfcd34bffaf8
   ) {
      if (arg2_m1d02bfcd34bffaf8) {
         return arg0_m1d02bfcd34bffaf8;
      }

      if (arg0_m1d02bfcd34bffaf8.getCount() >= arg1_m1d02bfcd34bffaf8) {
         return arg0_m1d02bfcd34bffaf8;
      }

      ItemStack local5_3_m1d02bfcd34bffaf8 = this.convertInto.copy();
      if (arg0_m1d02bfcd34bffaf8.isEmpty()) {
         return local5_3_m1d02bfcd34bffaf8;
      }

      arg3_m1d02bfcd34bffaf8.apply(local5_3_m1d02bfcd34bffaf8);
      return arg0_m1d02bfcd34bffaf8;
   }

   @FunctionalInterface
   public interface OnExtraCreatedRemainder {
      void apply(ItemStack var1);
   }
}
