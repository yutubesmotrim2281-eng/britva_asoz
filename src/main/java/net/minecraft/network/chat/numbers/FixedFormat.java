package net.minecraft.network.chat.numbers;

import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.codec.StreamCodec;

public class FixedFormat implements NumberFormat {
   public static final NumberFormatType<FixedFormat> TYPE = new NumberFormatType<FixedFormat>() {
      private static final MapCodec<FixedFormat> CODEC = ComponentSerialization.CODEC.fieldOf("value").xmap(FixedFormat::new, var0 -> var0.value);
      private static final StreamCodec<RegistryFriendlyByteBuf, FixedFormat> STREAM_CODEC = StreamCodec.composite(
         ComponentSerialization.TRUSTED_STREAM_CODEC, var0 -> var0.value, FixedFormat::new
      );

      @Override
      public MapCodec<FixedFormat> mapCodec() {
         return CODEC;
      }

      @Override
      public StreamCodec<RegistryFriendlyByteBuf, FixedFormat> streamCodec() {
         return STREAM_CODEC;
      }
   };
   final Component value;

   public FixedFormat(Component arg0_m98867b5bcc40f3e8) {
      this.value = arg0_m98867b5bcc40f3e8;
   }

   @Override
   public MutableComponent format(int arg0_m4f6c966a6e97d86f) {
      return this.value.copy();
   }

   @Override
   public NumberFormatType<FixedFormat> type() {
      return TYPE;
   }
}
