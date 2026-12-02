package net.minecraft.server.packs;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.regex.Pattern;
import net.minecraft.server.packs.metadata.MetadataSectionType;
import net.minecraft.util.InclusiveRange;

public record OverlayMetadataSection(List<OverlayMetadataSection.OverlayEntry> overlays) {
   private static final Pattern DIR_VALIDATOR = Pattern.compile("[-_a-zA-Z0-9.]+");
   private static final Codec<OverlayMetadataSection> CODEC = RecordCodecBuilder.create(
      arg0_m5005680429807340 -> arg0_m5005680429807340.group(
            OverlayMetadataSection.OverlayEntry.CODEC.listOf().fieldOf("entries").forGetter(OverlayMetadataSection::overlays)
         )
         .apply(arg0_m5005680429807340, OverlayMetadataSection::new)
   );
   public static final MetadataSectionType<OverlayMetadataSection> TYPE = new MetadataSectionType<>("overlays", CODEC);

   public List<String> overlaysForVersion(int arg0_m83b482d391d38e5d) {
      return this.overlays
         .stream()
         .filter(arg1_mc5ff3e1e445a92b1 -> arg1_mc5ff3e1e445a92b1.isApplicable(arg0_m83b482d391d38e5d))
         .map(OverlayMetadataSection.OverlayEntry::overlay)
         .toList();
   }

   private static DataResult<String> validateOverlayDir(String arg0_m575dfd4e122a9381) {
      return !DIR_VALIDATOR.matcher(arg0_m575dfd4e122a9381).matches()
         ? DataResult.error(() -> arg0_m575dfd4e122a9381 + " is not accepted directory name")
         : DataResult.success(arg0_m575dfd4e122a9381);
   }

   public record OverlayEntry(InclusiveRange<Integer> format, String overlay) {
      static final Codec<OverlayMetadataSection.OverlayEntry> CODEC = RecordCodecBuilder.create(
         arg0_m54eb826306822bbb -> arg0_m54eb826306822bbb.group(
               InclusiveRange.codec(Codec.INT).fieldOf("formats").forGetter(OverlayMetadataSection.OverlayEntry::format),
               Codec.STRING.validate(OverlayMetadataSection::validateOverlayDir).fieldOf("directory").forGetter(OverlayMetadataSection.OverlayEntry::overlay)
            )
            .apply(arg0_m54eb826306822bbb, OverlayMetadataSection.OverlayEntry::new)
      );

      public boolean isApplicable(int arg0_m7ab5bb69eead4bf3) {
         return this.format.isValueInRange(arg0_m7ab5bb69eead4bf3);
      }
   }
}
