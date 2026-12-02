package net.minecraft.advancements.critereon;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;

public record TagPredicate<T>(TagKey<T> tag, boolean expected) {
   public static <T> TagPredicate<T> isNot(TagKey<T> arg0_m51e2b94206ecc109) {
      return new TagPredicate<>(arg0_m51e2b94206ecc109, false);
   }

   public boolean matches(Holder<T> arg0_mb21e63105c07692e) {
      return arg0_mb21e63105c07692e.is(this.tag) == this.expected;
   }

   public static <T> Codec<TagPredicate<T>> codec(ResourceKey<? extends Registry<T>> arg0_m7663c032629dbef7) {
      return RecordCodecBuilder.create(
         arg1_m47cbce0b42c41bd5 -> arg1_m47cbce0b42c41bd5.group(
               TagKey.codec(arg0_m7663c032629dbef7).fieldOf("id").forGetter(TagPredicate::tag),
               Codec.BOOL.fieldOf("expected").forGetter(TagPredicate::expected)
            )
            .apply(arg1_m47cbce0b42c41bd5, TagPredicate::new)
      );
   }

   public static <T> TagPredicate<T> is(TagKey<T> arg0_ma356b0c2f1903e03) {
      return new TagPredicate<>(arg0_ma356b0c2f1903e03, true);
   }
}
