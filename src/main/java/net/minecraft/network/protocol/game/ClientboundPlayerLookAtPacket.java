package net.minecraft.network.protocol.game;

import javax.annotation.Nullable;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class ClientboundPlayerLookAtPacket implements Packet<ClientGamePacketListener> {
   public static final StreamCodec<FriendlyByteBuf, ClientboundPlayerLookAtPacket> STREAM_CODEC = Packet.codec(
      ClientboundPlayerLookAtPacket::write, ClientboundPlayerLookAtPacket::new
   );
   private final double x;
   private final double y;
   private final double z;
   private final int entity;
   private final EntityAnchorArgument.Anchor fromAnchor;
   private final EntityAnchorArgument.Anchor toAnchor;
   private final boolean atEntity;

   public void handle(ClientGamePacketListener arg0_m23db3c13511ec1ce) {
      arg0_m23db3c13511ec1ce.handleLookAt(this);
   }

   @Nullable
   public Vec3 getPosition(Level arg0_m9f313b9a431e5a74) {
      if (this.atEntity) {
         Entity local2_1_m9f313b9a431e5a74 = arg0_m9f313b9a431e5a74.getEntity(this.entity);
         return local2_1_m9f313b9a431e5a74 == null ? new Vec3(this.x, this.y, this.z) : this.toAnchor.apply(local2_1_m9f313b9a431e5a74);
      } else {
         return new Vec3(this.x, this.y, this.z);
      }
   }

   public ClientboundPlayerLookAtPacket(
      EntityAnchorArgument.Anchor arg0_m474e45b441c12324, Entity arg1_m474e45b441c12324, EntityAnchorArgument.Anchor arg2_m474e45b441c12324
   ) {
      this.fromAnchor = arg0_m474e45b441c12324;
      this.entity = arg1_m474e45b441c12324.getId();
      this.toAnchor = arg2_m474e45b441c12324;
      Vec3 local4_1_m474e45b441c12324 = arg2_m474e45b441c12324.apply(arg1_m474e45b441c12324);
      this.x = local4_1_m474e45b441c12324.x;
      this.y = local4_1_m474e45b441c12324.y;
      this.z = local4_1_m474e45b441c12324.z;
      this.atEntity = true;
   }

   public EntityAnchorArgument.Anchor getFromAnchor() {
      return this.fromAnchor;
   }

   @Override
   public PacketType<ClientboundPlayerLookAtPacket> type() {
      return GamePacketTypes.CLIENTBOUND_PLAYER_LOOK_AT;
   }

   private ClientboundPlayerLookAtPacket(FriendlyByteBuf arg0_m907e37ce231c1cb2) {
      this.fromAnchor = arg0_m907e37ce231c1cb2.readEnum(EntityAnchorArgument.Anchor.class);
      this.x = arg0_m907e37ce231c1cb2.readDouble();
      this.y = arg0_m907e37ce231c1cb2.readDouble();
      this.z = arg0_m907e37ce231c1cb2.readDouble();
      this.atEntity = arg0_m907e37ce231c1cb2.readBoolean();
      if (this.atEntity) {
         this.entity = arg0_m907e37ce231c1cb2.readVarInt();
         this.toAnchor = arg0_m907e37ce231c1cb2.readEnum(EntityAnchorArgument.Anchor.class);
      } else {
         this.entity = 0;
         this.toAnchor = null;
      }
   }

   private void write(FriendlyByteBuf arg0_m9df920aa49c26695) {
      arg0_m9df920aa49c26695.writeEnum(this.fromAnchor);
      arg0_m9df920aa49c26695.writeDouble(this.x);
      arg0_m9df920aa49c26695.writeDouble(this.y);
      arg0_m9df920aa49c26695.writeDouble(this.z);
      arg0_m9df920aa49c26695.writeBoolean(this.atEntity);
      if (this.atEntity) {
         arg0_m9df920aa49c26695.writeVarInt(this.entity);
         arg0_m9df920aa49c26695.writeEnum(this.toAnchor);
      }
   }

   public ClientboundPlayerLookAtPacket(
      EntityAnchorArgument.Anchor arg0_m09b72ae46c98b416, double arg1_m09b72ae46c98b416, double arg2_m09b72ae46c98b416, double arg3_m09b72ae46c98b416
   ) {
      this.fromAnchor = arg0_m09b72ae46c98b416;
      this.x = arg1_m09b72ae46c98b416;
      this.y = arg2_m09b72ae46c98b416;
      this.z = arg3_m09b72ae46c98b416;
      this.entity = 0;
      this.atEntity = false;
      this.toAnchor = null;
   }
}
