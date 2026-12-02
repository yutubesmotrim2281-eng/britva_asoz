package net.minecraft.network.protocol.game;

import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public record ClientboundDamageEventPacket(int entityId, Holder<DamageType> sourceType, int sourceCauseId, int sourceDirectId, Optional<Vec3> sourcePosition)
   implements Packet<ClientGamePacketListener> {
   public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundDamageEventPacket> STREAM_CODEC = Packet.codec(
      ClientboundDamageEventPacket::write, ClientboundDamageEventPacket::new
   );

   private static int readOptionalEntityId(FriendlyByteBuf arg0_m0ed3c4623f929333) {
      return arg0_m0ed3c4623f929333.readVarInt() - 1;
   }

   private static void writeOptionalEntityId(FriendlyByteBuf arg0_m734870527ee495d2, int arg1_m734870527ee495d2) {
      arg0_m734870527ee495d2.writeVarInt(arg1_m734870527ee495d2 + 1);
   }

   public ClientboundDamageEventPacket(Entity arg0_m110bab7b5219ec7b, DamageSource arg1_m110bab7b5219ec7b) {
      this(
         arg0_m110bab7b5219ec7b.getId(),
         arg1_m110bab7b5219ec7b.typeHolder(),
         arg1_m110bab7b5219ec7b.getEntity() != null ? arg1_m110bab7b5219ec7b.getEntity().getId() : -1,
         arg1_m110bab7b5219ec7b.getDirectEntity() != null ? arg1_m110bab7b5219ec7b.getDirectEntity().getId() : -1,
         Optional.ofNullable(arg1_m110bab7b5219ec7b.sourcePositionRaw())
      );
   }

   @Override
   public PacketType<ClientboundDamageEventPacket> type() {
      return GamePacketTypes.CLIENTBOUND_DAMAGE_EVENT;
   }

   private ClientboundDamageEventPacket(RegistryFriendlyByteBuf arg0_m4fd80bdf1955a341) {
      this(
         arg0_m4fd80bdf1955a341.readVarInt(),
         DamageType.STREAM_CODEC.decode(arg0_m4fd80bdf1955a341),
         readOptionalEntityId(arg0_m4fd80bdf1955a341),
         readOptionalEntityId(arg0_m4fd80bdf1955a341),
         arg0_m4fd80bdf1955a341.readOptional(
            arg0_m2a7a4c899296b713 -> new Vec3(arg0_m2a7a4c899296b713.readDouble(), arg0_m2a7a4c899296b713.readDouble(), arg0_m2a7a4c899296b713.readDouble())
         )
      );
   }

   public void handle(ClientGamePacketListener arg0_m9e199ee290536e9b) {
      arg0_m9e199ee290536e9b.handleDamageEvent(this);
   }

   public DamageSource getSource(Level arg0_me75cc63f426059cc) {
      if (this.sourcePosition.isPresent()) {
         return new DamageSource(this.sourceType, this.sourcePosition.get());
      }

      Entity local2_2_me75cc63f426059cc = arg0_me75cc63f426059cc.getEntity(this.sourceCauseId);
      Entity local3_3_me75cc63f426059cc = arg0_me75cc63f426059cc.getEntity(this.sourceDirectId);
      return new DamageSource(this.sourceType, local3_3_me75cc63f426059cc, local2_2_me75cc63f426059cc);
   }

   private void write(RegistryFriendlyByteBuf arg0_maa93df7cec18c3f3) {
      arg0_maa93df7cec18c3f3.writeVarInt(this.entityId);
      DamageType.STREAM_CODEC.encode(arg0_maa93df7cec18c3f3, this.sourceType);
      writeOptionalEntityId(arg0_maa93df7cec18c3f3, this.sourceCauseId);
      writeOptionalEntityId(arg0_maa93df7cec18c3f3, this.sourceDirectId);
      arg0_maa93df7cec18c3f3.writeOptional(this.sourcePosition, (arg0_m99154ea716e404f1, arg1_m99154ea716e404f1) -> {
         arg0_m99154ea716e404f1.writeDouble(arg1_m99154ea716e404f1.x());
         arg0_m99154ea716e404f1.writeDouble(arg1_m99154ea716e404f1.y());
         arg0_m99154ea716e404f1.writeDouble(arg1_m99154ea716e404f1.z());
      });
   }
}
