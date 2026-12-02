package net.minecraft.world.scores;

import com.google.common.collect.Lists;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntMaps;
import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Reference2ObjectMap;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.numbers.NumberFormat;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;
import org.apache.commons.lang3.mutable.MutableBoolean;
import org.slf4j.Logger;

public class Scoreboard {
   public static final String HIDDEN_SCORE_PREFIX = "#";
   private static final Logger LOGGER = LogUtils.getLogger();
   private final Object2ObjectMap<String, Objective> objectivesByName = new Object2ObjectOpenHashMap<>(16, 0.5F);
   private final Reference2ObjectMap<ObjectiveCriteria, List<Objective>> objectivesByCriteria = new Reference2ObjectOpenHashMap<>();
   private final Map<String, PlayerScores> playerScores = new Object2ObjectOpenHashMap<>(16, 0.5F);
   private final Map<DisplaySlot, Objective> displayObjectives = new EnumMap<>(DisplaySlot.class);
   private final Object2ObjectMap<String, PlayerTeam> teamsByName = new Object2ObjectOpenHashMap<>();
   private final Object2ObjectMap<String, PlayerTeam> teamsByPlayer = new Object2ObjectOpenHashMap<>();

   public ScoreAccess getOrCreatePlayerScore(ScoreHolder arg0_mcd476e4c079f9021, Objective arg1_mcd476e4c079f9021) {
      return this.getOrCreatePlayerScore(arg0_mcd476e4c079f9021, arg1_mcd476e4c079f9021, false);
   }

   public Collection<ScoreHolder> getTrackedPlayers() {
      return this.playerScores.keySet().stream().map(ScoreHolder::forNameOnly).toList();
   }

   @Nullable
   public ReadOnlyScoreInfo getPlayerScoreInfo(ScoreHolder arg0_m7c2c7cb448d25d3d, Objective arg1_m7c2c7cb448d25d3d) {
      PlayerScores local3_1_m7c2c7cb448d25d3d = this.playerScores.get(arg0_m7c2c7cb448d25d3d.getScoreboardName());
      return local3_1_m7c2c7cb448d25d3d != null ? local3_1_m7c2c7cb448d25d3d.get(arg1_m7c2c7cb448d25d3d) : null;
   }

   public void onTeamRemoved(PlayerTeam arg0_m2b80ca33ebd2c437) {
   }

   @Nullable
   public PlayerTeam getPlayersTeam(String arg0_m33f83e7b3f7c7862) {
      return this.teamsByPlayer.get(arg0_m33f83e7b3f7c7862);
   }

   @Nullable
   public PlayerTeam getPlayerTeam(String arg0_m1e387284ebabb846) {
      return this.teamsByName.get(arg0_m1e387284ebabb846);
   }

   public Collection<PlayerScoreEntry> listPlayerScores(Objective arg0_m341ffd9fc6d1f81e) {
      List<PlayerScoreEntry> local2_1_m341ffd9fc6d1f81e = new ArrayList<>();
      this.playerScores
         .forEach(
            (arg2_m51915a40132c0098, arg3_m51915a40132c0098) -> {
               Score local4_1_m51915a40132c0098 = arg3_m51915a40132c0098.get(arg0_m341ffd9fc6d1f81e);
               if (local4_1_m51915a40132c0098 != null) {
                  local2_1_m341ffd9fc6d1f81e.add(
                     new PlayerScoreEntry(
                        arg2_m51915a40132c0098,
                        local4_1_m51915a40132c0098.value(),
                        local4_1_m51915a40132c0098.display(),
                        local4_1_m51915a40132c0098.numberFormat()
                     )
                  );
               }
            }
         );
      return local2_1_m341ffd9fc6d1f81e;
   }

   public void onPlayerRemoved(ScoreHolder arg0_m45e23ad788742e48) {
   }

   public void onPlayerScoreRemoved(ScoreHolder arg0_m3c00f5f283731e79, Objective arg1_m3c00f5f283731e79) {
   }

   @Nullable
   public Objective getObjective(@Nullable String arg0_maa35ba519575e636) {
      return this.objectivesByName.get(arg0_maa35ba519575e636);
   }

   public void onObjectiveAdded(Objective arg0_mf3a2b18de751822f) {
   }

   public PlayerTeam addPlayerTeam(String arg0_m453f495c924dc0c6) {
      PlayerTeam local2_1_m453f495c924dc0c6 = this.getPlayerTeam(arg0_m453f495c924dc0c6);
      if (local2_1_m453f495c924dc0c6 != null) {
         LOGGER.warn("Requested creation of existing team '{}'", arg0_m453f495c924dc0c6);
         return local2_1_m453f495c924dc0c6;
      } else {
         local2_1_m453f495c924dc0c6 = new PlayerTeam(this, arg0_m453f495c924dc0c6);
         this.teamsByName.put(arg0_m453f495c924dc0c6, local2_1_m453f495c924dc0c6);
         this.onTeamAdded(local2_1_m453f495c924dc0c6);
         return local2_1_m453f495c924dc0c6;
      }
   }

   public void removeObjective(Objective arg0_m87ca360b33a991f3) {
      this.objectivesByName.remove(arg0_m87ca360b33a991f3.getName());

      for (DisplaySlot local5_2_m87ca360b33a991f3 : DisplaySlot.values()) {
         if (this.getDisplayObjective(local5_2_m87ca360b33a991f3) == arg0_m87ca360b33a991f3) {
            this.setDisplayObjective(local5_2_m87ca360b33a991f3, null);
         }
      }

      List<Objective> local2_5_m87ca360b33a991f3 = this.objectivesByCriteria.get(arg0_m87ca360b33a991f3.getCriteria());
      if (local2_5_m87ca360b33a991f3 != null) {
         local2_5_m87ca360b33a991f3.remove(arg0_m87ca360b33a991f3);
      }

      for (PlayerScores local4_8_m87ca360b33a991f3 : this.playerScores.values()) {
         local4_8_m87ca360b33a991f3.remove(arg0_m87ca360b33a991f3);
      }

      this.onObjectiveRemoved(arg0_m87ca360b33a991f3);
   }

   public Collection<String> getObjectiveNames() {
      return this.objectivesByName.keySet();
   }

   public boolean addPlayerToTeam(String arg0_m5fa970f48945ae04, PlayerTeam arg1_m5fa970f48945ae04) {
      if (this.getPlayersTeam(arg0_m5fa970f48945ae04) != null) {
         this.removePlayerFromTeam(arg0_m5fa970f48945ae04);
      }

      this.teamsByPlayer.put(arg0_m5fa970f48945ae04, arg1_m5fa970f48945ae04);
      return arg1_m5fa970f48945ae04.getPlayers().add(arg0_m5fa970f48945ae04);
   }

   public void setDisplayObjective(DisplaySlot arg0_mf61ee7ec504f5422, @Nullable Objective arg1_mf61ee7ec504f5422) {
      this.displayObjectives.put(arg0_mf61ee7ec504f5422, arg1_mf61ee7ec504f5422);
   }

   protected ListTag savePlayerScores(HolderLookup.Provider arg0_mfd0b06728bdb3556) {
      ListTag local2_1_mfd0b06728bdb3556 = new ListTag();
      this.playerScores
         .forEach(
            (arg2_mbb44c01fb6d0e8c8, arg3_mbb44c01fb6d0e8c8) -> arg3_mbb44c01fb6d0e8c8.listRawScores()
               .forEach((arg3_m69398bfc93eef7e4, arg4_m69398bfc93eef7e4) -> {
                  CompoundTag local5_1_m69398bfc93eef7e4 = arg4_m69398bfc93eef7e4.write(arg0_mfd0b06728bdb3556);
                  local5_1_m69398bfc93eef7e4.putString("Name", arg2_mbb44c01fb6d0e8c8);
                  local5_1_m69398bfc93eef7e4.putString("Objective", arg3_m69398bfc93eef7e4.getName());
                  local2_1_mfd0b06728bdb3556.add(local5_1_m69398bfc93eef7e4);
               })
         );
      return local2_1_mfd0b06728bdb3556;
   }

   public Collection<String> getTeamNames() {
      return this.teamsByName.keySet();
   }

   public Object2IntMap<Objective> listPlayerScores(ScoreHolder arg0_me47cd67ea349bf45) {
      PlayerScores local2_1_me47cd67ea349bf45 = this.playerScores.get(arg0_me47cd67ea349bf45.getScoreboardName());
      return local2_1_me47cd67ea349bf45 != null ? local2_1_me47cd67ea349bf45.listScores() : Object2IntMaps.emptyMap();
   }

   public void removePlayerTeam(PlayerTeam arg0_m5e46531b00f7e068) {
      this.teamsByName.remove(arg0_m5e46531b00f7e068.getName());

      for (String local3_2_m5e46531b00f7e068 : arg0_m5e46531b00f7e068.getPlayers()) {
         this.teamsByPlayer.remove(local3_2_m5e46531b00f7e068);
      }

      this.onTeamRemoved(arg0_m5e46531b00f7e068);
   }

   protected void loadPlayerScores(ListTag arg0_m5e682a3fb93b61c3, HolderLookup.Provider arg1_m5e682a3fb93b61c3) {
      for (int local3_1_m5e682a3fb93b61c3 = 0; local3_1_m5e682a3fb93b61c3 < arg0_m5e682a3fb93b61c3.size(); local3_1_m5e682a3fb93b61c3++) {
         CompoundTag local4_2_m5e682a3fb93b61c3 = arg0_m5e682a3fb93b61c3.getCompound(local3_1_m5e682a3fb93b61c3);
         Score local5_3_m5e682a3fb93b61c3 = Score.read(local4_2_m5e682a3fb93b61c3, arg1_m5e682a3fb93b61c3);
         String local6_4_m5e682a3fb93b61c3 = local4_2_m5e682a3fb93b61c3.getString("Name");
         String local7_5_m5e682a3fb93b61c3 = local4_2_m5e682a3fb93b61c3.getString("Objective");
         Objective local8_6_m5e682a3fb93b61c3 = this.getObjective(local7_5_m5e682a3fb93b61c3);
         if (local8_6_m5e682a3fb93b61c3 == null) {
            LOGGER.error("Unknown objective {} for name {}, ignoring", local7_5_m5e682a3fb93b61c3, local6_4_m5e682a3fb93b61c3);
         } else {
            this.getOrCreatePlayerInfo(local6_4_m5e682a3fb93b61c3).setScore(local8_6_m5e682a3fb93b61c3, local5_3_m5e682a3fb93b61c3);
         }
      }
   }

   public void onObjectiveChanged(Objective arg0_mdb6ee1df54d6792a) {
   }

   public void removePlayerFromTeam(String arg0_mbafc43389adb9e67, PlayerTeam arg1_mbafc43389adb9e67) {
      if (this.getPlayersTeam(arg0_mbafc43389adb9e67) != arg1_mbafc43389adb9e67) {
         throw new IllegalStateException(
            "Player is either on another team or not on any team. Cannot remove from team '" + arg1_mbafc43389adb9e67.getName() + "'."
         );
      }

      this.teamsByPlayer.remove(arg0_mbafc43389adb9e67);
      arg1_mbafc43389adb9e67.getPlayers().remove(arg0_mbafc43389adb9e67);
   }

   public void entityRemoved(Entity arg0_ma1ef7634e1a7c20d) {
      if (!(arg0_ma1ef7634e1a7c20d instanceof Player) && !arg0_ma1ef7634e1a7c20d.isAlive()) {
         this.resetAllPlayerScores(arg0_ma1ef7634e1a7c20d);
         this.removePlayerFromTeam(arg0_ma1ef7634e1a7c20d.getScoreboardName());
      }
   }

   public boolean removePlayerFromTeam(String arg0_m35b24d2579b623c2) {
      PlayerTeam local2_1_m35b24d2579b623c2 = this.getPlayersTeam(arg0_m35b24d2579b623c2);
      if (local2_1_m35b24d2579b623c2 != null) {
         this.removePlayerFromTeam(arg0_m35b24d2579b623c2, local2_1_m35b24d2579b623c2);
         return true;
      } else {
         return false;
      }
   }

   @Nullable
   public Objective getDisplayObjective(DisplaySlot arg0_m9762d1df75f3f2ca) {
      return this.displayObjectives.get(arg0_m9762d1df75f3f2ca);
   }

   public void onTeamChanged(PlayerTeam arg0_mc0c268b655579228) {
   }

   public Collection<PlayerTeam> getPlayerTeams() {
      return this.teamsByName.values();
   }

   public Collection<Objective> getObjectives() {
      return this.objectivesByName.values();
   }

   public Objective addObjective(
      String arg0_md9a375816eff9223,
      ObjectiveCriteria arg1_md9a375816eff9223,
      Component arg2_md9a375816eff9223,
      ObjectiveCriteria.RenderType arg3_md9a375816eff9223,
      boolean arg4_md9a375816eff9223,
      @Nullable NumberFormat arg5_md9a375816eff9223
   ) {
      if (this.objectivesByName.containsKey(arg0_md9a375816eff9223)) {
         throw new IllegalArgumentException("An objective with the name '" + arg0_md9a375816eff9223 + "' already exists!");
      }

      Objective local7_2_md9a375816eff9223 = new Objective(
         this, arg0_md9a375816eff9223, arg1_md9a375816eff9223, arg2_md9a375816eff9223, arg3_md9a375816eff9223, arg4_md9a375816eff9223, arg5_md9a375816eff9223
      );
      this.objectivesByCriteria.computeIfAbsent(arg1_md9a375816eff9223, arg0_m3324c046bfafbd90 -> Lists.newArrayList()).add(local7_2_md9a375816eff9223);
      this.objectivesByName.put(arg0_md9a375816eff9223, local7_2_md9a375816eff9223);
      this.onObjectiveAdded(local7_2_md9a375816eff9223);
      return local7_2_md9a375816eff9223;
   }

   public ScoreAccess getOrCreatePlayerScore(final ScoreHolder arg0_m8fc010117792ddfd, final Objective arg1_m8fc010117792ddfd, boolean arg2_m8fc010117792ddfd) {
      final boolean local4_4_m8fc010117792ddfd = arg2_m8fc010117792ddfd || !arg1_m8fc010117792ddfd.getCriteria().isReadOnly();
      PlayerScores local5_5_m8fc010117792ddfd = this.getOrCreatePlayerInfo(arg0_m8fc010117792ddfd.getScoreboardName());
      final MutableBoolean local6_6_m8fc010117792ddfd = new MutableBoolean();
      final Score local7_7_m8fc010117792ddfd = local5_5_m8fc010117792ddfd.getOrCreate(
         arg1_m8fc010117792ddfd, arg1_m5005987603c20be7 -> local6_6_m8fc010117792ddfd.setTrue()
      );
      return new ScoreAccess() {
         @Nullable
         @Override
         public Component display() {
            return local7_7_m8fc010117792ddfd.display();
         }

         private void sendScoreToPlayers() {
            Scoreboard.this.onScoreChanged(arg0_m8fc010117792ddfd, arg1_m8fc010117792ddfd, local7_7_m8fc010117792ddfd);
            local6_6_m8fc010117792ddfd.setFalse();
         }

         @Override
         public void lock() {
            this.setLocked(true);
         }

         @Override
         public boolean locked() {
            return local7_7_m8fc010117792ddfd.isLocked();
         }

         private void setLocked(boolean arg0_m33a5ac0c38f3bd8d) {
            local7_7_m8fc010117792ddfd.setLocked(arg0_m33a5ac0c38f3bd8d);
            if (local6_6_m8fc010117792ddfd.isTrue()) {
               this.sendScoreToPlayers();
            }

            Scoreboard.this.onScoreLockChanged(arg0_m8fc010117792ddfd, arg1_m8fc010117792ddfd);
         }

         @Override
         public void numberFormatOverride(@Nullable NumberFormat arg0_m772b83c9f311ef2a) {
            local7_7_m8fc010117792ddfd.numberFormat(arg0_m772b83c9f311ef2a);
            this.sendScoreToPlayers();
         }

         @Override
         public void unlock() {
            this.setLocked(false);
         }

         @Override
         public void set(int arg0_m2f27361ee3a4e4db) {
            if (!local4_4_m8fc010117792ddfd) {
               throw new IllegalStateException("Cannot modify read-only score");
            }

            boolean local2_2_m2f27361ee3a4e4db = local6_6_m8fc010117792ddfd.isTrue();
            if (arg1_m8fc010117792ddfd.displayAutoUpdate()) {
               Component local3_3_m2f27361ee3a4e4db = arg0_m8fc010117792ddfd.getDisplayName();
               if (local3_3_m2f27361ee3a4e4db != null && !local3_3_m2f27361ee3a4e4db.equals(local7_7_m8fc010117792ddfd.display())) {
                  local7_7_m8fc010117792ddfd.display(local3_3_m2f27361ee3a4e4db);
                  local2_2_m2f27361ee3a4e4db = true;
               }
            }

            if (arg0_m2f27361ee3a4e4db != local7_7_m8fc010117792ddfd.value()) {
               local7_7_m8fc010117792ddfd.value(arg0_m2f27361ee3a4e4db);
               local2_2_m2f27361ee3a4e4db = true;
            }

            if (local2_2_m2f27361ee3a4e4db) {
               this.sendScoreToPlayers();
            }
         }

         @Override
         public int get() {
            return local7_7_m8fc010117792ddfd.value();
         }

         @Override
         public void display(@Nullable Component arg0_m46115b724ed1a71b) {
            if (local6_6_m8fc010117792ddfd.isTrue() || !Objects.equals(arg0_m46115b724ed1a71b, local7_7_m8fc010117792ddfd.display())) {
               local7_7_m8fc010117792ddfd.display(arg0_m46115b724ed1a71b);
               this.sendScoreToPlayers();
            }
         }
      };
   }

   public void onObjectiveRemoved(Objective arg0_mfc8f9204ec5a1b46) {
   }

   protected void onScoreLockChanged(ScoreHolder arg0_m58a1f6ce7815a873, Objective arg1_m58a1f6ce7815a873) {
   }

   private PlayerScores getOrCreatePlayerInfo(String arg0_mf88548192c1dc524) {
      return this.playerScores.computeIfAbsent(arg0_mf88548192c1dc524, arg0_m8a60ee14ffb8d19a -> new PlayerScores());
   }

   public void onTeamAdded(PlayerTeam arg0_maf5faab1f0e0ac39) {
   }

   protected void onScoreChanged(ScoreHolder arg0_m11656bf59b579f08, Objective arg1_m11656bf59b579f08, Score arg2_m11656bf59b579f08) {
   }

   public void resetSinglePlayerScore(ScoreHolder arg0_md1a37c247c798a9a, Objective arg1_md1a37c247c798a9a) {
      PlayerScores local3_1_md1a37c247c798a9a = this.playerScores.get(arg0_md1a37c247c798a9a.getScoreboardName());
      if (local3_1_md1a37c247c798a9a != null) {
         boolean local4_2_md1a37c247c798a9a = local3_1_md1a37c247c798a9a.remove(arg1_md1a37c247c798a9a);
         if (!local3_1_md1a37c247c798a9a.hasScores()) {
            PlayerScores local5_3_md1a37c247c798a9a = this.playerScores.remove(arg0_md1a37c247c798a9a.getScoreboardName());
            if (local5_3_md1a37c247c798a9a != null) {
               this.onPlayerRemoved(arg0_md1a37c247c798a9a);
            }
         } else if (local4_2_md1a37c247c798a9a) {
            this.onPlayerScoreRemoved(arg0_md1a37c247c798a9a, arg1_md1a37c247c798a9a);
         }
      }
   }

   public final void forAllObjectives(
      ObjectiveCriteria arg0_m30c39b64de168cc7, ScoreHolder arg1_m30c39b64de168cc7, Consumer<ScoreAccess> arg2_m30c39b64de168cc7
   ) {
      this.objectivesByCriteria
         .getOrDefault(arg0_m30c39b64de168cc7, Collections.emptyList())
         .forEach(arg2_m4dc01577589c0d23 -> arg2_m30c39b64de168cc7.accept(this.getOrCreatePlayerScore(arg1_m30c39b64de168cc7, arg2_m4dc01577589c0d23, true)));
   }

   public void resetAllPlayerScores(ScoreHolder arg0_maf580b7c57b81cee) {
      PlayerScores local2_1_maf580b7c57b81cee = this.playerScores.remove(arg0_maf580b7c57b81cee.getScoreboardName());
      if (local2_1_maf580b7c57b81cee != null) {
         this.onPlayerRemoved(arg0_maf580b7c57b81cee);
      }
   }
}
