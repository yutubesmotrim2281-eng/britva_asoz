package net.minecraft.network.protocol.game;

import com.google.common.collect.Lists;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import java.util.List;
import java.util.Map.Entry;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.LongArrayTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.Heightmap;

public class ClientboundLevelChunkPacketData {
   private static final int TWO_MEGABYTES = 2097152;
   private final CompoundTag heightmaps;
   private final byte[] buffer;
   private final List<ClientboundLevelChunkPacketData.BlockEntityInfo> blockEntitiesData;

   public ClientboundLevelChunkPacketData(LevelChunk arg0_m982c5bd7e8afb5e9) {
      this.heightmaps = new CompoundTag();

      for (Entry<Heightmap.Types, Heightmap> local3_2_m982c5bd7e8afb5e9 : arg0_m982c5bd7e8afb5e9.getHeightmaps()) {
         if (local3_2_m982c5bd7e8afb5e9.getKey().sendToClient()) {
            this.heightmaps
               .put(local3_2_m982c5bd7e8afb5e9.getKey().getSerializationKey(), new LongArrayTag(local3_2_m982c5bd7e8afb5e9.getValue().getRawData()));
         }
      }

      this.buffer = new byte[calculateChunkSize(arg0_m982c5bd7e8afb5e9)];
      extractChunkData(new FriendlyByteBuf(this.getWriteBuffer()), arg0_m982c5bd7e8afb5e9);
      this.blockEntitiesData = Lists.newArrayList();

      for (Entry<BlockPos, BlockEntity> local3_6_m982c5bd7e8afb5e9 : arg0_m982c5bd7e8afb5e9.getBlockEntities().entrySet()) {
         this.blockEntitiesData.add(ClientboundLevelChunkPacketData.BlockEntityInfo.create(local3_6_m982c5bd7e8afb5e9.getValue()));
      }
   }

   private void getBlockEntitiesTags(
      ClientboundLevelChunkPacketData.BlockEntityTagOutput arg0_mb68a59f300e96a25, int arg1_mb68a59f300e96a25, int arg2_mb68a59f300e96a25
   ) {
      int local4_1_mb68a59f300e96a25 = 16 * arg1_mb68a59f300e96a25;
      int local5_2_mb68a59f300e96a25 = 16 * arg2_mb68a59f300e96a25;
      BlockPos.MutableBlockPos local6_3_mb68a59f300e96a25 = new BlockPos.MutableBlockPos();

      for (ClientboundLevelChunkPacketData.BlockEntityInfo local8_5_mb68a59f300e96a25 : this.blockEntitiesData) {
         int local9_6_mb68a59f300e96a25 = local4_1_mb68a59f300e96a25 + SectionPos.sectionRelative(local8_5_mb68a59f300e96a25.packedXZ >> 4);
         int local10_7_mb68a59f300e96a25 = local5_2_mb68a59f300e96a25 + SectionPos.sectionRelative(local8_5_mb68a59f300e96a25.packedXZ);
         local6_3_mb68a59f300e96a25.set(local9_6_mb68a59f300e96a25, local8_5_mb68a59f300e96a25.y, local10_7_mb68a59f300e96a25);
         arg0_mb68a59f300e96a25.accept(local6_3_mb68a59f300e96a25, local8_5_mb68a59f300e96a25.type, local8_5_mb68a59f300e96a25.tag);
      }
   }

   public ClientboundLevelChunkPacketData(RegistryFriendlyByteBuf arg0_m919fc1dcd4130e18, int arg1_m919fc1dcd4130e18, int arg2_m919fc1dcd4130e18) {
      this.heightmaps = arg0_m919fc1dcd4130e18.readNbt();
      if (this.heightmaps == null) {
         throw new RuntimeException("Can't read heightmap in packet for [" + arg1_m919fc1dcd4130e18 + ", " + arg2_m919fc1dcd4130e18 + "]");
      }

      int local4_2_m919fc1dcd4130e18 = arg0_m919fc1dcd4130e18.readVarInt();
      if (local4_2_m919fc1dcd4130e18 > 2097152) {
         throw new RuntimeException("Chunk Packet trying to allocate too much memory on read.");
      }

      this.buffer = new byte[local4_2_m919fc1dcd4130e18];
      arg0_m919fc1dcd4130e18.readBytes(this.buffer);
      this.blockEntitiesData = ClientboundLevelChunkPacketData.BlockEntityInfo.LIST_STREAM_CODEC.decode(arg0_m919fc1dcd4130e18);
   }

   public CompoundTag getHeightmaps() {
      return this.heightmaps;
   }

   private ByteBuf getWriteBuffer() {
      ByteBuf local1_1_m0ef75db1f26239cd = Unpooled.wrappedBuffer(this.buffer);
      local1_1_m0ef75db1f26239cd.writerIndex(0);
      return local1_1_m0ef75db1f26239cd;
   }

   public static void extractChunkData(FriendlyByteBuf arg0_m929c48ac303272c9, LevelChunk arg1_m929c48ac303272c9) {
      for (LevelChunkSection local5_2_m929c48ac303272c9 : arg1_m929c48ac303272c9.getSections()) {
         local5_2_m929c48ac303272c9.write(arg0_m929c48ac303272c9);
      }
   }

   public FriendlyByteBuf getReadBuffer() {
      return new FriendlyByteBuf(Unpooled.wrappedBuffer(this.buffer));
   }

   private static int calculateChunkSize(LevelChunk arg0_mcf3f034ede917902) {
      int local1_1_mcf3f034ede917902 = 0;

      for (LevelChunkSection local5_3_mcf3f034ede917902 : arg0_mcf3f034ede917902.getSections()) {
         local1_1_mcf3f034ede917902 += local5_3_mcf3f034ede917902.getSerializedSize();
      }

      return local1_1_mcf3f034ede917902;
   }

   public Consumer<ClientboundLevelChunkPacketData.BlockEntityTagOutput> getBlockEntitiesTagsConsumer(int arg0_m8a5faf73ccd53ae0, int arg1_m8a5faf73ccd53ae0) {
      return arg2_mc96dedd4648af3a1 -> this.getBlockEntitiesTags(arg2_mc96dedd4648af3a1, arg0_m8a5faf73ccd53ae0, arg1_m8a5faf73ccd53ae0);
   }

   public void write(RegistryFriendlyByteBuf arg0_mc2e183e24afee109) {
      arg0_mc2e183e24afee109.writeNbt(this.heightmaps);
      arg0_mc2e183e24afee109.writeVarInt(this.buffer.length);
      arg0_mc2e183e24afee109.writeBytes(this.buffer);
      ClientboundLevelChunkPacketData.BlockEntityInfo.LIST_STREAM_CODEC.encode(arg0_mc2e183e24afee109, this.blockEntitiesData);
   }

   static class BlockEntityInfo {
      public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundLevelChunkPacketData.BlockEntityInfo> STREAM_CODEC = StreamCodec.ofMember(
         ClientboundLevelChunkPacketData.BlockEntityInfo::write, ClientboundLevelChunkPacketData.BlockEntityInfo::new
      );
      public static final StreamCodec<RegistryFriendlyByteBuf, List<ClientboundLevelChunkPacketData.BlockEntityInfo>> LIST_STREAM_CODEC = STREAM_CODEC.apply(
         ByteBufCodecs.list()
      );
      final int packedXZ;
      final int y;
      final BlockEntityType<?> type;
      @Nullable
      final CompoundTag tag;

      private BlockEntityInfo(RegistryFriendlyByteBuf arg0_m4958540fa1df2dca) {
         this.packedXZ = arg0_m4958540fa1df2dca.readByte();
         this.y = arg0_m4958540fa1df2dca.readShort();
         this.type = ByteBufCodecs.registry(Registries.BLOCK_ENTITY_TYPE).decode(arg0_m4958540fa1df2dca);
         this.tag = arg0_m4958540fa1df2dca.readNbt();
      }

      static ClientboundLevelChunkPacketData.BlockEntityInfo create(BlockEntity arg0_mebc10228af71bc06) {
         CompoundTag local1_1_mebc10228af71bc06 = arg0_mebc10228af71bc06.getUpdateTag(arg0_mebc10228af71bc06.getLevel().registryAccess());
         BlockPos local2_2_mebc10228af71bc06 = arg0_mebc10228af71bc06.getBlockPos();
         int local3_3_mebc10228af71bc06 = SectionPos.sectionRelative(local2_2_mebc10228af71bc06.getX()) << 4
            | SectionPos.sectionRelative(local2_2_mebc10228af71bc06.getZ());
         return new ClientboundLevelChunkPacketData.BlockEntityInfo(
            local3_3_mebc10228af71bc06,
            local2_2_mebc10228af71bc06.getY(),
            arg0_mebc10228af71bc06.getType(),
            local1_1_mebc10228af71bc06.isEmpty() ? null : local1_1_mebc10228af71bc06
         );
      }

      private void write(RegistryFriendlyByteBuf arg0_mab190c087b666845) {
         arg0_mab190c087b666845.writeByte(this.packedXZ);
         arg0_mab190c087b666845.writeShort(this.y);
         ByteBufCodecs.registry(Registries.BLOCK_ENTITY_TYPE).encode(arg0_mab190c087b666845, this.type);
         arg0_mab190c087b666845.writeNbt(this.tag);
      }

      private BlockEntityInfo(
         int arg0_mc5f2c855bf6cc75f, int arg1_mc5f2c855bf6cc75f, BlockEntityType<?> arg2_mc5f2c855bf6cc75f, @Nullable CompoundTag arg3_mc5f2c855bf6cc75f
      ) {
         this.packedXZ = arg0_mc5f2c855bf6cc75f;
         this.y = arg1_mc5f2c855bf6cc75f;
         this.type = arg2_mc5f2c855bf6cc75f;
         this.tag = arg3_mc5f2c855bf6cc75f;
      }
   }

   @FunctionalInterface
   public interface BlockEntityTagOutput {
      void accept(BlockPos var1, BlockEntityType<?> var2, @Nullable CompoundTag var3);
   }
}
