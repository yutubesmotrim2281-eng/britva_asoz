package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;

public class ServerboundSelectTradePacket implements Packet<ServerGamePacketListener> {
   public static final StreamCodec<FriendlyByteBuf, ServerboundSelectTradePacket> STREAM_CODEC = Packet.codec(
      ServerboundSelectTradePacket::write, ServerboundSelectTradePacket::new
   );
   private final int item;

   public ServerboundSelectTradePacket(int arg0_mf521e903a28730b0) {
      this.item = arg0_mf521e903a28730b0;
   }

   private ServerboundSelectTradePacket(FriendlyByteBuf arg0_m018b31e673c0624c) {
      this.item = arg0_m018b31e673c0624c.readVarInt();
   }

   public void handle(ServerGamePacketListener arg0_mb9142257f44686d2) {
      arg0_mb9142257f44686d2.handleSelectTrade(this);
   }

   public int getItem() {
      return this.item;
   }

   private void write(FriendlyByteBuf arg0_m5691d2809b1877a3) {
      arg0_m5691d2809b1877a3.writeVarInt(this.item);
   }

   @Override
   public PacketType<ServerboundSelectTradePacket> type() {
      return GamePacketTypes.SERVERBOUND_SELECT_TRADE;
   }
}
