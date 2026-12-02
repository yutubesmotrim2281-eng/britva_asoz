package net.minecraft.network.chat;

import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.MapDecoder;
import com.mojang.serialization.MapEncoder;
import com.mojang.serialization.MapLike;
import com.mojang.serialization.RecordBuilder;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Stream;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.contents.KeybindContents;
import net.minecraft.network.chat.contents.NbtContents;
import net.minecraft.network.chat.contents.PlainTextContents;
import net.minecraft.network.chat.contents.ScoreContents;
import net.minecraft.network.chat.contents.SelectorContents;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.RegistryOps;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.StringRepresentable;

public class ComponentSerialization {
   public static final Codec<Component> CODEC = Codec.recursive("Component", ComponentSerialization::createCodec);
   public static final StreamCodec<RegistryFriendlyByteBuf, Component> STREAM_CODEC = ByteBufCodecs.fromCodecWithRegistries(CODEC);
   public static final StreamCodec<RegistryFriendlyByteBuf, Optional<Component>> OPTIONAL_STREAM_CODEC = STREAM_CODEC.apply(ByteBufCodecs::optional);
   public static final StreamCodec<RegistryFriendlyByteBuf, Component> TRUSTED_STREAM_CODEC = ByteBufCodecs.fromCodecWithRegistriesTrusted(CODEC);
   public static final StreamCodec<RegistryFriendlyByteBuf, Optional<Component>> TRUSTED_OPTIONAL_STREAM_CODEC = TRUSTED_STREAM_CODEC.apply(
      ByteBufCodecs::optional
   );
   public static final StreamCodec<ByteBuf, Component> TRUSTED_CONTEXT_FREE_STREAM_CODEC = ByteBufCodecs.fromCodecTrusted(CODEC);
   public static final Codec<Component> FLAT_CODEC = flatCodec(Integer.MAX_VALUE);

   public static <T extends StringRepresentable, E> MapCodec<E> createLegacyComponentMatcher(
      T[] arg0_m9736a3cf3754dd4e,
      Function<T, MapCodec<? extends E>> arg1_m9736a3cf3754dd4e,
      Function<E, T> arg2_m9736a3cf3754dd4e,
      String arg3_m9736a3cf3754dd4e
   ) {
      MapCodec<E> local4_1_m9736a3cf3754dd4e = new ComponentSerialization.FuzzyCodec<>(
         Stream.<T>of(arg0_m9736a3cf3754dd4e).map(arg1_m9736a3cf3754dd4e).toList(),
         arg2_mae334da6736dd5dc -> arg1_m9736a3cf3754dd4e.apply(arg2_m9736a3cf3754dd4e.apply(arg2_mae334da6736dd5dc))
      );
      Codec<T> local5_2_m9736a3cf3754dd4e = StringRepresentable.fromValues((Supplier<T[]>)(() -> arg0_m9736a3cf3754dd4e));
      MapCodec<E> local6_3_m9736a3cf3754dd4e = local5_2_m9736a3cf3754dd4e.dispatchMap(arg3_m9736a3cf3754dd4e, arg2_m9736a3cf3754dd4e, arg1_m9736a3cf3754dd4e);
      MapCodec<E> local7_4_m9736a3cf3754dd4e = new ComponentSerialization.StrictEither<>(
         arg3_m9736a3cf3754dd4e, local6_3_m9736a3cf3754dd4e, local4_1_m9736a3cf3754dd4e
      );
      return ExtraCodecs.orCompressed(local7_4_m9736a3cf3754dd4e, local6_3_m9736a3cf3754dd4e);
   }

   private static Codec<Component> createCodec(Codec<Component> arg0_m5870e253ce2e586f) {
      ComponentContents.Type<?>[] local1_1_m5870e253ce2e586f = new ComponentContents.Type[]{
         PlainTextContents.TYPE, TranslatableContents.TYPE, KeybindContents.TYPE, ScoreContents.TYPE, SelectorContents.TYPE, NbtContents.TYPE
      };
      MapCodec<ComponentContents> local2_2_m5870e253ce2e586f = createLegacyComponentMatcher(
         local1_1_m5870e253ce2e586f, ComponentContents.Type::codec, ComponentContents::type, "type"
      );
      Codec<Component> local3_3_m5870e253ce2e586f = RecordCodecBuilder.create(
         arg2_m5b9e8a4c9510e57c -> arg2_m5b9e8a4c9510e57c.group(
               local2_2_m5870e253ce2e586f.forGetter(Component::getContents),
               ExtraCodecs.nonEmptyList(arg0_m5870e253ce2e586f.listOf()).optionalFieldOf("extra", List.of()).forGetter(Component::getSiblings),
               Style.Serializer.MAP_CODEC.forGetter(Component::getStyle)
            )
            .apply(arg2_m5b9e8a4c9510e57c, MutableComponent::new)
      );
      return Codec.either(Codec.either(Codec.STRING, ExtraCodecs.nonEmptyList(arg0_m5870e253ce2e586f.listOf())), local3_3_m5870e253ce2e586f)
         .xmap(
            arg0_m741cdceeed4cc311 -> arg0_m741cdceeed4cc311.map(
               arg0_m1967a82350ff54f4 -> arg0_m1967a82350ff54f4.map(Component::literal, ComponentSerialization::createFromList),
               arg0_m9e9d629d8814cd83 -> (Component)arg0_m9e9d629d8814cd83
            ),
            arg0_m717e8559b1df9c90 -> {
               String local1_1_m717e8559b1df9c90 = arg0_m717e8559b1df9c90.tryCollapseToString();
               return local1_1_m717e8559b1df9c90 != null ? Either.left(Either.left(local1_1_m717e8559b1df9c90)) : Either.right(arg0_m717e8559b1df9c90);
            }
         );
   }

   public static Codec<Component> flatCodec(int arg0_m7fca75c72ea7d57d) {
      final Codec<String> local1_1_m7fca75c72ea7d57d = Codec.string(0, arg0_m7fca75c72ea7d57d);
      return new Codec<Component>() {
         @Override
         public <T> DataResult<Pair<Component, T>> decode(DynamicOps<T> var1, T var2) {
            com.mojang.serialization.DynamicOps<com.google.gson.JsonElement> var3 = asJsonOps(var1);
            return local1_1_m7fca75c72ea7d57d.decode(var1, var2).flatMap(var1x -> {
               try {
                  JsonElement var2x = JsonParser.parseString(var1x.getFirst());
                  return ComponentSerialization.CODEC.parse(var3, var2x).map(var1xx -> Pair.of(var1xx, (T)var1x.getSecond()));
               } catch (JsonParseException var3x) {
                  return DataResult.error(var3x::getMessage);
               }
            });
         }

         public <T> DataResult<T> encode(Component var1, DynamicOps<T> var2, T var3) {
            com.mojang.serialization.DynamicOps<com.google.gson.JsonElement> var4 = asJsonOps(var2);
            return ComponentSerialization.CODEC.<JsonElement>encodeStart(var4, var1).flatMap(var2x -> {
               try {
                  return local1_1_m7fca75c72ea7d57d.encodeStart(var2, GsonHelper.toStableString(var2x));
               } catch (IllegalArgumentException var4x) {
                  return DataResult.error(var4x::getMessage);
               }
            });
         }

         private static <T> DynamicOps<JsonElement> asJsonOps(DynamicOps<T> var0) {
            return var0 instanceof RegistryOps var1 ? var1.withParent(JsonOps.INSTANCE) : JsonOps.INSTANCE;
         }
      };
   }

   private static MutableComponent createFromList(List<Component> arg0_m319d84c216143190) {
      MutableComponent local1_1_m319d84c216143190 = arg0_m319d84c216143190.get(0).copy();

      for (int local2_2_m319d84c216143190 = 1; local2_2_m319d84c216143190 < arg0_m319d84c216143190.size(); local2_2_m319d84c216143190++) {
         local1_1_m319d84c216143190.append(arg0_m319d84c216143190.get(local2_2_m319d84c216143190));
      }

      return local1_1_m319d84c216143190;
   }

   static class FuzzyCodec<T> extends MapCodec<T> {
      private final List<MapCodec<? extends T>> codecs;
      private final Function<T, MapEncoder<? extends T>> encoderGetter;

      public FuzzyCodec(List<MapCodec<? extends T>> var1, Function<T, MapEncoder<? extends T>> var2) {
         this.codecs = var1;
         this.encoderGetter = var2;
      }

      @Override
      public <S> DataResult<T> decode(DynamicOps<S> var1, MapLike<S> var2) {
         for (MapDecoder var4 : this.codecs) {
            DataResult var5 = var4.decode(var1, var2);
            if (var5.result().isPresent()) {
               return var5;
            }
         }

         return DataResult.error(() -> "No matching codec found");
      }

      @Override
      public String toString() {
         return "FuzzyCodec[" + this.codecs + "]";
      }

      @Override
      public <S> RecordBuilder<S> encode(T var1, DynamicOps<S> var2, RecordBuilder<S> var3) {
         MapEncoder var4 = this.encoderGetter.apply((T)var1);
         return var4.encode(var1, var2, var3);
      }

      @Override
      public <S> Stream<S> keys(DynamicOps<S> var1) {
         return this.codecs.stream().flatMap(var1x -> var1x.keys(var1)).distinct();
      }
   }

   static class StrictEither<T> extends MapCodec<T> {
      private final String typeFieldName;
      private final MapCodec<T> typed;
      private final MapCodec<T> fuzzy;

      @Override
      public <O> DataResult<T> decode(DynamicOps<O> var1, MapLike<O> var2) {
         return var2.get(this.typeFieldName) != null ? this.typed.decode(var1, var2) : this.fuzzy.decode(var1, var2);
      }

      @Override
      public <O> RecordBuilder<O> encode(T var1, DynamicOps<O> var2, RecordBuilder<O> var3) {
         return this.fuzzy.encode((T)var1, var2, var3);
      }

      public StrictEither(String var1, MapCodec<T> var2, MapCodec<T> var3) {
         this.typeFieldName = var1;
         this.typed = var2;
         this.fuzzy = var3;
      }

      @Override
      public <T1> Stream<T1> keys(DynamicOps<T1> var1) {
         return Stream.concat(this.typed.keys(var1), this.fuzzy.keys(var1)).distinct();
      }
   }
}
