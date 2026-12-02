package net.minecraft.network;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufAllocator;
import io.netty.buffer.ByteBufInputStream;
import io.netty.buffer.ByteBufOutputStream;
import io.netty.handler.codec.DecoderException;
import io.netty.handler.codec.EncoderException;
import io.netty.util.ByteProcessor;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.channels.FileChannel;
import java.nio.channels.GatheringByteChannel;
import java.nio.channels.ScatteringByteChannel;
import java.nio.charset.Charset;
import java.security.PublicKey;
import java.time.Instant;
import java.util.Arrays;
import java.util.BitSet;
import java.util.Collection;
import java.util.Date;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.IntFunction;
import java.util.function.ToIntFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Registry;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.EndTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.Tag;
import net.minecraft.network.codec.StreamDecoder;
import net.minecraft.network.codec.StreamEncoder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Crypt;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import net.minecraft.util.CryptException;

public class FriendlyByteBuf extends ByteBuf {
   public static final int DEFAULT_NBT_QUOTA = 2097152;
   private final ByteBuf source;
   public static final short MAX_STRING_LENGTH = 32767;
   public static final int MAX_COMPONENT_STRING_LENGTH = 262144;
   private static final int PUBLIC_KEY_SIZE = 256;
   private static final int MAX_PUBLIC_KEY_HEADER_SIZE = 256;
   private static final int MAX_PUBLIC_KEY_LENGTH = 512;
   private static final Gson GSON = new Gson();

   @Override
   public int writeBytes(ScatteringByteChannel arg0_mbf3d7e74010f1bee, int arg1_mbf3d7e74010f1bee) throws IOException {
      return this.source.writeBytes(arg0_mbf3d7e74010f1bee, arg1_mbf3d7e74010f1bee);
   }

   public void writeResourceKey(ResourceKey<?> arg0_m5ae057c169787d27) {
      this.writeResourceLocation(arg0_m5ae057c169787d27.location());
   }

   public FriendlyByteBuf resetReaderIndex() {
      this.source.resetReaderIndex();
      return this;
   }

   public FriendlyByteBuf readBytes(byte[] arg0_m26fd6f50898e4de1) {
      this.source.readBytes(arg0_m26fd6f50898e4de1);
      return this;
   }

   public <T> ResourceKey<T> readResourceKey(ResourceKey<? extends Registry<T>> arg0_m0a0bf8f139cc334d) {
      ResourceLocation local2_1_m0a0bf8f139cc334d = this.readResourceLocation();
      return ResourceKey.create(arg0_m0a0bf8f139cc334d, local2_1_m0a0bf8f139cc334d);
   }

   @Override
   public boolean isWritable(int arg0_m0915218150c02ea4) {
      return this.source.isWritable(arg0_m0915218150c02ea4);
   }

   public ChunkPos readChunkPos() {
      return new ChunkPos(this.readLong());
   }

   @Override
   public int hashCode() {
      return this.source.hashCode();
   }

   public FriendlyByteBuf skipBytes(int arg0_m7c7824c882ab0358) {
      this.source.skipBytes(arg0_m7c7824c882ab0358);
      return this;
   }

   public FriendlyByteBuf writeInt(int arg0_m6e371e18659eb775) {
      this.source.writeInt(arg0_m6e371e18659eb775);
      return this;
   }

   public FriendlyByteBuf writeBytes(byte[] arg0_m9644fd572320da0a) {
      this.source.writeBytes(arg0_m9644fd572320da0a);
      return this;
   }

   @Override
   public int compareTo(ByteBuf arg0_mbd22948eb56615a5) {
      return this.source.compareTo(arg0_mbd22948eb56615a5);
   }

   @Override
   public boolean release() {
      return this.source.release();
   }

   public FriendlyByteBuf setDouble(int arg0_m57ff27bb17cccd1f, double arg1_m57ff27bb17cccd1f) {
      this.source.setDouble(arg0_m57ff27bb17cccd1f, arg1_m57ff27bb17cccd1f);
      return this;
   }

   public FriendlyByteBuf getBytes(int arg0_m3872732f5c164ff5, ByteBuffer arg1_m3872732f5c164ff5) {
      this.source.getBytes(arg0_m3872732f5c164ff5, arg1_m3872732f5c164ff5);
      return this;
   }

   public FriendlyByteBuf getBytes(int arg0_m9a42c1411125002e, ByteBuf arg1_m9a42c1411125002e, int arg2_m9a42c1411125002e, int arg3_m9a42c1411125002e) {
      this.source.getBytes(arg0_m9a42c1411125002e, arg1_m9a42c1411125002e, arg2_m9a42c1411125002e, arg3_m9a42c1411125002e);
      return this;
   }

   @Override
   public ByteBufAllocator alloc() {
      return this.source.alloc();
   }

   @Override
   public long readUnsignedInt() {
      return this.source.readUnsignedInt();
   }

   public <T> T readById(IntFunction<T> arg0_m471289de1185c384) {
      int local2_1_m471289de1185c384 = this.readVarInt();
      return arg0_m471289de1185c384.apply(local2_1_m471289de1185c384);
   }

   @Nullable
   public static <T, B extends ByteBuf> T readNullable(B arg0_mde20ca9188aaf37d, StreamDecoder<? super B, T> arg1_mde20ca9188aaf37d) {
      return arg0_mde20ca9188aaf37d.readBoolean() ? arg1_mde20ca9188aaf37d.decode(arg0_mde20ca9188aaf37d) : null;
   }

   @Override
   public long memoryAddress() {
      return this.source.memoryAddress();
   }

   public FriendlyByteBuf writeFloat(float arg0_m947772f66e3437dd) {
      this.source.writeFloat(arg0_m947772f66e3437dd);
      return this;
   }

   @Nullable
   public <T> T readNullable(StreamDecoder<? super FriendlyByteBuf, T> arg0_macad38aaee01bb62) {
      return readNullable(this, arg0_macad38aaee01bb62);
   }

   public SectionPos readSectionPos() {
      return SectionPos.of(this.readLong());
   }

   public static BlockPos readBlockPos(ByteBuf arg0_m5c38785f8c28687f) {
      return BlockPos.of(arg0_m5c38785f8c28687f.readLong());
   }

   @Override
   public boolean readBoolean() {
      return this.source.readBoolean();
   }

   @Override
   public int ensureWritable(int arg0_m7f146a8c48a822e4, boolean arg1_m7f146a8c48a822e4) {
      return this.source.ensureWritable(arg0_m7f146a8c48a822e4, arg1_m7f146a8c48a822e4);
   }

   public Vector3f readVector3f() {
      return readVector3f(this);
   }

   @Override
   public long getUnsignedIntLE(int arg0_m2940e71d9b154186) {
      return this.source.getUnsignedIntLE(arg0_m2940e71d9b154186);
   }

   public FriendlyByteBuf writeLong(long arg0_m9b8cd6307adbb219) {
      this.source.writeLong(arg0_m9b8cd6307adbb219);
      return this;
   }

   @Override
   public short getShort(int arg0_mf6cd102acc6f7810) {
      return this.source.getShort(arg0_mf6cd102acc6f7810);
   }

   public <T> List<T> readList(StreamDecoder<? super FriendlyByteBuf, T> arg0_mcd5979cdf3e02fff) {
      return this.readCollection(Lists::newArrayListWithCapacity, arg0_mcd5979cdf3e02fff);
   }

   public FriendlyByteBuf writeEnum(Enum<?> arg0_m4dd0d076d09da3ed) {
      return this.writeVarInt(arg0_m4dd0d076d09da3ed.ordinal());
   }

   @Override
   public long getUnsignedInt(int arg0_mf61af7268f6cfbb5) {
      return this.source.getUnsignedInt(arg0_mf61af7268f6cfbb5);
   }

   @Override
   public boolean isWritable() {
      return this.source.isWritable();
   }

   public static ChunkPos readChunkPos(ByteBuf arg0_mf52c5f64ee5ad927) {
      return new ChunkPos(arg0_mf52c5f64ee5ad927.readLong());
   }

   public <T> void writeOptional(Optional<T> arg0_md9d18e8f346bbbd0, StreamEncoder<? super FriendlyByteBuf, T> arg1_md9d18e8f346bbbd0) {
      if (arg0_md9d18e8f346bbbd0.isPresent()) {
         this.writeBoolean(true);
         arg1_md9d18e8f346bbbd0.encode(this, arg0_md9d18e8f346bbbd0.get());
      } else {
         this.writeBoolean(false);
      }
   }

   public FriendlyByteBuf writeVarIntArray(int[] arg0_m1a4153da405e5fd2) {
      this.writeVarInt(arg0_m1a4153da405e5fd2.length);

      for (int local5_2_m1a4153da405e5fd2 : arg0_m1a4153da405e5fd2) {
         this.writeVarInt(local5_2_m1a4153da405e5fd2);
      }

      return this;
   }

   public FriendlyByteBuf setBytes(int arg0_m86be1b3ef1f5e72d, ByteBuffer arg1_m86be1b3ef1f5e72d) {
      this.source.setBytes(arg0_m86be1b3ef1f5e72d, arg1_m86be1b3ef1f5e72d);
      return this;
   }

   @Override
   public ByteBuf copy() {
      return this.source.copy();
   }

   @Override
   public long readLongLE() {
      return this.source.readLongLE();
   }

   @Override
   public ByteBuf retainedSlice(int arg0_mdfa14055ff3e0473, int arg1_mdfa14055ff3e0473) {
      return this.source.retainedSlice(arg0_mdfa14055ff3e0473, arg1_mdfa14055ff3e0473);
   }

   @Override
   public int readableBytes() {
      return this.source.readableBytes();
   }

   public int[] readVarIntArray(int arg0_m94f763f98916436f) {
      int local2_1_m94f763f98916436f = this.readVarInt();
      if (local2_1_m94f763f98916436f > arg0_m94f763f98916436f) {
         throw new DecoderException("VarIntArray with size " + local2_1_m94f763f98916436f + " is bigger than allowed " + arg0_m94f763f98916436f);
      }

      int[] local3_3_m94f763f98916436f = new int[local2_1_m94f763f98916436f];

      for (int local4_4_m94f763f98916436f = 0; local4_4_m94f763f98916436f < local3_3_m94f763f98916436f.length; local4_4_m94f763f98916436f++) {
         local3_3_m94f763f98916436f[local4_4_m94f763f98916436f] = this.readVarInt();
      }

      return local3_3_m94f763f98916436f;
   }

   @Override
   public ByteBuffer internalNioBuffer(int arg0_m183b6c08dd32c054, int arg1_m183b6c08dd32c054) {
      return this.source.internalNioBuffer(arg0_m183b6c08dd32c054, arg1_m183b6c08dd32c054);
   }

   @Override
   public String toString() {
      return this.source.toString();
   }

   public FriendlyByteBuf getBytes(int arg0_ma2b1fbe9216c8e48, OutputStream arg1_ma2b1fbe9216c8e48, int arg2_ma2b1fbe9216c8e48) throws IOException {
      this.source.getBytes(arg0_ma2b1fbe9216c8e48, arg1_ma2b1fbe9216c8e48, arg2_ma2b1fbe9216c8e48);
      return this;
   }

   public FriendlyByteBuf writeResourceLocation(ResourceLocation arg0_m3beb93c30221b9e6) {
      this.writeUtf(arg0_m3beb93c30221b9e6.toString());
      return this;
   }

   @Override
   public short readShortLE() {
      return this.source.readShortLE();
   }

   public static Quaternionf readQuaternion(ByteBuf arg0_mbf9c507195f723b6) {
      return new Quaternionf(
         arg0_mbf9c507195f723b6.readFloat(), arg0_mbf9c507195f723b6.readFloat(), arg0_mbf9c507195f723b6.readFloat(), arg0_mbf9c507195f723b6.readFloat()
      );
   }

   public FriendlyByteBuf readerIndex(int arg0_m5f47104d002c25ce) {
      this.source.readerIndex(arg0_m5f47104d002c25ce);
      return this;
   }

   @Override
   public ByteBuf unwrap() {
      return this.source;
   }

   public FriendlyByteBuf writeSectionPos(SectionPos arg0_m9076e3910183706a) {
      this.writeLong(arg0_m9076e3910183706a.asLong());
      return this;
   }

   @Override
   public long getLongLE(int arg0_mc9644b9741d3ea6a) {
      return this.source.getLongLE(arg0_mc9644b9741d3ea6a);
   }

   public BlockPos readBlockPos() {
      return readBlockPos(this);
   }

   public FriendlyByteBuf writeBoolean(boolean arg0_md65c097a21be251c) {
      this.source.writeBoolean(arg0_md65c097a21be251c);
      return this;
   }

   @Override
   public int readInt() {
      return this.source.readInt();
   }

   public FriendlyByteBuf ensureWritable(int arg0_m1d212596cf7edf2e) {
      this.source.ensureWritable(arg0_m1d212596cf7edf2e);
      return this;
   }

   @Override
   public int readBytes(GatheringByteChannel arg0_m8eb347591307d056, int arg1_m8eb347591307d056) throws IOException {
      return this.source.readBytes(arg0_m8eb347591307d056, arg1_m8eb347591307d056);
   }

   public FriendlyByteBuf getBytes(int arg0_mcd0e7589d649c312, ByteBuf arg1_mcd0e7589d649c312) {
      this.source.getBytes(arg0_mcd0e7589d649c312, arg1_mcd0e7589d649c312);
      return this;
   }

   @Override
   public ByteBuf readRetainedSlice(int arg0_m58fc1ef5706999e5) {
      return this.source.readRetainedSlice(arg0_m58fc1ef5706999e5);
   }

   @Override
   public int getUnsignedShortLE(int arg0_m81f4a13d8e7e0311) {
      return this.source.getUnsignedShortLE(arg0_m81f4a13d8e7e0311);
   }

   public PublicKey readPublicKey() {
      try {
         return Crypt.byteToPublicKey(this.readByteArray(512));
      } catch (net.minecraft.util.CryptException local1_3_ma045236fdb4217ac) {
         throw new DecoderException("Malformed public key bytes", local1_3_ma045236fdb4217ac);
      }
   }

   @Override
   public int readBytes(FileChannel arg0_m9e2ceb4da45de01f, long arg1_m9e2ceb4da45de01f, int arg2_m9e2ceb4da45de01f) throws IOException {
      return this.source.readBytes(arg0_m9e2ceb4da45de01f, arg1_m9e2ceb4da45de01f, arg2_m9e2ceb4da45de01f);
   }

   public String readUtf(int arg0_mb5ee3ccdd63a2d5c) {
      return Utf8String.read(this.source, arg0_mb5ee3ccdd63a2d5c);
   }

   @Override
   public boolean getBoolean(int arg0_mf5ad5426a8eeec8e) {
      return this.source.getBoolean(arg0_mf5ad5426a8eeec8e);
   }

   public static void writeNbt(ByteBuf arg0_m5b1da040bbb8fa98, @Nullable Tag arg1_m5b1da040bbb8fa98) {
      if (arg1_m5b1da040bbb8fa98 == null) {
         arg1_m5b1da040bbb8fa98 = EndTag.INSTANCE;
      }

      try {
         NbtIo.writeAnyTag(arg1_m5b1da040bbb8fa98, new ByteBufOutputStream(arg0_m5b1da040bbb8fa98));
      } catch (IOException local2_4_m5b1da040bbb8fa98) {
         throw new EncoderException(local2_4_m5b1da040bbb8fa98);
      }
   }

   public static void writeVec3(ByteBuf arg0_m5a4160f59cb84cff, Vec3 arg1_m5a4160f59cb84cff) {
      arg0_m5a4160f59cb84cff.writeDouble(arg1_m5a4160f59cb84cff.x());
      arg0_m5a4160f59cb84cff.writeDouble(arg1_m5a4160f59cb84cff.y());
      arg0_m5a4160f59cb84cff.writeDouble(arg1_m5a4160f59cb84cff.z());
   }

   public static byte[] readByteArray(ByteBuf arg0_mfa46013fba782f07) {
      return readByteArray(arg0_mfa46013fba782f07, arg0_mfa46013fba782f07.readableBytes());
   }

   @Override
   public int setBytes(int arg0_mb1e789a759661e97, InputStream arg1_mb1e789a759661e97, int arg2_mb1e789a759661e97) throws IOException {
      return this.source.setBytes(arg0_mb1e789a759661e97, arg1_mb1e789a759661e97, arg2_mb1e789a759661e97);
   }

   public <K, V> Map<K, V> readMap(
      StreamDecoder<? super FriendlyByteBuf, K> arg0_m90eb9ad117e114b5, StreamDecoder<? super FriendlyByteBuf, V> arg1_m90eb9ad117e114b5
   ) {
      return this.readMap(Maps::newHashMapWithExpectedSize, arg0_m90eb9ad117e114b5, arg1_m90eb9ad117e114b5);
   }

   @Override
   public char getChar(int arg0_m40d6143d22340c73) {
      return this.source.getChar(arg0_m40d6143d22340c73);
   }

   public FriendlyByteBuf writeUUID(UUID arg0_m09fa56a1234d7e92) {
      writeUUID(this, arg0_m09fa56a1234d7e92);
      return this;
   }

   @Override
   public int getIntLE(int arg0_mfa6fd4e878915841) {
      return this.source.getIntLE(arg0_mfa6fd4e878915841);
   }

   public FriendlyByteBuf setInt(int arg0_m8660e0ea72a1d295, int arg1_m8660e0ea72a1d295) {
      this.source.setInt(arg0_m8660e0ea72a1d295, arg1_m8660e0ea72a1d295);
      return this;
   }

   @Override
   public int maxWritableBytes() {
      return this.source.maxWritableBytes();
   }

   public BitSet readBitSet() {
      return BitSet.valueOf(this.readLongArray());
   }

   @Nullable
   public Tag readNbt(NbtAccounter arg0_m03cfce3828dc23ea) {
      return readNbt(this, arg0_m03cfce3828dc23ea);
   }

   @Override
   public int getMediumLE(int arg0_mdf73da378c9b8465) {
      return this.source.getMediumLE(arg0_mdf73da378c9b8465);
   }

   public BitSet readFixedBitSet(int arg0_mc9fd2bf6897c20fb) {
      byte[] local2_1_mc9fd2bf6897c20fb = new byte[Mth.positiveCeilDiv(arg0_mc9fd2bf6897c20fb, 8)];
      this.readBytes(local2_1_mc9fd2bf6897c20fb);
      return BitSet.valueOf(local2_1_mc9fd2bf6897c20fb);
   }

   public FriendlyByteBuf writeBytes(ByteBuffer arg0_ma7f536df49ddf930) {
      this.source.writeBytes(arg0_ma7f536df49ddf930);
      return this;
   }

   @Override
   public int forEachByteDesc(int arg0_m633ecfb6d9ecfde9, int arg1_m633ecfb6d9ecfde9, ByteProcessor arg2_m633ecfb6d9ecfde9) {
      return this.source.forEachByteDesc(arg0_m633ecfb6d9ecfde9, arg1_m633ecfb6d9ecfde9, arg2_m633ecfb6d9ecfde9);
   }

   public static byte[] readByteArray(ByteBuf arg0_m221b824127463b58, int arg1_m221b824127463b58) {
      int local2_1_m221b824127463b58 = VarInt.read(arg0_m221b824127463b58);
      if (local2_1_m221b824127463b58 > arg1_m221b824127463b58) {
         throw new DecoderException("ByteArray with size " + local2_1_m221b824127463b58 + " is bigger than allowed " + arg1_m221b824127463b58);
      }

      byte[] local3_3_m221b824127463b58 = new byte[local2_1_m221b824127463b58];
      arg0_m221b824127463b58.readBytes(local3_3_m221b824127463b58);
      return local3_3_m221b824127463b58;
   }

   public FriendlyByteBuf setByte(int arg0_mc22682e8de14240a, int arg1_mc22682e8de14240a) {
      this.source.setByte(arg0_mc22682e8de14240a, arg1_mc22682e8de14240a);
      return this;
   }

   @Override
   public ByteBuf order(ByteOrder arg0_m7603f1c0dd246b1c) {
      return this.source.order(arg0_m7603f1c0dd246b1c);
   }

   public FriendlyByteBuf writePublicKey(PublicKey arg0_mad4d022fcdcdd0da) {
      this.writeByteArray(arg0_mad4d022fcdcdd0da.getEncoded());
      return this;
   }

   @Override
   public int bytesBefore(byte arg0_ma2cb6a3a95be44e8) {
      return this.source.bytesBefore(arg0_ma2cb6a3a95be44e8);
   }

   public IntList readIntIdList() {
      int local1_1_m7b103efd2410f880 = this.readVarInt();
      IntList local2_2_m7b103efd2410f880 = new IntArrayList();

      for (int local3_3_m7b103efd2410f880 = 0; local3_3_m7b103efd2410f880 < local1_1_m7b103efd2410f880; local3_3_m7b103efd2410f880++) {
         local2_2_m7b103efd2410f880.add(this.readVarInt());
      }

      return local2_2_m7b103efd2410f880;
   }

   @Override
   public short getShortLE(int arg0_m6700e32b062d0e52) {
      return this.source.getShortLE(arg0_m6700e32b062d0e52);
   }

   public FriendlyByteBuf writeByteArray(byte[] arg0_m627dae66a77d7797) {
      writeByteArray(this, arg0_m627dae66a77d7797);
      return this;
   }

   public FriendlyByteBuf discardSomeReadBytes() {
      this.source.discardSomeReadBytes();
      return this;
   }

   @Override
   public int forEachByte(int arg0_m31df2cf2332af613, int arg1_m31df2cf2332af613, ByteProcessor arg2_m31df2cf2332af613) {
      return this.source.forEachByte(arg0_m31df2cf2332af613, arg1_m31df2cf2332af613, arg2_m31df2cf2332af613);
   }

   public FriendlyByteBuf retain() {
      this.source.retain();
      return this;
   }

   public FriendlyByteBuf writeDate(Date arg0_me9ce03b2b562c37a) {
      this.writeLong(arg0_me9ce03b2b562c37a.getTime());
      return this;
   }

   public static void writeUUID(ByteBuf arg0_mf7582a2124ce4bc7, UUID arg1_mf7582a2124ce4bc7) {
      arg0_mf7582a2124ce4bc7.writeLong(arg1_mf7582a2124ce4bc7.getMostSignificantBits());
      arg0_mf7582a2124ce4bc7.writeLong(arg1_mf7582a2124ce4bc7.getLeastSignificantBits());
   }

   @Override
   public CharSequence getCharSequence(int arg0_m47fa52373e403e71, int arg1_m47fa52373e403e71, Charset arg2_m47fa52373e403e71) {
      return this.source.getCharSequence(arg0_m47fa52373e403e71, arg1_m47fa52373e403e71, arg2_m47fa52373e403e71);
   }

   @Override
   public int writeBytes(FileChannel arg0_me73ebb836d6aec89, long arg1_me73ebb836d6aec89, int arg2_me73ebb836d6aec89) throws IOException {
      return this.source.writeBytes(arg0_me73ebb836d6aec89, arg1_me73ebb836d6aec89, arg2_me73ebb836d6aec89);
   }

   public <K, V> void writeMap(
      Map<K, V> arg0_m8ae969fca2158629,
      StreamEncoder<? super FriendlyByteBuf, K> arg1_m8ae969fca2158629,
      StreamEncoder<? super FriendlyByteBuf, V> arg2_m8ae969fca2158629
   ) {
      this.writeVarInt(arg0_m8ae969fca2158629.size());
      arg0_m8ae969fca2158629.forEach((arg2_m7bbeff2860138612, arg3_m7bbeff2860138612) -> {
         arg1_m8ae969fca2158629.encode(this, (K)arg2_m7bbeff2860138612);
         arg2_m8ae969fca2158629.encode(this, (V)arg3_m7bbeff2860138612);
      });
   }

   public FriendlyByteBuf resetWriterIndex() {
      this.source.resetWriterIndex();
      return this;
   }

   public Date readDate() {
      return new Date(this.readLong());
   }

   @Override
   public String toString(Charset arg0_m028476d1ac6652fb) {
      return this.source.toString(arg0_m028476d1ac6652fb);
   }

   public FriendlyByteBuf writeChar(int arg0_mce73e1d75eaad7d3) {
      this.source.writeChar(arg0_mce73e1d75eaad7d3);
      return this;
   }

   public FriendlyByteBuf setBytes(int arg0_mdccaf3ce833f5037, byte[] arg1_mdccaf3ce833f5037) {
      this.source.setBytes(arg0_mdccaf3ce833f5037, arg1_mdccaf3ce833f5037);
      return this;
   }

   public FriendlyByteBuf writeChunkPos(ChunkPos arg0_m61ea3237bcf980d4) {
      this.writeLong(arg0_m61ea3237bcf980d4.toLong());
      return this;
   }

   @Override
   public byte[] array() {
      return this.source.array();
   }

   @Override
   public int readUnsignedMedium() {
      return this.source.readUnsignedMedium();
   }

   public FriendlyByteBuf writeNbt(@Nullable Tag arg0_m2d72bf7e81a813ba) {
      writeNbt(this, arg0_m2d72bf7e81a813ba);
      return this;
   }

   public <E extends Enum<E>> void writeEnumSet(EnumSet<E> arg0_md5d1113869c01efc, Class<E> arg1_md5d1113869c01efc) {
      E[] local3_1_md5d1113869c01efc = (E[])arg1_md5d1113869c01efc.getEnumConstants();
      BitSet local4_2_md5d1113869c01efc = new BitSet(local3_1_md5d1113869c01efc.length);

      for (int local5_3_md5d1113869c01efc = 0; local5_3_md5d1113869c01efc < local3_1_md5d1113869c01efc.length; local5_3_md5d1113869c01efc++) {
         local4_2_md5d1113869c01efc.set(local5_3_md5d1113869c01efc, arg0_md5d1113869c01efc.contains(local3_1_md5d1113869c01efc[local5_3_md5d1113869c01efc]));
      }

      this.writeFixedBitSet(local4_2_md5d1113869c01efc, local3_1_md5d1113869c01efc.length);
   }

   public FriendlyByteBuf writeByte(int arg0_m55f1493157d8de73) {
      this.source.writeByte(arg0_m55f1493157d8de73);
      return this;
   }

   @Override
   public char readChar() {
      return this.source.readChar();
   }

   public FriendlyByteBuf setFloat(int arg0_mc90afb1263f8ad83, float arg1_mc90afb1263f8ad83) {
      this.source.setFloat(arg0_mc90afb1263f8ad83, arg1_mc90afb1263f8ad83);
      return this;
   }

   public void writeQuaternion(Quaternionf arg0_m83b450787a3d8b9a) {
      writeQuaternion(this, arg0_m83b450787a3d8b9a);
   }

   @Override
   public int setBytes(int arg0_m389235d37041ef87, ScatteringByteChannel arg1_m389235d37041ef87, int arg2_m389235d37041ef87) throws IOException {
      return this.source.setBytes(arg0_m389235d37041ef87, arg1_m389235d37041ef87, arg2_m389235d37041ef87);
   }

   @Override
   public int writeCharSequence(CharSequence arg0_m27ff55ce2bbcd082, Charset arg1_m27ff55ce2bbcd082) {
      return this.source.writeCharSequence(arg0_m27ff55ce2bbcd082, arg1_m27ff55ce2bbcd082);
   }

   public FriendlyByteBuf setBytes(int arg0_mdd3de315d9b5198b, ByteBuf arg1_mdd3de315d9b5198b, int arg2_mdd3de315d9b5198b) {
      this.source.setBytes(arg0_mdd3de315d9b5198b, arg1_mdd3de315d9b5198b, arg2_mdd3de315d9b5198b);
      return this;
   }

   @Deprecated
   public <T> T readWithCodec(DynamicOps<Tag> arg0_m0e6c3d7ac187a629, Codec<T> arg1_m0e6c3d7ac187a629, NbtAccounter arg2_m0e6c3d7ac187a629) {
      Tag local4_1_m0e6c3d7ac187a629 = this.readNbt(arg2_m0e6c3d7ac187a629);
      return arg1_m0e6c3d7ac187a629.parse(arg0_m0e6c3d7ac187a629, local4_1_m0e6c3d7ac187a629)
         .getOrThrow(arg1_m1a567f3457549464 -> new DecoderException("Failed to decode: " + arg1_m1a567f3457549464 + " " + local4_1_m0e6c3d7ac187a629));
   }

   @Override
   public int bytesBefore(int arg0_m925031e3cf3025c0, int arg1_m925031e3cf3025c0, byte arg2_m925031e3cf3025c0) {
      return this.source.bytesBefore(arg0_m925031e3cf3025c0, arg1_m925031e3cf3025c0, arg2_m925031e3cf3025c0);
   }

   public FriendlyByteBuf writeZero(int arg0_mc89f8d73a85690e2) {
      this.source.writeZero(arg0_mc89f8d73a85690e2);
      return this;
   }

   public <T> void writeJsonWithCodec(Codec<T> arg0_m28f4a04c55e5a67e, T arg1_m28f4a04c55e5a67e) {
      DataResult<JsonElement> local3_1_m28f4a04c55e5a67e = arg0_m28f4a04c55e5a67e.encodeStart(JsonOps.INSTANCE, arg1_m28f4a04c55e5a67e);
      this.writeUtf(
         GSON.toJson(
            local3_1_m28f4a04c55e5a67e.getOrThrow(
               arg1_mdbb9fb6974a5aa2a -> new EncoderException("Failed to encode: " + arg1_mdbb9fb6974a5aa2a + " " + arg1_m28f4a04c55e5a67e)
            )
         )
      );
   }

   public int readContainerId() {
      return readContainerId(this.source);
   }

   @Override
   public ByteBuffer[] nioBuffers() {
      return this.source.nioBuffers();
   }

   @Override
   public int readUnsignedShortLE() {
      return this.source.readUnsignedShortLE();
   }

   public void writeGlobalPos(GlobalPos arg0_m2e081f488cd7f4bb) {
      this.writeResourceKey(arg0_m2e081f488cd7f4bb.dimension());
      this.writeBlockPos(arg0_m2e081f488cd7f4bb.pos());
   }

   @Override
   public int setCharSequence(int arg0_m367c2952da3942dc, CharSequence arg1_m367c2952da3942dc, Charset arg2_m367c2952da3942dc) {
      return this.source.setCharSequence(arg0_m367c2952da3942dc, arg1_m367c2952da3942dc, arg2_m367c2952da3942dc);
   }

   @Override
   public float getFloat(int arg0_m2d1bbd68506d5970) {
      return this.source.getFloat(arg0_m2d1bbd68506d5970);
   }

   public int[] readVarIntArray() {
      return this.readVarIntArray(this.readableBytes());
   }

   public FriendlyByteBuf getBytes(int arg0_m7bdc72195752d95b, byte[] arg1_m7bdc72195752d95b) {
      this.source.getBytes(arg0_m7bdc72195752d95b, arg1_m7bdc72195752d95b);
      return this;
   }

   @Override
   public int forEachByteDesc(ByteProcessor arg0_m03dd99857e511465) {
      return this.source.forEachByteDesc(arg0_m03dd99857e511465);
   }

   public FriendlyByteBuf writeBlockPos(BlockPos arg0_m8bae4c66c9994327) {
      writeBlockPos(this, arg0_m8bae4c66c9994327);
      return this;
   }

   @Override
   public ByteBuffer nioBuffer(int arg0_m9d356d3e29c6fdd1, int arg1_m9d356d3e29c6fdd1) {
      return this.source.nioBuffer(arg0_m9d356d3e29c6fdd1, arg1_m9d356d3e29c6fdd1);
   }

   @Override
   public int writerIndex() {
      return this.source.writerIndex();
   }

   @Override
   public byte getByte(int arg0_m2b5fb2bcd261f839) {
      return this.source.getByte(arg0_m2b5fb2bcd261f839);
   }

   public void writeInstant(Instant arg0_mfe6726cfe8754700) {
      this.writeLong(arg0_mfe6726cfe8754700.toEpochMilli());
   }

   @Override
   public ByteBuffer[] nioBuffers(int arg0_m87625fa9686fc552, int arg1_m87625fa9686fc552) {
      return this.source.nioBuffers(arg0_m87625fa9686fc552, arg1_m87625fa9686fc552);
   }

   @Override
   public ByteOrder order() {
      return this.source.order();
   }

   public FriendlyByteBuf writeLongArray(long[] arg0_me2e4533ab7e15096) {
      this.writeVarInt(arg0_me2e4533ab7e15096.length);

      for (long local5_2_me2e4533ab7e15096 : arg0_me2e4533ab7e15096) {
         this.writeLong(local5_2_me2e4533ab7e15096);
      }

      return this;
   }

   @Override
   public int capacity() {
      return this.source.capacity();
   }

   @Override
   public String toString(int arg0_m6df18c1d1bcabb86, int arg1_m6df18c1d1bcabb86, Charset arg2_m6df18c1d1bcabb86) {
      return this.source.toString(arg0_m6df18c1d1bcabb86, arg1_m6df18c1d1bcabb86, arg2_m6df18c1d1bcabb86);
   }

   public static void writeBlockPos(ByteBuf arg0_m8162127556502612, BlockPos arg1_m8162127556502612) {
      arg0_m8162127556502612.writeLong(arg1_m8162127556502612.asLong());
   }

   @Override
   public CharSequence readCharSequence(int arg0_md1494b7e1917de4c, Charset arg1_md1494b7e1917de4c) {
      return this.source.readCharSequence(arg0_md1494b7e1917de4c, arg1_md1494b7e1917de4c);
   }

   @Override
   public int getBytes(int arg0_mfa049f69014d7a4d, GatheringByteChannel arg1_mfa049f69014d7a4d, int arg2_mfa049f69014d7a4d) throws IOException {
      return this.source.getBytes(arg0_mfa049f69014d7a4d, arg1_mfa049f69014d7a4d, arg2_mfa049f69014d7a4d);
   }

   public long[] readLongArray(@Nullable long[] arg0_m8367e4d6d28a758b, int arg1_m8367e4d6d28a758b) {
      int local3_1_m8367e4d6d28a758b = this.readVarInt();
      if (arg0_m8367e4d6d28a758b == null || arg0_m8367e4d6d28a758b.length != local3_1_m8367e4d6d28a758b) {
         if (local3_1_m8367e4d6d28a758b > arg1_m8367e4d6d28a758b) {
            throw new DecoderException("LongArray with size " + local3_1_m8367e4d6d28a758b + " is bigger than allowed " + arg1_m8367e4d6d28a758b);
         }

         arg0_m8367e4d6d28a758b = new long[local3_1_m8367e4d6d28a758b];
      }

      for (int local4_5_m8367e4d6d28a758b = 0; local4_5_m8367e4d6d28a758b < arg0_m8367e4d6d28a758b.length; local4_5_m8367e4d6d28a758b++) {
         arg0_m8367e4d6d28a758b[local4_5_m8367e4d6d28a758b] = this.readLong();
      }

      return arg0_m8367e4d6d28a758b;
   }

   @Override
   public boolean equals(Object arg0_mc46157dcf743560d) {
      return this.source.equals(arg0_mc46157dcf743560d);
   }

   public Quaternionf readQuaternion() {
      return readQuaternion(this);
   }

   @Override
   public int readIntLE() {
      return this.source.readIntLE();
   }

   @Override
   public int getUnsignedMediumLE(int arg0_m93ce306efd63d91f) {
      return this.source.getUnsignedMediumLE(arg0_m93ce306efd63d91f);
   }

   public FriendlyByteBuf setMediumLE(int arg0_m53b5ae99491c03b3, int arg1_m53b5ae99491c03b3) {
      this.source.setMediumLE(arg0_m53b5ae99491c03b3, arg1_m53b5ae99491c03b3);
      return this;
   }

   public static Vector3f readVector3f(ByteBuf arg0_m599577229586605e) {
      return new Vector3f(arg0_m599577229586605e.readFloat(), arg0_m599577229586605e.readFloat(), arg0_m599577229586605e.readFloat());
   }

   public FriendlyByteBuf readBytes(ByteBuf arg0_m5fc211e2d47a7177, int arg1_m5fc211e2d47a7177, int arg2_m5fc211e2d47a7177) {
      this.source.readBytes(arg0_m5fc211e2d47a7177, arg1_m5fc211e2d47a7177, arg2_m5fc211e2d47a7177);
      return this;
   }

   public FriendlyByteBuf writeDouble(double arg0_mafa78c0fb6f9148a) {
      this.source.writeDouble(arg0_mafa78c0fb6f9148a);
      return this;
   }

   public FriendlyByteBuf writeVarLong(long arg0_maabd6eb56b08b972) {
      VarLong.write(this.source, arg0_maabd6eb56b08b972);
      return this;
   }

   public void readWithCount(Consumer<FriendlyByteBuf> arg0_mf3b0844b9e4ee596) {
      int local2_1_mf3b0844b9e4ee596 = this.readVarInt();

      for (int local3_2_mf3b0844b9e4ee596 = 0; local3_2_mf3b0844b9e4ee596 < local2_1_mf3b0844b9e4ee596; local3_2_mf3b0844b9e4ee596++) {
         arg0_mf3b0844b9e4ee596.accept(this);
      }
   }

   public FriendlyByteBuf writerIndex(int arg0_md947bee86759f2ee) {
      this.source.writerIndex(arg0_md947bee86759f2ee);
      return this;
   }

   public void writeFixedBitSet(BitSet arg0_m1dca5d7327645442, int arg1_m1dca5d7327645442) {
      if (arg0_m1dca5d7327645442.length() > arg1_m1dca5d7327645442) {
         throw new EncoderException("BitSet is larger than expected size (" + arg0_m1dca5d7327645442.length() + ">" + arg1_m1dca5d7327645442 + ")");
      }

      byte[] local3_2_m1dca5d7327645442 = arg0_m1dca5d7327645442.toByteArray();
      this.writeBytes(Arrays.copyOf(local3_2_m1dca5d7327645442, Mth.positiveCeilDiv(arg1_m1dca5d7327645442, 8)));
   }

   @Override
   public float readFloat() {
      return this.source.readFloat();
   }

   public FriendlyByteBuf readBytes(ByteBuf arg0_m39767b0e4082f1fa) {
      this.source.readBytes(arg0_m39767b0e4082f1fa);
      return this;
   }

   public FriendlyByteBuf setLong(int arg0_m8dd30c4bbd19aca0, long arg1_m8dd30c4bbd19aca0) {
      this.source.setLong(arg0_m8dd30c4bbd19aca0, arg1_m8dd30c4bbd19aca0);
      return this;
   }

   public GlobalPos readGlobalPos() {
      ResourceKey<Level> local1_1_m110a95a4e30c0d2c = this.readResourceKey(Registries.DIMENSION);
      BlockPos local2_2_m110a95a4e30c0d2c = this.readBlockPos();
      return GlobalPos.of(local1_1_m110a95a4e30c0d2c, local2_2_m110a95a4e30c0d2c);
   }

   public static int readContainerId(ByteBuf arg0_md33adc458c055fed) {
      return VarInt.read(arg0_md33adc458c055fed);
   }

   public FriendlyByteBuf writeMedium(int arg0_m6f5f4bc0a441e9f5) {
      this.source.writeMedium(arg0_m6f5f4bc0a441e9f5);
      return this;
   }

   @Override
   public boolean isReadable() {
      return this.source.isReadable();
   }

   @Override
   public int forEachByte(ByteProcessor arg0_ma1e69d94ac04193e) {
      return this.source.forEachByte(arg0_ma1e69d94ac04193e);
   }

   public long[] readLongArray() {
      return this.readLongArray(null);
   }

   public void writeBlockHitResult(BlockHitResult arg0_m50434be1e887de0f) {
      BlockPos local2_1_m50434be1e887de0f = arg0_m50434be1e887de0f.getBlockPos();
      this.writeBlockPos(local2_1_m50434be1e887de0f);
      this.writeEnum(arg0_m50434be1e887de0f.getDirection());
      Vec3 local3_2_m50434be1e887de0f = arg0_m50434be1e887de0f.getLocation();
      this.writeFloat((float)(local3_2_m50434be1e887de0f.x - local2_1_m50434be1e887de0f.getX()));
      this.writeFloat((float)(local3_2_m50434be1e887de0f.y - local2_1_m50434be1e887de0f.getY()));
      this.writeFloat((float)(local3_2_m50434be1e887de0f.z - local2_1_m50434be1e887de0f.getZ()));
      this.writeBoolean(arg0_m50434be1e887de0f.isInside());
      this.writeBoolean(arg0_m50434be1e887de0f.isWorldBorderHit());
   }

   @Override
   public double getDouble(int arg0_m281310182ee2c464) {
      return this.source.getDouble(arg0_m281310182ee2c464);
   }

   public void writeBitSet(BitSet arg0_mb2fe1ef03eac083f) {
      this.writeLongArray(arg0_mb2fe1ef03eac083f.toLongArray());
   }

   public FriendlyByteBuf setBytes(int arg0_mcb621a46d46be3e9, ByteBuf arg1_mcb621a46d46be3e9, int arg2_mcb621a46d46be3e9, int arg3_mcb621a46d46be3e9) {
      this.source.setBytes(arg0_mcb621a46d46be3e9, arg1_mcb621a46d46be3e9, arg2_mcb621a46d46be3e9, arg3_mcb621a46d46be3e9);
      return this;
   }

   public FriendlyByteBuf writeBytes(byte[] arg0_mbf5d3bb626cc4f76, int arg1_mbf5d3bb626cc4f76, int arg2_mbf5d3bb626cc4f76) {
      this.source.writeBytes(arg0_mbf5d3bb626cc4f76, arg1_mbf5d3bb626cc4f76, arg2_mbf5d3bb626cc4f76);
      return this;
   }

   public byte[] readByteArray(int arg0_m0e00736642655c26) {
      return readByteArray(this, arg0_m0e00736642655c26);
   }

   public static <T> IntFunction<T> limitValue(IntFunction<T> arg0_m199802e52d5ecdfd, int arg1_m199802e52d5ecdfd) {
      return arg2_m3369100bcfd4b7db -> {
         if (arg2_m3369100bcfd4b7db > arg1_m199802e52d5ecdfd) {
            throw new DecoderException("Value " + arg2_m3369100bcfd4b7db + " is larger than limit " + arg1_m199802e52d5ecdfd);
         } else {
            return arg0_m199802e52d5ecdfd.apply(arg2_m3369100bcfd4b7db);
         }
      };
   }

   @Override
   public boolean isContiguous() {
      return this.source.isContiguous();
   }

   public FriendlyByteBuf clear() {
      this.source.clear();
      return this;
   }

   public FriendlyByteBuf writeIntLE(int arg0_mc2441d3a231fe12e) {
      this.source.writeIntLE(arg0_mc2441d3a231fe12e);
      return this;
   }

   @Override
   public int readMediumLE() {
      return this.source.readMediumLE();
   }

   public static void writeVector3f(ByteBuf arg0_m82675b93749a213e, Vector3f arg1_m82675b93749a213e) {
      arg0_m82675b93749a213e.writeFloat(arg1_m82675b93749a213e.x());
      arg0_m82675b93749a213e.writeFloat(arg1_m82675b93749a213e.y());
      arg0_m82675b93749a213e.writeFloat(arg1_m82675b93749a213e.z());
   }

   public <T> Optional<T> readOptional(StreamDecoder<? super FriendlyByteBuf, T> arg0_mfd29f83eb5ffbe8a) {
      return this.readBoolean() ? Optional.of(arg0_mfd29f83eb5ffbe8a.decode(this)) : Optional.empty();
   }

   public FriendlyByteBuf setBytes(int arg0_m07f1f1530814dfa3, ByteBuf arg1_m07f1f1530814dfa3) {
      this.source.setBytes(arg0_m07f1f1530814dfa3, arg1_m07f1f1530814dfa3);
      return this;
   }

   public void writeVec3(Vec3 arg0_m89b45bade6d1af0b) {
      writeVec3(this, arg0_m89b45bade6d1af0b);
   }

   public FriendlyByteBuf setMedium(int arg0_mdf72eb1d23da39c5, int arg1_mdf72eb1d23da39c5) {
      this.source.setMedium(arg0_mdf72eb1d23da39c5, arg1_mdf72eb1d23da39c5);
      return this;
   }

   @Override
   public short getUnsignedByte(int arg0_m38020cc923f0c7d3) {
      return this.source.getUnsignedByte(arg0_m38020cc923f0c7d3);
   }

   public FriendlyByteBuf writeShort(int arg0_m97836d7e4a2dcaca) {
      this.source.writeShort(arg0_m97836d7e4a2dcaca);
      return this;
   }

   @Override
   public double readDouble() {
      return this.source.readDouble();
   }

   @Override
   public byte readByte() {
      return this.source.readByte();
   }

   public FriendlyByteBuf writeLongLE(long arg0_m8a3d8a5f14cdb5fd) {
      this.source.writeLongLE(arg0_m8a3d8a5f14cdb5fd);
      return this;
   }

   @Override
   public int readUnsignedShort() {
      return this.source.readUnsignedShort();
   }

   @Deprecated
   public <T> T readWithCodecTrusted(DynamicOps<Tag> arg0_m99fa8cae02ad5ad9, Codec<T> arg1_m99fa8cae02ad5ad9) {
      return this.readWithCodec(arg0_m99fa8cae02ad5ad9, arg1_m99fa8cae02ad5ad9, NbtAccounter.unlimitedHeap());
   }

   @Override
   public ByteBuf readBytes(int arg0_mc16cba1291ecffb1) {
      return this.source.readBytes(arg0_mc16cba1291ecffb1);
   }

   public void writeContainerId(int arg0_md678546bb05e6fc1) {
      writeContainerId(this.source, arg0_md678546bb05e6fc1);
   }

   public FriendlyByteBuf writeVarInt(int arg0_m0e8cbe5435359600) {
      VarInt.write(this.source, arg0_m0e8cbe5435359600);
      return this;
   }

   public FriendlyByteBuf writeUtf(String arg0_ma79970933d6d49f7, int arg1_ma79970933d6d49f7) {
      Utf8String.write(this.source, arg0_ma79970933d6d49f7, arg1_ma79970933d6d49f7);
      return this;
   }

   public static void writeQuaternion(ByteBuf arg0_m4fb6fef96c97f9d7, Quaternionf arg1_m4fb6fef96c97f9d7) {
      arg0_m4fb6fef96c97f9d7.writeFloat(arg1_m4fb6fef96c97f9d7.x);
      arg0_m4fb6fef96c97f9d7.writeFloat(arg1_m4fb6fef96c97f9d7.y);
      arg0_m4fb6fef96c97f9d7.writeFloat(arg1_m4fb6fef96c97f9d7.z);
      arg0_m4fb6fef96c97f9d7.writeFloat(arg1_m4fb6fef96c97f9d7.w);
   }

   @Override
   public ByteBuf copy(int arg0_mffe650e3ba365f4b, int arg1_mffe650e3ba365f4b) {
      return this.source.copy(arg0_mffe650e3ba365f4b, arg1_mffe650e3ba365f4b);
   }

   @Override
   public int indexOf(int arg0_m42c0603263a1b5d7, int arg1_m42c0603263a1b5d7, byte arg2_m42c0603263a1b5d7) {
      return this.source.indexOf(arg0_m42c0603263a1b5d7, arg1_m42c0603263a1b5d7, arg2_m42c0603263a1b5d7);
   }

   @Override
   public boolean isDirect() {
      return this.source.isDirect();
   }

   public FriendlyByteBuf readBytes(OutputStream arg0_md5828a345978d838, int arg1_md5828a345978d838) throws IOException {
      this.source.readBytes(arg0_md5828a345978d838, arg1_md5828a345978d838);
      return this;
   }

   @Override
   public ByteBuf retainedSlice() {
      return this.source.retainedSlice();
   }

   public FriendlyByteBuf discardReadBytes() {
      this.source.discardReadBytes();
      return this;
   }

   @Nullable
   public static Tag readNbt(ByteBuf arg0_m1e2b457ba34b564b, NbtAccounter arg1_m1e2b457ba34b564b) {
      try {
         Tag local2_1_m1e2b457ba34b564b = NbtIo.readAnyTag(new ByteBufInputStream(arg0_m1e2b457ba34b564b), arg1_m1e2b457ba34b564b);
         return local2_1_m1e2b457ba34b564b.getId() == 0 ? null : local2_1_m1e2b457ba34b564b;
      } catch (IOException local2_5_m1e2b457ba34b564b) {
         throw new EncoderException(local2_5_m1e2b457ba34b564b);
      }
   }

   @Override
   public ByteBuf readSlice(int arg0_m91659a0d0c7e1d03) {
      return this.source.readSlice(arg0_m91659a0d0c7e1d03);
   }

   public FriendlyByteBuf getBytes(int arg0_mf0b7026849ee5323, byte[] arg1_mf0b7026849ee5323, int arg2_mf0b7026849ee5323, int arg3_mf0b7026849ee5323) {
      this.source.getBytes(arg0_mf0b7026849ee5323, arg1_mf0b7026849ee5323, arg2_mf0b7026849ee5323, arg3_mf0b7026849ee5323);
      return this;
   }

   public FriendlyByteBuf writeShortLE(int arg0_mff51d629845e5e10) {
      this.source.writeShortLE(arg0_mff51d629845e5e10);
      return this;
   }

   public static void writeByteArray(ByteBuf arg0_mf0f8a6544a7c21fe, byte[] arg1_mf0f8a6544a7c21fe) {
      VarInt.write(arg0_mf0f8a6544a7c21fe, arg1_mf0f8a6544a7c21fe.length);
      arg0_mf0f8a6544a7c21fe.writeBytes(arg1_mf0f8a6544a7c21fe);
   }

   @Override
   public int getUnsignedMedium(int arg0_m8aee486b01b661e9) {
      return this.source.getUnsignedMedium(arg0_m8aee486b01b661e9);
   }

   public static void writeChunkPos(ByteBuf arg0_mc0e19c68ba4790e5, ChunkPos arg1_mc0e19c68ba4790e5) {
      arg0_mc0e19c68ba4790e5.writeLong(arg1_mc0e19c68ba4790e5.toLong());
   }

   public FriendlyByteBuf setBytes(int arg0_m001a74b26f528df8, byte[] arg1_m001a74b26f528df8, int arg2_m001a74b26f528df8, int arg3_m001a74b26f528df8) {
      this.source.setBytes(arg0_m001a74b26f528df8, arg1_m001a74b26f528df8, arg2_m001a74b26f528df8, arg3_m001a74b26f528df8);
      return this;
   }

   public FriendlyByteBuf readBytes(ByteBuf arg0_mc4b0569863614087, int arg1_mc4b0569863614087) {
      this.source.readBytes(arg0_mc4b0569863614087, arg1_mc4b0569863614087);
      return this;
   }

   @Override
   public int getMedium(int arg0_m76753c9192025ef7) {
      return this.source.getMedium(arg0_m76753c9192025ef7);
   }

   @Override
   public int readUnsignedMediumLE() {
      return this.source.readUnsignedMediumLE();
   }

   @Override
   public boolean hasArray() {
      return this.source.hasArray();
   }

   @Override
   public boolean release(int arg0_m9941cb2d9d1d11e5) {
      return this.source.release(arg0_m9941cb2d9d1d11e5);
   }

   public UUID readUUID() {
      return readUUID(this);
   }

   public static <T, B extends ByteBuf> void writeNullable(
      B arg0_m13276022ffcd8ebb, @Nullable T arg1_m13276022ffcd8ebb, StreamEncoder<? super B, T> arg2_m13276022ffcd8ebb
   ) {
      if (arg1_m13276022ffcd8ebb != null) {
         arg0_m13276022ffcd8ebb.writeBoolean(true);
         arg2_m13276022ffcd8ebb.encode(arg0_m13276022ffcd8ebb, arg1_m13276022ffcd8ebb);
      } else {
         arg0_m13276022ffcd8ebb.writeBoolean(false);
      }
   }

   public long readVarLong() {
      return VarLong.read(this.source);
   }

   @Override
   public short readShort() {
      return this.source.readShort();
   }

   public static void writeContainerId(ByteBuf arg0_m5a552c59a06f37a1, int arg1_m5a552c59a06f37a1) {
      VarInt.write(arg0_m5a552c59a06f37a1, arg1_m5a552c59a06f37a1);
   }

   public FriendlyByteBuf setLongLE(int arg0_m22c02f62e25a28e3, long arg1_m22c02f62e25a28e3) {
      this.source.setLongLE(arg0_m22c02f62e25a28e3, arg1_m22c02f62e25a28e3);
      return this;
   }

   @Override
   public short readUnsignedByte() {
      return this.source.readUnsignedByte();
   }

   public FriendlyByteBuf setIntLE(int arg0_m90d458f8c010165e, int arg1_m90d458f8c010165e) {
      this.source.setIntLE(arg0_m90d458f8c010165e, arg1_m90d458f8c010165e);
      return this;
   }

   public FriendlyByteBuf writeUtf(String arg0_m03dd91111f7b7cd7) {
      return this.writeUtf(arg0_m03dd91111f7b7cd7, 32767);
   }

   public byte[] readByteArray() {
      return readByteArray(this);
   }

   public <T, C extends Collection<T>> C readCollection(IntFunction<C> arg0_me44b1aee9f56b5f4, StreamDecoder<? super FriendlyByteBuf, T> arg1_me44b1aee9f56b5f4) {
      int local3_1_me44b1aee9f56b5f4 = this.readVarInt();
      C local4_2_me44b1aee9f56b5f4 = (C)arg0_me44b1aee9f56b5f4.apply(local3_1_me44b1aee9f56b5f4);

      for (int local5_3_me44b1aee9f56b5f4 = 0; local5_3_me44b1aee9f56b5f4 < local3_1_me44b1aee9f56b5f4; local5_3_me44b1aee9f56b5f4++) {
         local4_2_me44b1aee9f56b5f4.add(arg1_me44b1aee9f56b5f4.decode(this));
      }

      return local4_2_me44b1aee9f56b5f4;
   }

   public FriendlyByteBuf touch() {
      this.source.touch();
      return this;
   }

   @Override
   public int readerIndex() {
      return this.source.readerIndex();
   }

   @Nullable
   public CompoundTag readNbt() {
      return readNbt(this);
   }

   public void writeVector3f(Vector3f arg0_mdd63e37fafe555b7) {
      writeVector3f(this, arg0_mdd63e37fafe555b7);
   }

   public FriendlyByteBuf capacity(int arg0_m6d979fdea0efd0c0) {
      this.source.capacity(arg0_m6d979fdea0efd0c0);
      return this;
   }

   public static UUID readUUID(ByteBuf arg0_m4c0fc009d00991ee) {
      return new UUID(arg0_m4c0fc009d00991ee.readLong(), arg0_m4c0fc009d00991ee.readLong());
   }

   @Override
   public int getUnsignedShort(int arg0_m3154b2e8555a02a4) {
      return this.source.getUnsignedShort(arg0_m3154b2e8555a02a4);
   }

   @Nullable
   public static CompoundTag readNbt(ByteBuf arg0_m44ef68fd30db7700) {
      Tag local1_1_m44ef68fd30db7700 = readNbt(arg0_m44ef68fd30db7700, NbtAccounter.create(2097152L));
      if (local1_1_m44ef68fd30db7700 != null && !(local1_1_m44ef68fd30db7700 instanceof CompoundTag)) {
         throw new DecoderException("Not a compound tag: " + local1_1_m44ef68fd30db7700);
      } else {
         return (CompoundTag)local1_1_m44ef68fd30db7700;
      }
   }

   @Override
   public int refCnt() {
      return this.source.refCnt();
   }

   public FriendlyByteBuf setZero(int arg0_m0d14471e536168b7, int arg1_m0d14471e536168b7) {
      this.source.setZero(arg0_m0d14471e536168b7, arg1_m0d14471e536168b7);
      return this;
   }

   @Override
   public long getLong(int arg0_mdc1ab8c7d7032b2c) {
      return this.source.getLong(arg0_mdc1ab8c7d7032b2c);
   }

   public Instant readInstant() {
      return Instant.ofEpochMilli(this.readLong());
   }

   public FriendlyByteBuf readBytes(ByteBuffer arg0_m4e7fa16bb834b624) {
      this.source.readBytes(arg0_m4e7fa16bb834b624);
      return this;
   }

   @Override
   public ByteBuffer nioBuffer() {
      return this.source.nioBuffer();
   }

   @Override
   public ByteBuf duplicate() {
      return this.source.duplicate();
   }

   @Override
   public int maxCapacity() {
      return this.source.maxCapacity();
   }

   @Override
   public boolean isReadable(int arg0_mfb447cfededc4d33) {
      return this.source.isReadable(arg0_mfb447cfededc4d33);
   }

   public long[] readLongArray(@Nullable long[] arg0_mb47a9c4c1fefed8c) {
      return this.readLongArray(arg0_mb47a9c4c1fefed8c, this.readableBytes() / 8);
   }

   @Override
   public int writeBytes(InputStream arg0_m4249828caba0da35, int arg1_m4249828caba0da35) throws IOException {
      return this.source.writeBytes(arg0_m4249828caba0da35, arg1_m4249828caba0da35);
   }

   public FriendlyByteBuf touch(Object arg0_m361a34c11c6e7177) {
      this.source.touch(arg0_m361a34c11c6e7177);
      return this;
   }

   public FriendlyByteBuf setBoolean(int arg0_mc0e107d43908374c, boolean arg1_mc0e107d43908374c) {
      this.source.setBoolean(arg0_mc0e107d43908374c, arg1_mc0e107d43908374c);
      return this;
   }

   public <T extends Enum<T>> T readEnum(Class<T> arg0_m51d4ae1ccac8d606) {
      return arg0_m51d4ae1ccac8d606.getEnumConstants()[this.readVarInt()];
   }

   public FriendlyByteBuf getBytes(int arg0_mab7a20d8e44a0935, ByteBuf arg1_mab7a20d8e44a0935, int arg2_mab7a20d8e44a0935) {
      this.source.getBytes(arg0_mab7a20d8e44a0935, arg1_mab7a20d8e44a0935, arg2_mab7a20d8e44a0935);
      return this;
   }

   @Override
   public long readUnsignedIntLE() {
      return this.source.readUnsignedIntLE();
   }

   public BlockHitResult readBlockHitResult() {
      BlockPos local1_1_mf25571bad75b1276 = this.readBlockPos();
      Direction local2_2_mf25571bad75b1276 = this.readEnum(Direction.class);
      float local3_3_mf25571bad75b1276 = this.readFloat();
      float local4_4_mf25571bad75b1276 = this.readFloat();
      float local5_5_mf25571bad75b1276 = this.readFloat();
      boolean local6_6_mf25571bad75b1276 = this.readBoolean();
      boolean local7_7_mf25571bad75b1276 = this.readBoolean();
      return new BlockHitResult(
         new Vec3(
            (double)local1_1_mf25571bad75b1276.getX() + local3_3_mf25571bad75b1276,
            (double)local1_1_mf25571bad75b1276.getY() + local4_4_mf25571bad75b1276,
            (double)local1_1_mf25571bad75b1276.getZ() + local5_5_mf25571bad75b1276
         ),
         local2_2_mf25571bad75b1276,
         local1_1_mf25571bad75b1276,
         local6_6_mf25571bad75b1276,
         local7_7_mf25571bad75b1276
      );
   }

   public ResourceLocation readResourceLocation() {
      return ResourceLocation.parse(this.readUtf(32767));
   }

   public FriendlyByteBuf writeBytes(ByteBuf arg0_m1c7124fea2833a2f, int arg1_m1c7124fea2833a2f) {
      this.source.writeBytes(arg0_m1c7124fea2833a2f, arg1_m1c7124fea2833a2f);
      return this;
   }

   public FriendlyByteBuf writeBytes(ByteBuf arg0_m08a10f41b19bc1e3) {
      this.source.writeBytes(arg0_m08a10f41b19bc1e3);
      return this;
   }

   public FriendlyByteBuf markReaderIndex() {
      this.source.markReaderIndex();
      return this;
   }

   public static Vec3 readVec3(ByteBuf arg0_m23c3100761fbf1b3) {
      return new Vec3(arg0_m23c3100761fbf1b3.readDouble(), arg0_m23c3100761fbf1b3.readDouble(), arg0_m23c3100761fbf1b3.readDouble());
   }

   public FriendlyByteBuf retain(int arg0_m811b4302e0b48986) {
      this.source.retain(arg0_m811b4302e0b48986);
      return this;
   }

   public <T> void writeNullable(@Nullable T arg0_m32d581a5814e20aa, StreamEncoder<? super FriendlyByteBuf, T> arg1_m32d581a5814e20aa) {
      writeNullable(this, arg0_m32d581a5814e20aa, arg1_m32d581a5814e20aa);
   }

   public FriendlyByteBuf setShortLE(int arg0_m8a5edae579d9b682, int arg1_m8a5edae579d9b682) {
      this.source.setShortLE(arg0_m8a5edae579d9b682, arg1_m8a5edae579d9b682);
      return this;
   }

   public <T> ResourceKey<? extends Registry<T>> readRegistryKey() {
      ResourceLocation local1_1_m6f4e98a4892f6917 = this.readResourceLocation();
      return ResourceKey.createRegistryKey(local1_1_m6f4e98a4892f6917);
   }

   public FriendlyByteBuf setChar(int arg0_mfc61275c69d886fb, int arg1_mfc61275c69d886fb) {
      this.source.setChar(arg0_mfc61275c69d886fb, arg1_mfc61275c69d886fb);
      return this;
   }

   public int readVarInt() {
      return VarInt.read(this.source);
   }

   public <T> FriendlyByteBuf writeById(ToIntFunction<T> arg0_m1d1ca168ff01df40, T arg1_m1d1ca168ff01df40) {
      int local3_1_m1d1ca168ff01df40 = arg0_m1d1ca168ff01df40.applyAsInt(arg1_m1d1ca168ff01df40);
      return this.writeVarInt(local3_1_m1d1ca168ff01df40);
   }

   @Override
   public int bytesBefore(int arg0_maf06bddf84f99128, byte arg1_maf06bddf84f99128) {
      return this.source.bytesBefore(arg0_maf06bddf84f99128, arg1_maf06bddf84f99128);
   }

   @Override
   public ByteBuf slice(int arg0_m4e0791d2e433edb2, int arg1_m4e0791d2e433edb2) {
      return this.source.slice(arg0_m4e0791d2e433edb2, arg1_m4e0791d2e433edb2);
   }

   @Override
   public int readMedium() {
      return this.source.readMedium();
   }

   @Override
   public ByteBuf asReadOnly() {
      return this.source.asReadOnly();
   }

   public FriendlyByteBuf setIndex(int arg0_m1fd250504c176a10, int arg1_m1fd250504c176a10) {
      this.source.setIndex(arg0_m1fd250504c176a10, arg1_m1fd250504c176a10);
      return this;
   }

   @Override
   public int writableBytes() {
      return this.source.writableBytes();
   }

   public FriendlyByteBuf writeBytes(ByteBuf arg0_mb72fc8e76ecfa86a, int arg1_mb72fc8e76ecfa86a, int arg2_mb72fc8e76ecfa86a) {
      this.source.writeBytes(arg0_mb72fc8e76ecfa86a, arg1_mb72fc8e76ecfa86a, arg2_mb72fc8e76ecfa86a);
      return this;
   }

   public FriendlyByteBuf(ByteBuf arg0_m9342b7c4bf9bc1c4) {
      this.source = arg0_m9342b7c4bf9bc1c4;
   }

   @Override
   public int getBytes(int arg0_me2ab3405c3938d42, FileChannel arg1_me2ab3405c3938d42, long arg2_me2ab3405c3938d42, int arg3_me2ab3405c3938d42) throws IOException {
      return this.source.getBytes(arg0_me2ab3405c3938d42, arg1_me2ab3405c3938d42, arg2_me2ab3405c3938d42, arg3_me2ab3405c3938d42);
   }

   @Override
   public int maxFastWritableBytes() {
      return this.source.maxFastWritableBytes();
   }

   public FriendlyByteBuf writeMediumLE(int arg0_m3d3bfce09b2b99d9) {
      this.source.writeMediumLE(arg0_m3d3bfce09b2b99d9);
      return this;
   }

   public <E extends Enum<E>> EnumSet<E> readEnumSet(Class<E> arg0_m85fae1ccffd11ab4) {
      E[] local2_1_m85fae1ccffd11ab4 = (E[])arg0_m85fae1ccffd11ab4.getEnumConstants();
      BitSet local3_2_m85fae1ccffd11ab4 = this.readFixedBitSet(local2_1_m85fae1ccffd11ab4.length);
      EnumSet<E> local4_3_m85fae1ccffd11ab4 = EnumSet.noneOf(arg0_m85fae1ccffd11ab4);

      for (int local5_4_m85fae1ccffd11ab4 = 0; local5_4_m85fae1ccffd11ab4 < local2_1_m85fae1ccffd11ab4.length; local5_4_m85fae1ccffd11ab4++) {
         if (local3_2_m85fae1ccffd11ab4.get(local5_4_m85fae1ccffd11ab4)) {
            local4_3_m85fae1ccffd11ab4.add(local2_1_m85fae1ccffd11ab4[local5_4_m85fae1ccffd11ab4]);
         }
      }

      return local4_3_m85fae1ccffd11ab4;
   }

   @Override
   public long readLong() {
      return this.source.readLong();
   }

   @Override
   public ByteBuf slice() {
      return this.source.slice();
   }

   @Override
   public boolean isReadOnly() {
      return this.source.isReadOnly();
   }

   @Override
   public int arrayOffset() {
      return this.source.arrayOffset();
   }

   public FriendlyByteBuf markWriterIndex() {
      this.source.markWriterIndex();
      return this;
   }

   public FriendlyByteBuf setShort(int arg0_mde2daa55531e20b0, int arg1_mde2daa55531e20b0) {
      this.source.setShort(arg0_mde2daa55531e20b0, arg1_mde2daa55531e20b0);
      return this;
   }

   public <T> T readJsonWithCodec(Codec<T> arg0_m642478732480888d) {
      JsonElement local2_1_m642478732480888d = GsonHelper.fromJson(GSON, this.readUtf(), JsonElement.class);
      DataResult<T> local3_2_m642478732480888d = arg0_m642478732480888d.parse(JsonOps.INSTANCE, local2_1_m642478732480888d);
      return local3_2_m642478732480888d.getOrThrow(arg0_mb44a1abba30f3ff8 -> new DecoderException("Failed to decode json: " + arg0_mb44a1abba30f3ff8));
   }

   @Override
   public boolean hasMemoryAddress() {
      return this.source.hasMemoryAddress();
   }

   @Deprecated
   public <T> FriendlyByteBuf writeWithCodec(DynamicOps<Tag> arg0_m3be0cc449588329f, Codec<T> arg1_m3be0cc449588329f, T arg2_m3be0cc449588329f) {
      Tag local4_1_m3be0cc449588329f = arg1_m3be0cc449588329f.encodeStart(arg0_m3be0cc449588329f, arg2_m3be0cc449588329f)
         .getOrThrow(arg1_m0d006c739e4cc31f -> new EncoderException("Failed to encode: " + arg1_m0d006c739e4cc31f + " " + arg2_m3be0cc449588329f));
      this.writeNbt(local4_1_m3be0cc449588329f);
      return this;
   }

   public <K, V, M extends Map<K, V>> M readMap(
      IntFunction<M> arg0_mabe2360c85ad8de5,
      StreamDecoder<? super FriendlyByteBuf, K> arg1_mabe2360c85ad8de5,
      StreamDecoder<? super FriendlyByteBuf, V> arg2_mabe2360c85ad8de5
   ) {
      int local4_1_mabe2360c85ad8de5 = this.readVarInt();
      M local5_2_mabe2360c85ad8de5 = (M)arg0_mabe2360c85ad8de5.apply(local4_1_mabe2360c85ad8de5);

      for (int local6_3_mabe2360c85ad8de5 = 0; local6_3_mabe2360c85ad8de5 < local4_1_mabe2360c85ad8de5; local6_3_mabe2360c85ad8de5++) {
         K local7_4_mabe2360c85ad8de5 = arg1_mabe2360c85ad8de5.decode(this);
         V local8_5_mabe2360c85ad8de5 = arg2_mabe2360c85ad8de5.decode(this);
         local5_2_mabe2360c85ad8de5.put(local7_4_mabe2360c85ad8de5, local8_5_mabe2360c85ad8de5);
      }

      return local5_2_mabe2360c85ad8de5;
   }

   @Override
   public int nioBufferCount() {
      return this.source.nioBufferCount();
   }

   public FriendlyByteBuf readBytes(byte[] arg0_me741b3fc7564e7e4, int arg1_me741b3fc7564e7e4, int arg2_me741b3fc7564e7e4) {
      this.source.readBytes(arg0_me741b3fc7564e7e4, arg1_me741b3fc7564e7e4, arg2_me741b3fc7564e7e4);
      return this;
   }

   @Override
   public int getInt(int arg0_m124b20d363b13999) {
      return this.source.getInt(arg0_m124b20d363b13999);
   }

   @Override
   public int setBytes(int arg0_m4740fe395aa47916, FileChannel arg1_m4740fe395aa47916, long arg2_m4740fe395aa47916, int arg3_m4740fe395aa47916) throws IOException {
      return this.source.setBytes(arg0_m4740fe395aa47916, arg1_m4740fe395aa47916, arg2_m4740fe395aa47916, arg3_m4740fe395aa47916);
   }

   public void writeIntIdList(IntList arg0_m17732b82c89ea1da) {
      this.writeVarInt(arg0_m17732b82c89ea1da.size());
      arg0_m17732b82c89ea1da.forEach(this::writeVarInt);
   }

   @Override
   public ByteBuf retainedDuplicate() {
      return this.source.retainedDuplicate();
   }

   public String readUtf() {
      return this.readUtf(32767);
   }

   public <T> void writeCollection(Collection<T> arg0_m31a133d6f1fbf7d8, StreamEncoder<? super FriendlyByteBuf, T> arg1_m31a133d6f1fbf7d8) {
      this.writeVarInt(arg0_m31a133d6f1fbf7d8.size());

      for (T local4_2_m31a133d6f1fbf7d8 : arg0_m31a133d6f1fbf7d8) {
         arg1_m31a133d6f1fbf7d8.encode(this, local4_2_m31a133d6f1fbf7d8);
      }
   }

   public Vec3 readVec3() {
      return readVec3(this);
   }
}
