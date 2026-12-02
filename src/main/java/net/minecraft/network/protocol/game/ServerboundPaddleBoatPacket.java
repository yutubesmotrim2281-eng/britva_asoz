package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;

public class ServerboundPaddleBoatPacket implements Packet<ServerGamePacketListener> {
   public static final StreamCodec<FriendlyByteBuf, ServerboundPaddleBoatPacket> STREAM_CODEC = Packet.codec(
      ServerboundPaddleBoatPacket::write, ServerboundPaddleBoatPacket::new
   );
   private final boolean left;
   private final boolean right;

   public boolean getLeft() {
      return this.left;
   }

   public ServerboundPaddleBoatPacket(boolean arg0_m321462d507d6b7d3, boolean arg1_m321462d507d6b7d3) {
      this.left = arg0_m321462d507d6b7d3;
      this.right = arg1_m321462d507d6b7d3;
   }

   private ServerboundPaddleBoatPacket(FriendlyByteBuf arg0_m6ae4230df1fdd19c) {
      this.left = arg0_m6ae4230df1fdd19c.readBoolean();
      this.right = arg0_m6ae4230df1fdd19c.readBoolean();
   }

   public void handle(ServerGamePacketListener arg0_m3348934127ba87f9) {
      arg0_m3348934127ba87f9.handlePaddleBoat(this);
   }

   @Override
   public PacketType<ServerboundPaddleBoatPacket> type() {
      return GamePacketTypes.SERVERBOUND_PADDLE_BOAT;
   }

   private void write(FriendlyByteBuf arg0_m937ed764f8d3a971) {
      arg0_m937ed764f8d3a971.writeBoolean(this.left);
      arg0_m937ed764f8d3a971.writeBoolean(this.right);
   }

   public boolean getRight() {
      return this.right;
   }
}
