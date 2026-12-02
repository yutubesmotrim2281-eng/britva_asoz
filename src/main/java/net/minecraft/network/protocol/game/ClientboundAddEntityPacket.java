package net.minecraft.network.protocol.game;

import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.Vec3;

public class ClientboundAddEntityPacket implements Packet<ClientGamePacketListener> {
   public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundAddEntityPacket> STREAM_CODEC = Packet.codec(
      ClientboundAddEntityPacket::write, ClientboundAddEntityPacket::new
   );
   private static final double MAGICAL_QUANTIZATION = 8000.0;
   private static final double LIMIT = 3.9;
   private final int id;
   private final UUID uuid;
   private final EntityType<?> type;
   private final double x;
   private final double y;
   private final double z;
   private final int xa;
   private final int ya;
   private final int za;
   private final byte xRot;
   private final byte yRot;
   private final byte yHeadRot;
   private final int data;

   public UUID getUUID() {
      return this.uuid;
   }

   public double getZ() {
      return this.z;
   }

   public ClientboundAddEntityPacket(Entity arg0_m4b2dcca96dbb20b8, int arg1_m4b2dcca96dbb20b8, BlockPos arg2_m4b2dcca96dbb20b8) {
      this(
         arg0_m4b2dcca96dbb20b8.getId(),
         arg0_m4b2dcca96dbb20b8.getUUID(),
         arg2_m4b2dcca96dbb20b8.getX(),
         arg2_m4b2dcca96dbb20b8.getY(),
         arg2_m4b2dcca96dbb20b8.getZ(),
         arg0_m4b2dcca96dbb20b8.getXRot(),
         arg0_m4b2dcca96dbb20b8.getYRot(),
         arg0_m4b2dcca96dbb20b8.getType(),
         arg1_m4b2dcca96dbb20b8,
         arg0_m4b2dcca96dbb20b8.getDeltaMovement(),
         arg0_m4b2dcca96dbb20b8.getYHeadRot()
      );
   }

   public int getId() {
      return this.id;
   }

   public double getX() {
      return this.x;
   }

   public double getZa() {
      return this.za / 8000.0;
   }

   private void write(RegistryFriendlyByteBuf arg0_m6cec366524470a80) {
      arg0_m6cec366524470a80.writeVarInt(this.id);
      arg0_m6cec366524470a80.writeUUID(this.uuid);
      ByteBufCodecs.registry(Registries.ENTITY_TYPE).encode(arg0_m6cec366524470a80, this.type);
      arg0_m6cec366524470a80.writeDouble(this.x);
      arg0_m6cec366524470a80.writeDouble(this.y);
      arg0_m6cec366524470a80.writeDouble(this.z);
      arg0_m6cec366524470a80.writeByte(this.xRot);
      arg0_m6cec366524470a80.writeByte(this.yRot);
      arg0_m6cec366524470a80.writeByte(this.yHeadRot);
      arg0_m6cec366524470a80.writeVarInt(this.data);
      arg0_m6cec366524470a80.writeShort(this.xa);
      arg0_m6cec366524470a80.writeShort(this.ya);
      arg0_m6cec366524470a80.writeShort(this.za);
   }

   public int getData() {
      return this.data;
   }

   public double getXa() {
      return this.xa / 8000.0;
   }

   public double getY() {
      return this.y;
   }

   public EntityType<?> getType() {
      return this.type;
   }

   public float getYRot() {
      return Mth.unpackDegrees(this.yRot);
   }

   public float getYHeadRot() {
      return Mth.unpackDegrees(this.yHeadRot);
   }

   private ClientboundAddEntityPacket(RegistryFriendlyByteBuf arg0_m3fd5b8c43fa76bb7) {
      this.id = arg0_m3fd5b8c43fa76bb7.readVarInt();
      this.uuid = arg0_m3fd5b8c43fa76bb7.readUUID();
      this.type = ByteBufCodecs.registry(Registries.ENTITY_TYPE).decode(arg0_m3fd5b8c43fa76bb7);
      this.x = arg0_m3fd5b8c43fa76bb7.readDouble();
      this.y = arg0_m3fd5b8c43fa76bb7.readDouble();
      this.z = arg0_m3fd5b8c43fa76bb7.readDouble();
      this.xRot = arg0_m3fd5b8c43fa76bb7.readByte();
      this.yRot = arg0_m3fd5b8c43fa76bb7.readByte();
      this.yHeadRot = arg0_m3fd5b8c43fa76bb7.readByte();
      this.data = arg0_m3fd5b8c43fa76bb7.readVarInt();
      this.xa = arg0_m3fd5b8c43fa76bb7.readShort();
      this.ya = arg0_m3fd5b8c43fa76bb7.readShort();
      this.za = arg0_m3fd5b8c43fa76bb7.readShort();
   }

   public double getYa() {
      return this.ya / 8000.0;
   }

   public ClientboundAddEntityPacket(Entity arg0_m08837121db7df21e, ServerEntity arg1_m08837121db7df21e) {
      this(arg0_m08837121db7df21e, arg1_m08837121db7df21e, 0);
   }

   public ClientboundAddEntityPacket(Entity arg0_m0ca356e5ac7a3a9c, ServerEntity arg1_m0ca356e5ac7a3a9c, int arg2_m0ca356e5ac7a3a9c) {
      this(
         arg0_m0ca356e5ac7a3a9c.getId(),
         arg0_m0ca356e5ac7a3a9c.getUUID(),
         arg1_m0ca356e5ac7a3a9c.getPositionBase().x(),
         arg1_m0ca356e5ac7a3a9c.getPositionBase().y(),
         arg1_m0ca356e5ac7a3a9c.getPositionBase().z(),
         arg1_m0ca356e5ac7a3a9c.getLastSentXRot(),
         arg1_m0ca356e5ac7a3a9c.getLastSentYRot(),
         arg0_m0ca356e5ac7a3a9c.getType(),
         arg2_m0ca356e5ac7a3a9c,
         arg1_m0ca356e5ac7a3a9c.getLastSentMovement(),
         arg1_m0ca356e5ac7a3a9c.getLastSentYHeadRot()
      );
   }

   public void handle(ClientGamePacketListener arg0_me0816c1eb882ea20) {
      arg0_me0816c1eb882ea20.handleAddEntity(this);
   }

   @Override
   public PacketType<ClientboundAddEntityPacket> type() {
      return GamePacketTypes.CLIENTBOUND_ADD_ENTITY;
   }

   public ClientboundAddEntityPacket(
      int arg0_m7d348a5c203602e1,
      UUID arg1_m7d348a5c203602e1,
      double arg2_m7d348a5c203602e1,
      double arg3_m7d348a5c203602e1,
      double arg4_m7d348a5c203602e1,
      float arg5_m7d348a5c203602e1,
      float arg6_m7d348a5c203602e1,
      EntityType<?> arg7_m7d348a5c203602e1,
      int arg8_m7d348a5c203602e1,
      Vec3 arg9_m7d348a5c203602e1,
      double arg10_m7d348a5c203602e1
   ) {
      this.id = arg0_m7d348a5c203602e1;
      this.uuid = arg1_m7d348a5c203602e1;
      this.x = arg2_m7d348a5c203602e1;
      this.y = arg3_m7d348a5c203602e1;
      this.z = arg4_m7d348a5c203602e1;
      this.xRot = Mth.packDegrees(arg5_m7d348a5c203602e1);
      this.yRot = Mth.packDegrees(arg6_m7d348a5c203602e1);
      this.yHeadRot = Mth.packDegrees((float)arg10_m7d348a5c203602e1);
      this.type = arg7_m7d348a5c203602e1;
      this.data = arg8_m7d348a5c203602e1;
      this.xa = (int)(Mth.clamp(arg9_m7d348a5c203602e1.x, -3.9, 3.9) * 8000.0);
      this.ya = (int)(Mth.clamp(arg9_m7d348a5c203602e1.y, -3.9, 3.9) * 8000.0);
      this.za = (int)(Mth.clamp(arg9_m7d348a5c203602e1.z, -3.9, 3.9) * 8000.0);
   }

   public float getXRot() {
      return Mth.unpackDegrees(this.xRot);
   }
}
