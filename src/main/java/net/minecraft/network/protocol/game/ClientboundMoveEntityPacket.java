package net.minecraft.network.protocol.game;

import javax.annotation.Nullable;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

public abstract class ClientboundMoveEntityPacket implements Packet<ClientGamePacketListener> {
   protected final int entityId;
   protected final short xa;
   protected final short ya;
   protected final short za;
   protected final byte yRot;
   protected final byte xRot;
   protected final boolean onGround;
   protected final boolean hasRot;
   protected final boolean hasPos;

   public boolean isOnGround() {
      return this.onGround;
   }

   public boolean hasPosition() {
      return this.hasPos;
   }

   public float getyRot() {
      return Mth.unpackDegrees(this.yRot);
   }

   @Override
   public String toString() {
      return "Entity_" + super.toString();
   }

   @Nullable
   public Entity getEntity(Level arg0_m6092e2687c61b196) {
      return arg0_m6092e2687c61b196.getEntity(this.entityId);
   }

   public short getZa() {
      return this.za;
   }

   public float getxRot() {
      return Mth.unpackDegrees(this.xRot);
   }

   protected ClientboundMoveEntityPacket(
      int arg0_m84a448f5550087b6,
      short arg1_m84a448f5550087b6,
      short arg2_m84a448f5550087b6,
      short arg3_m84a448f5550087b6,
      byte arg4_m84a448f5550087b6,
      byte arg5_m84a448f5550087b6,
      boolean arg6_m84a448f5550087b6,
      boolean arg7_m84a448f5550087b6,
      boolean arg8_m84a448f5550087b6
   ) {
      this.entityId = arg0_m84a448f5550087b6;
      this.xa = arg1_m84a448f5550087b6;
      this.ya = arg2_m84a448f5550087b6;
      this.za = arg3_m84a448f5550087b6;
      this.yRot = arg4_m84a448f5550087b6;
      this.xRot = arg5_m84a448f5550087b6;
      this.onGround = arg6_m84a448f5550087b6;
      this.hasRot = arg7_m84a448f5550087b6;
      this.hasPos = arg8_m84a448f5550087b6;
   }

   public void handle(ClientGamePacketListener arg0_md0b6c7ef0acaf6e4) {
      arg0_md0b6c7ef0acaf6e4.handleMoveEntity(this);
   }

   public boolean hasRotation() {
      return this.hasRot;
   }

   public short getYa() {
      return this.ya;
   }

   public short getXa() {
      return this.xa;
   }

   @Override
   public abstract PacketType<? extends ClientboundMoveEntityPacket> type();

   public static class Pos extends ClientboundMoveEntityPacket {
      public static final StreamCodec<FriendlyByteBuf, ClientboundMoveEntityPacket.Pos> STREAM_CODEC = Packet.codec(
         ClientboundMoveEntityPacket.Pos::write, ClientboundMoveEntityPacket.Pos::read
      );

      private void write(FriendlyByteBuf arg0_m4fe4e40e4345cc4f) {
         arg0_m4fe4e40e4345cc4f.writeVarInt(this.entityId);
         arg0_m4fe4e40e4345cc4f.writeShort(this.xa);
         arg0_m4fe4e40e4345cc4f.writeShort(this.ya);
         arg0_m4fe4e40e4345cc4f.writeShort(this.za);
         arg0_m4fe4e40e4345cc4f.writeBoolean(this.onGround);
      }

      public Pos(
         int arg0_m7a59594fc8594c3d, short arg1_m7a59594fc8594c3d, short arg2_m7a59594fc8594c3d, short arg3_m7a59594fc8594c3d, boolean arg4_m7a59594fc8594c3d
      ) {
         super(
            arg0_m7a59594fc8594c3d,
            arg1_m7a59594fc8594c3d,
            arg2_m7a59594fc8594c3d,
            arg3_m7a59594fc8594c3d,
            (byte)0,
            (byte)0,
            arg4_m7a59594fc8594c3d,
            false,
            true
         );
      }

      @Override
      public PacketType<ClientboundMoveEntityPacket.Pos> type() {
         return GamePacketTypes.CLIENTBOUND_MOVE_ENTITY_POS;
      }

      private static ClientboundMoveEntityPacket.Pos read(FriendlyByteBuf arg0_m9dfd20ba765ba50f) {
         int local1_1_m9dfd20ba765ba50f = arg0_m9dfd20ba765ba50f.readVarInt();
         short local2_2_m9dfd20ba765ba50f = arg0_m9dfd20ba765ba50f.readShort();
         short local3_3_m9dfd20ba765ba50f = arg0_m9dfd20ba765ba50f.readShort();
         short local4_4_m9dfd20ba765ba50f = arg0_m9dfd20ba765ba50f.readShort();
         boolean local5_5_m9dfd20ba765ba50f = arg0_m9dfd20ba765ba50f.readBoolean();
         return new ClientboundMoveEntityPacket.Pos(
            local1_1_m9dfd20ba765ba50f, local2_2_m9dfd20ba765ba50f, local3_3_m9dfd20ba765ba50f, local4_4_m9dfd20ba765ba50f, local5_5_m9dfd20ba765ba50f
         );
      }
   }

   public static class PosRot extends ClientboundMoveEntityPacket {
      public static final StreamCodec<FriendlyByteBuf, ClientboundMoveEntityPacket.PosRot> STREAM_CODEC = Packet.codec(
         ClientboundMoveEntityPacket.PosRot::write, ClientboundMoveEntityPacket.PosRot::read
      );

      public PosRot(
         int arg0_m806f86f5b98d8a72,
         short arg1_m806f86f5b98d8a72,
         short arg2_m806f86f5b98d8a72,
         short arg3_m806f86f5b98d8a72,
         byte arg4_m806f86f5b98d8a72,
         byte arg5_m806f86f5b98d8a72,
         boolean arg6_m806f86f5b98d8a72
      ) {
         super(
            arg0_m806f86f5b98d8a72,
            arg1_m806f86f5b98d8a72,
            arg2_m806f86f5b98d8a72,
            arg3_m806f86f5b98d8a72,
            arg4_m806f86f5b98d8a72,
            arg5_m806f86f5b98d8a72,
            arg6_m806f86f5b98d8a72,
            true,
            true
         );
      }

      @Override
      public PacketType<ClientboundMoveEntityPacket.PosRot> type() {
         return GamePacketTypes.CLIENTBOUND_MOVE_ENTITY_POS_ROT;
      }

      private static ClientboundMoveEntityPacket.PosRot read(FriendlyByteBuf arg0_m88bb6b68cb3d8b66) {
         int local1_1_m88bb6b68cb3d8b66 = arg0_m88bb6b68cb3d8b66.readVarInt();
         short local2_2_m88bb6b68cb3d8b66 = arg0_m88bb6b68cb3d8b66.readShort();
         short local3_3_m88bb6b68cb3d8b66 = arg0_m88bb6b68cb3d8b66.readShort();
         short local4_4_m88bb6b68cb3d8b66 = arg0_m88bb6b68cb3d8b66.readShort();
         byte local5_5_m88bb6b68cb3d8b66 = arg0_m88bb6b68cb3d8b66.readByte();
         byte local6_6_m88bb6b68cb3d8b66 = arg0_m88bb6b68cb3d8b66.readByte();
         boolean local7_7_m88bb6b68cb3d8b66 = arg0_m88bb6b68cb3d8b66.readBoolean();
         return new ClientboundMoveEntityPacket.PosRot(
            local1_1_m88bb6b68cb3d8b66,
            local2_2_m88bb6b68cb3d8b66,
            local3_3_m88bb6b68cb3d8b66,
            local4_4_m88bb6b68cb3d8b66,
            local5_5_m88bb6b68cb3d8b66,
            local6_6_m88bb6b68cb3d8b66,
            local7_7_m88bb6b68cb3d8b66
         );
      }

      private void write(FriendlyByteBuf arg0_md7c62a8fe372b743) {
         arg0_md7c62a8fe372b743.writeVarInt(this.entityId);
         arg0_md7c62a8fe372b743.writeShort(this.xa);
         arg0_md7c62a8fe372b743.writeShort(this.ya);
         arg0_md7c62a8fe372b743.writeShort(this.za);
         arg0_md7c62a8fe372b743.writeByte(this.yRot);
         arg0_md7c62a8fe372b743.writeByte(this.xRot);
         arg0_md7c62a8fe372b743.writeBoolean(this.onGround);
      }
   }

   public static class Rot extends ClientboundMoveEntityPacket {
      public static final StreamCodec<FriendlyByteBuf, ClientboundMoveEntityPacket.Rot> STREAM_CODEC = Packet.codec(
         ClientboundMoveEntityPacket.Rot::write, ClientboundMoveEntityPacket.Rot::read
      );

      private static ClientboundMoveEntityPacket.Rot read(FriendlyByteBuf arg0_mbd31a3c721544a49) {
         int local1_1_mbd31a3c721544a49 = arg0_mbd31a3c721544a49.readVarInt();
         byte local2_2_mbd31a3c721544a49 = arg0_mbd31a3c721544a49.readByte();
         byte local3_3_mbd31a3c721544a49 = arg0_mbd31a3c721544a49.readByte();
         boolean local4_4_mbd31a3c721544a49 = arg0_mbd31a3c721544a49.readBoolean();
         return new ClientboundMoveEntityPacket.Rot(
            local1_1_mbd31a3c721544a49, local2_2_mbd31a3c721544a49, local3_3_mbd31a3c721544a49, local4_4_mbd31a3c721544a49
         );
      }

      @Override
      public PacketType<ClientboundMoveEntityPacket.Rot> type() {
         return GamePacketTypes.CLIENTBOUND_MOVE_ENTITY_ROT;
      }

      public Rot(int arg0_m560656bf6ff65b78, byte arg1_m560656bf6ff65b78, byte arg2_m560656bf6ff65b78, boolean arg3_m560656bf6ff65b78) {
         super(arg0_m560656bf6ff65b78, (short)0, (short)0, (short)0, arg1_m560656bf6ff65b78, arg2_m560656bf6ff65b78, arg3_m560656bf6ff65b78, true, false);
      }

      private void write(FriendlyByteBuf arg0_m9addf0a720356ba5) {
         arg0_m9addf0a720356ba5.writeVarInt(this.entityId);
         arg0_m9addf0a720356ba5.writeByte(this.yRot);
         arg0_m9addf0a720356ba5.writeByte(this.xRot);
         arg0_m9addf0a720356ba5.writeBoolean(this.onGround);
      }
   }
}
