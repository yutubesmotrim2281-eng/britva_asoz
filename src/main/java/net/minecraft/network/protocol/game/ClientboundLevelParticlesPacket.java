package net.minecraft.network.protocol.game;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;

public class ClientboundLevelParticlesPacket implements Packet<ClientGamePacketListener> {
   public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundLevelParticlesPacket> STREAM_CODEC = Packet.codec(
      ClientboundLevelParticlesPacket::write, ClientboundLevelParticlesPacket::new
   );
   private final double x;
   private final double y;
   private final double z;
   private final float xDist;
   private final float yDist;
   private final float zDist;
   private final float maxSpeed;
   private final int count;
   private final boolean overrideLimiter;
   private final boolean alwaysShow;
   private final ParticleOptions particle;

   public double getZ() {
      return this.z;
   }

   public int getCount() {
      return this.count;
   }

   public double getX() {
      return this.x;
   }

   public float getXDist() {
      return this.xDist;
   }

   public boolean alwaysShow() {
      return this.alwaysShow;
   }

   public double getY() {
      return this.y;
   }

   private ClientboundLevelParticlesPacket(RegistryFriendlyByteBuf arg0_mf21f8c47c278a89b) {
      this.overrideLimiter = arg0_mf21f8c47c278a89b.readBoolean();
      this.alwaysShow = arg0_mf21f8c47c278a89b.readBoolean();
      this.x = arg0_mf21f8c47c278a89b.readDouble();
      this.y = arg0_mf21f8c47c278a89b.readDouble();
      this.z = arg0_mf21f8c47c278a89b.readDouble();
      this.xDist = arg0_mf21f8c47c278a89b.readFloat();
      this.yDist = arg0_mf21f8c47c278a89b.readFloat();
      this.zDist = arg0_mf21f8c47c278a89b.readFloat();
      this.maxSpeed = arg0_mf21f8c47c278a89b.readFloat();
      this.count = arg0_mf21f8c47c278a89b.readInt();
      this.particle = ParticleTypes.STREAM_CODEC.decode(arg0_mf21f8c47c278a89b);
   }

   @Override
   public PacketType<ClientboundLevelParticlesPacket> type() {
      return GamePacketTypes.CLIENTBOUND_LEVEL_PARTICLES;
   }

   public ParticleOptions getParticle() {
      return this.particle;
   }

   public void handle(ClientGamePacketListener arg0_md30e6985dfab6326) {
      arg0_md30e6985dfab6326.handleParticleEvent(this);
   }

   private void write(RegistryFriendlyByteBuf arg0_m21bd5096b656fea3) {
      arg0_m21bd5096b656fea3.writeBoolean(this.overrideLimiter);
      arg0_m21bd5096b656fea3.writeBoolean(this.alwaysShow);
      arg0_m21bd5096b656fea3.writeDouble(this.x);
      arg0_m21bd5096b656fea3.writeDouble(this.y);
      arg0_m21bd5096b656fea3.writeDouble(this.z);
      arg0_m21bd5096b656fea3.writeFloat(this.xDist);
      arg0_m21bd5096b656fea3.writeFloat(this.yDist);
      arg0_m21bd5096b656fea3.writeFloat(this.zDist);
      arg0_m21bd5096b656fea3.writeFloat(this.maxSpeed);
      arg0_m21bd5096b656fea3.writeInt(this.count);
      ParticleTypes.STREAM_CODEC.encode(arg0_m21bd5096b656fea3, this.particle);
   }

   public <T extends ParticleOptions> ClientboundLevelParticlesPacket(
      T arg0_m9c490380167eb690,
      boolean arg1_m9c490380167eb690,
      boolean arg2_m9c490380167eb690,
      double arg3_m9c490380167eb690,
      double arg4_m9c490380167eb690,
      double arg5_m9c490380167eb690,
      float arg6_m9c490380167eb690,
      float arg7_m9c490380167eb690,
      float arg8_m9c490380167eb690,
      float arg9_m9c490380167eb690,
      int arg10_m9c490380167eb690
   ) {
      this.particle = arg0_m9c490380167eb690;
      this.overrideLimiter = arg1_m9c490380167eb690;
      this.alwaysShow = arg2_m9c490380167eb690;
      this.x = arg3_m9c490380167eb690;
      this.y = arg4_m9c490380167eb690;
      this.z = arg5_m9c490380167eb690;
      this.xDist = arg6_m9c490380167eb690;
      this.yDist = arg7_m9c490380167eb690;
      this.zDist = arg8_m9c490380167eb690;
      this.maxSpeed = arg9_m9c490380167eb690;
      this.count = arg10_m9c490380167eb690;
   }

   public float getMaxSpeed() {
      return this.maxSpeed;
   }

   public float getYDist() {
      return this.yDist;
   }

   public float getZDist() {
      return this.zDist;
   }

   public boolean isOverrideLimiter() {
      return this.overrideLimiter;
   }
}
