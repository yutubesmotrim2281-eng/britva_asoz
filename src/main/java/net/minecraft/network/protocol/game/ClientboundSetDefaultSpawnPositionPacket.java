package net.minecraft.network.protocol.game;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;

public class ClientboundSetDefaultSpawnPositionPacket implements Packet<ClientGamePacketListener> {
   public static final StreamCodec<FriendlyByteBuf, ClientboundSetDefaultSpawnPositionPacket> STREAM_CODEC = Packet.codec(
      ClientboundSetDefaultSpawnPositionPacket::write, ClientboundSetDefaultSpawnPositionPacket::new
   );
   private final BlockPos pos;
   private final float angle;

   public float getAngle() {
      return this.angle;
   }

   private ClientboundSetDefaultSpawnPositionPacket(FriendlyByteBuf arg0_m8382fc36a262debc) {
      this.pos = arg0_m8382fc36a262debc.readBlockPos();
      this.angle = arg0_m8382fc36a262debc.readFloat();
   }

   public BlockPos getPos() {
      return this.pos;
   }

   public void handle(ClientGamePacketListener arg0_mbf672916da24ac14) {
      arg0_mbf672916da24ac14.handleSetSpawn(this);
   }

   @Override
   public PacketType<ClientboundSetDefaultSpawnPositionPacket> type() {
      return GamePacketTypes.CLIENTBOUND_SET_DEFAULT_SPAWN_POSITION;
   }

   private void write(FriendlyByteBuf arg0_m392d2d648b08e6fd) {
      arg0_m392d2d648b08e6fd.writeBlockPos(this.pos);
      arg0_m392d2d648b08e6fd.writeFloat(this.angle);
   }

   public ClientboundSetDefaultSpawnPositionPacket(BlockPos arg0_mf704b01fd23db69b, float arg1_mf704b01fd23db69b) {
      this.pos = arg0_mf704b01fd23db69b;
      this.angle = arg1_mf704b01fd23db69b;
   }
}
