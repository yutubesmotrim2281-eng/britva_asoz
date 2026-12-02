package net.minecraft.client.multiplayer.prediction;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap.Entry;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class BlockStatePredictionHandler implements AutoCloseable {
   private final Long2ObjectOpenHashMap<BlockStatePredictionHandler.ServerVerifiedState> serverVerifiedStates = new Long2ObjectOpenHashMap<>();
   private int currentSequenceNr;
   private boolean isPredicting;

   public boolean isPredicting() {
      return this.isPredicting;
   }

   public void retainKnownServerState(BlockPos arg0_m23466880c6d8077c, BlockState arg1_m23466880c6d8077c, LocalPlayer arg2_m23466880c6d8077c) {
      this.serverVerifiedStates
         .compute(
            arg0_m23466880c6d8077c.asLong(),
            (arg2_m3b6078455c6aa3ec, arg3_m3b6078455c6aa3ec) -> arg3_m3b6078455c6aa3ec != null
               ? arg3_m3b6078455c6aa3ec.setSequence(this.currentSequenceNr)
               : new BlockStatePredictionHandler.ServerVerifiedState(this.currentSequenceNr, arg1_m23466880c6d8077c, arg2_m23466880c6d8077c.position())
         );
   }

   public boolean updateKnownServerState(BlockPos arg0_m18b8f63e700dc9d4, BlockState arg1_m18b8f63e700dc9d4) {
      BlockStatePredictionHandler.ServerVerifiedState local3_1_m18b8f63e700dc9d4 = this.serverVerifiedStates.get(arg0_m18b8f63e700dc9d4.asLong());
      if (local3_1_m18b8f63e700dc9d4 == null) {
         return false;
      }

      local3_1_m18b8f63e700dc9d4.setBlockState(arg1_m18b8f63e700dc9d4);
      return true;
   }

   public void endPredictionsUpTo(int arg0_mf58e9e503f718b4b, ClientLevel arg1_mf58e9e503f718b4b) {
      ObjectIterator<Entry<BlockStatePredictionHandler.ServerVerifiedState>> local3_1_mf58e9e503f718b4b = this.serverVerifiedStates
         .long2ObjectEntrySet()
         .iterator();

      while (local3_1_mf58e9e503f718b4b.hasNext()) {
         Entry<BlockStatePredictionHandler.ServerVerifiedState> local4_2_mf58e9e503f718b4b = local3_1_mf58e9e503f718b4b.next();
         BlockStatePredictionHandler.ServerVerifiedState local5_3_mf58e9e503f718b4b = local4_2_mf58e9e503f718b4b.getValue();
         if (local5_3_mf58e9e503f718b4b.sequence <= arg0_mf58e9e503f718b4b) {
            BlockPos local6_4_mf58e9e503f718b4b = BlockPos.of(local4_2_mf58e9e503f718b4b.getLongKey());
            local3_1_mf58e9e503f718b4b.remove();
            arg1_mf58e9e503f718b4b.syncBlockState(local6_4_mf58e9e503f718b4b, local5_3_mf58e9e503f718b4b.blockState, local5_3_mf58e9e503f718b4b.playerPos);
         }
      }
   }

   @Override
   public void close() {
      this.isPredicting = false;
   }

   public BlockStatePredictionHandler startPredicting() {
      this.currentSequenceNr++;
      this.isPredicting = true;
      return this;
   }

   public int currentSequence() {
      return this.currentSequenceNr;
   }

   @OnlyIn(Dist.CLIENT)
   static class ServerVerifiedState {
      final Vec3 playerPos;
      int sequence;
      BlockState blockState;

      BlockStatePredictionHandler.ServerVerifiedState setSequence(int arg0_m62a8c3e5cf00d758) {
         this.sequence = arg0_m62a8c3e5cf00d758;
         return this;
      }

      ServerVerifiedState(int arg0_m7c3457c899bda07a, BlockState arg1_m7c3457c899bda07a, Vec3 arg2_m7c3457c899bda07a) {
         this.sequence = arg0_m7c3457c899bda07a;
         this.blockState = arg1_m7c3457c899bda07a;
         this.playerPos = arg2_m7c3457c899bda07a;
      }

      void setBlockState(BlockState arg0_m388827ab04622dec) {
         this.blockState = arg0_m388827ab04622dec;
      }
   }
}
