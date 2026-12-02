package net.minecraft.network.protocol.game;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.syncher.SynchedEntityData;

public record ClientboundSetEntityDataPacket(int id, List<SynchedEntityData.DataValue<?>> packedItems) implements Packet<ClientGamePacketListener> {
   public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundSetEntityDataPacket> STREAM_CODEC = Packet.codec(
      ClientboundSetEntityDataPacket::write, ClientboundSetEntityDataPacket::new
   );
   public static final int EOF_MARKER = 255;

   private void write(RegistryFriendlyByteBuf arg0_mc550331853735adf) {
      arg0_mc550331853735adf.writeVarInt(this.id);
      pack(this.packedItems, arg0_mc550331853735adf);
   }

   private ClientboundSetEntityDataPacket(RegistryFriendlyByteBuf arg0_m642300267728c2d3) {
      this(arg0_m642300267728c2d3.readVarInt(), unpack(arg0_m642300267728c2d3));
   }

   public void handle(ClientGamePacketListener arg0_mfa12fff7965ff11a) {
      arg0_mfa12fff7965ff11a.handleSetEntityData(this);
   }

   private static List<SynchedEntityData.DataValue<?>> unpack(RegistryFriendlyByteBuf arg0_m73e1e7a08dbd07ad) {
      List<SynchedEntityData.DataValue<?>> local1_1_m73e1e7a08dbd07ad = new ArrayList<>();

      int local2_2_m73e1e7a08dbd07ad;
      while ((local2_2_m73e1e7a08dbd07ad = arg0_m73e1e7a08dbd07ad.readUnsignedByte()) != 255) {
         local1_1_m73e1e7a08dbd07ad.add(SynchedEntityData.DataValue.read(arg0_m73e1e7a08dbd07ad, local2_2_m73e1e7a08dbd07ad));
      }

      return local1_1_m73e1e7a08dbd07ad;
   }

   private static void pack(List<SynchedEntityData.DataValue<?>> arg0_m511adf43f7f5a5c4, RegistryFriendlyByteBuf arg1_m511adf43f7f5a5c4) {
      for (SynchedEntityData.DataValue<?> local3_2_m511adf43f7f5a5c4 : arg0_m511adf43f7f5a5c4) {
         local3_2_m511adf43f7f5a5c4.write(arg1_m511adf43f7f5a5c4);
      }

      arg1_m511adf43f7f5a5c4.writeByte(255);
   }

   @Override
   public PacketType<ClientboundSetEntityDataPacket> type() {
      return GamePacketTypes.CLIENTBOUND_SET_ENTITY_DATA;
   }
}
