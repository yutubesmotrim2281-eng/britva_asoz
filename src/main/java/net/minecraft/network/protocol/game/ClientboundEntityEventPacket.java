package net.minecraft.network.protocol.game;

import javax.annotation.Nullable;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

public class ClientboundEntityEventPacket implements Packet<ClientGamePacketListener> {
   public static final StreamCodec<FriendlyByteBuf, ClientboundEntityEventPacket> STREAM_CODEC = Packet.codec(
      ClientboundEntityEventPacket::write, ClientboundEntityEventPacket::new
   );
   private final int entityId;
   private final byte eventId;

   private ClientboundEntityEventPacket(FriendlyByteBuf arg0_mfd6cbe466df8f790) {
      this.entityId = arg0_mfd6cbe466df8f790.readInt();
      this.eventId = arg0_mfd6cbe466df8f790.readByte();
   }

   public void handle(ClientGamePacketListener arg0_m6d3e842c8df3b4a6) {
      arg0_m6d3e842c8df3b4a6.handleEntityEvent(this);
   }

   @Nullable
   public Entity getEntity(Level arg0_md667c795e5b1ca60) {
      return arg0_md667c795e5b1ca60.getEntity(this.entityId);
   }

   public ClientboundEntityEventPacket(Entity arg0_md762ff676bf35ecb, byte arg1_md762ff676bf35ecb) {
      this.entityId = arg0_md762ff676bf35ecb.getId();
      this.eventId = arg1_md762ff676bf35ecb;
   }

   private void write(FriendlyByteBuf arg0_m50d883bc0b1a291f) {
      arg0_m50d883bc0b1a291f.writeInt(this.entityId);
      arg0_m50d883bc0b1a291f.writeByte(this.eventId);
   }

   public byte getEventId() {
      return this.eventId;
   }

   @Override
   public PacketType<ClientboundEntityEventPacket> type() {
      return GamePacketTypes.CLIENTBOUND_ENTITY_EVENT;
   }
}
