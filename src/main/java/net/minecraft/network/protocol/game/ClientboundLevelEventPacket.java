package net.minecraft.network.protocol.game;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;

public class ClientboundLevelEventPacket implements Packet<ClientGamePacketListener> {
   public static final StreamCodec<FriendlyByteBuf, ClientboundLevelEventPacket> STREAM_CODEC = Packet.codec(
      ClientboundLevelEventPacket::write, ClientboundLevelEventPacket::new
   );
   private final int type;
   private final BlockPos pos;
   private final int data;
   private final boolean globalEvent;

   public BlockPos getPos() {
      return this.pos;
   }

   private ClientboundLevelEventPacket(FriendlyByteBuf arg0_m435cc59522a22a3c) {
      this.type = arg0_m435cc59522a22a3c.readInt();
      this.pos = arg0_m435cc59522a22a3c.readBlockPos();
      this.data = arg0_m435cc59522a22a3c.readInt();
      this.globalEvent = arg0_m435cc59522a22a3c.readBoolean();
   }

   @Override
   public PacketType<ClientboundLevelEventPacket> type() {
      return GamePacketTypes.CLIENTBOUND_LEVEL_EVENT;
   }

   public boolean isGlobalEvent() {
      return this.globalEvent;
   }

   public ClientboundLevelEventPacket(int arg0_m498ad389cf4a173a, BlockPos arg1_m498ad389cf4a173a, int arg2_m498ad389cf4a173a, boolean arg3_m498ad389cf4a173a) {
      this.type = arg0_m498ad389cf4a173a;
      this.pos = arg1_m498ad389cf4a173a.immutable();
      this.data = arg2_m498ad389cf4a173a;
      this.globalEvent = arg3_m498ad389cf4a173a;
   }

   public int getData() {
      return this.data;
   }

   public int getType() {
      return this.type;
   }

   private void write(FriendlyByteBuf arg0_m7cb23d7a8a37276e) {
      arg0_m7cb23d7a8a37276e.writeInt(this.type);
      arg0_m7cb23d7a8a37276e.writeBlockPos(this.pos);
      arg0_m7cb23d7a8a37276e.writeInt(this.data);
      arg0_m7cb23d7a8a37276e.writeBoolean(this.globalEvent);
   }

   public void handle(ClientGamePacketListener arg0_m2d63ff08bb84d34e) {
      arg0_m2d63ff08bb84d34e.handleLevelEvent(this);
   }
}
