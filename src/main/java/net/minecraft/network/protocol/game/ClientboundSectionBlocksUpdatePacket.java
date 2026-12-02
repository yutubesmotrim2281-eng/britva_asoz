package net.minecraft.network.protocol.game;

import it.unimi.dsi.fastutil.shorts.ShortSet;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunkSection;

public class ClientboundSectionBlocksUpdatePacket implements Packet<ClientGamePacketListener> {
   public static final StreamCodec<FriendlyByteBuf, ClientboundSectionBlocksUpdatePacket> STREAM_CODEC = Packet.codec(
      ClientboundSectionBlocksUpdatePacket::write, ClientboundSectionBlocksUpdatePacket::new
   );
   private static final int POS_IN_SECTION_BITS = 12;
   private final SectionPos sectionPos;
   private final short[] positions;
   private final BlockState[] states;

   public void handle(ClientGamePacketListener arg0_m719960699083d85c) {
      arg0_m719960699083d85c.handleChunkBlocksUpdate(this);
   }

   private void write(FriendlyByteBuf arg0_m43d618b9e807b8ca) {
      arg0_m43d618b9e807b8ca.writeLong(this.sectionPos.asLong());
      arg0_m43d618b9e807b8ca.writeVarInt(this.positions.length);

      for (int local2_1_m43d618b9e807b8ca = 0; local2_1_m43d618b9e807b8ca < this.positions.length; local2_1_m43d618b9e807b8ca++) {
         arg0_m43d618b9e807b8ca.writeVarLong((long)Block.getId(this.states[local2_1_m43d618b9e807b8ca]) << 12 | this.positions[local2_1_m43d618b9e807b8ca]);
      }
   }

   private ClientboundSectionBlocksUpdatePacket(FriendlyByteBuf arg0_m8b6a896c57b9342f) {
      this.sectionPos = SectionPos.of(arg0_m8b6a896c57b9342f.readLong());
      int local2_1_m8b6a896c57b9342f = arg0_m8b6a896c57b9342f.readVarInt();
      this.positions = new short[local2_1_m8b6a896c57b9342f];
      this.states = new BlockState[local2_1_m8b6a896c57b9342f];

      for (int local3_2_m8b6a896c57b9342f = 0; local3_2_m8b6a896c57b9342f < local2_1_m8b6a896c57b9342f; local3_2_m8b6a896c57b9342f++) {
         long local4_3_m8b6a896c57b9342f = arg0_m8b6a896c57b9342f.readVarLong();
         this.positions[local3_2_m8b6a896c57b9342f] = (short)(local4_3_m8b6a896c57b9342f & 4095L);
         this.states[local3_2_m8b6a896c57b9342f] = Block.BLOCK_STATE_REGISTRY.byId((int)(local4_3_m8b6a896c57b9342f >>> 12));
      }
   }

   @Override
   public PacketType<ClientboundSectionBlocksUpdatePacket> type() {
      return GamePacketTypes.CLIENTBOUND_SECTION_BLOCKS_UPDATE;
   }

   public void runUpdates(BiConsumer<BlockPos, BlockState> arg0_m9c2fa717689f01ca) {
      BlockPos.MutableBlockPos local2_1_m9c2fa717689f01ca = new BlockPos.MutableBlockPos();

      for (int local3_2_m9c2fa717689f01ca = 0; local3_2_m9c2fa717689f01ca < this.positions.length; local3_2_m9c2fa717689f01ca++) {
         short local4_3_m9c2fa717689f01ca = this.positions[local3_2_m9c2fa717689f01ca];
         local2_1_m9c2fa717689f01ca.set(
            this.sectionPos.relativeToBlockX(local4_3_m9c2fa717689f01ca),
            this.sectionPos.relativeToBlockY(local4_3_m9c2fa717689f01ca),
            this.sectionPos.relativeToBlockZ(local4_3_m9c2fa717689f01ca)
         );
         arg0_m9c2fa717689f01ca.accept(local2_1_m9c2fa717689f01ca, this.states[local3_2_m9c2fa717689f01ca]);
      }
   }

   public ClientboundSectionBlocksUpdatePacket(SectionPos arg0_m9c970f73df23d481, ShortSet arg1_m9c970f73df23d481, LevelChunkSection arg2_m9c970f73df23d481) {
      this.sectionPos = arg0_m9c970f73df23d481;
      int local4_1_m9c970f73df23d481 = arg1_m9c970f73df23d481.size();
      this.positions = new short[local4_1_m9c970f73df23d481];
      this.states = new BlockState[local4_1_m9c970f73df23d481];
      int local5_2_m9c970f73df23d481 = 0;

      for (short local7_4_m9c970f73df23d481 : arg1_m9c970f73df23d481) {
         this.positions[local5_2_m9c970f73df23d481] = local7_4_m9c970f73df23d481;
         this.states[local5_2_m9c970f73df23d481] = arg2_m9c970f73df23d481.getBlockState(
            SectionPos.sectionRelativeX(local7_4_m9c970f73df23d481),
            SectionPos.sectionRelativeY(local7_4_m9c970f73df23d481),
            SectionPos.sectionRelativeZ(local7_4_m9c970f73df23d481)
         );
         local5_2_m9c970f73df23d481++;
      }
   }
}
