package net.minecraft.tags;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;

public record TagFile(List<TagEntry> entries, boolean replace) {
   public static final Codec<TagFile> CODEC = RecordCodecBuilder.create(
      arg0_ma666901d070043a2 -> arg0_ma666901d070043a2.group(
            TagEntry.CODEC.listOf().fieldOf("values").forGetter(TagFile::entries), Codec.BOOL.optionalFieldOf("replace", false).forGetter(TagFile::replace)
         )
         .apply(arg0_ma666901d070043a2, TagFile::new)
   );
}
