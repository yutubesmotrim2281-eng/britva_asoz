package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;

public class ClientboundProjectilePowerPacket implements Packet<ClientGamePacketListener> {
   public static final StreamCodec<FriendlyByteBuf, ClientboundProjectilePowerPacket> STREAM_CODEC = Packet.codec(
      ClientboundProjectilePowerPacket::write, ClientboundProjectilePowerPacket::new
   );
   private final int id;
   private final double accelerationPower;

   private void write(FriendlyByteBuf arg0_mac815721db370e01) {
      arg0_mac815721db370e01.writeVarInt(this.id);
      arg0_mac815721db370e01.writeDouble(this.accelerationPower);
   }

   @Override
   public PacketType<ClientboundProjectilePowerPacket> type() {
      return GamePacketTypes.CLIENTBOUND_PROJECTILE_POWER;
   }

   private ClientboundProjectilePowerPacket(FriendlyByteBuf arg0_m6182ad67c3b216bd) {
      this.id = arg0_m6182ad67c3b216bd.readVarInt();
      this.accelerationPower = arg0_m6182ad67c3b216bd.readDouble();
   }

   public ClientboundProjectilePowerPacket(int arg0_m197785c475495b6e, double arg1_m197785c475495b6e) {
      this.id = arg0_m197785c475495b6e;
      this.accelerationPower = arg1_m197785c475495b6e;
   }

   public void handle(ClientGamePacketListener arg0_m4277add5d824822c) {
      arg0_m4277add5d824822c.handleProjectilePowerPacket(this);
   }

   public double getAccelerationPower() {
      return this.accelerationPower;
   }

   public int getId() {
      return this.id;
   }
}
