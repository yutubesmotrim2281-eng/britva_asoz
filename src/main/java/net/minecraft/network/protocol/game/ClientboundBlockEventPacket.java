package net.minecraft.network.protocol.game;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.world.level.block.Block;

public class ClientboundBlockEventPacket implements Packet<ClientGamePacketListener> {
   public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundBlockEventPacket> STREAM_CODEC = Packet.codec(
      ClientboundBlockEventPacket::write, ClientboundBlockEventPacket::new
   );
   private final BlockPos pos;
   private final int b0;
   private final int b1;
   private final Block block;

   public int getB0() {
      return this.b0;
   }

   public Block getBlock() {
      return this.block;
   }

   public BlockPos getPos() {
      return this.pos;
   }

   private ClientboundBlockEventPacket(RegistryFriendlyByteBuf arg0_mf1d8e6427129eb6c) {
      this.pos = arg0_mf1d8e6427129eb6c.readBlockPos();
      this.b0 = arg0_mf1d8e6427129eb6c.readUnsignedByte();
      this.b1 = arg0_mf1d8e6427129eb6c.readUnsignedByte();
      this.block = ByteBufCodecs.registry(Registries.BLOCK).decode(arg0_mf1d8e6427129eb6c);
   }

   public int getB1() {
      return this.b1;
   }

   private void write(RegistryFriendlyByteBuf arg0_m9d37b39742ac78da) {
      arg0_m9d37b39742ac78da.writeBlockPos(this.pos);
      arg0_m9d37b39742ac78da.writeByte(this.b0);
      arg0_m9d37b39742ac78da.writeByte(this.b1);
      ByteBufCodecs.registry(Registries.BLOCK).encode(arg0_m9d37b39742ac78da, this.block);
   }

   @Override
   public PacketType<ClientboundBlockEventPacket> type() {
      return GamePacketTypes.CLIENTBOUND_BLOCK_EVENT;
   }

   public ClientboundBlockEventPacket(BlockPos arg0_mce5bae4b227e80f2, Block arg1_mce5bae4b227e80f2, int arg2_mce5bae4b227e80f2, int arg3_mce5bae4b227e80f2) {
      this.pos = arg0_mce5bae4b227e80f2;
      this.block = arg1_mce5bae4b227e80f2;
      this.b0 = arg2_mce5bae4b227e80f2;
      this.b1 = arg3_mce5bae4b227e80f2;
   }

   public void handle(ClientGamePacketListener arg0_m804b00edfd25c85e) {
      arg0_m804b00edfd25c85e.handleBlockEvent(this);
   }
}
