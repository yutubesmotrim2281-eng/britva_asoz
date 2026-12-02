package net.minecraft.network.protocol.game;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.resources.ResourceLocation;

public record ClientboundCooldownPacket(ResourceLocation cooldownGroup, int duration) implements Packet<ClientGamePacketListener> {
   public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundCooldownPacket> STREAM_CODEC = StreamCodec.composite(
      ResourceLocation.STREAM_CODEC,
      ClientboundCooldownPacket::cooldownGroup,
      ByteBufCodecs.VAR_INT,
      ClientboundCooldownPacket::duration,
      ClientboundCooldownPacket::new
   );

   public void handle(ClientGamePacketListener arg0_m42390875b513c7f6) {
      arg0_m42390875b513c7f6.handleItemCooldown(this);
   }

   @Override
   public PacketType<ClientboundCooldownPacket> type() {
      return GamePacketTypes.CLIENTBOUND_COOLDOWN;
   }
}
