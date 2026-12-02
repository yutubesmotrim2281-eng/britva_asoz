package net.minecraft.world.item.crafting;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import java.util.function.IntFunction;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;

public enum CookingBookCategory implements StringRepresentable {
   FOOD(0, "food"),
   BLOCKS(1, "blocks"),
   MISC(2, "misc");

   private static final IntFunction<CookingBookCategory> BY_ID = ByIdMap.continuous(
      arg0_mf6388feb6eb4b347 -> arg0_mf6388feb6eb4b347.id, values(), ByIdMap.OutOfBoundsStrategy.ZERO
   );
   public static final Codec<CookingBookCategory> CODEC = StringRepresentable.fromEnum(CookingBookCategory::values);
   public static final StreamCodec<ByteBuf, CookingBookCategory> STREAM_CODEC = ByteBufCodecs.idMapper(
      BY_ID, arg0_mfc6e9a51f34abc61 -> arg0_mfc6e9a51f34abc61.id
   );
   private final int id;
   private final String name;

   CookingBookCategory(int arg2_mf3307a76dbe5dd46, String arg3_mf3307a76dbe5dd46) {
      this.id = arg2_mf3307a76dbe5dd46;
      this.name = arg3_mf3307a76dbe5dd46;
   }

   @Override
   public String getSerializedName() {
      return this.name;
   }
}
