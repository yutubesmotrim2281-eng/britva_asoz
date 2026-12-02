package net.minecraft.network.chat;

import britva.client.module.impl.utils.InfoSpoof;
import com.google.common.collect.Lists;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import com.google.gson.stream.JsonReader;
import com.mojang.brigadier.Message;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.JsonOps;
import java.io.StringReader;
import java.lang.reflect.Type;
import java.net.URI;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.arguments.selector.SelectorPattern;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.chat.contents.DataSource;
import net.minecraft.network.chat.contents.KeybindContents;
import net.minecraft.network.chat.contents.NbtContents;
import net.minecraft.network.chat.contents.PlainTextContents;
import net.minecraft.network.chat.contents.ScoreContents;
import net.minecraft.network.chat.contents.SelectorContents;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.level.ChunkPos;

public interface Component extends Message, FormattedText {
   ComponentContents getContents();

   static MutableComponent nbt(
      String arg0_m06b54740d2827f56, boolean arg1_m06b54740d2827f56, Optional<Component> arg2_m06b54740d2827f56, DataSource arg3_m06b54740d2827f56
   ) {
      return MutableComponent.create(new NbtContents(arg0_m06b54740d2827f56, arg1_m06b54740d2827f56, arg2_m06b54740d2827f56, arg3_m06b54740d2827f56));
   }

   static Component translationArg(URI arg0_m529728175c954189) {
      return literal(arg0_m529728175c954189.toString());
   }

   static Component translationArg(UUID arg0_m2a2bc22e78903490) {
      return literal(arg0_m2a2bc22e78903490.toString());
   }

   static Component nullToEmpty(@Nullable String arg0_m4c0aa77206d3d14d) {
      return arg0_m4c0aa77206d3d14d != null ? literal(arg0_m4c0aa77206d3d14d) : CommonComponents.EMPTY;
   }

   @Override
   default <T> Optional<T> visit(FormattedText.StyledContentConsumer<T> arg0_m1ca16b5d2e1c6c83, Style arg1_m1ca16b5d2e1c6c83) {
      Style local3_1_m1ca16b5d2e1c6c83 = this.getStyle().applyTo(arg1_m1ca16b5d2e1c6c83);
      Optional<T> local4_2_m1ca16b5d2e1c6c83 = this.getContents().visit((arg1_md50385da4e6713bb, arg2_md50385da4e6713bb) -> {
         if (Minecraft.getInstance() != null) {
            InfoSpoof local3_1_md50385da4e6713bb = InfoSpoof.INSTANCE.get();
            if (local3_1_md50385da4e6713bb.shouldReplaceName()) {
               arg2_md50385da4e6713bb = local3_1_md50385da4e6713bb.replaceName(arg2_md50385da4e6713bb);
            }
         }

         return arg0_m1ca16b5d2e1c6c83.accept(arg1_md50385da4e6713bb, arg2_md50385da4e6713bb);
      }, local3_1_m1ca16b5d2e1c6c83);
      if (local4_2_m1ca16b5d2e1c6c83.isPresent()) {
         return local4_2_m1ca16b5d2e1c6c83;
      }

      for (Component local6_5_m1ca16b5d2e1c6c83 : this.getSiblings()) {
         Optional<T> local7_6_m1ca16b5d2e1c6c83 = local6_5_m1ca16b5d2e1c6c83.visit(arg0_m1ca16b5d2e1c6c83, local3_1_m1ca16b5d2e1c6c83);
         if (local7_6_m1ca16b5d2e1c6c83.isPresent()) {
            return local7_6_m1ca16b5d2e1c6c83;
         }
      }

      return Optional.empty();
   }

   static MutableComponent selector(SelectorPattern arg0_m84d92c1a5708b422, Optional<Component> arg1_m84d92c1a5708b422) {
      return MutableComponent.create(new SelectorContents(arg0_m84d92c1a5708b422, arg1_m84d92c1a5708b422));
   }

   static MutableComponent translatable(String arg0_m7a4d5bf8e6ae6fd9) {
      return MutableComponent.create(new TranslatableContents(arg0_m7a4d5bf8e6ae6fd9, null, TranslatableContents.NO_ARGS));
   }

   @Override
   default String getString() {
      return FormattedText.super.getString();
   }

   static Component translationArg(Date arg0_m914bb2ad4fc71d21) {
      return literal(arg0_m914bb2ad4fc71d21.toString());
   }

   static MutableComponent empty() {
      return MutableComponent.create(PlainTextContents.EMPTY);
   }

   static MutableComponent translatableWithFallback(String arg0_ma70e9dcd1c719c8a, @Nullable String arg1_ma70e9dcd1c719c8a, Object... arg2_ma70e9dcd1c719c8a) {
      return MutableComponent.create(new TranslatableContents(arg0_ma70e9dcd1c719c8a, arg1_ma70e9dcd1c719c8a, arg2_ma70e9dcd1c719c8a));
   }

   static MutableComponent translatable(String arg0_mc9a26fbf9e3e54fc, Object... arg1_mc9a26fbf9e3e54fc) {
      return MutableComponent.create(new TranslatableContents(arg0_mc9a26fbf9e3e54fc, null, arg1_mc9a26fbf9e3e54fc));
   }

   static MutableComponent translatableWithFallback(String arg0_m517cf9de77083cd7, @Nullable String arg1_m517cf9de77083cd7) {
      return MutableComponent.create(new TranslatableContents(arg0_m517cf9de77083cd7, arg1_m517cf9de77083cd7, TranslatableContents.NO_ARGS));
   }

   @Nullable
   default String tryCollapseToString() {
      return this.getContents() instanceof PlainTextContents local1_1_m468673ea9dfacb35 && this.getSiblings().isEmpty() && this.getStyle().isEmpty()
         ? local1_1_m468673ea9dfacb35.text()
         : null;
   }

   static MutableComponent keybind(String arg0_mdb81a22756ab5b44) {
      return MutableComponent.create(new KeybindContents(arg0_mdb81a22756ab5b44));
   }

   default MutableComponent plainCopy() {
      return MutableComponent.create(this.getContents());
   }

   @Override
   default <T> Optional<T> visit(FormattedText.ContentConsumer<T> arg0_mcee507869234044d) {
      Optional<T> local2_1_mcee507869234044d = this.getContents().visit(arg1_m8697a125a328c10b -> {
         if (Minecraft.getInstance() != null) {
            InfoSpoof local2_1_m8697a125a328c10b = InfoSpoof.INSTANCE.get();
            if (local2_1_m8697a125a328c10b.shouldReplaceName()) {
               arg1_m8697a125a328c10b = local2_1_m8697a125a328c10b.replaceName(arg1_m8697a125a328c10b);
            }
         }

         return arg0_mcee507869234044d.accept(arg1_m8697a125a328c10b);
      });
      if (local2_1_mcee507869234044d.isPresent()) {
         return local2_1_mcee507869234044d;
      }

      for (Component local4_4_mcee507869234044d : this.getSiblings()) {
         Optional<T> local5_5_mcee507869234044d = local4_4_mcee507869234044d.visit(arg0_mcee507869234044d);
         if (local5_5_mcee507869234044d.isPresent()) {
            return local5_5_mcee507869234044d;
         }
      }

      return Optional.empty();
   }

   static Component translationArg(Message arg0_mace4d02b1be2a0f9) {
      return arg0_mace4d02b1be2a0f9 instanceof Component local1_1_mace4d02b1be2a0f9 ? local1_1_mace4d02b1be2a0f9 : literal(arg0_mace4d02b1be2a0f9.getString());
   }

   static MutableComponent translatableEscape(String arg0_mce9529324f8d8d91, Object... arg1_mce9529324f8d8d91) {
      for (int local2_1_mce9529324f8d8d91 = 0; local2_1_mce9529324f8d8d91 < arg1_mce9529324f8d8d91.length; local2_1_mce9529324f8d8d91++) {
         Object local3_2_mce9529324f8d8d91 = arg1_mce9529324f8d8d91[local2_1_mce9529324f8d8d91];
         if (!TranslatableContents.isAllowedPrimitiveArgument(local3_2_mce9529324f8d8d91) && !(local3_2_mce9529324f8d8d91 instanceof Component)) {
            arg1_mce9529324f8d8d91[local2_1_mce9529324f8d8d91] = String.valueOf(local3_2_mce9529324f8d8d91);
         }
      }

      return translatable(arg0_mce9529324f8d8d91, arg1_mce9529324f8d8d91);
   }

   Style getStyle();

   List<Component> getSiblings();

   static MutableComponent score(SelectorPattern arg0_md6014168beecbb85, String arg1_md6014168beecbb85) {
      return MutableComponent.create(new ScoreContents(Either.left(arg0_md6014168beecbb85), arg1_md6014168beecbb85));
   }

   default List<Component> toFlatList() {
      return this.toFlatList(Style.EMPTY);
   }

   static Component translationArg(ChunkPos arg0_m02d878bb4789d1d4) {
      return literal(arg0_m02d878bb4789d1d4.toString());
   }

   default MutableComponent copy() {
      return new MutableComponent(this.getContents(), new ArrayList<>(this.getSiblings()), this.getStyle());
   }

   default List<Component> toFlatList(Style arg0_ma3517e7a9059bc9a) {
      List<Component> local2_1_ma3517e7a9059bc9a = Lists.newArrayList();
      this.visit((arg1_m150d85a26000d39c, arg2_m150d85a26000d39c) -> {
         if (!arg2_m150d85a26000d39c.isEmpty()) {
            local2_1_ma3517e7a9059bc9a.add(literal(arg2_m150d85a26000d39c).withStyle(arg1_m150d85a26000d39c));
         }

         return Optional.empty();
      }, arg0_ma3517e7a9059bc9a);
      return local2_1_ma3517e7a9059bc9a;
   }

   static Component translationArg(ResourceLocation arg0_mdd179238d3a8697a) {
      return literal(arg0_mdd179238d3a8697a.toString());
   }

   default String getString(int arg0_m958c2a63da1bfb77) {
      StringBuilder local2_1_m958c2a63da1bfb77 = new StringBuilder();
      this.visit(
         arg2_m05b1bf98aa7a49c9 -> {
            int local3_1_m05b1bf98aa7a49c9 = arg0_m958c2a63da1bfb77 - local2_1_m958c2a63da1bfb77.length();
            if (local3_1_m05b1bf98aa7a49c9 <= 0) {
               return STOP_ITERATION;
            }

            local2_1_m958c2a63da1bfb77.append(
               arg2_m05b1bf98aa7a49c9.length() <= local3_1_m05b1bf98aa7a49c9
                  ? arg2_m05b1bf98aa7a49c9
                  : arg2_m05b1bf98aa7a49c9.substring(0, local3_1_m05b1bf98aa7a49c9)
            );
            return Optional.empty();
         }
      );
      return local2_1_m958c2a63da1bfb77.toString();
   }

   static MutableComponent literal(String arg0_m546d3abb9f570cdd) {
      return MutableComponent.create(PlainTextContents.create(arg0_m546d3abb9f570cdd));
   }

   static MutableComponent score(String arg0_mb9626205e2180fac, String arg1_mb9626205e2180fac) {
      return MutableComponent.create(new ScoreContents(Either.right(arg0_mb9626205e2180fac), arg1_mb9626205e2180fac));
   }

   default boolean contains(Component arg0_m4c2bdd318e295740) {
      if (this.equals(arg0_m4c2bdd318e295740)) {
         return true;
      }

      List<Component> local2_2_m4c2bdd318e295740 = this.toFlatList();
      List<Component> local3_3_m4c2bdd318e295740 = arg0_m4c2bdd318e295740.toFlatList(this.getStyle());
      return Collections.indexOfSubList(local2_2_m4c2bdd318e295740, local3_3_m4c2bdd318e295740) != -1;
   }

   FormattedCharSequence getVisualOrderText();

   class Serializer {
      private static final Gson GSON = new GsonBuilder().disableHtmlEscaping().create();

      static MutableComponent deserialize(JsonElement var0, HolderLookup.Provider var1) {
         return (MutableComponent)ComponentSerialization.CODEC
            .parse(var1.createSerializationContext(JsonOps.INSTANCE), var0)
            .getOrThrow(JsonParseException::new);
      }

      @Nullable
      public static MutableComponent fromJson(@Nullable JsonElement var0, HolderLookup.Provider var1) {
         return var0 == null ? null : deserialize(var0, var1);
      }

      static JsonElement serialize(Component var0, HolderLookup.Provider var1) {
         return ComponentSerialization.CODEC.encodeStart(var1.createSerializationContext(JsonOps.INSTANCE), var0).getOrThrow(JsonParseException::new);
      }

      public static String toJson(Component var0, HolderLookup.Provider var1) {
         return GSON.toJson(serialize(var0, var1));
      }

      @Nullable
      public static MutableComponent fromJson(String var0, HolderLookup.Provider var1) {
         JsonElement var2 = JsonParser.parseString(var0);
         return var2 == null ? null : deserialize(var2, var1);
      }

      @Nullable
      public static MutableComponent fromJsonLenient(String var0, HolderLookup.Provider var1) {
         JsonReader var2 = new JsonReader(new StringReader(var0));
         var2.setLenient(true);
         JsonElement var3 = JsonParser.parseReader(var2);
         return var3 == null ? null : deserialize(var3, var1);
      }

      private Serializer() {
      }
   }

   class SerializerAdapter implements JsonDeserializer<MutableComponent>, JsonSerializer<Component> {
      private final HolderLookup.Provider registries;

      public MutableComponent deserialize(JsonElement var1, Type var2, JsonDeserializationContext var3) throws JsonParseException {
         return Component.Serializer.deserialize(var1, this.registries);
      }

      public SerializerAdapter(HolderLookup.Provider var1) {
         this.registries = var1;
      }

      public JsonElement serialize(Component var1, Type var2, JsonSerializationContext var3) {
         return Component.Serializer.serialize(var1, this.registries);
      }
   }
}
