package net.minecraft.network.protocol.game;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;

public record ClientboundRespawnPacket(CommonPlayerSpawnInfo commonPlayerSpawnInfo, byte dataToKeep) implements Packet<ClientGamePacketListener> {
   public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundRespawnPacket> STREAM_CODEC = Packet.codec(
      ClientboundRespawnPacket::write, ClientboundRespawnPacket::new
   );
   public static final byte KEEP_ATTRIBUTE_MODIFIERS = 1;
   public static final byte KEEP_ENTITY_DATA = 2;
   public static final byte KEEP_ALL_DATA = 3;

   public void handle(ClientGamePacketListener arg0_m80b1804abdb8666b) {
      arg0_m80b1804abdb8666b.handleRespawn(this);
   }

   private void write(RegistryFriendlyByteBuf arg0_m1355da6aee4256da) {
      this.commonPlayerSpawnInfo.write(arg0_m1355da6aee4256da);
      arg0_m1355da6aee4256da.writeByte(this.dataToKeep);
   }

   @Override
   public PacketType<ClientboundRespawnPacket> type() {
      return GamePacketTypes.CLIENTBOUND_RESPAWN;
   }

   public boolean shouldKeep(byte arg0_m49164994a4ec7250) {
      return (this.dataToKeep & arg0_m49164994a4ec7250) != 0;
   }

   private ClientboundRespawnPacket(RegistryFriendlyByteBuf arg0_m298a6619aa61c5df) {
      this(new CommonPlayerSpawnInfo(arg0_m298a6619aa61c5df), arg0_m298a6619aa61c5df.readByte());
   }
}
