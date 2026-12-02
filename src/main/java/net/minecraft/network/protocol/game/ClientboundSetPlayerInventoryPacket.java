package net.minecraft.network.protocol.game;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.world.item.ItemStack;

public record ClientboundSetPlayerInventoryPacket(int slot, ItemStack contents) implements Packet<ClientGamePacketListener> {
   public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundSetPlayerInventoryPacket> STREAM_CODEC = StreamCodec.composite(
      ByteBufCodecs.VAR_INT,
      ClientboundSetPlayerInventoryPacket::slot,
      ItemStack.OPTIONAL_STREAM_CODEC,
      ClientboundSetPlayerInventoryPacket::contents,
      ClientboundSetPlayerInventoryPacket::new
   );

   public void handle(ClientGamePacketListener arg0_m39430365b08046a8) {
      arg0_m39430365b08046a8.handleSetPlayerInventory(this);
   }

   @Override
   public PacketType<ClientboundSetPlayerInventoryPacket> type() {
      return GamePacketTypes.CLIENTBOUND_SET_PLAYER_INVENTORY;
   }
}
