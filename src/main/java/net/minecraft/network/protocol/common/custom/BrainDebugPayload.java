package net.minecraft.network.protocol.common.custom;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;

public record BrainDebugPayload(BrainDebugPayload.BrainDump brainDump) implements CustomPacketPayload {
   public static final StreamCodec<FriendlyByteBuf, BrainDebugPayload> STREAM_CODEC = CustomPacketPayload.codec(
      BrainDebugPayload::write, BrainDebugPayload::new
   );
   public static final CustomPacketPayload.Type<BrainDebugPayload> TYPE = CustomPacketPayload.createType("debug/brain");

   @Override
   public CustomPacketPayload.Type<BrainDebugPayload> type() {
      return TYPE;
   }

   private BrainDebugPayload(FriendlyByteBuf var1) {
      this(new BrainDebugPayload.BrainDump(var1));
   }

   private void write(FriendlyByteBuf var1) {
      this.brainDump.write(var1);
   }

   public record BrainDump(
      UUID uuid,
      int id,
      String name,
      String profession,
      int xp,
      float health,
      float maxHealth,
      Vec3 pos,
      String inventory,
      @Nullable Path path,
      boolean wantsGolem,
      int angerLevel,
      List<String> activities,
      List<String> behaviors,
      List<String> memories,
      List<String> gossips,
      Set<BlockPos> pois,
      Set<BlockPos> potentialPois
   ) {
      public boolean hasPotentialPoi(BlockPos arg0_mcd6ae993e52d86d7) {
         return this.potentialPois.contains(arg0_mcd6ae993e52d86d7);
      }

      public void write(FriendlyByteBuf arg0_m039e7425c3ce83c8) {
         arg0_m039e7425c3ce83c8.writeUUID(this.uuid);
         arg0_m039e7425c3ce83c8.writeInt(this.id);
         arg0_m039e7425c3ce83c8.writeUtf(this.name);
         arg0_m039e7425c3ce83c8.writeUtf(this.profession);
         arg0_m039e7425c3ce83c8.writeInt(this.xp);
         arg0_m039e7425c3ce83c8.writeFloat(this.health);
         arg0_m039e7425c3ce83c8.writeFloat(this.maxHealth);
         arg0_m039e7425c3ce83c8.writeVec3(this.pos);
         arg0_m039e7425c3ce83c8.writeUtf(this.inventory);
         arg0_m039e7425c3ce83c8.writeNullable(
            this.path, (arg0_m3c1de88e3623b0a5, arg1_m3c1de88e3623b0a5) -> arg1_m3c1de88e3623b0a5.writeToStream(arg0_m3c1de88e3623b0a5)
         );
         arg0_m039e7425c3ce83c8.writeBoolean(this.wantsGolem);
         arg0_m039e7425c3ce83c8.writeInt(this.angerLevel);
         arg0_m039e7425c3ce83c8.writeCollection(this.activities, FriendlyByteBuf::writeUtf);
         arg0_m039e7425c3ce83c8.writeCollection(this.behaviors, FriendlyByteBuf::writeUtf);
         arg0_m039e7425c3ce83c8.writeCollection(this.memories, FriendlyByteBuf::writeUtf);
         arg0_m039e7425c3ce83c8.writeCollection(this.gossips, FriendlyByteBuf::writeUtf);
         arg0_m039e7425c3ce83c8.writeCollection(this.pois, BlockPos.STREAM_CODEC);
         arg0_m039e7425c3ce83c8.writeCollection(this.potentialPois, BlockPos.STREAM_CODEC);
      }

      public boolean hasPoi(BlockPos arg0_ma24f434d5aa94096) {
         return this.pois.contains(arg0_ma24f434d5aa94096);
      }

      public BrainDump(FriendlyByteBuf arg0_mcc13e95e17272b15) {
         this(
            arg0_mcc13e95e17272b15.readUUID(),
            arg0_mcc13e95e17272b15.readInt(),
            arg0_mcc13e95e17272b15.readUtf(),
            arg0_mcc13e95e17272b15.readUtf(),
            arg0_mcc13e95e17272b15.readInt(),
            arg0_mcc13e95e17272b15.readFloat(),
            arg0_mcc13e95e17272b15.readFloat(),
            arg0_mcc13e95e17272b15.readVec3(),
            arg0_mcc13e95e17272b15.readUtf(),
            arg0_mcc13e95e17272b15.readNullable(Path::createFromStream),
            arg0_mcc13e95e17272b15.readBoolean(),
            arg0_mcc13e95e17272b15.readInt(),
            arg0_mcc13e95e17272b15.readList(FriendlyByteBuf::readUtf),
            arg0_mcc13e95e17272b15.readList(FriendlyByteBuf::readUtf),
            arg0_mcc13e95e17272b15.readList(FriendlyByteBuf::readUtf),
            arg0_mcc13e95e17272b15.readList(FriendlyByteBuf::readUtf),
            arg0_mcc13e95e17272b15.readCollection(HashSet::new, BlockPos.STREAM_CODEC),
            arg0_mcc13e95e17272b15.readCollection(HashSet::new, BlockPos.STREAM_CODEC)
         );
      }
   }
}
