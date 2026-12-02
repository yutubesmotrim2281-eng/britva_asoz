package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public class ClientboundSetEntityMotionPacket implements Packet<ClientGamePacketListener> {
   public static final StreamCodec<FriendlyByteBuf, ClientboundSetEntityMotionPacket> STREAM_CODEC = Packet.codec(
      ClientboundSetEntityMotionPacket::write, ClientboundSetEntityMotionPacket::new
   );
   private final int id;
   private final int xa;
   private final int ya;
   private final int za;

   public int getId() {
      return this.id;
   }

   private ClientboundSetEntityMotionPacket(FriendlyByteBuf arg0_m199074ada3bb4b1e) {
      this.id = arg0_m199074ada3bb4b1e.readVarInt();
      this.xa = arg0_m199074ada3bb4b1e.readShort();
      this.ya = arg0_m199074ada3bb4b1e.readShort();
      this.za = arg0_m199074ada3bb4b1e.readShort();
   }

   public ClientboundSetEntityMotionPacket(int arg0_m8819c69771d81cba, Vec3 arg1_m8819c69771d81cba) {
      this.id = arg0_m8819c69771d81cba;
      double local3_1_m8819c69771d81cba = 3.9;
      double local5_2_m8819c69771d81cba = Mth.clamp(arg1_m8819c69771d81cba.x, -3.9, 3.9);
      double local7_3_m8819c69771d81cba = Mth.clamp(arg1_m8819c69771d81cba.y, -3.9, 3.9);
      double local9_4_m8819c69771d81cba = Mth.clamp(arg1_m8819c69771d81cba.z, -3.9, 3.9);
      this.xa = (int)(local5_2_m8819c69771d81cba * 8000.0);
      this.ya = (int)(local7_3_m8819c69771d81cba * 8000.0);
      this.za = (int)(local9_4_m8819c69771d81cba * 8000.0);
   }

   public ClientboundSetEntityMotionPacket(Entity arg0_m436d77cc98ad473e) {
      this(arg0_m436d77cc98ad473e.getId(), arg0_m436d77cc98ad473e.getDeltaMovement());
   }

   @Override
   public PacketType<ClientboundSetEntityMotionPacket> type() {
      return GamePacketTypes.CLIENTBOUND_SET_ENTITY_MOTION;
   }

   public double getZa() {
      return this.za / 8000.0;
   }

   private void write(FriendlyByteBuf arg0_m405b22642b585fc6) {
      arg0_m405b22642b585fc6.writeVarInt(this.id);
      arg0_m405b22642b585fc6.writeShort(this.xa);
      arg0_m405b22642b585fc6.writeShort(this.ya);
      arg0_m405b22642b585fc6.writeShort(this.za);
   }

   public void handle(ClientGamePacketListener arg0_mb8b42a79ae760f4c) {
      arg0_mb8b42a79ae760f4c.handleSetEntityMotion(this);
   }

   public double getXa() {
      return this.xa / 8000.0;
   }

   public double getYa() {
      return this.ya / 8000.0;
   }
}
