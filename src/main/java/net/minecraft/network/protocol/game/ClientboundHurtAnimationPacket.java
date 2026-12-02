package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.world.entity.LivingEntity;

public record ClientboundHurtAnimationPacket(int id, float yaw) implements Packet<ClientGamePacketListener> {
   public static final StreamCodec<FriendlyByteBuf, ClientboundHurtAnimationPacket> STREAM_CODEC = Packet.codec(
      ClientboundHurtAnimationPacket::write, ClientboundHurtAnimationPacket::new
   );

   private void write(FriendlyByteBuf arg0_mb6ecfc69f135d594) {
      arg0_mb6ecfc69f135d594.writeVarInt(this.id);
      arg0_mb6ecfc69f135d594.writeFloat(this.yaw);
   }

   @Override
   public PacketType<ClientboundHurtAnimationPacket> type() {
      return GamePacketTypes.CLIENTBOUND_HURT_ANIMATION;
   }

   public void handle(ClientGamePacketListener arg0_mb1dc84e89cb0d24c) {
      arg0_mb1dc84e89cb0d24c.handleHurtAnimation(this);
   }

   private ClientboundHurtAnimationPacket(FriendlyByteBuf arg0_m24f9c4111617dc06) {
      this(arg0_m24f9c4111617dc06.readVarInt(), arg0_m24f9c4111617dc06.readFloat());
   }

   public ClientboundHurtAnimationPacket(LivingEntity arg0_m9de2c220d1be72de) {
      this(arg0_m9de2c220d1be72de.getId(), arg0_m9de2c220d1be72de.getHurtDir());
   }
}
