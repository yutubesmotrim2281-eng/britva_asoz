package net.minecraft.world.item.component;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.google.common.collect.ImmutableList.Builder;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.network.Filterable;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.entity.player.Player;

public record WrittenBookContent(Filterable<String> title, String author, int generation, List<Filterable<Component>> pages, boolean resolved)
   implements BookContent<Component, WrittenBookContent> {
   public static final WrittenBookContent EMPTY = new WrittenBookContent(Filterable.passThrough(""), "", 0, List.of(), true);
   public static final int PAGE_LENGTH = 32767;
   public static final int TITLE_LENGTH = 16;
   public static final int TITLE_MAX_LENGTH = 32;
   public static final int MAX_GENERATION = 3;
   public static final int MAX_CRAFTABLE_GENERATION = 2;
   public static final Codec<Component> CONTENT_CODEC = ComponentSerialization.flatCodec(32767);
   public static final Codec<List<Filterable<Component>>> PAGES_CODEC = pagesCodec(CONTENT_CODEC);
   public static final Codec<WrittenBookContent> CODEC = RecordCodecBuilder.create(
      arg0_mffaef178b4bc9fcf -> arg0_mffaef178b4bc9fcf.group(
            Filterable.codec(Codec.string(0, 32)).fieldOf("title").forGetter(WrittenBookContent::title),
            Codec.STRING.fieldOf("author").forGetter(WrittenBookContent::author),
            ExtraCodecs.intRange(0, 3).optionalFieldOf("generation", 0).forGetter(WrittenBookContent::generation),
            PAGES_CODEC.optionalFieldOf("pages", List.of()).forGetter(WrittenBookContent::pages),
            Codec.BOOL.optionalFieldOf("resolved", false).forGetter(WrittenBookContent::resolved)
         )
         .apply(arg0_mffaef178b4bc9fcf, WrittenBookContent::new)
   );
   public static final StreamCodec<RegistryFriendlyByteBuf, WrittenBookContent> STREAM_CODEC = StreamCodec.composite(
      Filterable.streamCodec(ByteBufCodecs.stringUtf8(32)),
      WrittenBookContent::title,
      ByteBufCodecs.STRING_UTF8,
      WrittenBookContent::author,
      ByteBufCodecs.VAR_INT,
      WrittenBookContent::generation,
      Filterable.streamCodec(ComponentSerialization.STREAM_CODEC).apply(ByteBufCodecs.list()),
      WrittenBookContent::pages,
      ByteBufCodecs.BOOL,
      WrittenBookContent::resolved,
      WrittenBookContent::new
   );

   @Nullable
   public WrittenBookContent tryCraftCopy() {
      return this.generation >= 2 ? null : new WrittenBookContent(this.title, this.author, this.generation + 1, this.pages, this.resolved);
   }

   public static Codec<List<Filterable<Component>>> pagesCodec(Codec<Component> arg0_mb7af6b14ed4f7137) {
      return pageCodec(arg0_mb7af6b14ed4f7137).listOf();
   }

   private static Codec<Filterable<Component>> pageCodec(Codec<Component> arg0_m2c37dc6d2008e0d0) {
      return Filterable.codec(arg0_m2c37dc6d2008e0d0);
   }

   private static Optional<Filterable<Component>> resolvePage(
      CommandSourceStack arg0_m83045d0568ffbd36, @Nullable Player arg1_m83045d0568ffbd36, Filterable<Component> arg2_m83045d0568ffbd36
   ) {
      return arg2_m83045d0568ffbd36.resolve(
         arg2_m9a78dd2414eda89c -> {
            try {
               Component local3_1_m9a78dd2414eda89c = ComponentUtils.updateForEntity(arg0_m83045d0568ffbd36, arg2_m9a78dd2414eda89c, arg1_m83045d0568ffbd36, 0);
               return isPageTooLarge(local3_1_m9a78dd2414eda89c, arg0_m83045d0568ffbd36.registryAccess())
                  ? Optional.empty()
                  : Optional.of(local3_1_m9a78dd2414eda89c);
            } catch (Exception local3_5_m9a78dd2414eda89c) {
               return Optional.of(arg2_m9a78dd2414eda89c);
            }
         }
      );
   }

   private static boolean isPageTooLarge(Component arg0_m613d4a636a2a3488, HolderLookup.Provider arg1_m613d4a636a2a3488) {
      return Component.Serializer.toJson(arg0_m613d4a636a2a3488, arg1_m613d4a636a2a3488).length() > 32767;
   }

   public WrittenBookContent withReplacedPages(List<Filterable<Component>> arg0_m77c42cfd5fd0689e) {
      return new WrittenBookContent(this.title, this.author, this.generation, arg0_m77c42cfd5fd0689e, false);
   }

   public WrittenBookContent markResolved() {
      return new WrittenBookContent(this.title, this.author, this.generation, this.pages, true);
   }

   public List<Component> getPages(boolean arg0_m6aa7dd2faa0af13a) {
      return Lists.transform(this.pages, arg1_m530d2d838569f111 -> arg1_m530d2d838569f111.get(arg0_m6aa7dd2faa0af13a));
   }

   public WrittenBookContent(Filterable<String> title, String author, int generation, List<Filterable<Component>> pages, boolean resolved) {
      if (generation >= 0 && generation <= 3) {
         this.title = title;
         this.author = author;
         this.generation = generation;
         this.pages = pages;
         this.resolved = resolved;
      } else {
         throw new IllegalArgumentException("Generation was " + generation + ", but must be between 0 and 3");
      }
   }

   @Nullable
   public WrittenBookContent resolve(CommandSourceStack arg0_m0efd6a7572e27a27, @Nullable Player arg1_m0efd6a7572e27a27) {
      if (this.resolved) {
         return null;
      }

      Builder<Filterable<Component>> local3_2_m0efd6a7572e27a27 = ImmutableList.builderWithExpectedSize(this.pages.size());

      for (Filterable<Component> local5_4_m0efd6a7572e27a27 : this.pages) {
         Optional<Filterable<Component>> local6_5_m0efd6a7572e27a27 = resolvePage(arg0_m0efd6a7572e27a27, arg1_m0efd6a7572e27a27, local5_4_m0efd6a7572e27a27);
         if (local6_5_m0efd6a7572e27a27.isEmpty()) {
            return null;
         }

         local3_2_m0efd6a7572e27a27.add(local6_5_m0efd6a7572e27a27.get());
      }

      return new WrittenBookContent(this.title, this.author, this.generation, local3_2_m0efd6a7572e27a27.build(), true);
   }
}
