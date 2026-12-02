package net.minecraft.network.protocol.common.custom;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

public record GoalDebugPayload(int entityId, BlockPos pos, List<GoalDebugPayload.DebugGoal> goals) implements CustomPacketPayload {
   public static final StreamCodec<FriendlyByteBuf, GoalDebugPayload> STREAM_CODEC = CustomPacketPayload.codec(GoalDebugPayload::write, GoalDebugPayload::new);
   public static final CustomPacketPayload.Type<GoalDebugPayload> TYPE = CustomPacketPayload.createType("debug/goal_selector");

   @Override
   public CustomPacketPayload.Type<GoalDebugPayload> type() {
      return TYPE;
   }

   private GoalDebugPayload(FriendlyByteBuf arg0_mf356d8a25c113294) {
      this(arg0_mf356d8a25c113294.readInt(), arg0_mf356d8a25c113294.readBlockPos(), arg0_mf356d8a25c113294.readList(GoalDebugPayload.DebugGoal::new));
   }

   private void write(FriendlyByteBuf arg0_mfb2c0e37384e203c) {
      arg0_mfb2c0e37384e203c.writeInt(this.entityId);
      arg0_mfb2c0e37384e203c.writeBlockPos(this.pos);
      arg0_mfb2c0e37384e203c.writeCollection(
         this.goals, (arg0_m97f9a57edf6c7dfb, arg1_m97f9a57edf6c7dfb) -> arg1_m97f9a57edf6c7dfb.write(arg0_m97f9a57edf6c7dfb)
      );
   }

   public record DebugGoal(int priority, boolean isRunning, String name) {
      public DebugGoal(FriendlyByteBuf arg0_m5681137e1f182cd1) {
         this(arg0_m5681137e1f182cd1.readInt(), arg0_m5681137e1f182cd1.readBoolean(), arg0_m5681137e1f182cd1.readUtf(255));
      }

      public void write(FriendlyByteBuf arg0_m8361fa424e3206da) {
         arg0_m8361fa424e3206da.writeInt(this.priority);
         arg0_m8361fa424e3206da.writeBoolean(this.isRunning);
         arg0_m8361fa424e3206da.writeUtf(this.name);
      }
   }
}
