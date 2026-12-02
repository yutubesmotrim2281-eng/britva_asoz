package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.world.entity.Entity;

public class ClientboundAnimatePacket implements Packet<ClientGamePacketListener> {
   public static final StreamCodec<FriendlyByteBuf, ClientboundAnimatePacket> STREAM_CODEC = Packet.codec(
      ClientboundAnimatePacket::write, ClientboundAnimatePacket::new
   );
   public static final int SWING_MAIN_HAND = 0;
   public static final int WAKE_UP = 2;
   public static final int SWING_OFF_HAND = 3;
   public static final int CRITICAL_HIT = 4;
   public static final int MAGIC_CRITICAL_HIT = 5;
   private final int id;
   private final int action;

   public int getId() {
      return this.id;
   }

   private ClientboundAnimatePacket(FriendlyByteBuf arg0_m2573d20ab18e5d6d) {
      this.id = arg0_m2573d20ab18e5d6d.readVarInt();
      this.action = arg0_m2573d20ab18e5d6d.readUnsignedByte();
   }

   public ClientboundAnimatePacket(Entity arg0_m43bd18e11e7593e9, int arg1_m43bd18e11e7593e9) {
      this.id = arg0_m43bd18e11e7593e9.getId();
      this.action = arg1_m43bd18e11e7593e9;
   }

   private void write(FriendlyByteBuf arg0_m0f0b341adb2dbb26) {
      arg0_m0f0b341adb2dbb26.writeVarInt(this.id);
      arg0_m0f0b341adb2dbb26.writeByte(this.action);
   }

   public int getAction() {
      return this.action;
   }

   @Override
   public PacketType<ClientboundAnimatePacket> type() {
      return GamePacketTypes.CLIENTBOUND_ANIMATE;
   }

   public void handle(ClientGamePacketListener arg0_ma1742fa2aa534ea1) {
      arg0_ma1742fa2aa534ea1.handleAnimate(this);
   }
}
