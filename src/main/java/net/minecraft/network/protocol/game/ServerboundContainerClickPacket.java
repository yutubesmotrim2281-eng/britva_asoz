package net.minecraft.network.protocol.game;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMaps;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;

public class ServerboundContainerClickPacket implements Packet<ServerGamePacketListener> {
   public static final StreamCodec<RegistryFriendlyByteBuf, ServerboundContainerClickPacket> STREAM_CODEC = Packet.codec(
      ServerboundContainerClickPacket::write, ServerboundContainerClickPacket::new
   );
   private static final int MAX_SLOT_COUNT = 128;
   private static final StreamCodec<RegistryFriendlyByteBuf, Int2ObjectMap<ItemStack>> SLOTS_STREAM_CODEC = ByteBufCodecs.map(
      Int2ObjectOpenHashMap::new, ByteBufCodecs.SHORT.map(Short::intValue, Integer::shortValue), ItemStack.OPTIONAL_STREAM_CODEC, 128
   );
   private final int containerId;
   private final int stateId;
   private final int slotNum;
   private final int buttonNum;
   private final ClickType clickType;
   private final ItemStack carriedItem;
   private final Int2ObjectMap<ItemStack> changedSlots;

   public int getButtonNum() {
      return this.buttonNum;
   }

   @Override
   public PacketType<ServerboundContainerClickPacket> type() {
      return GamePacketTypes.SERVERBOUND_CONTAINER_CLICK;
   }

   public void handle(ServerGamePacketListener arg0_m6e89192b01b80a55) {
      arg0_m6e89192b01b80a55.handleContainerClick(this);
   }

   public ServerboundContainerClickPacket(
      int arg0_mf886e327ce254103,
      int arg1_mf886e327ce254103,
      int arg2_mf886e327ce254103,
      int arg3_mf886e327ce254103,
      ClickType arg4_mf886e327ce254103,
      ItemStack arg5_mf886e327ce254103,
      Int2ObjectMap<ItemStack> arg6_mf886e327ce254103
   ) {
      this.containerId = arg0_mf886e327ce254103;
      this.stateId = arg1_mf886e327ce254103;
      this.slotNum = arg2_mf886e327ce254103;
      this.buttonNum = arg3_mf886e327ce254103;
      this.clickType = arg4_mf886e327ce254103;
      this.carriedItem = arg5_mf886e327ce254103;
      this.changedSlots = Int2ObjectMaps.unmodifiable(arg6_mf886e327ce254103);
   }

   public Int2ObjectMap<ItemStack> getChangedSlots() {
      return this.changedSlots;
   }

   private ServerboundContainerClickPacket(RegistryFriendlyByteBuf arg0_m82d02e4fae6d93ce) {
      this.containerId = arg0_m82d02e4fae6d93ce.readContainerId();
      this.stateId = arg0_m82d02e4fae6d93ce.readVarInt();
      this.slotNum = arg0_m82d02e4fae6d93ce.readShort();
      this.buttonNum = arg0_m82d02e4fae6d93ce.readByte();
      this.clickType = arg0_m82d02e4fae6d93ce.readEnum(ClickType.class);
      this.changedSlots = Int2ObjectMaps.unmodifiable(SLOTS_STREAM_CODEC.decode(arg0_m82d02e4fae6d93ce));
      this.carriedItem = ItemStack.OPTIONAL_STREAM_CODEC.decode(arg0_m82d02e4fae6d93ce);
   }

   public int getContainerId() {
      return this.containerId;
   }

   public ClickType getClickType() {
      return this.clickType;
   }

   private void write(RegistryFriendlyByteBuf arg0_m06a2e05d4dec8979) {
      arg0_m06a2e05d4dec8979.writeContainerId(this.containerId);
      arg0_m06a2e05d4dec8979.writeVarInt(this.stateId);
      arg0_m06a2e05d4dec8979.writeShort(this.slotNum);
      arg0_m06a2e05d4dec8979.writeByte(this.buttonNum);
      arg0_m06a2e05d4dec8979.writeEnum(this.clickType);
      SLOTS_STREAM_CODEC.encode(arg0_m06a2e05d4dec8979, this.changedSlots);
      ItemStack.OPTIONAL_STREAM_CODEC.encode(arg0_m06a2e05d4dec8979, this.carriedItem);
   }

   public int getStateId() {
      return this.stateId;
   }

   public ItemStack getCarriedItem() {
      return this.carriedItem;
   }

   public int getSlotNum() {
      return this.slotNum;
   }
}
