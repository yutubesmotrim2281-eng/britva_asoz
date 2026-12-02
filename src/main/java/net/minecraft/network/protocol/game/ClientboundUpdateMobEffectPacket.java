package net.minecraft.network.protocol.game;

import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;

public class ClientboundUpdateMobEffectPacket implements Packet<ClientGamePacketListener> {
   public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundUpdateMobEffectPacket> STREAM_CODEC = Packet.codec(
      ClientboundUpdateMobEffectPacket::write, ClientboundUpdateMobEffectPacket::new
   );
   private static final int FLAG_AMBIENT = 1;
   private static final int FLAG_VISIBLE = 2;
   private static final int FLAG_SHOW_ICON = 4;
   private static final int FLAG_BLEND = 8;
   private final int entityId;
   private final Holder<MobEffect> effect;
   private final int effectAmplifier;
   private final int effectDurationTicks;
   private final byte flags;

   private ClientboundUpdateMobEffectPacket(RegistryFriendlyByteBuf arg0_m2bc493ae312cef3e) {
      this.entityId = arg0_m2bc493ae312cef3e.readVarInt();
      this.effect = MobEffect.STREAM_CODEC.decode(arg0_m2bc493ae312cef3e);
      this.effectAmplifier = arg0_m2bc493ae312cef3e.readVarInt();
      this.effectDurationTicks = arg0_m2bc493ae312cef3e.readVarInt();
      this.flags = arg0_m2bc493ae312cef3e.readByte();
   }

   public int getEffectAmplifier() {
      return this.effectAmplifier;
   }

   public int getEffectDurationTicks() {
      return this.effectDurationTicks;
   }

   public int getEntityId() {
      return this.entityId;
   }

   public boolean isEffectAmbient() {
      return (this.flags & 1) != 0;
   }

   public boolean shouldBlend() {
      return (this.flags & 8) != 0;
   }

   public void handle(ClientGamePacketListener arg0_m51a7e979ea39e1fc) {
      arg0_m51a7e979ea39e1fc.handleUpdateMobEffect(this);
   }

   private void write(RegistryFriendlyByteBuf arg0_mfbda69dc6097c58d) {
      arg0_mfbda69dc6097c58d.writeVarInt(this.entityId);
      MobEffect.STREAM_CODEC.encode(arg0_mfbda69dc6097c58d, this.effect);
      arg0_mfbda69dc6097c58d.writeVarInt(this.effectAmplifier);
      arg0_mfbda69dc6097c58d.writeVarInt(this.effectDurationTicks);
      arg0_mfbda69dc6097c58d.writeByte(this.flags);
   }

   public ClientboundUpdateMobEffectPacket(int arg0_m04f022de3508efbd, MobEffectInstance arg1_m04f022de3508efbd, boolean arg2_m04f022de3508efbd) {
      this.entityId = arg0_m04f022de3508efbd;
      this.effect = arg1_m04f022de3508efbd.getEffect();
      this.effectAmplifier = arg1_m04f022de3508efbd.getAmplifier();
      this.effectDurationTicks = arg1_m04f022de3508efbd.getDuration();
      byte local4_1_m04f022de3508efbd = 0;
      if (arg1_m04f022de3508efbd.isAmbient()) {
         local4_1_m04f022de3508efbd = (byte)(local4_1_m04f022de3508efbd | 1);
      }

      if (arg1_m04f022de3508efbd.isVisible()) {
         local4_1_m04f022de3508efbd = (byte)(local4_1_m04f022de3508efbd | 2);
      }

      if (arg1_m04f022de3508efbd.showIcon()) {
         local4_1_m04f022de3508efbd = (byte)(local4_1_m04f022de3508efbd | 4);
      }

      if (arg2_m04f022de3508efbd) {
         local4_1_m04f022de3508efbd = (byte)(local4_1_m04f022de3508efbd | 8);
      }

      this.flags = local4_1_m04f022de3508efbd;
   }

   public Holder<MobEffect> getEffect() {
      return this.effect;
   }

   public boolean isEffectVisible() {
      return (this.flags & 2) != 0;
   }

   public boolean effectShowsIcon() {
      return (this.flags & 4) != 0;
   }

   @Override
   public PacketType<ClientboundUpdateMobEffectPacket> type() {
      return GamePacketTypes.CLIENTBOUND_UPDATE_MOB_EFFECT;
   }
}
