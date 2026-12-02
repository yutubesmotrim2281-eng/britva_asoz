package net.minecraft.network.protocol.game;

import javax.annotation.Nullable;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

public record ClientboundRemoveMobEffectPacket(int entityId, Holder<MobEffect> effect) implements Packet<ClientGamePacketListener> {
   public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundRemoveMobEffectPacket> STREAM_CODEC = StreamCodec.composite(
      ByteBufCodecs.VAR_INT,
      ClientboundRemoveMobEffectPacket::entityId,
      MobEffect.STREAM_CODEC,
      ClientboundRemoveMobEffectPacket::effect,
      ClientboundRemoveMobEffectPacket::new
   );

   @Override
   public PacketType<ClientboundRemoveMobEffectPacket> type() {
      return GamePacketTypes.CLIENTBOUND_REMOVE_MOB_EFFECT;
   }

   public void handle(ClientGamePacketListener arg0_m385507a021808ff9) {
      arg0_m385507a021808ff9.handleRemoveMobEffect(this);
   }

   @Nullable
   public Entity getEntity(Level arg0_ma9926a83867d63aa) {
      return arg0_ma9926a83867d63aa.getEntity(this.entityId);
   }
}
