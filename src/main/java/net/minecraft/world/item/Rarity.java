package net.minecraft.world.item;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import java.util.function.IntFunction;
import net.minecraft.ChatFormatting;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;

public enum Rarity implements StringRepresentable {
   COMMON(0, "common", ChatFormatting.WHITE),
   UNCOMMON(1, "uncommon", ChatFormatting.YELLOW),
   RARE(2, "rare", ChatFormatting.AQUA),
   EPIC(3, "epic", ChatFormatting.LIGHT_PURPLE);

   public static final Codec<Rarity> CODEC = StringRepresentable.fromValues(Rarity::values);
   public static final IntFunction<Rarity> BY_ID = ByIdMap.continuous(
      arg0_m6788df937f81117f -> arg0_m6788df937f81117f.id, values(), ByIdMap.OutOfBoundsStrategy.ZERO
   );
   public static final StreamCodec<ByteBuf, Rarity> STREAM_CODEC = ByteBufCodecs.idMapper(BY_ID, arg0_m47d9a37b36fb6ec4 -> arg0_m47d9a37b36fb6ec4.id);
   private final int id;
   private final String name;
   private final ChatFormatting color;

   Rarity(int arg2_mf3691eeb3ed9577d, String arg3_mf3691eeb3ed9577d, ChatFormatting arg4_mf3691eeb3ed9577d) {
      this.id = arg2_mf3691eeb3ed9577d;
      this.name = arg3_mf3691eeb3ed9577d;
      this.color = arg4_mf3691eeb3ed9577d;
   }

   public ChatFormatting color() {
      return this.color;
   }

   @Override
   public String getSerializedName() {
      return this.name;
   }
}
