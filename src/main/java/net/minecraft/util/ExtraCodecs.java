package net.minecraft.util;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableMap.Builder;
import com.google.common.primitives.UnsignedBytes;
import com.google.gson.JsonElement;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.mojang.authlib.properties.PropertyMap;
import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Decoder;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JavaOps;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.Lifecycle;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.MapLike;
import com.mojang.serialization.RecordBuilder;
import com.mojang.serialization.Codec.ResultFunction;
import com.mojang.serialization.DataResult.Error;
import com.mojang.serialization.codecs.BaseMapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.floats.FloatArrayList;
import it.unimi.dsi.fastutil.floats.FloatList;
import it.unimi.dsi.fastutil.objects.Object2BooleanMap;
import it.unimi.dsi.fastutil.objects.Object2BooleanOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAccessor;
import java.util.Arrays;
import java.util.Base64;
import java.util.BitSet;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalLong;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.function.ToIntFunction;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;
import java.util.stream.Stream;
import net.minecraft.Util;
import net.minecraft.core.HolderSet;
import net.minecraft.core.UUIDUtil;
import net.minecraft.resources.ResourceLocation;
import org.apache.commons.lang3.StringEscapeUtils;
import org.apache.commons.lang3.mutable.MutableObject;
import org.joml.AxisAngle4f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector4f;

public class ExtraCodecs {
   public static final Codec<JsonElement> JSON = converter(JsonOps.INSTANCE);
   public static final Codec<Object> JAVA = converter(JavaOps.INSTANCE);
   public static final Codec<Vector3f> VECTOR3F = Codec.FLOAT
      .listOf()
      .comapFlatMap(
         arg0_meb3fe0f46a70905e -> Util.fixedSize((List<Float>)arg0_meb3fe0f46a70905e, 3)
            .map(arg0_m8651fbbf3b1756c8 -> new Vector3f(arg0_m8651fbbf3b1756c8.get(0), arg0_m8651fbbf3b1756c8.get(1), arg0_m8651fbbf3b1756c8.get(2))),
         arg0_mea4ae2f59560d379 -> List.of(arg0_mea4ae2f59560d379.x(), arg0_mea4ae2f59560d379.y(), arg0_mea4ae2f59560d379.z())
      );
   public static final Codec<Vector4f> VECTOR4F = Codec.FLOAT
      .listOf()
      .comapFlatMap(
         arg0_m9eb8ba54851da228 -> Util.fixedSize((List<Float>)arg0_m9eb8ba54851da228, 4)
            .map(
               arg0_mc48d1a79511e8144 -> new Vector4f(
                  arg0_mc48d1a79511e8144.get(0), arg0_mc48d1a79511e8144.get(1), arg0_mc48d1a79511e8144.get(2), arg0_mc48d1a79511e8144.get(3)
               )
            ),
         arg0_m6224b149991537fc -> List.of(arg0_m6224b149991537fc.x(), arg0_m6224b149991537fc.y(), arg0_m6224b149991537fc.z(), arg0_m6224b149991537fc.w())
      );
   public static final Codec<Quaternionf> QUATERNIONF_COMPONENTS = Codec.FLOAT
      .listOf()
      .comapFlatMap(
         arg0_m95f8d5c789a78e2d -> Util.fixedSize((List<Float>)arg0_m95f8d5c789a78e2d, 4)
            .map(
               arg0_m31d3a243876111c9 -> new Quaternionf(
                     arg0_m31d3a243876111c9.get(0), arg0_m31d3a243876111c9.get(1), arg0_m31d3a243876111c9.get(2), arg0_m31d3a243876111c9.get(3)
                  )
                  .normalize()
            ),
         arg0_me27f69bf3d68a614 -> List.of(arg0_me27f69bf3d68a614.x, arg0_me27f69bf3d68a614.y, arg0_me27f69bf3d68a614.z, arg0_me27f69bf3d68a614.w)
      );
   public static final Codec<AxisAngle4f> AXISANGLE4F = RecordCodecBuilder.create(
      arg0_m364c0cb89efdcb44 -> arg0_m364c0cb89efdcb44.group(
            Codec.FLOAT.fieldOf("angle").forGetter(arg0_m9ecf2508c86674e3 -> arg0_m9ecf2508c86674e3.angle),
            VECTOR3F.fieldOf("axis")
               .forGetter(arg0_m282a89e1b558cec0 -> new Vector3f(arg0_m282a89e1b558cec0.x, arg0_m282a89e1b558cec0.y, arg0_m282a89e1b558cec0.z))
         )
         .apply(arg0_m364c0cb89efdcb44, AxisAngle4f::new)
   );
   public static final Codec<Quaternionf> QUATERNIONF = Codec.withAlternative(QUATERNIONF_COMPONENTS, AXISANGLE4F.xmap(Quaternionf::new, AxisAngle4f::new));
   public static final Codec<Matrix4f> MATRIX4F = Codec.FLOAT
      .listOf()
      .comapFlatMap(
         arg0_m7c4fb0330ed2d1aa -> Util.fixedSize((List<Float>)arg0_m7c4fb0330ed2d1aa, 16)
            .map(
               arg0_m8ae98732313d5c9d -> {
                  Matrix4f local1_1_m8ae98732313d5c9d = new Matrix4f();

                  for (int local2_2_m8ae98732313d5c9d = 0; local2_2_m8ae98732313d5c9d < arg0_m8ae98732313d5c9d.size(); local2_2_m8ae98732313d5c9d++) {
                     local1_1_m8ae98732313d5c9d.setRowColumn(
                        local2_2_m8ae98732313d5c9d >> 2, local2_2_m8ae98732313d5c9d & 3, arg0_m8ae98732313d5c9d.get(local2_2_m8ae98732313d5c9d)
                     );
                  }

                  return local1_1_m8ae98732313d5c9d.determineProperties();
               }
            ),
         arg0_m96ea487e555ce877 -> {
            FloatList local1_1_m96ea487e555ce877 = new FloatArrayList(16);

            for (int local2_2_m96ea487e555ce877 = 0; local2_2_m96ea487e555ce877 < 16; local2_2_m96ea487e555ce877++) {
               local1_1_m96ea487e555ce877.add(arg0_m96ea487e555ce877.getRowColumn(local2_2_m96ea487e555ce877 >> 2, local2_2_m96ea487e555ce877 & 3));
            }

            return local1_1_m96ea487e555ce877;
         }
      );
   public static final Codec<Integer> RGB_COLOR_CODEC = Codec.withAlternative(
      Codec.INT,
      VECTOR3F,
      arg0_m6385521d9ae59162 -> ARGB.colorFromFloat(1.0F, arg0_m6385521d9ae59162.x(), arg0_m6385521d9ae59162.y(), arg0_m6385521d9ae59162.z())
   );
   public static final Codec<Integer> ARGB_COLOR_CODEC = Codec.withAlternative(
      Codec.INT,
      VECTOR4F,
      arg0_m27bd81dac1f29346 -> ARGB.colorFromFloat(
         arg0_m27bd81dac1f29346.w(), arg0_m27bd81dac1f29346.x(), arg0_m27bd81dac1f29346.y(), arg0_m27bd81dac1f29346.z()
      )
   );
   public static final Codec<Integer> UNSIGNED_BYTE = Codec.BYTE
      .flatComapMap(
         UnsignedBytes::toInt,
         arg0_md0394bf50939df8e -> arg0_md0394bf50939df8e > 255
            ? DataResult.error(() -> "Unsigned byte was too large: " + arg0_md0394bf50939df8e + " > 255")
            : DataResult.success(arg0_md0394bf50939df8e.byteValue())
      );
   public static final Codec<Integer> NON_NEGATIVE_INT = intRangeWithMessage(
      0, Integer.MAX_VALUE, arg0_m60601eb3aa61af88 -> "Value must be non-negative: " + arg0_m60601eb3aa61af88
   );
   public static final Codec<Integer> POSITIVE_INT = intRangeWithMessage(
      1, Integer.MAX_VALUE, arg0_m4f265cfda325ddb7 -> "Value must be positive: " + arg0_m4f265cfda325ddb7
   );
   public static final Codec<Float> NON_NEGATIVE_FLOAT = floatRangeMinInclusiveWithMessage(
      0.0F, Float.MAX_VALUE, arg0_mfab4afe411f2c0b7 -> "Value must be non-negative: " + arg0_mfab4afe411f2c0b7
   );
   public static final Codec<Float> POSITIVE_FLOAT = floatRangeMinExclusiveWithMessage(
      0.0F, Float.MAX_VALUE, arg0_m9649e39dfb23e5bd -> "Value must be positive: " + arg0_m9649e39dfb23e5bd
   );
   public static final Codec<Pattern> PATTERN = Codec.STRING.comapFlatMap(arg0_m9df5d7447fcc5e8c -> {
      try {
         return DataResult.success(Pattern.compile(arg0_m9df5d7447fcc5e8c));
      } catch (PatternSyntaxException local1_3_m9df5d7447fcc5e8c) {
         return DataResult.error(() -> "Invalid regex pattern '" + arg0_m9df5d7447fcc5e8c + "': " + local1_3_m9df5d7447fcc5e8c.getMessage());
      }
   }, Pattern::pattern);
   public static final Codec<Instant> INSTANT_ISO8601 = temporalCodec(DateTimeFormatter.ISO_INSTANT).xmap(Instant::from, Function.identity());
   public static final Codec<byte[]> BASE64_STRING = Codec.STRING.comapFlatMap(arg0_m053a33b4cf737fc7 -> {
      try {
         return DataResult.success(Base64.getDecoder().decode(arg0_m053a33b4cf737fc7));
      } catch (IllegalArgumentException local1_3_m053a33b4cf737fc7) {
         return DataResult.error(() -> "Malformed base64 string");
      }
   }, arg0_mc1adffe19acc731a -> Base64.getEncoder().encodeToString(arg0_mc1adffe19acc731a));
   public static final Codec<String> ESCAPED_STRING = Codec.STRING
      .comapFlatMap(arg0_m74150bbbfe43c1b4 -> DataResult.success(StringEscapeUtils.unescapeJava(arg0_m74150bbbfe43c1b4)), StringEscapeUtils::escapeJava);
   public static final Codec<ExtraCodecs.TagOrElementLocation> TAG_OR_ELEMENT_ID = Codec.STRING
      .comapFlatMap(
         arg0_m633333a9d9db06d0 -> arg0_m633333a9d9db06d0.startsWith("#")
            ? ResourceLocation.read(arg0_m633333a9d9db06d0.substring(1))
               .map(arg0_m338fc95e095becdb -> new ExtraCodecs.TagOrElementLocation(arg0_m338fc95e095becdb, true))
            : ResourceLocation.read(arg0_m633333a9d9db06d0).map(arg0_mac89eb6cd4b5cb93 -> new ExtraCodecs.TagOrElementLocation(arg0_mac89eb6cd4b5cb93, false)),
         ExtraCodecs.TagOrElementLocation::decoratedId
      );
   public static final Function<Optional<Long>, OptionalLong> toOptionalLong = arg0_m0a13db8007266274 -> arg0_m0a13db8007266274.map(OptionalLong::of)
      .orElseGet(OptionalLong::empty);
   public static final Function<OptionalLong, Optional<Long>> fromOptionalLong = arg0_me3b3f975d7ae82d4 -> arg0_me3b3f975d7ae82d4.isPresent()
      ? Optional.of(arg0_me3b3f975d7ae82d4.getAsLong())
      : Optional.empty();
   public static final Codec<BitSet> BIT_SET = Codec.LONG_STREAM
      .xmap(
         arg0_m43c39532952796ae -> BitSet.valueOf(arg0_m43c39532952796ae.toArray()),
         arg0_m8cebad059efefa77 -> Arrays.stream(arg0_m8cebad059efefa77.toLongArray())
      );
   private static final Codec<Property> PROPERTY = RecordCodecBuilder.create(
      arg0_mc4b91e57f5e429f7 -> arg0_mc4b91e57f5e429f7.group(
            Codec.STRING.fieldOf("name").forGetter(Property::name),
            Codec.STRING.fieldOf("value").forGetter(Property::value),
            Codec.STRING.lenientOptionalFieldOf("signature").forGetter(arg0_m2346aa9f30aa4cf7 -> Optional.ofNullable(arg0_m2346aa9f30aa4cf7.signature()))
         )
         .apply(
            arg0_mc4b91e57f5e429f7,
            (arg0_m4bf8e396c94acab6, arg1_m4bf8e396c94acab6, arg2_m4bf8e396c94acab6) -> new Property(
               arg0_m4bf8e396c94acab6, arg1_m4bf8e396c94acab6, arg2_m4bf8e396c94acab6.orElse(null)
            )
         )
   );
   public static final Codec<PropertyMap> PROPERTY_MAP = Codec.either(Codec.unboundedMap(Codec.STRING, Codec.STRING.listOf()), PROPERTY.listOf())
      .xmap(arg0_m573c35293deb72c8 -> {
         PropertyMap local1_1_m573c35293deb72c8 = new PropertyMap();
         arg0_m573c35293deb72c8.ifLeft(arg1_m2714e2f83c63b8ab -> arg1_m2714e2f83c63b8ab.forEach((arg1_m10e0ff0904048204, arg2_m10e0ff0904048204) -> {
            for (String local4_2_m10e0ff0904048204 : arg2_m10e0ff0904048204) {
               local1_1_m573c35293deb72c8.put(arg1_m10e0ff0904048204, new Property(arg1_m10e0ff0904048204, local4_2_m10e0ff0904048204));
            }
         })).ifRight(arg1_m28f451f2d28c76f3 -> {
            for (Property local3_2_m28f451f2d28c76f3 : arg1_m28f451f2d28c76f3) {
               local1_1_m573c35293deb72c8.put(local3_2_m28f451f2d28c76f3.name(), local3_2_m28f451f2d28c76f3);
            }
         });
         return local1_1_m573c35293deb72c8;
      }, arg0_m9b8427462a3e78dd -> Either.right(arg0_m9b8427462a3e78dd.values().stream().toList()));
   public static final Codec<String> PLAYER_NAME = Codec.string(0, 16)
      .validate(
         arg0_m786533b542f48dcc -> StringUtil.isValidPlayerName(arg0_m786533b542f48dcc)
            ? DataResult.success(arg0_m786533b542f48dcc)
            : DataResult.error(() -> "Player name contained disallowed characters: '" + arg0_m786533b542f48dcc + "'")
      );
   private static final MapCodec<GameProfile> GAME_PROFILE_WITHOUT_PROPERTIES = RecordCodecBuilder.mapCodec(
      arg0_me5ba386bb8fe1285 -> arg0_me5ba386bb8fe1285.group(
            UUIDUtil.AUTHLIB_CODEC.fieldOf("id").forGetter(GameProfile::getId), PLAYER_NAME.fieldOf("name").forGetter(GameProfile::getName)
         )
         .apply(arg0_me5ba386bb8fe1285, GameProfile::new)
   );
   public static final Codec<GameProfile> GAME_PROFILE = RecordCodecBuilder.create(
      arg0_meef88221507c0355 -> arg0_meef88221507c0355.group(
            GAME_PROFILE_WITHOUT_PROPERTIES.forGetter(Function.identity()),
            PROPERTY_MAP.lenientOptionalFieldOf("properties", new PropertyMap()).forGetter(GameProfile::getProperties)
         )
         .apply(
            arg0_meef88221507c0355,
            (arg0_md5b184bd156a617f, arg1_md5b184bd156a617f) -> {
               arg1_md5b184bd156a617f.forEach(
                  (arg1_mdfca5a16a4bc456f, arg2_mdfca5a16a4bc456f) -> arg0_md5b184bd156a617f.getProperties()
                     .put(arg1_mdfca5a16a4bc456f, arg2_mdfca5a16a4bc456f)
               );
               return arg0_md5b184bd156a617f;
            }
         )
   );
   public static final Codec<String> NON_EMPTY_STRING = Codec.STRING
      .validate(
         arg0_m35ba5fed2fb4d65a -> arg0_m35ba5fed2fb4d65a.isEmpty()
            ? DataResult.error(() -> "Expected non-empty string")
            : DataResult.success(arg0_m35ba5fed2fb4d65a)
      );
   public static final Codec<Integer> CODEPOINT = Codec.STRING
      .comapFlatMap(
         arg0_med1a716d4803be8f -> {
            int[] local1_1_med1a716d4803be8f = arg0_med1a716d4803be8f.codePoints().toArray();
            return local1_1_med1a716d4803be8f.length != 1
               ? DataResult.error(() -> "Expected one codepoint, got: " + arg0_med1a716d4803be8f)
               : DataResult.success(local1_1_med1a716d4803be8f[0]);
         },
         Character::toString
      );
   public static final Codec<String> RESOURCE_PATH_CODEC = Codec.STRING
      .validate(
         arg0_m6e6beca0733b07db -> !ResourceLocation.isValidPath(arg0_m6e6beca0733b07db)
            ? DataResult.error(() -> "Invalid string to use as a resource path element: " + arg0_m6e6beca0733b07db)
            : DataResult.success(arg0_m6e6beca0733b07db)
      );

   public static <E> Codec<E> orCompressed(final Codec<E> arg0_m6715627bcb9f36a4, final Codec<E> arg1_m6715627bcb9f36a4) {
      return new Codec<E>() {
         @Override
         public <T> DataResult<T> encode(E var1, DynamicOps<T> var2, T var3) {
            return var2.compressMaps() ? arg1_m6715627bcb9f36a4.encode((E)var1, var2, (T)var3) : arg0_m6715627bcb9f36a4.encode((E)var1, var2, (T)var3);
         }

         @Override
         public String toString() {
            return arg0_m6715627bcb9f36a4 + " orCompressed " + arg1_m6715627bcb9f36a4;
         }

         @Override
         public <T> DataResult<Pair<E, T>> decode(DynamicOps<T> var1, T var2) {
            return var1.compressMaps() ? arg1_m6715627bcb9f36a4.decode(var1, (T)var2) : arg0_m6715627bcb9f36a4.decode(var1, (T)var2);
         }
      };
   }

   public static <A> ResultFunction<A> orElsePartial(final A arg0_m0e82db89aa751b1a) {
      return new ResultFunction<A>() {
         @Override
         public String toString() {
            return "OrElsePartial[" + arg0_m0e82db89aa751b1a + "]";
         }

         @Override
         public <T> DataResult<Pair<A, T>> apply(DynamicOps<T> var1, T var2, DataResult<Pair<A, T>> var3) {
            MutableObject var4 = new MutableObject();
            java.util.Optional<com.mojang.datafixers.util.Pair<A,T>> var5 = var3.resultOrPartial(var4::setValue);
            return var5.isPresent()
               ? var3
               : DataResult.error(() -> "(" + (String)var4.getValue() + " -> using default)", Pair.of(arg0_m0e82db89aa751b1a, (T)var2));
         }

         @Override
         public <T> DataResult<T> coApply(DynamicOps<T> var1, A var2, DataResult<T> var3) {
            return var3;
         }
      };
   }

   public static <K, V> ExtraCodecs.StrictUnboundedMapCodec<K, V> strictUnboundedMap(Codec<K> arg0_m29e6ac4b954e5f13, Codec<V> arg1_m29e6ac4b954e5f13) {
      return new ExtraCodecs.StrictUnboundedMapCodec<>(arg0_m29e6ac4b954e5f13, arg1_m29e6ac4b954e5f13);
   }

   public static <E> MapCodec<E> orCompressed(final MapCodec<E> arg0_m1c6a315b7518a8a2, final MapCodec<E> arg1_m1c6a315b7518a8a2) {
      return new MapCodec<E>() {
         @Override
         public String toString() {
            return arg0_m1c6a315b7518a8a2 + " orCompressed " + arg1_m1c6a315b7518a8a2;
         }

         @Override
         public <T> Stream<T> keys(DynamicOps<T> var1) {
            return arg1_m1c6a315b7518a8a2.keys(var1);
         }

         @Override
         public <T> DataResult<E> decode(DynamicOps<T> var1, MapLike<T> var2) {
            return var1.compressMaps() ? arg1_m1c6a315b7518a8a2.decode(var1, var2) : arg0_m1c6a315b7518a8a2.decode(var1, var2);
         }

         @Override
         public <T> RecordBuilder<T> encode(E var1, DynamicOps<T> var2, RecordBuilder<T> var3) {
            return var2.compressMaps() ? arg1_m1c6a315b7518a8a2.encode((E)var1, var2, var3) : arg0_m1c6a315b7518a8a2.encode((E)var1, var2, var3);
         }
      };
   }

   public static <E> MapCodec<E> retrieveContext(final Function<DynamicOps<?>, DataResult<E>> arg0_m09a04ff79865deda) {
      class ContextRetrievalCodec extends MapCodec<E> {
         @Override
         public <T> DataResult<E> decode(DynamicOps<T> var1, MapLike<T> var2) {
            return arg0_m09a04ff79865deda.apply(var1);
         }

         @Override
         public <T> Stream<T> keys(DynamicOps<T> var1) {
            return Stream.empty();
         }

         @Override
         public <T> RecordBuilder<T> encode(E var1, DynamicOps<T> var2, RecordBuilder<T> var3) {
            return var3;
         }

         @Override
         public String toString() {
            return "ContextRetrievalCodec[" + arg0_m09a04ff79865deda + "]";
         }
      }

      return new ContextRetrievalCodec();
   }

   public static <T> Codec<HolderSet<T>> nonEmptyHolderSet(Codec<HolderSet<T>> arg0_m052acc9e3c3338cf) {
      return arg0_m052acc9e3c3338cf.validate(
         arg0_ma311f44de3ba54a5 -> arg0_ma311f44de3ba54a5.unwrap().right().filter(List::isEmpty).isPresent()
            ? DataResult.error(() -> "List must have contents")
            : DataResult.success(arg0_ma311f44de3ba54a5)
      );
   }

   public static <E> Codec<E> idResolverCodec(ToIntFunction<E> arg0_mc8bfaaa979b7c178, IntFunction<E> arg1_mc8bfaaa979b7c178, int arg2_mc8bfaaa979b7c178) {
      return Codec.INT
         .flatXmap(
            arg1_m8f72381eb403af79 -> Optional.ofNullable(arg1_mc8bfaaa979b7c178.apply(arg1_m8f72381eb403af79))
               .map(DataResult::success)
               .orElseGet(() -> DataResult.error(() -> "Unknown element id: " + arg1_m8f72381eb403af79)),
            arg2_m5afe17b22c0915cf -> {
               int local3_1_m5afe17b22c0915cf = arg0_mc8bfaaa979b7c178.applyAsInt((E)arg2_m5afe17b22c0915cf);
               return local3_1_m5afe17b22c0915cf == arg2_mc8bfaaa979b7c178
                  ? DataResult.error(() -> "Element with unknown id: " + arg2_m5afe17b22c0915cf)
                  : DataResult.success(local3_1_m5afe17b22c0915cf);
            }
         );
   }

   public static Codec<Integer> intRange(int arg0_m594c412c730d8226, int arg1_m594c412c730d8226) {
      return intRangeWithMessage(
         arg0_m594c412c730d8226,
         arg1_m594c412c730d8226,
         arg2_m5771c42254c428b9 -> "Value must be within range [" + arg0_m594c412c730d8226 + ";" + arg1_m594c412c730d8226 + "]: " + arg2_m5771c42254c428b9
      );
   }

   public static <T> Codec<List<T>> nonEmptyList(Codec<List<T>> arg0_mfed78874a43102ed) {
      return arg0_mfed78874a43102ed.validate(
         arg0_ma965b49eb54561eb -> arg0_ma965b49eb54561eb.isEmpty()
            ? DataResult.error(() -> "List must have contents")
            : DataResult.success(arg0_ma965b49eb54561eb)
      );
   }

   public static <T> Codec<Object2BooleanMap<T>> object2BooleanMap(Codec<T> arg0_mf8c808259945f9e0) {
      return Codec.unboundedMap(arg0_mf8c808259945f9e0, Codec.BOOL).xmap(Object2BooleanOpenHashMap::new, Object2ObjectOpenHashMap::new);
   }

   public static <I, E> Codec<E> idResolverCodec(Codec<I> arg0_mb7190daa562f10b5, Function<I, E> arg1_mb7190daa562f10b5, Function<E, I> arg2_mb7190daa562f10b5) {
      return arg0_mb7190daa562f10b5.flatXmap(
         arg1_m687cc13d70960879 -> {
            E local2_1_m687cc13d70960879 = arg1_mb7190daa562f10b5.apply((I)arg1_m687cc13d70960879);
            return local2_1_m687cc13d70960879 == null
               ? DataResult.error(() -> "Unknown element id: " + arg1_m687cc13d70960879)
               : DataResult.success(local2_1_m687cc13d70960879);
         },
         arg1_m1ff9d018ba34e4a5 -> {
            I local2_1_m1ff9d018ba34e4a5 = arg2_mb7190daa562f10b5.apply((E)arg1_m1ff9d018ba34e4a5);
            return local2_1_m1ff9d018ba34e4a5 == null
               ? DataResult.error(() -> "Element with unknown id: " + arg1_m1ff9d018ba34e4a5)
               : DataResult.success(local2_1_m1ff9d018ba34e4a5);
         }
      );
   }

   public static <E> Codec<List<E>> compactListCodec(Codec<E> arg0_m70763216494f9a71, Codec<List<E>> arg1_m70763216494f9a71) {
      return Codec.either(arg1_m70763216494f9a71, arg0_m70763216494f9a71)
         .xmap(
            arg0_m3804b1989e27cbbf -> arg0_m3804b1989e27cbbf.map(arg0_m509a85fee711cb9f -> arg0_m509a85fee711cb9f, List::of),
            arg0_m9f919a857172394d -> arg0_m9f919a857172394d.size() == 1
               ? Either.right(arg0_m9f919a857172394d.getFirst())
               : Either.left((List<E>)arg0_m9f919a857172394d)
         );
   }

   public static <K, V> Codec<Map<K, V>> sizeLimitedMap(Codec<Map<K, V>> arg0_m7ab5841ef59c88de, int arg1_m7ab5841ef59c88de) {
      return arg0_m7ab5841ef59c88de.validate(
         arg1_m39e8d68bb95fbabc -> arg1_m39e8d68bb95fbabc.size() > arg1_m7ab5841ef59c88de
            ? DataResult.error(() -> "Map is too long: " + arg1_m39e8d68bb95fbabc.size() + ", expected range [0-" + arg1_m7ab5841ef59c88de + "]")
            : DataResult.success(arg1_m39e8d68bb95fbabc)
      );
   }

   public static <E> Codec<E> overrideLifecycle(Codec<E> arg0_md36fc4658b3d7239, Function<E, Lifecycle> arg1_md36fc4658b3d7239) {
      return overrideLifecycle(arg0_md36fc4658b3d7239, arg1_md36fc4658b3d7239, arg1_md36fc4658b3d7239);
   }

   @Deprecated
   public static <K, V> MapCodec<V> dispatchOptionalValue(
      final String arg0_m2adfb9d19882feca,
      final String arg1_m2adfb9d19882feca,
      final Codec<K> arg2_m2adfb9d19882feca,
      final Function<? super V, ? extends K> arg3_m2adfb9d19882feca,
      final Function<? super K, ? extends Codec<? extends V>> arg4_m2adfb9d19882feca
   ) {
      return new MapCodec<V>() {
         @Override
         public <T> RecordBuilder<T> encode(V var1, DynamicOps<T> var2, RecordBuilder<T> var3) {
            Object var4 = arg3_m2adfb9d19882feca.apply((V)var1);
            var3.add(arg0_m2adfb9d19882feca, arg2_m2adfb9d19882feca.encodeStart(var2, (K)var4));
            com.mojang.serialization.DataResult<T> var5 = this.encode(arg4_m2adfb9d19882feca.apply((K)var4), (V)var1, var2);
            if (var5.result().isEmpty() || !Objects.equals(var5.result().get(), var2.emptyMap())) {
               var3.add(arg1_m2adfb9d19882feca, var5);
            }

            return var3;
         }

         private <T, V2 extends V> DataResult<T> encode(Codec<V2> var1, V var2, DynamicOps<T> var3) {
            return var1.encodeStart(var3, (V2)var2);
         }

         @Override
         public <T> Stream<T> keys(DynamicOps<T> var1) {
            return Stream.of((T[])(new Object[]{var1.createString(arg0_m2adfb9d19882feca), var1.createString(arg1_m2adfb9d19882feca)}));
         }

         @Override
         public <T> DataResult<V> decode(DynamicOps<T> var1, MapLike<T> var2) {
            T var3 = var2.get(arg0_m2adfb9d19882feca);
            return var3 == null
               ? DataResult.error(() -> "Missing \"" + arg0_m2adfb9d19882feca + "\" in: " + var2)
               : arg2_m2adfb9d19882feca.decode(var1, var3).flatMap(var4 -> {
                  T var5 = Objects.requireNonNullElseGet(var2.get(arg1_m2adfb9d19882feca), var1::emptyMap);
                  return arg4_m2adfb9d19882feca.apply(var4.getFirst()).decode(var1, var5).map(Pair::getFirst);
               });
         }
      };
   }

   private static Codec<Float> floatRangeMinExclusiveWithMessage(
      float arg0_mc4894781bb663895, float arg1_mc4894781bb663895, Function<Float, String> arg2_mc4894781bb663895
   ) {
      return Codec.FLOAT
         .validate(
            arg3_m8b1c0334c4eaf47e -> arg3_m8b1c0334c4eaf47e.compareTo(arg0_mc4894781bb663895) > 0
                  && arg3_m8b1c0334c4eaf47e.compareTo(arg1_mc4894781bb663895) <= 0
               ? DataResult.success(arg3_m8b1c0334c4eaf47e)
               : DataResult.error(() -> arg2_mc4894781bb663895.apply(arg3_m8b1c0334c4eaf47e))
         );
   }

   public static <A> Codec<Optional<A>> optionalEmptyMap(final Codec<A> arg0_m36a6154850763f7f) {
      return new Codec<Optional<A>>() {
         public <T> DataResult<T> encode(Optional<A> var1, DynamicOps<T> var2, T var3) {
            return var1.isEmpty() ? DataResult.success((T)var2.emptyMap()) : arg0_m36a6154850763f7f.encode((A)var1.get(), var2, (T)var3);
         }

         @Override
         public <T> DataResult<Pair<Optional<A>, T>> decode(DynamicOps<T> var1, T var2) {
            return isEmptyMap(var1, (T)var2)
               ? DataResult.success(Pair.of(Optional.empty(), (T)var2))
               : arg0_m36a6154850763f7f.decode(var1, var2).map(var0 -> (Pair<Optional<A>, T>)var0.mapFirst(Optional::of));
         }

         private static <T> boolean isEmptyMap(DynamicOps<T> var0, T var1) {
            java.util.Optional<com.mojang.serialization.MapLike<T>> var2 = var0.getMap(var1).result();
            return var2.isPresent() && ((MapLike)var2.get()).entries().findAny().isEmpty();
         }
      };
   }

   private static Codec<Integer> intRangeWithMessage(int arg0_m0ad61e6101f83c37, int arg1_m0ad61e6101f83c37, Function<Integer, String> arg2_m0ad61e6101f83c37) {
      return Codec.INT
         .validate(
            arg3_mab0c19bee6bab622 -> arg3_mab0c19bee6bab622.compareTo(arg0_m0ad61e6101f83c37) >= 0
                  && arg3_mab0c19bee6bab622.compareTo(arg1_m0ad61e6101f83c37) <= 0
               ? DataResult.success(arg3_mab0c19bee6bab622)
               : DataResult.error(() -> arg2_m0ad61e6101f83c37.apply(arg3_mab0c19bee6bab622))
         );
   }

   private static Codec<Float> floatRangeMinInclusiveWithMessage(
      float arg0_ma8b2d39a3db4a958, float arg1_ma8b2d39a3db4a958, Function<Float, String> arg2_ma8b2d39a3db4a958
   ) {
      return Codec.FLOAT
         .validate(
            arg3_m1ab347dd5136ea98 -> arg3_m1ab347dd5136ea98.compareTo(arg0_ma8b2d39a3db4a958) >= 0
                  && arg3_m1ab347dd5136ea98.compareTo(arg1_ma8b2d39a3db4a958) <= 0
               ? DataResult.success(arg3_m1ab347dd5136ea98)
               : DataResult.error(() -> arg2_ma8b2d39a3db4a958.apply(arg3_m1ab347dd5136ea98))
         );
   }

   public static <P, I> Codec<I> intervalCodec(
      Codec<P> arg0_md3356a3954cf8f1b,
      String arg1_md3356a3954cf8f1b,
      String arg2_md3356a3954cf8f1b,
      BiFunction<P, P, DataResult<I>> arg3_md3356a3954cf8f1b,
      Function<I, P> arg4_md3356a3954cf8f1b,
      Function<I, P> arg5_md3356a3954cf8f1b
   ) {
      Codec<I> local6_1_md3356a3954cf8f1b = Codec.list(arg0_md3356a3954cf8f1b)
         .comapFlatMap(
            arg1_m403b534f7ff6b950 -> Util.fixedSize((List<P>)arg1_m403b534f7ff6b950, 2).flatMap(arg1_m3fef6e0ecb84ea4b -> {
               P local2_1_m3fef6e0ecb84ea4b = arg1_m3fef6e0ecb84ea4b.get(0);
               P local3_2_m3fef6e0ecb84ea4b = arg1_m3fef6e0ecb84ea4b.get(1);
               return arg3_md3356a3954cf8f1b.apply(local2_1_m3fef6e0ecb84ea4b, local3_2_m3fef6e0ecb84ea4b);
            }),
            arg2_mcd05eac81bbb4ad9 -> ImmutableList.of(
               arg4_md3356a3954cf8f1b.apply((I)arg2_mcd05eac81bbb4ad9), arg5_md3356a3954cf8f1b.apply((I)arg2_mcd05eac81bbb4ad9)
            )
         );
      Codec<I> local7_2_md3356a3954cf8f1b = RecordCodecBuilder.<Pair<P, P>>create(
            arg3_mf5b481694c4ae7c5 -> arg3_mf5b481694c4ae7c5.group(
                  arg0_md3356a3954cf8f1b.fieldOf(arg1_md3356a3954cf8f1b).forGetter(Pair::getFirst),
                  arg0_md3356a3954cf8f1b.fieldOf(arg2_md3356a3954cf8f1b).forGetter(Pair::getSecond)
               )
               .apply(arg3_mf5b481694c4ae7c5, Pair::of)
         )
         .comapFlatMap(
            arg1_m1fd1934e526f6d53 -> arg3_md3356a3954cf8f1b.apply((P)arg1_m1fd1934e526f6d53.getFirst(), (P)arg1_m1fd1934e526f6d53.getSecond()),
            arg2_m335df14da2421e9a -> Pair.of(arg4_md3356a3954cf8f1b.apply((I)arg2_m335df14da2421e9a), arg5_md3356a3954cf8f1b.apply((I)arg2_m335df14da2421e9a))
         );
      Codec<I> local8_3_md3356a3954cf8f1b = Codec.withAlternative(local6_1_md3356a3954cf8f1b, local7_2_md3356a3954cf8f1b);
      return Codec.either(arg0_md3356a3954cf8f1b, local8_3_md3356a3954cf8f1b)
         .comapFlatMap(
            arg1_md19f423a6f56fea8 -> arg1_md19f423a6f56fea8.map(
               arg1_m6705f8d12135a78d -> arg3_md3356a3954cf8f1b.apply((P)arg1_m6705f8d12135a78d, (P)arg1_m6705f8d12135a78d), DataResult::success
            ),
            arg2_mcabd8b00cb79808c -> {
               P local3_1_mcabd8b00cb79808c = arg4_md3356a3954cf8f1b.apply((I)arg2_mcabd8b00cb79808c);
               P local4_2_mcabd8b00cb79808c = arg5_md3356a3954cf8f1b.apply((I)arg2_mcabd8b00cb79808c);
               return Objects.equals(local3_1_mcabd8b00cb79808c, local4_2_mcabd8b00cb79808c)
                  ? Either.left(local3_1_mcabd8b00cb79808c)
                  : Either.right((I)arg2_mcabd8b00cb79808c);
            }
         );
   }

   public static <E> Codec<List<E>> compactListCodec(Codec<E> arg0_mb8fd90c335e09fe5) {
      return compactListCodec(arg0_mb8fd90c335e09fe5, arg0_mb8fd90c335e09fe5.listOf());
   }

   public static Codec<Float> floatRange(float arg0_m155c62a712607194, float arg1_m155c62a712607194) {
      return floatRangeMinInclusiveWithMessage(
         arg0_m155c62a712607194,
         arg1_m155c62a712607194,
         arg2_m80a4840bfe94a475 -> "Value must be within range [" + arg0_m155c62a712607194 + ";" + arg1_m155c62a712607194 + "]: " + arg2_m80a4840bfe94a475
      );
   }

   public static MapCodec<OptionalLong> asOptionalLong(MapCodec<Optional<Long>> arg0_mbd51d7c16f2d8fa6) {
      return arg0_mbd51d7c16f2d8fa6.xmap(toOptionalLong, fromOptionalLong);
   }

   public static <A> Codec<A> catchDecoderException(final Codec<A> arg0_mf8ddaa83470310f0) {
      return Codec.of(arg0_mf8ddaa83470310f0, new Decoder<A>() {
         @Override
         public <T> DataResult<Pair<A, T>> decode(DynamicOps<T> var1, T var2) {
            try {
               return arg0_mf8ddaa83470310f0.decode(var1, (T)var2);
            } catch (Exception var4) {
               return DataResult.error(() -> "Caught exception decoding " + var2 + ": " + var4.getMessage());
            }
         }
      });
   }

   public static <E, L extends Collection<E>, T> Function<L, DataResult<L>> ensureHomogenous(Function<E, T> arg0_m11bfb3ea5d7f26e5) {
      return arg1_m8c631a262e6e5360 -> {
         Iterator<E> local2_1_m8c631a262e6e5360 = arg1_m8c631a262e6e5360.iterator();
         if (local2_1_m8c631a262e6e5360.hasNext()) {
            T local3_2_m8c631a262e6e5360 = arg0_m11bfb3ea5d7f26e5.apply(local2_1_m8c631a262e6e5360.next());

            while (local2_1_m8c631a262e6e5360.hasNext()) {
               E local4_3_m8c631a262e6e5360 = local2_1_m8c631a262e6e5360.next();
               T local5_4_m8c631a262e6e5360 = arg0_m11bfb3ea5d7f26e5.apply(local4_3_m8c631a262e6e5360);
               if (local5_4_m8c631a262e6e5360 != local3_2_m8c631a262e6e5360) {
                  return DataResult.error(
                     () -> "Mixed type list: element "
                        + local4_3_m8c631a262e6e5360
                        + " had type "
                        + local5_4_m8c631a262e6e5360
                        + ", but list is of type "
                        + local3_2_m8c631a262e6e5360
                  );
               }
            }
         }

         return DataResult.success(arg1_m8c631a262e6e5360, Lifecycle.stable());
      };
   }

   public static <M extends Map<?, ?>> Codec<M> nonEmptyMap(Codec<M> arg0_m741cc37af24463e8) {
      return arg0_m741cc37af24463e8.validate(
         arg0_m84fbf8a9ddc27f18 -> arg0_m84fbf8a9ddc27f18.isEmpty()
            ? DataResult.error(() -> "Map must have contents")
            : DataResult.success(arg0_m84fbf8a9ddc27f18)
      );
   }

   public static <T> Codec<T> converter(DynamicOps<T> arg0_m6052a25db8859089) {
      return Codec.PASSTHROUGH
         .xmap(
            arg1_m39f5e14cb9afb085 -> arg1_m39f5e14cb9afb085.convert(arg0_m6052a25db8859089).getValue(),
            arg1_m5895a4065ffba8cb -> new Dynamic<>(arg0_m6052a25db8859089, (T)arg1_m5895a4065ffba8cb)
         );
   }

   public static <E> Codec<E> overrideLifecycle(
      Codec<E> arg0_m18543a652b802210, final Function<E, Lifecycle> arg1_m18543a652b802210, final Function<E, Lifecycle> arg2_m18543a652b802210
   ) {
      return arg0_m18543a652b802210.mapResult(new ResultFunction<E>() {
         @Override
         public <T> DataResult<T> coApply(DynamicOps<T> var1, E var2, DataResult<T> var3) {
            return var3.setLifecycle(arg2_m18543a652b802210.apply((E)var2));
         }

         @Override
         public <T> DataResult<Pair<E, T>> apply(DynamicOps<T> var1, T var2, DataResult<Pair<E, T>> var3) {
            return var3.result().map(var2x -> var3.setLifecycle(arg1_m18543a652b802210.apply((E)var2x.getFirst()))).orElse(var3);
         }

         @Override
         public String toString() {
            return "WithLifecycle[" + arg1_m18543a652b802210 + " " + arg2_m18543a652b802210 + "]";
         }
      });
   }

   public static Codec<TemporalAccessor> temporalCodec(DateTimeFormatter arg0_m9b93494000374b5b) {
      return Codec.STRING.comapFlatMap(arg1_m72e5157dbe3b68de -> {
         try {
            return DataResult.success(arg0_m9b93494000374b5b.parse(arg1_m72e5157dbe3b68de));
         } catch (Exception local2_3_m72e5157dbe3b68de) {
            return DataResult.error(local2_3_m72e5157dbe3b68de::getMessage);
         }
      }, arg0_m9b93494000374b5b::format);
   }

   public static class LateBoundIdMapper<I, V> {
      private final BiMap<I, V> idToValue = HashBiMap.create();

      public Codec<V> codec(Codec<I> var1) {
         com.google.common.collect.BiMap<V,I> var2 = this.idToValue.inverse();
         return ExtraCodecs.idResolverCodec(var1, this.idToValue::get, var2::get);
      }

      public ExtraCodecs.LateBoundIdMapper<I, V> put(I var1, V var2) {
         Objects.requireNonNull(var2, () -> "Value for " + var1 + " is null");
         this.idToValue.put((I)var1, (V)var2);
         return this;
      }
   }

   public record StrictUnboundedMapCodec<K, V>(Codec<K> keyCodec, Codec<V> elementCodec) implements Codec<Map<K, V>>, BaseMapCodec<K, V> {
      @Override
      public String toString() {
         return "StrictUnboundedMapCodec[" + this.keyCodec + " -> " + this.elementCodec + "]";
      }

      @Override
      public <T> DataResult<Pair<Map<K, V>, T>> decode(DynamicOps<T> var1, T var2) {
         return var1.getMap(var2)
            .setLifecycle(Lifecycle.stable())
            .flatMap(var2x -> this.decode(var1, (MapLike<T>)var2x))
            .map(var1x -> Pair.of((Map<K, V>)var1x, (T)var2));
      }

      @Override
      public <T> DataResult<Map<K, V>> decode(DynamicOps<T> var1, MapLike<T> var2) {
         Builder var3 = ImmutableMap.builder();

         for (com.mojang.datafixers.util.Pair<T,T> var5 : var2.entries().toList()) {
            DataResult var6 = this.keyCodec().parse(var1, var5.getFirst());
            DataResult var7 = this.elementCodec().parse(var1, var5.getSecond());
            DataResult var8 = var6.apply2stable(Pair::of, var7);
            Optional var9 = var8.error();
            if (var9.isPresent()) {
               String var12 = ((Error)var9.get()).message();
               return DataResult.error(() -> var6.result().isPresent() ? "Map entry '" + var6.result().get() + "' : " + var12 : var12);
            }

            if (!var8.result().isPresent()) {
               return DataResult.error(() -> "Empty or invalid map contents are not allowed");
            }

            Pair var10 = (Pair)var8.result().get();
            var3.put(var10.getFirst(), var10.getSecond());
         }

         ImmutableMap var11 = var3.build();
         return DataResult.success(var11);
      }

      public <T> DataResult<T> encode(Map<K, V> var1, DynamicOps<T> var2, T var3) {
         return this.<T>encode(var1, var2, var2.mapBuilder()).build((T)var3);
      }
   }

   public record TagOrElementLocation(ResourceLocation id, boolean tag) {
      @Override
      public String toString() {
         return this.decoratedId();
      }

      private String decoratedId() {
         return this.tag ? "#" + this.id : this.id.toString();
      }
   }
}
