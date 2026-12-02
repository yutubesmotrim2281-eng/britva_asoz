package net.minecraft.network.protocol.common;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;

public class ServerboundPongPacket implements Packet<ServerCommonPacketListener> {
   public static final StreamCodec<FriendlyByteBuf, ServerboundPongPacket> STREAM_CODEC = Packet.codec(ServerboundPongPacket::write, ServerboundPongPacket::new);
   private final int id;

   public int getId() {
      return this.id;
   }

   public ServerboundPongPacket(int arg0_mb9f668259810ac2a) {
      this.id = arg0_mb9f668259810ac2a;
   }

   private ServerboundPongPacket(FriendlyByteBuf arg0_m0223898f82444c60) {
      this.id = arg0_m0223898f82444c60.readInt();
   }

   public void handle(ServerCommonPacketListener arg0_mfaa26f2b62b3ecd4) {
      arg0_mfaa26f2b62b3ecd4.handlePong(this);
   }

   private void write(FriendlyByteBuf arg0_m430e521e26618bda) {
      arg0_m430e521e26618bda.writeInt(this.id);
   }

   @Override
   public PacketType<ServerboundPongPacket> type() {
      return CommonPacketTypes.SERVERBOUND_PONG;
   }
}
