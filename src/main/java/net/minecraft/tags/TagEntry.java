package net.minecraft.tags;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Collection;
import java.util.function.Consumer;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ExtraCodecs;

public class TagEntry {
   private static final Codec<TagEntry> FULL_CODEC = RecordCodecBuilder.create(
      arg0_m5c2b5127e4baa464 -> arg0_m5c2b5127e4baa464.group(
            ExtraCodecs.TAG_OR_ELEMENT_ID.fieldOf("id").forGetter(TagEntry::elementOrTag),
            Codec.BOOL.optionalFieldOf("required", true).forGetter(arg0_mc1bfcda664f43d34 -> arg0_mc1bfcda664f43d34.required)
         )
         .apply(arg0_m5c2b5127e4baa464, TagEntry::new)
   );
   public static final Codec<TagEntry> CODEC = Codec.either(ExtraCodecs.TAG_OR_ELEMENT_ID, FULL_CODEC)
      .xmap(
         arg0_md592fa19152fabb6 -> arg0_md592fa19152fabb6.map(
            arg0_m32107363408b94ee -> new TagEntry(arg0_m32107363408b94ee, true), arg0_meaf1577820f40061 -> (TagEntry)arg0_meaf1577820f40061
         ),
         arg0_me3d432dc7dc04e46 -> arg0_me3d432dc7dc04e46.required ? Either.left(arg0_me3d432dc7dc04e46.elementOrTag()) : Either.right(arg0_me3d432dc7dc04e46)
      );
   private final ResourceLocation id;
   private final boolean tag;
   private final boolean required;

   public <T> boolean build(TagEntry.Lookup<T> arg0_maf964f4a1b54d833, Consumer<T> arg1_maf964f4a1b54d833) {
      if (this.tag) {
         Collection<T> local3_1_maf964f4a1b54d833 = arg0_maf964f4a1b54d833.tag(this.id);
         if (local3_1_maf964f4a1b54d833 == null) {
            return !this.required;
         }

         local3_1_maf964f4a1b54d833.forEach(arg1_maf964f4a1b54d833);
      } else {
         T local3_7_maf964f4a1b54d833 = arg0_maf964f4a1b54d833.element(this.id, this.required);
         if (local3_7_maf964f4a1b54d833 == null) {
            return !this.required;
         }

         arg1_maf964f4a1b54d833.accept(local3_7_maf964f4a1b54d833);
      }

      return true;
   }

   private ExtraCodecs.TagOrElementLocation elementOrTag() {
      return new ExtraCodecs.TagOrElementLocation(this.id, this.tag);
   }

   public void visitRequiredDependencies(Consumer<ResourceLocation> arg0_m8c6d99345131ab55) {
      if (this.tag && this.required) {
         arg0_m8c6d99345131ab55.accept(this.id);
      }
   }

   public void visitOptionalDependencies(Consumer<ResourceLocation> arg0_m22db732cbfefb167) {
      if (this.tag && !this.required) {
         arg0_m22db732cbfefb167.accept(this.id);
      }
   }

   public static TagEntry optionalElement(ResourceLocation arg0_mdaf9b848925b97fb) {
      return new TagEntry(arg0_mdaf9b848925b97fb, false, false);
   }

   public static TagEntry optionalTag(ResourceLocation arg0_m04574f043f1696d2) {
      return new TagEntry(arg0_m04574f043f1696d2, true, false);
   }

   public static TagEntry tag(ResourceLocation arg0_mb3442892145eacb9) {
      return new TagEntry(arg0_mb3442892145eacb9, true, true);
   }

   public boolean verifyIfPresent(Predicate<ResourceLocation> arg0_m828f0b6b1f2f20ff, Predicate<ResourceLocation> arg1_m828f0b6b1f2f20ff) {
      return !this.required || (this.tag ? arg1_m828f0b6b1f2f20ff : arg0_m828f0b6b1f2f20ff).test(this.id);
   }

   private TagEntry(ExtraCodecs.TagOrElementLocation arg0_m7fcec99345a38bfa, boolean arg1_m7fcec99345a38bfa) {
      this.id = arg0_m7fcec99345a38bfa.id();
      this.tag = arg0_m7fcec99345a38bfa.tag();
      this.required = arg1_m7fcec99345a38bfa;
   }

   private TagEntry(ResourceLocation arg0_m455c67d9c14134b2, boolean arg1_m455c67d9c14134b2, boolean arg2_m455c67d9c14134b2) {
      this.id = arg0_m455c67d9c14134b2;
      this.tag = arg1_m455c67d9c14134b2;
      this.required = arg2_m455c67d9c14134b2;
   }

   @Override
   public String toString() {
      StringBuilder local1_1_m90a92cc3e9152c59 = new StringBuilder();
      if (this.tag) {
         local1_1_m90a92cc3e9152c59.append('#');
      }

      local1_1_m90a92cc3e9152c59.append(this.id);
      if (!this.required) {
         local1_1_m90a92cc3e9152c59.append('?');
      }

      return local1_1_m90a92cc3e9152c59.toString();
   }

   public static TagEntry element(ResourceLocation arg0_m44b5dd1706807af6) {
      return new TagEntry(arg0_m44b5dd1706807af6, false, true);
   }

   public interface Lookup<T> {
      @Nullable
      Collection<T> tag(ResourceLocation var1);

      @Nullable
      T element(ResourceLocation var1, boolean var2);
   }
}
