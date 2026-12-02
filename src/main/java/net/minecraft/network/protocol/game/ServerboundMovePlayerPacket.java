package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;

public abstract class ServerboundMovePlayerPacket implements Packet<ServerGamePacketListener> {
   private static final int FLAG_ON_GROUND = 1;
   private static final int FLAG_HORIZONTAL_COLLISION = 2;
   protected final double x;
   protected final double y;
   protected final double z;
   protected final float yRot;
   protected final float xRot;
   protected final boolean onGround;
   protected final boolean horizontalCollision;
   protected final boolean hasPos;
   protected final boolean hasRot;

   public void handle(ServerGamePacketListener arg0_m68568c25048780cd) {
      arg0_m68568c25048780cd.handleMovePlayer(this);
   }

   public boolean hasRotation() {
      return this.hasRot;
   }

   public float getXRot(float arg0_m420d61bfdcecfdee) {
      return this.hasRot ? this.xRot : arg0_m420d61bfdcecfdee;
   }

   public boolean hasPosition() {
      return this.hasPos;
   }

   protected ServerboundMovePlayerPacket(
      double arg0_mee736b78b2f78441,
      double arg1_mee736b78b2f78441,
      double arg2_mee736b78b2f78441,
      float arg3_mee736b78b2f78441,
      float arg4_mee736b78b2f78441,
      boolean arg5_mee736b78b2f78441,
      boolean arg6_mee736b78b2f78441,
      boolean arg7_mee736b78b2f78441,
      boolean arg8_mee736b78b2f78441
   ) {
      this.x = arg0_mee736b78b2f78441;
      this.y = arg1_mee736b78b2f78441;
      this.z = arg2_mee736b78b2f78441;
      this.yRot = arg3_mee736b78b2f78441;
      this.xRot = arg4_mee736b78b2f78441;
      this.onGround = arg5_mee736b78b2f78441;
      this.horizontalCollision = arg6_mee736b78b2f78441;
      this.hasPos = arg7_mee736b78b2f78441;
      this.hasRot = arg8_mee736b78b2f78441;
   }

   public float getYRot(float arg0_mb2d1e9690129f848) {
      return this.hasRot ? this.yRot : arg0_mb2d1e9690129f848;
   }

   static int packFlags(boolean arg0_m640765dbdc009f8f, boolean arg1_m640765dbdc009f8f) {
      int local2_1_m640765dbdc009f8f = 0;
      if (arg0_m640765dbdc009f8f) {
         local2_1_m640765dbdc009f8f |= 1;
      }

      if (arg1_m640765dbdc009f8f) {
         local2_1_m640765dbdc009f8f |= 2;
      }

      return local2_1_m640765dbdc009f8f;
   }

   public double getX(double arg0_m499f3a59e09a85ad) {
      return this.hasPos ? this.x : arg0_m499f3a59e09a85ad;
   }

   public boolean horizontalCollision() {
      return this.horizontalCollision;
   }

   static boolean unpackOnGround(int arg0_m19f453137ecb61ba) {
      return (arg0_m19f453137ecb61ba & 1) != 0;
   }

   public double getY(double arg0_m474b4035e8ce1608) {
      return this.hasPos ? this.y : arg0_m474b4035e8ce1608;
   }

   public boolean isOnGround() {
      return this.onGround;
   }

   public double getZ(double arg0_m4db00c7dd7aa5057) {
      return this.hasPos ? this.z : arg0_m4db00c7dd7aa5057;
   }

   @Override
   public abstract PacketType<? extends ServerboundMovePlayerPacket> type();

   static boolean unpackHorizontalCollision(int arg0_mb7596613c67351f0) {
      return (arg0_mb7596613c67351f0 & 2) != 0;
   }

   public static class Pos extends ServerboundMovePlayerPacket {
      public static final StreamCodec<FriendlyByteBuf, ServerboundMovePlayerPacket.Pos> STREAM_CODEC = Packet.codec(
         ServerboundMovePlayerPacket.Pos::write, ServerboundMovePlayerPacket.Pos::read
      );

      public Pos(
         double arg0_maed5cec8f6b70b3d,
         double arg1_maed5cec8f6b70b3d,
         double arg2_maed5cec8f6b70b3d,
         boolean arg3_maed5cec8f6b70b3d,
         boolean arg4_maed5cec8f6b70b3d
      ) {
         super(arg0_maed5cec8f6b70b3d, arg1_maed5cec8f6b70b3d, arg2_maed5cec8f6b70b3d, 0.0F, 0.0F, arg3_maed5cec8f6b70b3d, arg4_maed5cec8f6b70b3d, true, false);
      }

      @Override
      public PacketType<ServerboundMovePlayerPacket.Pos> type() {
         return GamePacketTypes.SERVERBOUND_MOVE_PLAYER_POS;
      }

      private static ServerboundMovePlayerPacket.Pos read(FriendlyByteBuf arg0_ma61b00b9d8bb3df1) {
         double local1_1_ma61b00b9d8bb3df1 = arg0_ma61b00b9d8bb3df1.readDouble();
         double local3_2_ma61b00b9d8bb3df1 = arg0_ma61b00b9d8bb3df1.readDouble();
         double local5_3_ma61b00b9d8bb3df1 = arg0_ma61b00b9d8bb3df1.readDouble();
         short local7_4_ma61b00b9d8bb3df1 = arg0_ma61b00b9d8bb3df1.readUnsignedByte();
         boolean local8_5_ma61b00b9d8bb3df1 = ServerboundMovePlayerPacket.unpackOnGround(local7_4_ma61b00b9d8bb3df1);
         boolean local9_6_ma61b00b9d8bb3df1 = ServerboundMovePlayerPacket.unpackHorizontalCollision(local7_4_ma61b00b9d8bb3df1);
         return new ServerboundMovePlayerPacket.Pos(
            local1_1_ma61b00b9d8bb3df1, local3_2_ma61b00b9d8bb3df1, local5_3_ma61b00b9d8bb3df1, local8_5_ma61b00b9d8bb3df1, local9_6_ma61b00b9d8bb3df1
         );
      }

      private void write(FriendlyByteBuf arg0_mf390b512ff0cc3d1) {
         arg0_mf390b512ff0cc3d1.writeDouble(this.x);
         arg0_mf390b512ff0cc3d1.writeDouble(this.y);
         arg0_mf390b512ff0cc3d1.writeDouble(this.z);
         arg0_mf390b512ff0cc3d1.writeByte(ServerboundMovePlayerPacket.packFlags(this.onGround, this.horizontalCollision));
      }
   }

   public static class PosRot extends ServerboundMovePlayerPacket {
      public static final StreamCodec<FriendlyByteBuf, ServerboundMovePlayerPacket.PosRot> STREAM_CODEC = Packet.codec(
         ServerboundMovePlayerPacket.PosRot::write, ServerboundMovePlayerPacket.PosRot::read
      );

      public PosRot(
         double arg0_m3a25a208a452131f,
         double arg1_m3a25a208a452131f,
         double arg2_m3a25a208a452131f,
         float arg3_m3a25a208a452131f,
         float arg4_m3a25a208a452131f,
         boolean arg5_m3a25a208a452131f,
         boolean arg6_m3a25a208a452131f
      ) {
         super(
            arg0_m3a25a208a452131f,
            arg1_m3a25a208a452131f,
            arg2_m3a25a208a452131f,
            arg3_m3a25a208a452131f,
            arg4_m3a25a208a452131f,
            arg5_m3a25a208a452131f,
            arg6_m3a25a208a452131f,
            true,
            true
         );
      }

      @Override
      public PacketType<ServerboundMovePlayerPacket.PosRot> type() {
         return GamePacketTypes.SERVERBOUND_MOVE_PLAYER_POS_ROT;
      }

      private static ServerboundMovePlayerPacket.PosRot read(FriendlyByteBuf arg0_ma85ab085911aadc9) {
         double local1_1_ma85ab085911aadc9 = arg0_ma85ab085911aadc9.readDouble();
         double local3_2_ma85ab085911aadc9 = arg0_ma85ab085911aadc9.readDouble();
         double local5_3_ma85ab085911aadc9 = arg0_ma85ab085911aadc9.readDouble();
         float local7_4_ma85ab085911aadc9 = arg0_ma85ab085911aadc9.readFloat();
         float local8_5_ma85ab085911aadc9 = arg0_ma85ab085911aadc9.readFloat();
         short local9_6_ma85ab085911aadc9 = arg0_ma85ab085911aadc9.readUnsignedByte();
         boolean local10_7_ma85ab085911aadc9 = ServerboundMovePlayerPacket.unpackOnGround(local9_6_ma85ab085911aadc9);
         boolean local11_8_ma85ab085911aadc9 = ServerboundMovePlayerPacket.unpackHorizontalCollision(local9_6_ma85ab085911aadc9);
         return new ServerboundMovePlayerPacket.PosRot(
            local1_1_ma85ab085911aadc9,
            local3_2_ma85ab085911aadc9,
            local5_3_ma85ab085911aadc9,
            local7_4_ma85ab085911aadc9,
            local8_5_ma85ab085911aadc9,
            local10_7_ma85ab085911aadc9,
            local11_8_ma85ab085911aadc9
         );
      }

      private void write(FriendlyByteBuf arg0_md54156f85c3d7652) {
         arg0_md54156f85c3d7652.writeDouble(this.x);
         arg0_md54156f85c3d7652.writeDouble(this.y);
         arg0_md54156f85c3d7652.writeDouble(this.z);
         arg0_md54156f85c3d7652.writeFloat(this.yRot);
         arg0_md54156f85c3d7652.writeFloat(this.xRot);
         arg0_md54156f85c3d7652.writeByte(ServerboundMovePlayerPacket.packFlags(this.onGround, this.horizontalCollision));
      }
   }

   public static class Rot extends ServerboundMovePlayerPacket {
      public static final StreamCodec<FriendlyByteBuf, ServerboundMovePlayerPacket.Rot> STREAM_CODEC = Packet.codec(
         ServerboundMovePlayerPacket.Rot::write, ServerboundMovePlayerPacket.Rot::read
      );

      @Override
      public PacketType<ServerboundMovePlayerPacket.Rot> type() {
         return GamePacketTypes.SERVERBOUND_MOVE_PLAYER_ROT;
      }

      private void write(FriendlyByteBuf arg0_m618fd90c2dec2568) {
         arg0_m618fd90c2dec2568.writeFloat(this.yRot);
         arg0_m618fd90c2dec2568.writeFloat(this.xRot);
         arg0_m618fd90c2dec2568.writeByte(ServerboundMovePlayerPacket.packFlags(this.onGround, this.horizontalCollision));
      }

      public Rot(float arg0_mab4c24089962a54a, float arg1_mab4c24089962a54a, boolean arg2_mab4c24089962a54a, boolean arg3_mab4c24089962a54a) {
         super(0.0, 0.0, 0.0, arg0_mab4c24089962a54a, arg1_mab4c24089962a54a, arg2_mab4c24089962a54a, arg3_mab4c24089962a54a, false, true);
      }

      private static ServerboundMovePlayerPacket.Rot read(FriendlyByteBuf arg0_m6966353079451a3d) {
         float local1_1_m6966353079451a3d = arg0_m6966353079451a3d.readFloat();
         float local2_2_m6966353079451a3d = arg0_m6966353079451a3d.readFloat();
         short local3_3_m6966353079451a3d = arg0_m6966353079451a3d.readUnsignedByte();
         boolean local4_4_m6966353079451a3d = ServerboundMovePlayerPacket.unpackOnGround(local3_3_m6966353079451a3d);
         boolean local5_5_m6966353079451a3d = ServerboundMovePlayerPacket.unpackHorizontalCollision(local3_3_m6966353079451a3d);
         return new ServerboundMovePlayerPacket.Rot(
            local1_1_m6966353079451a3d, local2_2_m6966353079451a3d, local4_4_m6966353079451a3d, local5_5_m6966353079451a3d
         );
      }
   }

   public static class StatusOnly extends ServerboundMovePlayerPacket {
      public static final StreamCodec<FriendlyByteBuf, ServerboundMovePlayerPacket.StatusOnly> STREAM_CODEC = Packet.codec(
         ServerboundMovePlayerPacket.StatusOnly::write, ServerboundMovePlayerPacket.StatusOnly::read
      );

      public StatusOnly(boolean arg0_m76c428e388227e05, boolean arg1_m76c428e388227e05) {
         super(0.0, 0.0, 0.0, 0.0F, 0.0F, arg0_m76c428e388227e05, arg1_m76c428e388227e05, false, false);
      }

      private static ServerboundMovePlayerPacket.StatusOnly read(FriendlyByteBuf arg0_m53ef5905d88ee155) {
         short local1_1_m53ef5905d88ee155 = arg0_m53ef5905d88ee155.readUnsignedByte();
         boolean local2_2_m53ef5905d88ee155 = ServerboundMovePlayerPacket.unpackOnGround(local1_1_m53ef5905d88ee155);
         boolean local3_3_m53ef5905d88ee155 = ServerboundMovePlayerPacket.unpackHorizontalCollision(local1_1_m53ef5905d88ee155);
         return new ServerboundMovePlayerPacket.StatusOnly(local2_2_m53ef5905d88ee155, local3_3_m53ef5905d88ee155);
      }

      @Override
      public PacketType<ServerboundMovePlayerPacket.StatusOnly> type() {
         return GamePacketTypes.SERVERBOUND_MOVE_PLAYER_STATUS_ONLY;
      }

      private void write(FriendlyByteBuf arg0_me593ffa4f4236899) {
         arg0_me593ffa4f4236899.writeByte(ServerboundMovePlayerPacket.packFlags(this.onGround, this.horizontalCollision));
      }
   }
}
