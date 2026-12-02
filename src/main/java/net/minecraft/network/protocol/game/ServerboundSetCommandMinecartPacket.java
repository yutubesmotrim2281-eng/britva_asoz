package net.minecraft.network.protocol.game;

import javax.annotation.Nullable;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.MinecartCommandBlock;
import net.minecraft.world.level.BaseCommandBlock;
import net.minecraft.world.level.Level;

public class ServerboundSetCommandMinecartPacket implements Packet<ServerGamePacketListener> {
   public static final StreamCodec<FriendlyByteBuf, ServerboundSetCommandMinecartPacket> STREAM_CODEC = Packet.codec(
      ServerboundSetCommandMinecartPacket::write, ServerboundSetCommandMinecartPacket::new
   );
   private final int entity;
   private final String command;
   private final boolean trackOutput;

   @Override
   public PacketType<ServerboundSetCommandMinecartPacket> type() {
      return GamePacketTypes.SERVERBOUND_SET_COMMAND_MINECART;
   }

   public ServerboundSetCommandMinecartPacket(int arg0_mf2ac3dc4d83e9f60, String arg1_mf2ac3dc4d83e9f60, boolean arg2_mf2ac3dc4d83e9f60) {
      this.entity = arg0_mf2ac3dc4d83e9f60;
      this.command = arg1_mf2ac3dc4d83e9f60;
      this.trackOutput = arg2_mf2ac3dc4d83e9f60;
   }

   public void handle(ServerGamePacketListener arg0_me93c6aded2b015e7) {
      arg0_me93c6aded2b015e7.handleSetCommandMinecart(this);
   }

   public String getCommand() {
      return this.command;
   }

   public boolean isTrackOutput() {
      return this.trackOutput;
   }

   private void write(FriendlyByteBuf arg0_m2afc3ba70069eb99) {
      arg0_m2afc3ba70069eb99.writeVarInt(this.entity);
      arg0_m2afc3ba70069eb99.writeUtf(this.command);
      arg0_m2afc3ba70069eb99.writeBoolean(this.trackOutput);
   }

   @Nullable
   public BaseCommandBlock getCommandBlock(Level arg0_m5279b9679e060b30) {
      Entity local2_1_m5279b9679e060b30 = arg0_m5279b9679e060b30.getEntity(this.entity);
      return local2_1_m5279b9679e060b30 instanceof MinecartCommandBlock ? ((MinecartCommandBlock)local2_1_m5279b9679e060b30).getCommandBlock() : null;
   }

   private ServerboundSetCommandMinecartPacket(FriendlyByteBuf arg0_mff49f0f50e23b144) {
      this.entity = arg0_mff49f0f50e23b144.readVarInt();
      this.command = arg0_mff49f0f50e23b144.readUtf();
      this.trackOutput = arg0_mff49f0f50e23b144.readBoolean();
   }
}
