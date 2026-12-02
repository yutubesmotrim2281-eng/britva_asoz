package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.world.entity.player.Abilities;

public class ClientboundPlayerAbilitiesPacket implements Packet<ClientGamePacketListener> {
   public static final StreamCodec<FriendlyByteBuf, ClientboundPlayerAbilitiesPacket> STREAM_CODEC = Packet.codec(
      ClientboundPlayerAbilitiesPacket::write, ClientboundPlayerAbilitiesPacket::new
   );
   private static final int FLAG_INVULNERABLE = 1;
   private static final int FLAG_FLYING = 2;
   private static final int FLAG_CAN_FLY = 4;
   private static final int FLAG_INSTABUILD = 8;
   private final boolean invulnerable;
   private final boolean isFlying;
   private final boolean canFly;
   private final boolean instabuild;
   private final float flyingSpeed;
   private final float walkingSpeed;

   public boolean canInstabuild() {
      return this.instabuild;
   }

   public void handle(ClientGamePacketListener arg0_mdcf7844cdbbd271e) {
      arg0_mdcf7844cdbbd271e.handlePlayerAbilities(this);
   }

   public float getWalkingSpeed() {
      return this.walkingSpeed;
   }

   private ClientboundPlayerAbilitiesPacket(FriendlyByteBuf arg0_m9f34efda7eada031) {
      byte local2_1_m9f34efda7eada031 = arg0_m9f34efda7eada031.readByte();
      this.invulnerable = (local2_1_m9f34efda7eada031 & 1) != 0;
      this.isFlying = (local2_1_m9f34efda7eada031 & 2) != 0;
      this.canFly = (local2_1_m9f34efda7eada031 & 4) != 0;
      this.instabuild = (local2_1_m9f34efda7eada031 & 8) != 0;
      this.flyingSpeed = arg0_m9f34efda7eada031.readFloat();
      this.walkingSpeed = arg0_m9f34efda7eada031.readFloat();
   }

   public boolean isFlying() {
      return this.isFlying;
   }

   public ClientboundPlayerAbilitiesPacket(Abilities arg0_ma5d46eb5227f50e6) {
      this.invulnerable = arg0_ma5d46eb5227f50e6.invulnerable;
      this.isFlying = arg0_ma5d46eb5227f50e6.flying;
      this.canFly = arg0_ma5d46eb5227f50e6.mayfly;
      this.instabuild = arg0_ma5d46eb5227f50e6.instabuild;
      this.flyingSpeed = arg0_ma5d46eb5227f50e6.getFlyingSpeed();
      this.walkingSpeed = arg0_ma5d46eb5227f50e6.getWalkingSpeed();
   }

   private void write(FriendlyByteBuf arg0_ma773df854dff00e8) {
      byte local2_1_ma773df854dff00e8 = 0;
      if (this.invulnerable) {
         local2_1_ma773df854dff00e8 = (byte)(local2_1_ma773df854dff00e8 | 1);
      }

      if (this.isFlying) {
         local2_1_ma773df854dff00e8 = (byte)(local2_1_ma773df854dff00e8 | 2);
      }

      if (this.canFly) {
         local2_1_ma773df854dff00e8 = (byte)(local2_1_ma773df854dff00e8 | 4);
      }

      if (this.instabuild) {
         local2_1_ma773df854dff00e8 = (byte)(local2_1_ma773df854dff00e8 | 8);
      }

      arg0_ma773df854dff00e8.writeByte(local2_1_ma773df854dff00e8);
      arg0_ma773df854dff00e8.writeFloat(this.flyingSpeed);
      arg0_ma773df854dff00e8.writeFloat(this.walkingSpeed);
   }

   public boolean isInvulnerable() {
      return this.invulnerable;
   }

   @Override
   public PacketType<ClientboundPlayerAbilitiesPacket> type() {
      return GamePacketTypes.CLIENTBOUND_PLAYER_ABILITIES;
   }

   public float getFlyingSpeed() {
      return this.flyingSpeed;
   }

   public boolean canFly() {
      return this.canFly;
   }
}
