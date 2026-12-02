package net.minecraft.world.scores;

import com.mojang.logging.LogUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.numbers.NumberFormat;
import net.minecraft.network.chat.numbers.NumberFormatTypes;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;
import org.slf4j.Logger;

public class ScoreboardSaveData extends SavedData {
   private static final Logger LOGGER = LogUtils.getLogger();
   public static final String FILE_ID = "scoreboard";
   private final Scoreboard scoreboard;

   public ScoreboardSaveData load(CompoundTag arg0_mfb9e11e06109c1c8, HolderLookup.Provider arg1_mfb9e11e06109c1c8) {
      this.loadObjectives(arg0_mfb9e11e06109c1c8.getList("Objectives", 10), arg1_mfb9e11e06109c1c8);
      this.scoreboard.loadPlayerScores(arg0_mfb9e11e06109c1c8.getList("PlayerScores", 10), arg1_mfb9e11e06109c1c8);
      if (arg0_mfb9e11e06109c1c8.contains("DisplaySlots", 10)) {
         this.loadDisplaySlots(arg0_mfb9e11e06109c1c8.getCompound("DisplaySlots"));
      }

      if (arg0_mfb9e11e06109c1c8.contains("Teams", 9)) {
         this.loadTeams(arg0_mfb9e11e06109c1c8.getList("Teams", 10), arg1_mfb9e11e06109c1c8);
      }

      return this;
   }

   private void loadObjectives(ListTag arg0_m9cf2940e02098712, HolderLookup.Provider arg1_m9cf2940e02098712) {
      for (int local3_1_m9cf2940e02098712 = 0; local3_1_m9cf2940e02098712 < arg0_m9cf2940e02098712.size(); local3_1_m9cf2940e02098712++) {
         CompoundTag local4_2_m9cf2940e02098712 = arg0_m9cf2940e02098712.getCompound(local3_1_m9cf2940e02098712);
         String local5_3_m9cf2940e02098712 = local4_2_m9cf2940e02098712.getString("CriteriaName");
         ObjectiveCriteria local6_4_m9cf2940e02098712 = ObjectiveCriteria.byName(local5_3_m9cf2940e02098712).orElseGet(() -> {
            LOGGER.warn("Unknown scoreboard criteria {}, replacing with {}", local5_3_m9cf2940e02098712, ObjectiveCriteria.DUMMY.getName());
            return ObjectiveCriteria.DUMMY;
         });
         String local7_5_m9cf2940e02098712 = local4_2_m9cf2940e02098712.getString("Name");
         Component local8_6_m9cf2940e02098712 = Component.Serializer.fromJson(local4_2_m9cf2940e02098712.getString("DisplayName"), arg1_m9cf2940e02098712);
         ObjectiveCriteria.RenderType local9_7_m9cf2940e02098712 = ObjectiveCriteria.RenderType.byId(local4_2_m9cf2940e02098712.getString("RenderType"));
         boolean local10_8_m9cf2940e02098712 = local4_2_m9cf2940e02098712.getBoolean("display_auto_update");
         NumberFormat local11_9_m9cf2940e02098712 = NumberFormatTypes.CODEC
            .parse(arg1_m9cf2940e02098712.createSerializationContext(NbtOps.INSTANCE), local4_2_m9cf2940e02098712.get("format"))
            .result()
            .orElse(null);
         this.scoreboard
            .addObjective(
               local7_5_m9cf2940e02098712,
               local6_4_m9cf2940e02098712,
               local8_6_m9cf2940e02098712,
               local9_7_m9cf2940e02098712,
               local10_8_m9cf2940e02098712,
               local11_9_m9cf2940e02098712
            );
      }
   }

   private void loadDisplaySlots(CompoundTag arg0_m08d687228fe12735) {
      for (String local3_2_m08d687228fe12735 : arg0_m08d687228fe12735.getAllKeys()) {
         DisplaySlot local4_3_m08d687228fe12735 = DisplaySlot.CODEC.byName(local3_2_m08d687228fe12735);
         if (local4_3_m08d687228fe12735 != null) {
            String local5_4_m08d687228fe12735 = arg0_m08d687228fe12735.getString(local3_2_m08d687228fe12735);
            Objective local6_5_m08d687228fe12735 = this.scoreboard.getObjective(local5_4_m08d687228fe12735);
            this.scoreboard.setDisplayObjective(local4_3_m08d687228fe12735, local6_5_m08d687228fe12735);
         }
      }
   }

   private ListTag saveObjectives(HolderLookup.Provider arg0_mb9a458c114c1093c) {
      ListTag local2_1_mb9a458c114c1093c = new ListTag();

      for (Objective local4_3_mb9a458c114c1093c : this.scoreboard.getObjectives()) {
         CompoundTag local5_4_mb9a458c114c1093c = new CompoundTag();
         local5_4_mb9a458c114c1093c.putString("Name", local4_3_mb9a458c114c1093c.getName());
         local5_4_mb9a458c114c1093c.putString("CriteriaName", local4_3_mb9a458c114c1093c.getCriteria().getName());
         local5_4_mb9a458c114c1093c.putString("DisplayName", Component.Serializer.toJson(local4_3_mb9a458c114c1093c.getDisplayName(), arg0_mb9a458c114c1093c));
         local5_4_mb9a458c114c1093c.putString("RenderType", local4_3_mb9a458c114c1093c.getRenderType().getId());
         local5_4_mb9a458c114c1093c.putBoolean("display_auto_update", local4_3_mb9a458c114c1093c.displayAutoUpdate());
         NumberFormat local6_5_mb9a458c114c1093c = local4_3_mb9a458c114c1093c.numberFormat();
         if (local6_5_mb9a458c114c1093c != null) {
            NumberFormatTypes.CODEC
               .encodeStart(arg0_mb9a458c114c1093c.createSerializationContext(NbtOps.INSTANCE), local6_5_mb9a458c114c1093c)
               .ifSuccess(arg1_m437e26c3c077cff4 -> local5_4_mb9a458c114c1093c.put("format", arg1_m437e26c3c077cff4));
         }

         local2_1_mb9a458c114c1093c.add(local5_4_mb9a458c114c1093c);
      }

      return local2_1_mb9a458c114c1093c;
   }

   private void saveDisplaySlots(CompoundTag arg0_m93afa4a7921040ff) {
      CompoundTag local2_1_m93afa4a7921040ff = new CompoundTag();

      for (DisplaySlot local6_3_m93afa4a7921040ff : DisplaySlot.values()) {
         Objective local7_4_m93afa4a7921040ff = this.scoreboard.getDisplayObjective(local6_3_m93afa4a7921040ff);
         if (local7_4_m93afa4a7921040ff != null) {
            local2_1_m93afa4a7921040ff.putString(local6_3_m93afa4a7921040ff.getSerializedName(), local7_4_m93afa4a7921040ff.getName());
         }
      }

      if (!local2_1_m93afa4a7921040ff.isEmpty()) {
         arg0_m93afa4a7921040ff.put("DisplaySlots", local2_1_m93afa4a7921040ff);
      }
   }

   public ScoreboardSaveData(Scoreboard arg0_mf75e7fcd5eabfe59) {
      this.scoreboard = arg0_mf75e7fcd5eabfe59;
   }

   @Override
   public CompoundTag save(CompoundTag arg0_mfc38f74958b94161, HolderLookup.Provider arg1_mfc38f74958b94161) {
      arg0_mfc38f74958b94161.put("Objectives", this.saveObjectives(arg1_mfc38f74958b94161));
      arg0_mfc38f74958b94161.put("PlayerScores", this.scoreboard.savePlayerScores(arg1_mfc38f74958b94161));
      arg0_mfc38f74958b94161.put("Teams", this.saveTeams(arg1_mfc38f74958b94161));
      this.saveDisplaySlots(arg0_mfc38f74958b94161);
      return arg0_mfc38f74958b94161;
   }

   private ListTag saveTeams(HolderLookup.Provider arg0_m87de276e21fbd1e9) {
      ListTag local2_1_m87de276e21fbd1e9 = new ListTag();

      for (PlayerTeam local4_3_m87de276e21fbd1e9 : this.scoreboard.getPlayerTeams()) {
         CompoundTag local5_4_m87de276e21fbd1e9 = new CompoundTag();
         local5_4_m87de276e21fbd1e9.putString("Name", local4_3_m87de276e21fbd1e9.getName());
         local5_4_m87de276e21fbd1e9.putString("DisplayName", Component.Serializer.toJson(local4_3_m87de276e21fbd1e9.getDisplayName(), arg0_m87de276e21fbd1e9));
         if (local4_3_m87de276e21fbd1e9.getColor().getId() >= 0) {
            local5_4_m87de276e21fbd1e9.putString("TeamColor", local4_3_m87de276e21fbd1e9.getColor().getName());
         }

         local5_4_m87de276e21fbd1e9.putBoolean("AllowFriendlyFire", local4_3_m87de276e21fbd1e9.isAllowFriendlyFire());
         local5_4_m87de276e21fbd1e9.putBoolean("SeeFriendlyInvisibles", local4_3_m87de276e21fbd1e9.canSeeFriendlyInvisibles());
         local5_4_m87de276e21fbd1e9.putString(
            "MemberNamePrefix", Component.Serializer.toJson(local4_3_m87de276e21fbd1e9.getPlayerPrefix(), arg0_m87de276e21fbd1e9)
         );
         local5_4_m87de276e21fbd1e9.putString(
            "MemberNameSuffix", Component.Serializer.toJson(local4_3_m87de276e21fbd1e9.getPlayerSuffix(), arg0_m87de276e21fbd1e9)
         );
         local5_4_m87de276e21fbd1e9.putString("NameTagVisibility", local4_3_m87de276e21fbd1e9.getNameTagVisibility().name);
         local5_4_m87de276e21fbd1e9.putString("DeathMessageVisibility", local4_3_m87de276e21fbd1e9.getDeathMessageVisibility().name);
         local5_4_m87de276e21fbd1e9.putString("CollisionRule", local4_3_m87de276e21fbd1e9.getCollisionRule().name);
         ListTag local6_6_m87de276e21fbd1e9 = new ListTag();

         for (String local8_8_m87de276e21fbd1e9 : local4_3_m87de276e21fbd1e9.getPlayers()) {
            local6_6_m87de276e21fbd1e9.add(StringTag.valueOf(local8_8_m87de276e21fbd1e9));
         }

         local5_4_m87de276e21fbd1e9.put("Players", local6_6_m87de276e21fbd1e9);
         local2_1_m87de276e21fbd1e9.add(local5_4_m87de276e21fbd1e9);
      }

      return local2_1_m87de276e21fbd1e9;
   }

   private void loadTeamPlayers(PlayerTeam arg0_m678cbb8245f334d1, ListTag arg1_m678cbb8245f334d1) {
      for (int local3_1_m678cbb8245f334d1 = 0; local3_1_m678cbb8245f334d1 < arg1_m678cbb8245f334d1.size(); local3_1_m678cbb8245f334d1++) {
         this.scoreboard.addPlayerToTeam(arg1_m678cbb8245f334d1.getString(local3_1_m678cbb8245f334d1), arg0_m678cbb8245f334d1);
      }
   }

   private void loadTeams(ListTag arg0_mcff7b1dadc763543, HolderLookup.Provider arg1_mcff7b1dadc763543) {
      for (int local3_1_mcff7b1dadc763543 = 0; local3_1_mcff7b1dadc763543 < arg0_mcff7b1dadc763543.size(); local3_1_mcff7b1dadc763543++) {
         CompoundTag local4_2_mcff7b1dadc763543 = arg0_mcff7b1dadc763543.getCompound(local3_1_mcff7b1dadc763543);
         String local5_3_mcff7b1dadc763543 = local4_2_mcff7b1dadc763543.getString("Name");
         PlayerTeam local6_4_mcff7b1dadc763543 = this.scoreboard.addPlayerTeam(local5_3_mcff7b1dadc763543);
         Component local7_5_mcff7b1dadc763543 = Component.Serializer.fromJson(local4_2_mcff7b1dadc763543.getString("DisplayName"), arg1_mcff7b1dadc763543);
         if (local7_5_mcff7b1dadc763543 != null) {
            local6_4_mcff7b1dadc763543.setDisplayName(local7_5_mcff7b1dadc763543);
         }

         if (local4_2_mcff7b1dadc763543.contains("TeamColor", 8)) {
            local6_4_mcff7b1dadc763543.setColor(ChatFormatting.getByName(local4_2_mcff7b1dadc763543.getString("TeamColor")));
         }

         if (local4_2_mcff7b1dadc763543.contains("AllowFriendlyFire", 99)) {
            local6_4_mcff7b1dadc763543.setAllowFriendlyFire(local4_2_mcff7b1dadc763543.getBoolean("AllowFriendlyFire"));
         }

         if (local4_2_mcff7b1dadc763543.contains("SeeFriendlyInvisibles", 99)) {
            local6_4_mcff7b1dadc763543.setSeeFriendlyInvisibles(local4_2_mcff7b1dadc763543.getBoolean("SeeFriendlyInvisibles"));
         }

         if (local4_2_mcff7b1dadc763543.contains("MemberNamePrefix", 8)) {
            Component local8_10_mcff7b1dadc763543 = Component.Serializer.fromJson(
               local4_2_mcff7b1dadc763543.getString("MemberNamePrefix"), arg1_mcff7b1dadc763543
            );
            if (local8_10_mcff7b1dadc763543 != null) {
               local6_4_mcff7b1dadc763543.setPlayerPrefix(local8_10_mcff7b1dadc763543);
            }
         }

         if (local4_2_mcff7b1dadc763543.contains("MemberNameSuffix", 8)) {
            Component local8_12_mcff7b1dadc763543 = Component.Serializer.fromJson(
               local4_2_mcff7b1dadc763543.getString("MemberNameSuffix"), arg1_mcff7b1dadc763543
            );
            if (local8_12_mcff7b1dadc763543 != null) {
               local6_4_mcff7b1dadc763543.setPlayerSuffix(local8_12_mcff7b1dadc763543);
            }
         }

         if (local4_2_mcff7b1dadc763543.contains("NameTagVisibility", 8)) {
            Team.Visibility local8_14_mcff7b1dadc763543 = Team.Visibility.byName(local4_2_mcff7b1dadc763543.getString("NameTagVisibility"));
            if (local8_14_mcff7b1dadc763543 != null) {
               local6_4_mcff7b1dadc763543.setNameTagVisibility(local8_14_mcff7b1dadc763543);
            }
         }

         if (local4_2_mcff7b1dadc763543.contains("DeathMessageVisibility", 8)) {
            Team.Visibility local8_16_mcff7b1dadc763543 = Team.Visibility.byName(local4_2_mcff7b1dadc763543.getString("DeathMessageVisibility"));
            if (local8_16_mcff7b1dadc763543 != null) {
               local6_4_mcff7b1dadc763543.setDeathMessageVisibility(local8_16_mcff7b1dadc763543);
            }
         }

         if (local4_2_mcff7b1dadc763543.contains("CollisionRule", 8)) {
            Team.CollisionRule local8_18_mcff7b1dadc763543 = Team.CollisionRule.byName(local4_2_mcff7b1dadc763543.getString("CollisionRule"));
            if (local8_18_mcff7b1dadc763543 != null) {
               local6_4_mcff7b1dadc763543.setCollisionRule(local8_18_mcff7b1dadc763543);
            }
         }

         this.loadTeamPlayers(local6_4_mcff7b1dadc763543, local4_2_mcff7b1dadc763543.getList("Players", 8));
      }
   }
}
