package net.minecraft.network.protocol.common.custom;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;

public record DiscardedPayload(ResourceLocation id) implements CustomPacketPayload {
   public static <T extends FriendlyByteBuf> StreamCodec<T, DiscardedPayload> codec(ResourceLocation arg0_mca0691bf68098313, int arg1_mca0691bf68098313) {
      return CustomPacketPayload.codec((arg0_m036316c0f9928f9c, arg1_m036316c0f9928f9c) -> {}, arg2_mcd203623bd95d0f1 -> {
         int local3_1_mcd203623bd95d0f1 = arg2_mcd203623bd95d0f1.readableBytes();
         if (local3_1_mcd203623bd95d0f1 >= 0 && local3_1_mcd203623bd95d0f1 <= arg1_mca0691bf68098313) {
            arg2_mcd203623bd95d0f1.skipBytes(local3_1_mcd203623bd95d0f1);
            return new DiscardedPayload(arg0_mca0691bf68098313);
         } else {
            throw new IllegalArgumentException("Payload may not be larger than " + arg1_mca0691bf68098313 + " bytes");
         }
      });
   }

   @Override
   public CustomPacketPayload.Type<DiscardedPayload> type() {
      return new CustomPacketPayload.Type<>(this.id);
   }
}
