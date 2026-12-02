package net.minecraft.world.item.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;

public record CustomModelData(List<Float> floats, List<Boolean> flags, List<String> strings, List<Integer> colors) {
   public static final CustomModelData EMPTY = new CustomModelData(List.of(), List.of(), List.of(), List.of());
   public static final Codec<CustomModelData> CODEC = RecordCodecBuilder.create(
      arg0_me44a540ccf457d59 -> arg0_me44a540ccf457d59.group(
            Codec.FLOAT.listOf().optionalFieldOf("floats", List.of()).forGetter(CustomModelData::floats),
            Codec.BOOL.listOf().optionalFieldOf("flags", List.of()).forGetter(CustomModelData::flags),
            Codec.STRING.listOf().optionalFieldOf("strings", List.of()).forGetter(CustomModelData::strings),
            ExtraCodecs.RGB_COLOR_CODEC.listOf().optionalFieldOf("colors", List.of()).forGetter(CustomModelData::colors)
         )
         .apply(arg0_me44a540ccf457d59, CustomModelData::new)
   );
   public static final StreamCodec<ByteBuf, CustomModelData> STREAM_CODEC = StreamCodec.composite(
      ByteBufCodecs.FLOAT.apply(ByteBufCodecs.list()),
      CustomModelData::floats,
      ByteBufCodecs.BOOL.apply(ByteBufCodecs.list()),
      CustomModelData::flags,
      ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()),
      CustomModelData::strings,
      ByteBufCodecs.INT.apply(ByteBufCodecs.list()),
      CustomModelData::colors,
      CustomModelData::new
   );

   @Nullable
   public String getString(int arg0_m39ca1ed51ddcd113) {
      return getSafe(this.strings, arg0_m39ca1ed51ddcd113);
   }

   @Nullable
   public Float getFloat(int arg0_m12e182c8ac056782) {
      return getSafe(this.floats, arg0_m12e182c8ac056782);
   }

   @Nullable
   public Boolean getBoolean(int arg0_m3e065c27748f14e4) {
      return getSafe(this.flags, arg0_m3e065c27748f14e4);
   }

   @Nullable
   private static <T> T getSafe(List<T> arg0_m548f7f1b2e318946, int arg1_m548f7f1b2e318946) {
      return arg1_m548f7f1b2e318946 >= 0 && arg1_m548f7f1b2e318946 < arg0_m548f7f1b2e318946.size() ? arg0_m548f7f1b2e318946.get(arg1_m548f7f1b2e318946) : null;
   }

   @Nullable
   public Integer getColor(int arg0_m94b03aab14e975e3) {
      return getSafe(this.colors, arg0_m94b03aab14e975e3);
   }
}
