package net.minecraft.network.protocol.game;

import java.util.List;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.world.item.ItemStack;

public class ClientboundContainerSetContentPacket implements Packet<ClientGamePacketListener> {
   public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundContainerSetContentPacket> STREAM_CODEC = Packet.codec(
      ClientboundContainerSetContentPacket::write, ClientboundContainerSetContentPacket::new
   );
   private final int containerId;
   private final int stateId;
   private final List<ItemStack> items;
   private final ItemStack carriedItem;

   public ItemStack getCarriedItem() {
      return this.carriedItem;
   }

   public void handle(ClientGamePacketListener arg0_m2c52f5a9023c851d) {
      arg0_m2c52f5a9023c851d.handleContainerContent(this);
   }

   public ClientboundContainerSetContentPacket(
      int arg0_m341751bdbcb0e8b5, int arg1_m341751bdbcb0e8b5, NonNullList<ItemStack> arg2_m341751bdbcb0e8b5, ItemStack arg3_m341751bdbcb0e8b5
   ) {
      this.containerId = arg0_m341751bdbcb0e8b5;
      this.stateId = arg1_m341751bdbcb0e8b5;
      this.items = NonNullList.withSize(arg2_m341751bdbcb0e8b5.size(), ItemStack.EMPTY);

      for (int local5_1_m341751bdbcb0e8b5 = 0; local5_1_m341751bdbcb0e8b5 < arg2_m341751bdbcb0e8b5.size(); local5_1_m341751bdbcb0e8b5++) {
         this.items.set(local5_1_m341751bdbcb0e8b5, arg2_m341751bdbcb0e8b5.get(local5_1_m341751bdbcb0e8b5).copy());
      }

      this.carriedItem = arg3_m341751bdbcb0e8b5.copy();
   }

   public List<ItemStack> getItems() {
      return this.items;
   }

   private void write(RegistryFriendlyByteBuf arg0_mda36af2704a22af1) {
      arg0_mda36af2704a22af1.writeContainerId(this.containerId);
      arg0_mda36af2704a22af1.writeVarInt(this.stateId);
      ItemStack.OPTIONAL_LIST_STREAM_CODEC.encode(arg0_mda36af2704a22af1, this.items);
      ItemStack.OPTIONAL_STREAM_CODEC.encode(arg0_mda36af2704a22af1, this.carriedItem);
   }

   public int getContainerId() {
      return this.containerId;
   }

   private ClientboundContainerSetContentPacket(RegistryFriendlyByteBuf arg0_m04891f75aa791cf9) {
      this.containerId = arg0_m04891f75aa791cf9.readContainerId();
      this.stateId = arg0_m04891f75aa791cf9.readVarInt();
      this.items = ItemStack.OPTIONAL_LIST_STREAM_CODEC.decode(arg0_m04891f75aa791cf9);
      this.carriedItem = ItemStack.OPTIONAL_STREAM_CODEC.decode(arg0_m04891f75aa791cf9);
   }

   public int getStateId() {
      return this.stateId;
   }

   @Override
   public PacketType<ClientboundContainerSetContentPacket> type() {
      return GamePacketTypes.CLIENTBOUND_CONTAINER_SET_CONTENT;
   }
}
