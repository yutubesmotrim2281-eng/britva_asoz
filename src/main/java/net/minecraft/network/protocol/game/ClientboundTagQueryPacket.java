package net.minecraft.network.protocol.game;

import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;

public class ClientboundTagQueryPacket implements Packet<ClientGamePacketListener> {
   public static final StreamCodec<FriendlyByteBuf, ClientboundTagQueryPacket> STREAM_CODEC = Packet.codec(
      ClientboundTagQueryPacket::write, ClientboundTagQueryPacket::new
   );
   private final int transactionId;
   @Nullable
   private final CompoundTag tag;

   @Nullable
   public CompoundTag getTag() {
      return this.tag;
   }

   public ClientboundTagQueryPacket(int arg0_m57e994cdda784c1d, @Nullable CompoundTag arg1_m57e994cdda784c1d) {
      this.transactionId = arg0_m57e994cdda784c1d;
      this.tag = arg1_m57e994cdda784c1d;
   }

   private void write(FriendlyByteBuf arg0_m7c9c3ecea25050ae) {
      arg0_m7c9c3ecea25050ae.writeVarInt(this.transactionId);
      arg0_m7c9c3ecea25050ae.writeNbt(this.tag);
   }

   private ClientboundTagQueryPacket(FriendlyByteBuf arg0_m4e12a26775bbd393) {
      this.transactionId = arg0_m4e12a26775bbd393.readVarInt();
      this.tag = arg0_m4e12a26775bbd393.readNbt();
   }

   @Override
   public PacketType<ClientboundTagQueryPacket> type() {
      return GamePacketTypes.CLIENTBOUND_TAG_QUERY;
   }

   @Override
   public boolean isSkippable() {
      return true;
   }

   public void handle(ClientGamePacketListener arg0_mad69424fe4637955) {
      arg0_mad69424fe4637955.handleTagQueryPacket(this);
   }

   public int getTransactionId() {
      return this.transactionId;
   }
}
