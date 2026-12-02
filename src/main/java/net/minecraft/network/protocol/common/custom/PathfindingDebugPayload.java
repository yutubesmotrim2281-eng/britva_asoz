package net.minecraft.network.protocol.common.custom;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.pathfinder.Path;

public record PathfindingDebugPayload(int entityId, Path path, float maxNodeDistance) implements CustomPacketPayload {
   public static final StreamCodec<FriendlyByteBuf, PathfindingDebugPayload> STREAM_CODEC = CustomPacketPayload.codec(
      PathfindingDebugPayload::write, PathfindingDebugPayload::new
   );
   public static final CustomPacketPayload.Type<PathfindingDebugPayload> TYPE = CustomPacketPayload.createType("debug/path");

   @Override
   public CustomPacketPayload.Type<PathfindingDebugPayload> type() {
      return TYPE;
   }

   private PathfindingDebugPayload(FriendlyByteBuf arg0_m65a9c9479de4ca27) {
      this(arg0_m65a9c9479de4ca27.readInt(), Path.createFromStream(arg0_m65a9c9479de4ca27), arg0_m65a9c9479de4ca27.readFloat());
   }

   private void write(FriendlyByteBuf arg0_m7d4faaa48d501454) {
      arg0_m7d4faaa48d501454.writeInt(this.entityId);
      this.path.writeToStream(arg0_m7d4faaa48d501454);
      arg0_m7d4faaa48d501454.writeFloat(this.maxNodeDistance);
   }
}
