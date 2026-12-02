package net.minecraft.network.protocol.common.custom;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.game.DebugEntityNameGenerator;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;

public record BeeDebugPayload(BeeDebugPayload.BeeInfo beeInfo) implements CustomPacketPayload {
   public static final StreamCodec<FriendlyByteBuf, BeeDebugPayload> STREAM_CODEC = CustomPacketPayload.codec(BeeDebugPayload::write, BeeDebugPayload::new);
   public static final CustomPacketPayload.Type<BeeDebugPayload> TYPE = CustomPacketPayload.createType("debug/bee");

   private BeeDebugPayload(FriendlyByteBuf var1) {
      this(new BeeDebugPayload.BeeInfo(var1));
   }

   @Override
   public CustomPacketPayload.Type<BeeDebugPayload> type() {
      return TYPE;
   }

   private void write(FriendlyByteBuf var1) {
      this.beeInfo.write(var1);
   }

   public record BeeInfo(
      UUID uuid,
      int id,
      Vec3 pos,
      @Nullable Path path,
      @Nullable BlockPos hivePos,
      @Nullable BlockPos flowerPos,
      int travelTicks,
      Set<String> goals,
      List<BlockPos> blacklistedHives
   ) {
      public BeeInfo(FriendlyByteBuf arg0_meb9cd558adab75ab) {
         this(
            arg0_meb9cd558adab75ab.readUUID(),
            arg0_meb9cd558adab75ab.readInt(),
            arg0_meb9cd558adab75ab.readVec3(),
            arg0_meb9cd558adab75ab.readNullable(Path::createFromStream),
            arg0_meb9cd558adab75ab.readNullable(BlockPos.STREAM_CODEC),
            arg0_meb9cd558adab75ab.readNullable(BlockPos.STREAM_CODEC),
            arg0_meb9cd558adab75ab.readInt(),
            arg0_meb9cd558adab75ab.readCollection(HashSet::new, FriendlyByteBuf::readUtf),
            arg0_meb9cd558adab75ab.readList(BlockPos.STREAM_CODEC)
         );
      }

      public boolean hasHive(BlockPos arg0_mabd417994b50c213) {
         return Objects.equals(arg0_mabd417994b50c213, this.hivePos);
      }

      @Override
      public String toString() {
         return this.generateName();
      }

      public void write(FriendlyByteBuf arg0_m0038e745ea314d62) {
         arg0_m0038e745ea314d62.writeUUID(this.uuid);
         arg0_m0038e745ea314d62.writeInt(this.id);
         arg0_m0038e745ea314d62.writeVec3(this.pos);
         arg0_m0038e745ea314d62.writeNullable(
            this.path, (arg0_m9e83ffb745d5c30f, arg1_m9e83ffb745d5c30f) -> arg1_m9e83ffb745d5c30f.writeToStream(arg0_m9e83ffb745d5c30f)
         );
         arg0_m0038e745ea314d62.writeNullable(this.hivePos, BlockPos.STREAM_CODEC);
         arg0_m0038e745ea314d62.writeNullable(this.flowerPos, BlockPos.STREAM_CODEC);
         arg0_m0038e745ea314d62.writeInt(this.travelTicks);
         arg0_m0038e745ea314d62.writeCollection(this.goals, FriendlyByteBuf::writeUtf);
         arg0_m0038e745ea314d62.writeCollection(this.blacklistedHives, BlockPos.STREAM_CODEC);
      }

      public String generateName() {
         return DebugEntityNameGenerator.getEntityName(this.uuid);
      }
   }
}
