package net.minecraft.network.protocol.game;

import com.google.common.collect.Lists;
import com.mojang.datafixers.util.Pair;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

public class ClientboundSetEquipmentPacket implements Packet<ClientGamePacketListener> {
   public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundSetEquipmentPacket> STREAM_CODEC = Packet.codec(
      ClientboundSetEquipmentPacket::write, ClientboundSetEquipmentPacket::new
   );
   private static final byte CONTINUE_MASK = -128;
   private final int entity;
   private final List<Pair<EquipmentSlot, ItemStack>> slots;

   public void handle(ClientGamePacketListener arg0_m502f7292f5b18aa2) {
      arg0_m502f7292f5b18aa2.handleSetEquipment(this);
   }

   @Override
   public PacketType<ClientboundSetEquipmentPacket> type() {
      return GamePacketTypes.CLIENTBOUND_SET_EQUIPMENT;
   }

   private void write(RegistryFriendlyByteBuf arg0_m7fd3f645cb126d88) {
      arg0_m7fd3f645cb126d88.writeVarInt(this.entity);
      int local2_1_m7fd3f645cb126d88 = this.slots.size();

      for (int local3_2_m7fd3f645cb126d88 = 0; local3_2_m7fd3f645cb126d88 < local2_1_m7fd3f645cb126d88; local3_2_m7fd3f645cb126d88++) {
         Pair<EquipmentSlot, ItemStack> local4_3_m7fd3f645cb126d88 = this.slots.get(local3_2_m7fd3f645cb126d88);
         EquipmentSlot local5_4_m7fd3f645cb126d88 = local4_3_m7fd3f645cb126d88.getFirst();
         boolean local6_7_m7fd3f645cb126d88 = local3_2_m7fd3f645cb126d88 != local2_1_m7fd3f645cb126d88 - 1;
         int local7_8_m7fd3f645cb126d88 = local5_4_m7fd3f645cb126d88.ordinal();
         arg0_m7fd3f645cb126d88.writeByte(local6_7_m7fd3f645cb126d88 ? local7_8_m7fd3f645cb126d88 | -128 : local7_8_m7fd3f645cb126d88);
         ItemStack.OPTIONAL_STREAM_CODEC.encode(arg0_m7fd3f645cb126d88, local4_3_m7fd3f645cb126d88.getSecond());
      }
   }

   public List<Pair<EquipmentSlot, ItemStack>> getSlots() {
      return this.slots;
   }

   public int getEntity() {
      return this.entity;
   }

   private ClientboundSetEquipmentPacket(RegistryFriendlyByteBuf arg0_m502685f0c24eddc4) {
      this.entity = arg0_m502685f0c24eddc4.readVarInt();
      this.slots = Lists.newArrayList();

      int local2_2_m502685f0c24eddc4;
      do {
         local2_2_m502685f0c24eddc4 = arg0_m502685f0c24eddc4.readByte();
         EquipmentSlot local3_3_m502685f0c24eddc4 = EquipmentSlot.VALUES.get(local2_2_m502685f0c24eddc4 & 127);
         ItemStack local4_4_m502685f0c24eddc4 = ItemStack.OPTIONAL_STREAM_CODEC.decode(arg0_m502685f0c24eddc4);
         this.slots.add(Pair.of(local3_3_m502685f0c24eddc4, local4_4_m502685f0c24eddc4));
      } while ((local2_2_m502685f0c24eddc4 & -128) != 0);
   }

   public ClientboundSetEquipmentPacket(int arg0_m7cf6b18650feed71, List<Pair<EquipmentSlot, ItemStack>> arg1_m7cf6b18650feed71) {
      this.entity = arg0_m7cf6b18650feed71;
      this.slots = arg1_m7cf6b18650feed71;
   }
}
