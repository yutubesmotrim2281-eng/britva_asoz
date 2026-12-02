package net.minecraft.network.protocol.game;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.world.inventory.MenuType;

public class ClientboundOpenScreenPacket implements Packet<ClientGamePacketListener> {
   public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundOpenScreenPacket> STREAM_CODEC = StreamCodec.composite(
      ByteBufCodecs.CONTAINER_ID,
      ClientboundOpenScreenPacket::getContainerId,
      ByteBufCodecs.registry(Registries.MENU),
      ClientboundOpenScreenPacket::getType,
      ComponentSerialization.TRUSTED_STREAM_CODEC,
      ClientboundOpenScreenPacket::getTitle,
      ClientboundOpenScreenPacket::new
   );
   private final int containerId;
   private final MenuType<?> type;
   private final Component title;

   public ClientboundOpenScreenPacket(int arg0_m317e515488deb5f5, MenuType<?> arg1_m317e515488deb5f5, Component arg2_m317e515488deb5f5) {
      this.containerId = arg0_m317e515488deb5f5;
      this.type = arg1_m317e515488deb5f5;
      this.title = arg2_m317e515488deb5f5;
   }

   public MenuType<?> getType() {
      return this.type;
   }

   @Override
   public PacketType<ClientboundOpenScreenPacket> type() {
      return GamePacketTypes.CLIENTBOUND_OPEN_SCREEN;
   }

   public void handle(ClientGamePacketListener arg0_mc701dc55bb13ec45) {
      arg0_mc701dc55bb13ec45.handleOpenScreen(this);
   }

   public Component getTitle() {
      return this.title;
   }

   public int getContainerId() {
      return this.containerId;
   }
}
