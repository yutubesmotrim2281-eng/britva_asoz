package net.minecraft.network.codec;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.mojang.authlib.properties.PropertyMap;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import io.netty.handler.codec.DecoderException;
import io.netty.handler.codec.EncoderException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.IdMap;
import net.minecraft.core.Registry;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.EndTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.Utf8String;
import net.minecraft.network.VarInt;
import net.minecraft.network.VarLong;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public interface ByteBufCodecs {
   int MAX_INITIAL_COLLECTION_SIZE = 65536;
   StreamCodec<ByteBuf, Boolean> BOOL = new StreamCodec<ByteBuf, Boolean>() {
      public Boolean decode(ByteBuf var1) {
         return var1.readBoolean();
      }

      public void encode(ByteBuf var1, Boolean var2) {
         var1.writeBoolean(var2);
      }
   };
   StreamCodec<ByteBuf, Byte> BYTE = new StreamCodec<ByteBuf, Byte>() {
      public void encode(ByteBuf var1, Byte var2) {
         var1.writeByte(var2);
      }

      public Byte decode(ByteBuf var1) {
         return var1.readByte();
      }
   };
   StreamCodec<ByteBuf, Float> ROTATION_BYTE = BYTE.map(Mth::unpackDegrees, Mth::packDegrees);
   StreamCodec<ByteBuf, Short> SHORT = new StreamCodec<ByteBuf, Short>() {
      public Short decode(ByteBuf var1) {
         return var1.readShort();
      }

      public void encode(ByteBuf var1, Short var2) {
         var1.writeShort(var2);
      }
   };
   StreamCodec<ByteBuf, Integer> UNSIGNED_SHORT = new StreamCodec<ByteBuf, Integer>() {
      public Integer decode(ByteBuf var1) {
         return var1.readUnsignedShort();
      }

      public void encode(ByteBuf var1, Integer var2) {
         var1.writeShort(var2);
      }
   };
   StreamCodec<ByteBuf, Integer> INT = new StreamCodec<ByteBuf, Integer>() {
      public void encode(ByteBuf var1, Integer var2) {
         var1.writeInt(var2);
      }

      public Integer decode(ByteBuf var1) {
         return var1.readInt();
      }
   };
   StreamCodec<ByteBuf, Integer> VAR_INT = new StreamCodec<ByteBuf, Integer>() {
      public Integer decode(ByteBuf var1) {
         return VarInt.read(var1);
      }

      public void encode(ByteBuf var1, Integer var2) {
         VarInt.write(var1, var2);
      }
   };
   StreamCodec<ByteBuf, OptionalInt> OPTIONAL_VAR_INT = VAR_INT.map(
      arg0_m736a6f9f13364bfa -> arg0_m736a6f9f13364bfa == 0 ? OptionalInt.empty() : OptionalInt.of(arg0_m736a6f9f13364bfa - 1),
      arg0_m06d74f7f5f9a71dd -> arg0_m06d74f7f5f9a71dd.isPresent() ? arg0_m06d74f7f5f9a71dd.getAsInt() + 1 : 0
   );
   StreamCodec<ByteBuf, Long> LONG = new StreamCodec<ByteBuf, Long>() {
      public void encode(ByteBuf var1, Long var2) {
         var1.writeLong(var2);
      }

      public Long decode(ByteBuf var1) {
         return var1.readLong();
      }
   };
   StreamCodec<ByteBuf, Long> VAR_LONG = new StreamCodec<ByteBuf, Long>() {
      public Long decode(ByteBuf var1) {
         return VarLong.read(var1);
      }

      public void encode(ByteBuf var1, Long var2) {
         VarLong.write(var1, var2);
      }
   };
   StreamCodec<ByteBuf, Float> FLOAT = new StreamCodec<ByteBuf, Float>() {
      public void encode(ByteBuf var1, Float var2) {
         var1.writeFloat(var2);
      }

      public Float decode(ByteBuf var1) {
         return var1.readFloat();
      }
   };
   StreamCodec<ByteBuf, Double> DOUBLE = new StreamCodec<ByteBuf, Double>() {
      public Double decode(ByteBuf var1) {
         return var1.readDouble();
      }

      public void encode(ByteBuf var1, Double var2) {
         var1.writeDouble(var2);
      }
   };
   StreamCodec<ByteBuf, byte[]> BYTE_ARRAY = new StreamCodec<ByteBuf, byte[]>() {
      public void encode(ByteBuf var1, byte[] var2) {
         FriendlyByteBuf.writeByteArray(var1, var2);
      }

      public byte[] decode(ByteBuf var1) {
         return FriendlyByteBuf.readByteArray(var1);
      }
   };
   StreamCodec<ByteBuf, String> STRING_UTF8 = stringUtf8(32767);
   StreamCodec<ByteBuf, Tag> TAG = tagCodec(() -> NbtAccounter.create(2097152L));
   StreamCodec<ByteBuf, Tag> TRUSTED_TAG = tagCodec(NbtAccounter::unlimitedHeap);
   StreamCodec<ByteBuf, CompoundTag> COMPOUND_TAG = compoundTagCodec(() -> NbtAccounter.create(2097152L));
   StreamCodec<ByteBuf, CompoundTag> TRUSTED_COMPOUND_TAG = compoundTagCodec(NbtAccounter::unlimitedHeap);
   StreamCodec<ByteBuf, Optional<CompoundTag>> OPTIONAL_COMPOUND_TAG = new StreamCodec<ByteBuf, Optional<CompoundTag>>() {
      public Optional<CompoundTag> decode(ByteBuf var1) {
         return Optional.ofNullable(FriendlyByteBuf.readNbt(var1));
      }

      public void encode(ByteBuf var1, Optional<CompoundTag> var2) {
         FriendlyByteBuf.writeNbt(var1, (Tag)var2.orElse(null));
      }
   };
   StreamCodec<ByteBuf, Vector3f> VECTOR3F = new StreamCodec<ByteBuf, Vector3f>() {
      public Vector3f decode(ByteBuf var1) {
         return FriendlyByteBuf.readVector3f(var1);
      }

      public void encode(ByteBuf var1, Vector3f var2) {
         FriendlyByteBuf.writeVector3f(var1, var2);
      }
   };
   StreamCodec<ByteBuf, Quaternionf> QUATERNIONF = new StreamCodec<ByteBuf, Quaternionf>() {
      public void encode(ByteBuf var1, Quaternionf var2) {
         FriendlyByteBuf.writeQuaternion(var1, var2);
      }

      public Quaternionf decode(ByteBuf var1) {
         return FriendlyByteBuf.readQuaternion(var1);
      }
   };
   StreamCodec<ByteBuf, Integer> CONTAINER_ID = new StreamCodec<ByteBuf, Integer>() {
      public void encode(ByteBuf var1, Integer var2) {
         FriendlyByteBuf.writeContainerId(var1, var2);
      }

      public Integer decode(ByteBuf var1) {
         return FriendlyByteBuf.readContainerId(var1);
      }
   };
   StreamCodec<ByteBuf, PropertyMap> GAME_PROFILE_PROPERTIES = new StreamCodec<ByteBuf, PropertyMap>() {
      private static final int MAX_PROPERTY_NAME_LENGTH = 64;
      private static final int MAX_PROPERTY_VALUE_LENGTH = 32767;
      private static final int MAX_PROPERTY_SIGNATURE_LENGTH = 1024;
      private static final int MAX_PROPERTIES = 16;

      public PropertyMap decode(ByteBuf arg0_mf7be474992e33a2a) {
         int local2_1_mf7be474992e33a2a = ByteBufCodecs.readCount(arg0_mf7be474992e33a2a, 16);
         PropertyMap local3_2_mf7be474992e33a2a = new PropertyMap();

         for (int local4_3_mf7be474992e33a2a = 0; local4_3_mf7be474992e33a2a < local2_1_mf7be474992e33a2a; local4_3_mf7be474992e33a2a++) {
            String local5_4_mf7be474992e33a2a = Utf8String.read(arg0_mf7be474992e33a2a, 64);
            String local6_5_mf7be474992e33a2a = Utf8String.read(arg0_mf7be474992e33a2a, 32767);
            String local7_6_mf7be474992e33a2a = FriendlyByteBuf.readNullable(
               arg0_mf7be474992e33a2a, arg0_m772cedc5b2d870c2 -> Utf8String.read(arg0_m772cedc5b2d870c2, 1024)
            );
            Property local8_7_mf7be474992e33a2a = new Property(local5_4_mf7be474992e33a2a, local6_5_mf7be474992e33a2a, local7_6_mf7be474992e33a2a);
            local3_2_mf7be474992e33a2a.put(local8_7_mf7be474992e33a2a.name(), local8_7_mf7be474992e33a2a);
         }

         return local3_2_mf7be474992e33a2a;
      }

      public void encode(ByteBuf arg0_m29c405d2c3024f23, PropertyMap arg1_m29c405d2c3024f23) {
         ByteBufCodecs.writeCount(arg0_m29c405d2c3024f23, arg1_m29c405d2c3024f23.size(), 16);

         for (Property local4_2_m29c405d2c3024f23 : arg1_m29c405d2c3024f23.values()) {
            Utf8String.write(arg0_m29c405d2c3024f23, local4_2_m29c405d2c3024f23.name(), 64);
            Utf8String.write(arg0_m29c405d2c3024f23, local4_2_m29c405d2c3024f23.value(), 32767);
            FriendlyByteBuf.writeNullable(
               arg0_m29c405d2c3024f23,
               local4_2_m29c405d2c3024f23.signature(),
               (arg0_m9fe05ed19b52b9ee, arg1_m9fe05ed19b52b9ee) -> Utf8String.write(arg0_m9fe05ed19b52b9ee, arg1_m9fe05ed19b52b9ee, 1024)
            );
         }
      }
   };
   StreamCodec<ByteBuf, GameProfile> GAME_PROFILE = new StreamCodec<ByteBuf, GameProfile>() {
      public void encode(ByteBuf var1, GameProfile var2) {
         UUIDUtil.STREAM_CODEC.encode(var1, var2.getId());
         Utf8String.write(var1, var2.getName(), 16);
         ByteBufCodecs.GAME_PROFILE_PROPERTIES.encode(var1, var2.getProperties());
      }

      public GameProfile decode(ByteBuf var1) {
         UUID var2 = UUIDUtil.STREAM_CODEC.decode(var1);
         String var3 = Utf8String.read(var1, 16);
         GameProfile var4 = new GameProfile(var2, var3);
         var4.getProperties().putAll(ByteBufCodecs.GAME_PROFILE_PROPERTIES.decode(var1));
         return var4;
      }
   };

   static <T> StreamCodec<RegistryFriendlyByteBuf, T> fromCodecWithRegistriesTrusted(Codec<T> arg0_m0ae40090076d7759) {
      return fromCodecWithRegistries(arg0_m0ae40090076d7759, NbtAccounter::unlimitedHeap);
   }

   static <B extends ByteBuf, V, C extends Collection<V>> StreamCodec<B, C> collection(
      final IntFunction<C> arg0_m81ec5452646f30d4, final StreamCodec<? super B, V> arg1_m81ec5452646f30d4, final int arg2_m81ec5452646f30d4
   ) {
      return new StreamCodec<B, C>() {
         public void encode(B arg0_m49087071a25b5494, C arg1_m49087071a25b5494) {
            ByteBufCodecs.writeCount(arg0_m49087071a25b5494, arg1_m49087071a25b5494.size(), arg2_m81ec5452646f30d4);

            for (V local4_2_m49087071a25b5494 : arg1_m49087071a25b5494) {
               arg1_m81ec5452646f30d4.encode(arg0_m49087071a25b5494, local4_2_m49087071a25b5494);
            }
         }

         public C decode(B arg0_mfbaf57c0154f436d) {
            int local2_1_mfbaf57c0154f436d = ByteBufCodecs.readCount(arg0_mfbaf57c0154f436d, arg2_m81ec5452646f30d4);
            C local3_2_mfbaf57c0154f436d = arg0_m81ec5452646f30d4.apply(Math.min(local2_1_mfbaf57c0154f436d, 65536));

            for (int local4_3_mfbaf57c0154f436d = 0; local4_3_mfbaf57c0154f436d < local2_1_mfbaf57c0154f436d; local4_3_mfbaf57c0154f436d++) {
               local3_2_mfbaf57c0154f436d.add(arg1_m81ec5452646f30d4.decode(arg0_mfbaf57c0154f436d));
            }

            return local3_2_mfbaf57c0154f436d;
         }
      };
   }

   static <B extends ByteBuf, V, C extends Collection<V>> StreamCodec.CodecOperation<B, V, C> collection(IntFunction<C> arg0_maa0c487a3f87553e) {
      return arg1_m68a103b4b9586a2d -> collection(arg0_maa0c487a3f87553e, arg1_m68a103b4b9586a2d);
   }

   static <T> StreamCodec<RegistryFriendlyByteBuf, HolderSet<T>> holderSet(final ResourceKey<? extends Registry<T>> arg0_mb95ba5c496ea3a73) {
      return new StreamCodec<RegistryFriendlyByteBuf, HolderSet<T>>() {
         private static final int NAMED_SET = -1;
         private final StreamCodec<RegistryFriendlyByteBuf, Holder<T>> holderCodec = ByteBufCodecs.holderRegistry(arg0_mb95ba5c496ea3a73);

         public void encode(RegistryFriendlyByteBuf arg0_mda2d90b06373f71c, HolderSet<T> arg1_mda2d90b06373f71c) {
            Optional<TagKey<T>> local3_1_mda2d90b06373f71c = arg1_mda2d90b06373f71c.unwrapKey();
            if (local3_1_mda2d90b06373f71c.isPresent()) {
               VarInt.write(arg0_mda2d90b06373f71c, 0);
               ResourceLocation.STREAM_CODEC.encode(arg0_mda2d90b06373f71c, local3_1_mda2d90b06373f71c.get().location());
            } else {
               VarInt.write(arg0_mda2d90b06373f71c, arg1_mda2d90b06373f71c.size() + 1);

               for (Holder<T> local5_4_mda2d90b06373f71c : arg1_mda2d90b06373f71c) {
                  this.holderCodec.encode(arg0_mda2d90b06373f71c, local5_4_mda2d90b06373f71c);
               }
            }
         }

         public HolderSet<T> decode(RegistryFriendlyByteBuf arg0_m6767869a3723f948) {
            int local2_1_m6767869a3723f948 = VarInt.read(arg0_m6767869a3723f948) - 1;
            if (local2_1_m6767869a3723f948 == -1) {
               Registry<T> local3_2_m6767869a3723f948 = arg0_m6767869a3723f948.registryAccess().lookupOrThrow(arg0_mb95ba5c496ea3a73);
               return local3_2_m6767869a3723f948.get(TagKey.create(arg0_mb95ba5c496ea3a73, ResourceLocation.STREAM_CODEC.decode(arg0_m6767869a3723f948)))
                  .orElseThrow();
            }

            List<Holder<T>> local3_4_m6767869a3723f948 = new ArrayList<>(Math.min(local2_1_m6767869a3723f948, 65536));

            for (int local4_5_m6767869a3723f948 = 0; local4_5_m6767869a3723f948 < local2_1_m6767869a3723f948; local4_5_m6767869a3723f948++) {
               local3_4_m6767869a3723f948.add(this.holderCodec.decode(arg0_m6767869a3723f948));
            }

            return HolderSet.direct(local3_4_m6767869a3723f948);
         }
      };
   }

   static void writeCount(ByteBuf arg0_ma76c0fd5a931db46, int arg1_ma76c0fd5a931db46, int arg2_ma76c0fd5a931db46) {
      if (arg1_ma76c0fd5a931db46 > arg2_ma76c0fd5a931db46) {
         throw new EncoderException(arg1_ma76c0fd5a931db46 + " elements exceeded max size of: " + arg2_ma76c0fd5a931db46);
      }

      VarInt.write(arg0_ma76c0fd5a931db46, arg1_ma76c0fd5a931db46);
   }

   static StreamCodec<ByteBuf, String> stringUtf8(final int arg0_m6445cbac663b4e26) {
      return new StreamCodec<ByteBuf, String>() {
         public void encode(ByteBuf var1, String var2) {
            Utf8String.write(var1, var2, arg0_m6445cbac663b4e26);
         }

         public String decode(ByteBuf var1) {
            return Utf8String.read(var1, arg0_m6445cbac663b4e26);
         }
      };
   }

   static <T> StreamCodec<ByteBuf, T> fromCodecTrusted(Codec<T> arg0_m5928d6701bce63a0) {
      return fromCodec(arg0_m5928d6701bce63a0, NbtAccounter::unlimitedHeap);
   }

   static <T> StreamCodec<RegistryFriendlyByteBuf, T> fromCodecWithRegistries(
      final Codec<T> arg0_m26ecc5e7de611a38, Supplier<NbtAccounter> arg1_m26ecc5e7de611a38
   ) {
      final StreamCodec<ByteBuf, Tag> local2_1_m26ecc5e7de611a38 = tagCodec(arg1_m26ecc5e7de611a38);
      return new StreamCodec<RegistryFriendlyByteBuf, T>() {
         public T decode(RegistryFriendlyByteBuf var1) {
            Tag var2 = local2_1_m26ecc5e7de611a38.decode(var1);
            net.minecraft.resources.RegistryOps<net.minecraft.nbt.Tag> var3 = var1.registryAccess().createSerializationContext(NbtOps.INSTANCE);
            return arg0_m26ecc5e7de611a38.parse(var3, var2).getOrThrow(var1x -> new DecoderException("Failed to decode: " + var1x + " " + var2));
         }

         public void encode(RegistryFriendlyByteBuf var1, T var2) {
            net.minecraft.resources.RegistryOps<net.minecraft.nbt.Tag> var3 = var1.registryAccess().createSerializationContext(NbtOps.INSTANCE);
            Tag var4 = (Tag)arg0_m26ecc5e7de611a38.encodeStart(var3, (T)var2)
               .getOrThrow(var1x -> new EncoderException("Failed to encode: " + var1x + " " + var2));
            local2_1_m26ecc5e7de611a38.encode(var1, var4);
         }
      };
   }

   static <T> StreamCodec<ByteBuf, T> fromCodec(Codec<T> arg0_m318cd4b03a6b1308, Supplier<NbtAccounter> arg1_m318cd4b03a6b1308) {
      return tagCodec(arg1_m318cd4b03a6b1308)
         .map(
            arg1_m34057a3a38138fdc -> arg0_m318cd4b03a6b1308.parse(NbtOps.INSTANCE, arg1_m34057a3a38138fdc)
               .getOrThrow(arg1_m6641e54b6f294dc8 -> new DecoderException("Failed to decode: " + arg1_m6641e54b6f294dc8 + " " + arg1_m34057a3a38138fdc)),
            arg1_mf3ca2bd1ac3631c8 -> arg0_m318cd4b03a6b1308.encodeStart(NbtOps.INSTANCE, (T)arg1_mf3ca2bd1ac3631c8)
               .getOrThrow(arg1_mfa0d24cd56026489 -> new EncoderException("Failed to encode: " + arg1_mfa0d24cd56026489 + " " + arg1_mf3ca2bd1ac3631c8))
         );
   }

   static <B extends ByteBuf, V> StreamCodec.CodecOperation<B, V, List<V>> list(int arg0_m1611fda7bc7a4a2a) {
      return arg1_m57126bf162d2794c -> collection(ArrayList::new, arg1_m57126bf162d2794c, arg0_m1611fda7bc7a4a2a);
   }

   static <B extends ByteBuf, K, V, M extends Map<K, V>> StreamCodec<B, M> map(
      IntFunction<? extends M> arg0_m6922269609d83557, StreamCodec<? super B, K> arg1_m6922269609d83557, StreamCodec<? super B, V> arg2_m6922269609d83557
   ) {
      return map(arg0_m6922269609d83557, arg1_m6922269609d83557, arg2_m6922269609d83557, Integer.MAX_VALUE);
   }

   static <B extends ByteBuf, V> StreamCodec.CodecOperation<B, V, List<V>> list() {
      return arg0_m5a921645717ec5c0 -> collection(ArrayList::new, arg0_m5a921645717ec5c0);
   }

   static <B extends ByteBuf, K, V, M extends Map<K, V>> StreamCodec<B, M> map(
      final IntFunction<? extends M> arg0_m8f7b28d3093fc684,
      final StreamCodec<? super B, K> arg1_m8f7b28d3093fc684,
      final StreamCodec<? super B, V> arg2_m8f7b28d3093fc684,
      final int arg3_m8f7b28d3093fc684
   ) {
      return new StreamCodec<B, M>() {
         public void encode(B arg0_m96e3ff6804dd2d0c, M arg1_m96e3ff6804dd2d0c) {
            ByteBufCodecs.writeCount(arg0_m96e3ff6804dd2d0c, arg1_m96e3ff6804dd2d0c.size(), arg3_m8f7b28d3093fc684);
            arg1_m96e3ff6804dd2d0c.forEach((arg3_mf096a9042647a1db, arg4_mf096a9042647a1db) -> {
               arg1_m8f7b28d3093fc684.encode(arg0_m96e3ff6804dd2d0c, (K)arg3_mf096a9042647a1db);
               arg2_m8f7b28d3093fc684.encode(arg0_m96e3ff6804dd2d0c, (V)arg4_mf096a9042647a1db);
            });
         }

         public M decode(B arg0_m2bc7974c315479cb) {
            int local2_1_m2bc7974c315479cb = ByteBufCodecs.readCount(arg0_m2bc7974c315479cb, arg3_m8f7b28d3093fc684);
            M local3_2_m2bc7974c315479cb = (M)arg0_m8f7b28d3093fc684.apply(Math.min(local2_1_m2bc7974c315479cb, 65536));

            for (int local4_3_m2bc7974c315479cb = 0; local4_3_m2bc7974c315479cb < local2_1_m2bc7974c315479cb; local4_3_m2bc7974c315479cb++) {
               K local5_4_m2bc7974c315479cb = arg1_m8f7b28d3093fc684.decode(arg0_m2bc7974c315479cb);
               V local6_5_m2bc7974c315479cb = arg2_m8f7b28d3093fc684.decode(arg0_m2bc7974c315479cb);
               local3_2_m2bc7974c315479cb.put(local5_4_m2bc7974c315479cb, local6_5_m2bc7974c315479cb);
            }

            return local3_2_m2bc7974c315479cb;
         }
      };
   }

   static StreamCodec<ByteBuf, byte[]> byteArray(final int arg0_m90a5377e92522330) {
      return new StreamCodec<ByteBuf, byte[]>() {
         public byte[] decode(ByteBuf var1) {
            return FriendlyByteBuf.readByteArray(var1, arg0_m90a5377e92522330);
         }

         public void encode(ByteBuf var1, byte[] var2) {
            if (var2.length > arg0_m90a5377e92522330) {
               throw new EncoderException("ByteArray with size " + var2.length + " is bigger than allowed " + arg0_m90a5377e92522330);
            }

            FriendlyByteBuf.writeByteArray(var1, var2);
         }
      };
   }

   static StreamCodec<ByteBuf, Tag> tagCodec(final Supplier<NbtAccounter> arg0_m2ad241f3d436d249) {
      return new StreamCodec<ByteBuf, Tag>() {
         public Tag decode(ByteBuf var1) {
            Tag var2 = FriendlyByteBuf.readNbt(var1, arg0_m2ad241f3d436d249.get());
            if (var2 == null) {
               throw new DecoderException("Expected non-null compound tag");
            } else {
               return var2;
            }
         }

         public void encode(ByteBuf var1, Tag var2) {
            if (var2 == EndTag.INSTANCE) {
               throw new EncoderException("Expected non-null compound tag");
            }

            FriendlyByteBuf.writeNbt(var1, var2);
         }
      };
   }

   static <T> StreamCodec<ByteBuf, T> fromCodec(Codec<T> arg0_m1000e5449d1874d7) {
      return fromCodec(arg0_m1000e5449d1874d7, () -> NbtAccounter.create(2097152L));
   }

   static <T> StreamCodec<RegistryFriendlyByteBuf, Holder<T>> holder(
      final ResourceKey<? extends Registry<T>> arg0_m92b372fea1b26cf2, final StreamCodec<? super RegistryFriendlyByteBuf, T> arg1_m92b372fea1b26cf2
   ) {
      return new StreamCodec<RegistryFriendlyByteBuf, Holder<T>>() {
         private static final int DIRECT_HOLDER_ID = 0;

         public void encode(RegistryFriendlyByteBuf arg0_md4810962e82bb4bc, Holder<T> arg1_md4810962e82bb4bc) {
            switch (arg1_md4810962e82bb4bc.kind()) {
               case REFERENCE:
                  int local3_2_md4810962e82bb4bc = this.getRegistryOrThrow(arg0_md4810962e82bb4bc).getIdOrThrow(arg1_md4810962e82bb4bc);
                  VarInt.write(arg0_md4810962e82bb4bc, local3_2_md4810962e82bb4bc + 1);
                  break;
               case DIRECT:
                  VarInt.write(arg0_md4810962e82bb4bc, 0);
                  arg1_m92b372fea1b26cf2.encode(arg0_md4810962e82bb4bc, arg1_md4810962e82bb4bc.value());
            }
         }

         public Holder<T> decode(RegistryFriendlyByteBuf arg0_m0121be3a65b24b72) {
            int local2_1_m0121be3a65b24b72 = VarInt.read(arg0_m0121be3a65b24b72);
            return local2_1_m0121be3a65b24b72 == 0
               ? Holder.direct(arg1_m92b372fea1b26cf2.decode(arg0_m0121be3a65b24b72))
               : (Holder)this.getRegistryOrThrow(arg0_m0121be3a65b24b72).byIdOrThrow(local2_1_m0121be3a65b24b72 - 1);
         }

         private IdMap<Holder<T>> getRegistryOrThrow(RegistryFriendlyByteBuf arg0_m5f899bbe54b14ab4) {
            return arg0_m5f899bbe54b14ab4.registryAccess().lookupOrThrow(arg0_m92b372fea1b26cf2).asHolderIdMap();
         }
      };
   }

   static int readCount(ByteBuf arg0_m281408d8ef0bc66c, int arg1_m281408d8ef0bc66c) {
      int local2_1_m281408d8ef0bc66c = VarInt.read(arg0_m281408d8ef0bc66c);
      if (local2_1_m281408d8ef0bc66c > arg1_m281408d8ef0bc66c) {
         throw new DecoderException(local2_1_m281408d8ef0bc66c + " elements exceeded max size of: " + arg1_m281408d8ef0bc66c);
      } else {
         return local2_1_m281408d8ef0bc66c;
      }
   }

   static <B extends ByteBuf, V> StreamCodec<B, Optional<V>> optional(final StreamCodec<B, V> arg0_mc28842a4387febc7) {
      return new StreamCodec<B, Optional<V>>() {
         public Optional<V> decode(B var1) {
            return var1.readBoolean() ? Optional.of(arg0_mc28842a4387febc7.decode((B)var1)) : Optional.empty();
         }

         public void encode(B var1, Optional<V> var2) {
            if (var2.isPresent()) {
               var1.writeBoolean(true);
               arg0_mc28842a4387febc7.encode((B)var1, (V)var2.get());
            } else {
               var1.writeBoolean(false);
            }
         }
      };
   }

   static <T> StreamCodec<RegistryFriendlyByteBuf, T> fromCodecWithRegistries(Codec<T> arg0_m76e71eb176cf6fbc) {
      return fromCodecWithRegistries(arg0_m76e71eb176cf6fbc, () -> NbtAccounter.create(2097152L));
   }

   private static <T, R> StreamCodec<RegistryFriendlyByteBuf, R> registry(
      final ResourceKey<? extends Registry<T>> arg0_mc72738c1e45f5ea6, final Function<Registry<T>, IdMap<R>> arg1_mc72738c1e45f5ea6
   ) {
      return new StreamCodec<RegistryFriendlyByteBuf, R>() {
         public R decode(RegistryFriendlyByteBuf arg0_md404df851e54662e) {
            int local2_1_md404df851e54662e = VarInt.read(arg0_md404df851e54662e);
            return (R)this.getRegistryOrThrow(arg0_md404df851e54662e).byIdOrThrow(local2_1_md404df851e54662e);
         }

         public void encode(RegistryFriendlyByteBuf arg0_m052a98d51825c15e, R arg1_m052a98d51825c15e) {
            int local3_1_m052a98d51825c15e = this.getRegistryOrThrow(arg0_m052a98d51825c15e).getIdOrThrow(arg1_m052a98d51825c15e);
            VarInt.write(arg0_m052a98d51825c15e, local3_1_m052a98d51825c15e);
         }

         private IdMap<R> getRegistryOrThrow(RegistryFriendlyByteBuf arg0_m2e43e6a2b536381f) {
            return arg1_mc72738c1e45f5ea6.apply(arg0_m2e43e6a2b536381f.registryAccess().lookupOrThrow(arg0_mc72738c1e45f5ea6));
         }
      };
   }

   static <T> StreamCodec<RegistryFriendlyByteBuf, Holder<T>> holderRegistry(ResourceKey<? extends Registry<T>> arg0_m78f13876b9f03572) {
      return registry(arg0_m78f13876b9f03572, Registry::asHolderIdMap);
   }

   static StreamCodec<ByteBuf, CompoundTag> compoundTagCodec(Supplier<NbtAccounter> arg0_m4e1cf1724d1174a9) {
      return tagCodec(arg0_m4e1cf1724d1174a9).map(arg0_m184b835a34b7c1d4 -> {
         if (arg0_m184b835a34b7c1d4 instanceof CompoundTag) {
            return (CompoundTag)arg0_m184b835a34b7c1d4;
         } else {
            throw new DecoderException("Not a compound tag: " + arg0_m184b835a34b7c1d4);
         }
      }, arg0_m190bacf34ba174bd -> (Tag)arg0_m190bacf34ba174bd);
   }

   static <T> StreamCodec<ByteBuf, T> idMapper(final IntFunction<T> arg0_mff170d8bd05aa2ab, final ToIntFunction<T> arg1_mff170d8bd05aa2ab) {
      return new StreamCodec<ByteBuf, T>() {
         public T decode(ByteBuf arg0_mb9a103474692b428) {
            int local2_1_mb9a103474692b428 = VarInt.read(arg0_mb9a103474692b428);
            return arg0_mff170d8bd05aa2ab.apply(local2_1_mb9a103474692b428);
         }

         public void encode(ByteBuf arg0_m3925f2a194fc486f, T arg1_m3925f2a194fc486f) {
            int local3_1_m3925f2a194fc486f = arg1_mff170d8bd05aa2ab.applyAsInt(arg1_m3925f2a194fc486f);
            VarInt.write(arg0_m3925f2a194fc486f, local3_1_m3925f2a194fc486f);
         }
      };
   }

   static <T> StreamCodec<RegistryFriendlyByteBuf, T> registry(ResourceKey<? extends Registry<T>> arg0_m4256dfa4f3c32701) {
      return registry(arg0_m4256dfa4f3c32701, arg0_m9ba8e6f1c97cde91 -> arg0_m9ba8e6f1c97cde91);
   }

   static <B extends ByteBuf, L, R> StreamCodec<B, Either<L, R>> either(
      final StreamCodec<? super B, L> arg0_mb59bcf0f6ca61ca1, final StreamCodec<? super B, R> arg1_mb59bcf0f6ca61ca1
   ) {
      return new StreamCodec<B, Either<L, R>>() {
         public void encode(B var1, Either<L, R> var2) {
            var2.ifLeft(var2x -> {
               var1.writeBoolean(true);
               arg0_mb59bcf0f6ca61ca1.encode((B)var1, (L)var2x);
            }).ifRight(var2x -> {
               var1.writeBoolean(false);
               arg1_mb59bcf0f6ca61ca1.encode((B)var1, (R)var2x);
            });
         }

         public Either<L, R> decode(B var1) {
            return var1.readBoolean() ? Either.left(arg0_mb59bcf0f6ca61ca1.decode((B)var1)) : Either.right(arg1_mb59bcf0f6ca61ca1.decode((B)var1));
         }
      };
   }

   static <T> StreamCodec<ByteBuf, T> idMapper(IdMap<T> arg0_m8b79dd6f98487456) {
      return idMapper(arg0_m8b79dd6f98487456::byIdOrThrow, arg0_m8b79dd6f98487456::getIdOrThrow);
   }

   static <B extends ByteBuf, V, C extends Collection<V>> StreamCodec<B, C> collection(
      IntFunction<C> arg0_m533e7d23bb3ba275, StreamCodec<? super B, V> arg1_m533e7d23bb3ba275
   ) {
      return collection(arg0_m533e7d23bb3ba275, arg1_m533e7d23bb3ba275, Integer.MAX_VALUE);
   }
}
