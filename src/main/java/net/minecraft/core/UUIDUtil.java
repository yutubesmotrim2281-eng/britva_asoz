package net.minecraft.core;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.mojang.authlib.GameProfile;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.Lifecycle;
import com.mojang.util.UndashedUuid;
import io.netty.buffer.ByteBuf;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Set;
import java.util.UUID;
import net.minecraft.Util;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

public final class UUIDUtil {
   public static final Codec<UUID> CODEC = Codec.INT_STREAM
      .comapFlatMap(
         arg0_m7075d2ef869f85b7 -> Util.fixedSize(arg0_m7075d2ef869f85b7, 4).map(UUIDUtil::uuidFromIntArray),
         arg0_mb5dbe2edc8b80ebb -> Arrays.stream(uuidToIntArray(arg0_mb5dbe2edc8b80ebb))
      );
   public static final Codec<Set<UUID>> CODEC_SET = Codec.list(CODEC).xmap(Sets::newHashSet, Lists::newArrayList);
   public static final Codec<Set<UUID>> CODEC_LINKED_SET = Codec.list(CODEC).xmap(Sets::newLinkedHashSet, Lists::newArrayList);
   public static final Codec<UUID> STRING_CODEC = Codec.STRING.comapFlatMap(arg0_m87078e79adf25343 -> {
      try {
         return DataResult.success(UUID.fromString(arg0_m87078e79adf25343), Lifecycle.stable());
      } catch (IllegalArgumentException local1_3_m87078e79adf25343) {
         return DataResult.error(() -> "Invalid UUID " + arg0_m87078e79adf25343 + ": " + local1_3_m87078e79adf25343.getMessage());
      }
   }, UUID::toString);
   public static final Codec<UUID> AUTHLIB_CODEC = Codec.withAlternative(Codec.STRING.comapFlatMap(arg0_mac6ff7e595701342 -> {
      try {
         return DataResult.success(UndashedUuid.fromStringLenient(arg0_mac6ff7e595701342), Lifecycle.stable());
      } catch (IllegalArgumentException local1_3_mac6ff7e595701342) {
         return DataResult.error(() -> "Invalid UUID " + arg0_mac6ff7e595701342 + ": " + local1_3_mac6ff7e595701342.getMessage());
      }
   }, UndashedUuid::toString), CODEC);
   public static final Codec<UUID> LENIENT_CODEC = Codec.withAlternative(CODEC, STRING_CODEC);
   public static final StreamCodec<ByteBuf, UUID> STREAM_CODEC = new StreamCodec<ByteBuf, UUID>() {
      public UUID decode(ByteBuf var1) {
         return FriendlyByteBuf.readUUID(var1);
      }

      public void encode(ByteBuf var1, UUID var2) {
         FriendlyByteBuf.writeUUID(var1, var2);
      }
   };
   public static final int UUID_BYTES = 16;
   private static final String UUID_PREFIX_OFFLINE_PLAYER = "OfflinePlayer:";

   public static UUID uuidFromIntArray(int[] arg0_m646d7ce8d3d898e4) {
      return new UUID(
         (long)arg0_m646d7ce8d3d898e4[0] << 32 | arg0_m646d7ce8d3d898e4[1] & 4294967295L,
         (long)arg0_m646d7ce8d3d898e4[2] << 32 | arg0_m646d7ce8d3d898e4[3] & 4294967295L
      );
   }

   private static int[] leastMostToIntArray(long arg0_m43abb1fc7e4ae767, long arg1_m43abb1fc7e4ae767) {
      return new int[]{(int)(arg0_m43abb1fc7e4ae767 >> 32), (int)arg0_m43abb1fc7e4ae767, (int)(arg1_m43abb1fc7e4ae767 >> 32), (int)arg1_m43abb1fc7e4ae767};
   }

   private UUIDUtil() {
   }

   public static int[] uuidToIntArray(UUID arg0_m6cbc0a281cd59baa) {
      long local1_1_m6cbc0a281cd59baa = arg0_m6cbc0a281cd59baa.getMostSignificantBits();
      long local3_2_m6cbc0a281cd59baa = arg0_m6cbc0a281cd59baa.getLeastSignificantBits();
      return leastMostToIntArray(local1_1_m6cbc0a281cd59baa, local3_2_m6cbc0a281cd59baa);
   }

   public static byte[] uuidToByteArray(UUID arg0_mf22e0f9a32f8ea56) {
      byte[] local1_1_mf22e0f9a32f8ea56 = new byte[16];
      ByteBuffer.wrap(local1_1_mf22e0f9a32f8ea56)
         .order(ByteOrder.BIG_ENDIAN)
         .putLong(arg0_mf22e0f9a32f8ea56.getMostSignificantBits())
         .putLong(arg0_mf22e0f9a32f8ea56.getLeastSignificantBits());
      return local1_1_mf22e0f9a32f8ea56;
   }

   public static GameProfile createOfflineProfile(String arg0_meccd2d2d0f28652d) {
      UUID local1_1_meccd2d2d0f28652d = createOfflinePlayerUUID(arg0_meccd2d2d0f28652d);
      return new GameProfile(local1_1_meccd2d2d0f28652d, arg0_meccd2d2d0f28652d);
   }

   public static UUID createOfflinePlayerUUID(String arg0_mf5bc6ecdbce5505b) {
      return UUID.nameUUIDFromBytes(("OfflinePlayer:" + arg0_mf5bc6ecdbce5505b).getBytes(StandardCharsets.UTF_8));
   }

   public static UUID readUUID(Dynamic<?> arg0_m29621dd210fa9e52) {
      int[] local1_1_m29621dd210fa9e52 = arg0_m29621dd210fa9e52.asIntStream().toArray();
      if (local1_1_m29621dd210fa9e52.length != 4) {
         throw new IllegalArgumentException("Could not read UUID. Expected int-array of length 4, got " + local1_1_m29621dd210fa9e52.length + ".");
      } else {
         return uuidFromIntArray(local1_1_m29621dd210fa9e52);
      }
   }
}
