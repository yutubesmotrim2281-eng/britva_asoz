package net.minecraft.network.protocol.game;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;

public class ServerboundSetJigsawBlockPacket implements Packet<ServerGamePacketListener> {
   public static final StreamCodec<FriendlyByteBuf, ServerboundSetJigsawBlockPacket> STREAM_CODEC = Packet.codec(
      ServerboundSetJigsawBlockPacket::write, ServerboundSetJigsawBlockPacket::new
   );
   private final BlockPos pos;
   private final ResourceLocation name;
   private final ResourceLocation target;
   private final ResourceLocation pool;
   private final String finalState;
   private final JigsawBlockEntity.JointType joint;
   private final int selectionPriority;
   private final int placementPriority;

   public ServerboundSetJigsawBlockPacket(
      BlockPos arg0_mefecf6673e744fe1,
      ResourceLocation arg1_mefecf6673e744fe1,
      ResourceLocation arg2_mefecf6673e744fe1,
      ResourceLocation arg3_mefecf6673e744fe1,
      String arg4_mefecf6673e744fe1,
      JigsawBlockEntity.JointType arg5_mefecf6673e744fe1,
      int arg6_mefecf6673e744fe1,
      int arg7_mefecf6673e744fe1
   ) {
      this.pos = arg0_mefecf6673e744fe1;
      this.name = arg1_mefecf6673e744fe1;
      this.target = arg2_mefecf6673e744fe1;
      this.pool = arg3_mefecf6673e744fe1;
      this.finalState = arg4_mefecf6673e744fe1;
      this.joint = arg5_mefecf6673e744fe1;
      this.selectionPriority = arg6_mefecf6673e744fe1;
      this.placementPriority = arg7_mefecf6673e744fe1;
   }

   private ServerboundSetJigsawBlockPacket(FriendlyByteBuf arg0_m8cf22fc1bf862654) {
      this.pos = arg0_m8cf22fc1bf862654.readBlockPos();
      this.name = arg0_m8cf22fc1bf862654.readResourceLocation();
      this.target = arg0_m8cf22fc1bf862654.readResourceLocation();
      this.pool = arg0_m8cf22fc1bf862654.readResourceLocation();
      this.finalState = arg0_m8cf22fc1bf862654.readUtf();
      this.joint = JigsawBlockEntity.JointType.CODEC.byName(arg0_m8cf22fc1bf862654.readUtf(), JigsawBlockEntity.JointType.ALIGNED);
      this.selectionPriority = arg0_m8cf22fc1bf862654.readVarInt();
      this.placementPriority = arg0_m8cf22fc1bf862654.readVarInt();
   }

   public void handle(ServerGamePacketListener arg0_mb30830063653d119) {
      arg0_mb30830063653d119.handleSetJigsawBlock(this);
   }

   public BlockPos getPos() {
      return this.pos;
   }

   private void write(FriendlyByteBuf arg0_mbac41110dfd4b883) {
      arg0_mbac41110dfd4b883.writeBlockPos(this.pos);
      arg0_mbac41110dfd4b883.writeResourceLocation(this.name);
      arg0_mbac41110dfd4b883.writeResourceLocation(this.target);
      arg0_mbac41110dfd4b883.writeResourceLocation(this.pool);
      arg0_mbac41110dfd4b883.writeUtf(this.finalState);
      arg0_mbac41110dfd4b883.writeUtf(this.joint.getSerializedName());
      arg0_mbac41110dfd4b883.writeVarInt(this.selectionPriority);
      arg0_mbac41110dfd4b883.writeVarInt(this.placementPriority);
   }

   public String getFinalState() {
      return this.finalState;
   }

   public int getSelectionPriority() {
      return this.selectionPriority;
   }

   public JigsawBlockEntity.JointType getJoint() {
      return this.joint;
   }

   public ResourceLocation getName() {
      return this.name;
   }

   public ResourceLocation getTarget() {
      return this.target;
   }

   public int getPlacementPriority() {
      return this.placementPriority;
   }

   public ResourceLocation getPool() {
      return this.pool;
   }

   @Override
   public PacketType<ServerboundSetJigsawBlockPacket> type() {
      return GamePacketTypes.SERVERBOUND_SET_JIGSAW_BLOCK;
   }
}
