package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;

public class ClientboundHorseScreenOpenPacket implements Packet<ClientGamePacketListener> {
   public static final StreamCodec<FriendlyByteBuf, ClientboundHorseScreenOpenPacket> STREAM_CODEC = Packet.codec(
      ClientboundHorseScreenOpenPacket::write, ClientboundHorseScreenOpenPacket::new
   );
   private final int containerId;
   private final int inventoryColumns;
   private final int entityId;

   public int getContainerId() {
      return this.containerId;
   }

   public void handle(ClientGamePacketListener arg0_md88907ec727c3a77) {
      arg0_md88907ec727c3a77.handleHorseScreenOpen(this);
   }

   public ClientboundHorseScreenOpenPacket(int arg0_md4e2ab44c4f1c7fb, int arg1_md4e2ab44c4f1c7fb, int arg2_md4e2ab44c4f1c7fb) {
      this.containerId = arg0_md4e2ab44c4f1c7fb;
      this.inventoryColumns = arg1_md4e2ab44c4f1c7fb;
      this.entityId = arg2_md4e2ab44c4f1c7fb;
   }

   private void write(FriendlyByteBuf arg0_m7a2926f6493b8b5a) {
      arg0_m7a2926f6493b8b5a.writeContainerId(this.containerId);
      arg0_m7a2926f6493b8b5a.writeVarInt(this.inventoryColumns);
      arg0_m7a2926f6493b8b5a.writeInt(this.entityId);
   }

   private ClientboundHorseScreenOpenPacket(FriendlyByteBuf arg0_mc7fd70ad47b66501) {
      this.containerId = arg0_mc7fd70ad47b66501.readContainerId();
      this.inventoryColumns = arg0_mc7fd70ad47b66501.readVarInt();
      this.entityId = arg0_mc7fd70ad47b66501.readInt();
   }

   public int getInventoryColumns() {
      return this.inventoryColumns;
   }

   @Override
   public PacketType<ClientboundHorseScreenOpenPacket> type() {
      return GamePacketTypes.CLIENTBOUND_HORSE_SCREEN_OPEN;
   }

   public int getEntityId() {
      return this.entityId;
   }
}
