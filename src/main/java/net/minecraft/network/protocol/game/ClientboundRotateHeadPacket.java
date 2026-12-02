package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

public class ClientboundRotateHeadPacket implements Packet<ClientGamePacketListener> {
   public static final StreamCodec<FriendlyByteBuf, ClientboundRotateHeadPacket> STREAM_CODEC = Packet.codec(
      ClientboundRotateHeadPacket::write, ClientboundRotateHeadPacket::new
   );
   private final int entityId;
   private final byte yHeadRot;

   private void write(FriendlyByteBuf arg0_m089955a18cf46a5c) {
      arg0_m089955a18cf46a5c.writeVarInt(this.entityId);
      arg0_m089955a18cf46a5c.writeByte(this.yHeadRot);
   }

   public Entity getEntity(Level arg0_mcb5885c1f39b7dfe) {
      return arg0_mcb5885c1f39b7dfe.getEntity(this.entityId);
   }

   public void handle(ClientGamePacketListener arg0_m689d0bfb5be9b16f) {
      arg0_m689d0bfb5be9b16f.handleRotateMob(this);
   }

   @Override
   public PacketType<ClientboundRotateHeadPacket> type() {
      return GamePacketTypes.CLIENTBOUND_ROTATE_HEAD;
   }

   public float getYHeadRot() {
      return Mth.unpackDegrees(this.yHeadRot);
   }

   private ClientboundRotateHeadPacket(FriendlyByteBuf arg0_m1bcd0f565cabb6cc) {
      this.entityId = arg0_m1bcd0f565cabb6cc.readVarInt();
      this.yHeadRot = arg0_m1bcd0f565cabb6cc.readByte();
   }

   public ClientboundRotateHeadPacket(Entity arg0_m87319e751b91abbf, byte arg1_m87319e751b91abbf) {
      this.entityId = arg0_m87319e751b91abbf.getId();
      this.yHeadRot = arg1_m87319e751b91abbf;
   }
}
