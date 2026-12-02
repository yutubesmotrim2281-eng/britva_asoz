package net.minecraft.network.protocol.game;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.world.item.ItemStack;

public class ClientboundContainerSetSlotPacket implements Packet<ClientGamePacketListener> {
   public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundContainerSetSlotPacket> STREAM_CODEC = Packet.codec(
      ClientboundContainerSetSlotPacket::write, ClientboundContainerSetSlotPacket::new
   );
   private final int containerId;
   private final int stateId;
   private final int slot;
   private final ItemStack itemStack;

   public void handle(ClientGamePacketListener arg0_mbc06ea5a174f431f) {
      arg0_mbc06ea5a174f431f.handleContainerSetSlot(this);
   }

   public ItemStack getItem() {
      return this.itemStack;
   }

   public int getStateId() {
      return this.stateId;
   }

   public int getContainerId() {
      return this.containerId;
   }

   private void write(RegistryFriendlyByteBuf arg0_m644fc3e334e4d081) {
      arg0_m644fc3e334e4d081.writeContainerId(this.containerId);
      arg0_m644fc3e334e4d081.writeVarInt(this.stateId);
      arg0_m644fc3e334e4d081.writeShort(this.slot);
      ItemStack.OPTIONAL_STREAM_CODEC.encode(arg0_m644fc3e334e4d081, this.itemStack);
   }

   private ClientboundContainerSetSlotPacket(RegistryFriendlyByteBuf arg0_m545d8f67bf535d7b) {
      this.containerId = arg0_m545d8f67bf535d7b.readContainerId();
      this.stateId = arg0_m545d8f67bf535d7b.readVarInt();
      this.slot = arg0_m545d8f67bf535d7b.readShort();
      this.itemStack = ItemStack.OPTIONAL_STREAM_CODEC.decode(arg0_m545d8f67bf535d7b);
   }

   public ClientboundContainerSetSlotPacket(
      int arg0_m97360c911d4dcdc1, int arg1_m97360c911d4dcdc1, int arg2_m97360c911d4dcdc1, ItemStack arg3_m97360c911d4dcdc1
   ) {
      this.containerId = arg0_m97360c911d4dcdc1;
      this.stateId = arg1_m97360c911d4dcdc1;
      this.slot = arg2_m97360c911d4dcdc1;
      this.itemStack = arg3_m97360c911d4dcdc1.copy();
   }

   @Override
   public PacketType<ClientboundContainerSetSlotPacket> type() {
      return GamePacketTypes.CLIENTBOUND_CONTAINER_SET_SLOT;
   }

   public int getSlot() {
      return this.slot;
   }
}
