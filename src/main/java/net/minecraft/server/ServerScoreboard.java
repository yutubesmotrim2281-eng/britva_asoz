package net.minecraft.server;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundResetScorePacket;
import net.minecraft.network.protocol.game.ClientboundSetDisplayObjectivePacket;
import net.minecraft.network.protocol.game.ClientboundSetObjectivePacket;
import net.minecraft.network.protocol.game.ClientboundSetPlayerTeamPacket;
import net.minecraft.network.protocol.game.ClientboundSetScorePacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerScoreEntry;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Score;
import net.minecraft.world.scores.ScoreHolder;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.ScoreboardSaveData;

public class ServerScoreboard extends Scoreboard {
   private final MinecraftServer server;
   private final Set<Objective> trackedObjectives = Sets.newHashSet();
   private final List<Runnable> dirtyListeners = Lists.newArrayList();

   @Override
   public void onTeamRemoved(PlayerTeam arg0_mab5a6ba4287544d3) {
      super.onTeamRemoved(arg0_mab5a6ba4287544d3);
      this.server.getPlayerList().broadcastAll(ClientboundSetPlayerTeamPacket.createRemovePacket(arg0_mab5a6ba4287544d3));
      this.setDirty();
   }

   @Override
   public void setDisplayObjective(DisplaySlot arg0_m7e0dbbdd6e7d6908, @Nullable Objective arg1_m7e0dbbdd6e7d6908) {
      Objective local3_1_m7e0dbbdd6e7d6908 = this.getDisplayObjective(arg0_m7e0dbbdd6e7d6908);
      super.setDisplayObjective(arg0_m7e0dbbdd6e7d6908, arg1_m7e0dbbdd6e7d6908);
      if (local3_1_m7e0dbbdd6e7d6908 != arg1_m7e0dbbdd6e7d6908 && local3_1_m7e0dbbdd6e7d6908 != null) {
         if (this.getObjectiveDisplaySlotCount(local3_1_m7e0dbbdd6e7d6908) > 0) {
            this.server.getPlayerList().broadcastAll(new ClientboundSetDisplayObjectivePacket(arg0_m7e0dbbdd6e7d6908, arg1_m7e0dbbdd6e7d6908));
         } else {
            this.stopTrackingObjective(local3_1_m7e0dbbdd6e7d6908);
         }
      }

      if (arg1_m7e0dbbdd6e7d6908 != null) {
         if (this.trackedObjectives.contains(arg1_m7e0dbbdd6e7d6908)) {
            this.server.getPlayerList().broadcastAll(new ClientboundSetDisplayObjectivePacket(arg0_m7e0dbbdd6e7d6908, arg1_m7e0dbbdd6e7d6908));
         } else {
            this.startTrackingObjective(arg1_m7e0dbbdd6e7d6908);
         }
      }

      this.setDirty();
   }

   public ServerScoreboard(MinecraftServer arg0_mbade0318b33596db) {
      this.server = arg0_mbade0318b33596db;
   }

   @Override
   public void onPlayerRemoved(ScoreHolder arg0_m59addf53e4c35e92) {
      super.onPlayerRemoved(arg0_m59addf53e4c35e92);
      this.server.getPlayerList().broadcastAll(new ClientboundResetScorePacket(arg0_m59addf53e4c35e92.getScoreboardName(), null));
      this.setDirty();
   }

   @Override
   public void removePlayerFromTeam(String arg0_m509d8c1ef5e2ac7c, PlayerTeam arg1_m509d8c1ef5e2ac7c) {
      super.removePlayerFromTeam(arg0_m509d8c1ef5e2ac7c, arg1_m509d8c1ef5e2ac7c);
      this.server
         .getPlayerList()
         .broadcastAll(
            ClientboundSetPlayerTeamPacket.createPlayerPacket(arg1_m509d8c1ef5e2ac7c, arg0_m509d8c1ef5e2ac7c, ClientboundSetPlayerTeamPacket.Action.REMOVE)
         );
      this.setDirty();
   }

   @Override
   public void onObjectiveRemoved(Objective arg0_m2695ea818799542d) {
      super.onObjectiveRemoved(arg0_m2695ea818799542d);
      if (this.trackedObjectives.contains(arg0_m2695ea818799542d)) {
         this.stopTrackingObjective(arg0_m2695ea818799542d);
      }

      this.setDirty();
   }

   public List<Packet<?>> getStartTrackingPackets(Objective arg0_m84b63201333f7707) {
      List<Packet<?>> local2_1_m84b63201333f7707 = Lists.newArrayList();
      local2_1_m84b63201333f7707.add(new ClientboundSetObjectivePacket(arg0_m84b63201333f7707, 0));

      for (DisplaySlot local6_3_m84b63201333f7707 : DisplaySlot.values()) {
         if (this.getDisplayObjective(local6_3_m84b63201333f7707) == arg0_m84b63201333f7707) {
            local2_1_m84b63201333f7707.add(new ClientboundSetDisplayObjectivePacket(local6_3_m84b63201333f7707, arg0_m84b63201333f7707));
         }
      }

      for (PlayerScoreEntry local4_7_m84b63201333f7707 : this.listPlayerScores(arg0_m84b63201333f7707)) {
         local2_1_m84b63201333f7707.add(
            new ClientboundSetScorePacket(
               local4_7_m84b63201333f7707.owner(),
               arg0_m84b63201333f7707.getName(),
               local4_7_m84b63201333f7707.value(),
               Optional.ofNullable(local4_7_m84b63201333f7707.display()),
               Optional.ofNullable(local4_7_m84b63201333f7707.numberFormatOverride())
            )
         );
      }

      return local2_1_m84b63201333f7707;
   }

   @Override
   public boolean addPlayerToTeam(String arg0_mdbb326491cd3ff64, PlayerTeam arg1_mdbb326491cd3ff64) {
      if (super.addPlayerToTeam(arg0_mdbb326491cd3ff64, arg1_mdbb326491cd3ff64)) {
         this.server
            .getPlayerList()
            .broadcastAll(
               ClientboundSetPlayerTeamPacket.createPlayerPacket(arg1_mdbb326491cd3ff64, arg0_mdbb326491cd3ff64, ClientboundSetPlayerTeamPacket.Action.ADD)
            );
         this.setDirty();
         return true;
      } else {
         return false;
      }
   }

   @Override
   public void onObjectiveChanged(Objective arg0_m0156745995a2857f) {
      super.onObjectiveChanged(arg0_m0156745995a2857f);
      if (this.trackedObjectives.contains(arg0_m0156745995a2857f)) {
         this.server.getPlayerList().broadcastAll(new ClientboundSetObjectivePacket(arg0_m0156745995a2857f, 2));
      }

      this.setDirty();
   }

   public int getObjectiveDisplaySlotCount(Objective arg0_m1bdd1e4e1fd91447) {
      int local2_1_m1bdd1e4e1fd91447 = 0;

      for (DisplaySlot local6_3_m1bdd1e4e1fd91447 : DisplaySlot.values()) {
         if (this.getDisplayObjective(local6_3_m1bdd1e4e1fd91447) == arg0_m1bdd1e4e1fd91447) {
            local2_1_m1bdd1e4e1fd91447++;
         }
      }

      return local2_1_m1bdd1e4e1fd91447;
   }

   public void stopTrackingObjective(Objective arg0_mdebc8b2312dabf41) {
      List<Packet<?>> local2_1_mdebc8b2312dabf41 = this.getStopTrackingPackets(arg0_mdebc8b2312dabf41);

      for (ServerPlayer local4_3_mdebc8b2312dabf41 : this.server.getPlayerList().getPlayers()) {
         for (Packet<?> local6_5_mdebc8b2312dabf41 : local2_1_mdebc8b2312dabf41) {
            local4_3_mdebc8b2312dabf41.connection.send(local6_5_mdebc8b2312dabf41);
         }
      }

      this.trackedObjectives.remove(arg0_mdebc8b2312dabf41);
   }

   private ScoreboardSaveData createData(CompoundTag arg0_meb1b3e864725f6e7, HolderLookup.Provider arg1_meb1b3e864725f6e7) {
      return this.createData().load(arg0_meb1b3e864725f6e7, arg1_meb1b3e864725f6e7);
   }

   @Override
   public void onTeamAdded(PlayerTeam arg0_mfd0c94477cf72fc8) {
      super.onTeamAdded(arg0_mfd0c94477cf72fc8);
      this.server.getPlayerList().broadcastAll(ClientboundSetPlayerTeamPacket.createAddOrModifyPacket(arg0_mfd0c94477cf72fc8, true));
      this.setDirty();
   }

   @Override
   protected void onScoreChanged(ScoreHolder arg0_m60b97bef1b6559a8, Objective arg1_m60b97bef1b6559a8, Score arg2_m60b97bef1b6559a8) {
      super.onScoreChanged(arg0_m60b97bef1b6559a8, arg1_m60b97bef1b6559a8, arg2_m60b97bef1b6559a8);
      if (this.trackedObjectives.contains(arg1_m60b97bef1b6559a8)) {
         this.server
            .getPlayerList()
            .broadcastAll(
               new ClientboundSetScorePacket(
                  arg0_m60b97bef1b6559a8.getScoreboardName(),
                  arg1_m60b97bef1b6559a8.getName(),
                  arg2_m60b97bef1b6559a8.value(),
                  Optional.ofNullable(arg2_m60b97bef1b6559a8.display()),
                  Optional.ofNullable(arg2_m60b97bef1b6559a8.numberFormat())
               )
            );
      }

      this.setDirty();
   }

   public SavedData.Factory<ScoreboardSaveData> dataFactory() {
      return new SavedData.Factory<>(this::createData, this::createData, DataFixTypes.SAVED_DATA_SCOREBOARD);
   }

   @Override
   public void onPlayerScoreRemoved(ScoreHolder arg0_m592f9f043498c5b8, Objective arg1_m592f9f043498c5b8) {
      super.onPlayerScoreRemoved(arg0_m592f9f043498c5b8, arg1_m592f9f043498c5b8);
      if (this.trackedObjectives.contains(arg1_m592f9f043498c5b8)) {
         this.server
            .getPlayerList()
            .broadcastAll(new ClientboundResetScorePacket(arg0_m592f9f043498c5b8.getScoreboardName(), arg1_m592f9f043498c5b8.getName()));
      }

      this.setDirty();
   }

   public List<Packet<?>> getStopTrackingPackets(Objective arg0_m63fdeb0ec1eed2cf) {
      List<Packet<?>> local2_1_m63fdeb0ec1eed2cf = Lists.newArrayList();
      local2_1_m63fdeb0ec1eed2cf.add(new ClientboundSetObjectivePacket(arg0_m63fdeb0ec1eed2cf, 1));

      for (DisplaySlot local6_3_m63fdeb0ec1eed2cf : DisplaySlot.values()) {
         if (this.getDisplayObjective(local6_3_m63fdeb0ec1eed2cf) == arg0_m63fdeb0ec1eed2cf) {
            local2_1_m63fdeb0ec1eed2cf.add(new ClientboundSetDisplayObjectivePacket(local6_3_m63fdeb0ec1eed2cf, arg0_m63fdeb0ec1eed2cf));
         }
      }

      return local2_1_m63fdeb0ec1eed2cf;
   }

   @Override
   protected void onScoreLockChanged(ScoreHolder arg0_m70bd1944d49732c2, Objective arg1_m70bd1944d49732c2) {
      super.onScoreLockChanged(arg0_m70bd1944d49732c2, arg1_m70bd1944d49732c2);
      this.setDirty();
   }

   protected void setDirty() {
      for (Runnable local2_2_m3487ae2bced2a68f : this.dirtyListeners) {
         local2_2_m3487ae2bced2a68f.run();
      }
   }

   public void startTrackingObjective(Objective arg0_m14835ea7980fd46d) {
      List<Packet<?>> local2_1_m14835ea7980fd46d = this.getStartTrackingPackets(arg0_m14835ea7980fd46d);

      for (ServerPlayer local4_3_m14835ea7980fd46d : this.server.getPlayerList().getPlayers()) {
         for (Packet<?> local6_5_m14835ea7980fd46d : local2_1_m14835ea7980fd46d) {
            local4_3_m14835ea7980fd46d.connection.send(local6_5_m14835ea7980fd46d);
         }
      }

      this.trackedObjectives.add(arg0_m14835ea7980fd46d);
   }

   @Override
   public void onObjectiveAdded(Objective arg0_m4e3c3e543c7d4cf1) {
      super.onObjectiveAdded(arg0_m4e3c3e543c7d4cf1);
      this.setDirty();
   }

   private ScoreboardSaveData createData() {
      ScoreboardSaveData local1_1_m6765d9bd6725dcbb = new ScoreboardSaveData(this);
      this.addDirtyListener(local1_1_m6765d9bd6725dcbb::setDirty);
      return local1_1_m6765d9bd6725dcbb;
   }

   public void addDirtyListener(Runnable arg0_m255bc8de0eadf652) {
      this.dirtyListeners.add(arg0_m255bc8de0eadf652);
   }

   @Override
   public void onTeamChanged(PlayerTeam arg0_m26a6a6c338b4aaa3) {
      super.onTeamChanged(arg0_m26a6a6c338b4aaa3);
      this.server.getPlayerList().broadcastAll(ClientboundSetPlayerTeamPacket.createAddOrModifyPacket(arg0_m26a6a6c338b4aaa3, false));
      this.setDirty();
   }

   public enum Method {
      CHANGE,
      REMOVE;
   }
}
