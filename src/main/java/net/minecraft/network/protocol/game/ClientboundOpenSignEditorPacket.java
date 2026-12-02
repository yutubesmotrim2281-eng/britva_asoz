package net.minecraft.network.protocol.game;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;

public class ClientboundOpenSignEditorPacket implements Packet<ClientGamePacketListener> {
   public static final StreamCodec<FriendlyByteBuf, ClientboundOpenSignEditorPacket> STREAM_CODEC = Packet.codec(
      ClientboundOpenSignEditorPacket::write, ClientboundOpenSignEditorPacket::new
   );
   private final BlockPos pos;
   private final boolean isFrontText;

   private void write(FriendlyByteBuf arg0_m955e11ce5aa8f22f) {
      arg0_m955e11ce5aa8f22f.writeBlockPos(this.pos);
      arg0_m955e11ce5aa8f22f.writeBoolean(this.isFrontText);
   }

   public BlockPos getPos() {
      return this.pos;
   }

   public boolean isFrontText() {
      return this.isFrontText;
   }

   @Override
   public PacketType<ClientboundOpenSignEditorPacket> type() {
      return GamePacketTypes.CLIENTBOUND_OPEN_SIGN_EDITOR;
   }

   private ClientboundOpenSignEditorPacket(FriendlyByteBuf arg0_mc8038ee0a8cd6e72) {
      this.pos = arg0_mc8038ee0a8cd6e72.readBlockPos();
      this.isFrontText = arg0_mc8038ee0a8cd6e72.readBoolean();
   }

   public ClientboundOpenSignEditorPacket(BlockPos arg0_ma195c0361cdb213c, boolean arg1_ma195c0361cdb213c) {
      this.pos = arg0_ma195c0361cdb213c;
      this.isFrontText = arg1_ma195c0361cdb213c;
   }

   public void handle(ClientGamePacketListener arg0_m53732b74529d837b) {
      arg0_m53732b74529d837b.handleOpenSignEditor(this);
   }
}
