package net.minecraft.world.scores;

import java.util.Arrays;
import java.util.Collection;
import java.util.Map;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public abstract class Team {
   public abstract boolean isAllowFriendlyFire();

   public abstract Team.Visibility getDeathMessageVisibility();

   public abstract Collection<String> getPlayers();

   public abstract Team.CollisionRule getCollisionRule();

   public abstract Team.Visibility getNameTagVisibility();

   public abstract ChatFormatting getColor();

   public abstract MutableComponent getFormattedName(Component var1);

   public abstract boolean canSeeFriendlyInvisibles();

   public abstract String getName();

   public boolean isAlliedTo(@Nullable Team var1) {
      return var1 == null ? false : this == var1;
   }

   public enum CollisionRule {
      ALWAYS("always", 0),
      NEVER("never", 1),
      PUSH_OTHER_TEAMS("pushOtherTeams", 2),
      PUSH_OWN_TEAM("pushOwnTeam", 3);

      private static final Map<String, Team.CollisionRule> BY_NAME = Arrays.stream(values())
         .collect(Collectors.toMap(arg0_ma107461a6b388d09 -> arg0_ma107461a6b388d09.name, arg0_mc6c07d3f94167875 -> (Team.CollisionRule)arg0_mc6c07d3f94167875));
      public final String name;
      public final int id;

      @Nullable
      public static Team.CollisionRule byName(String arg0_m0c6dbeaa736da694) {
         return BY_NAME.get(arg0_m0c6dbeaa736da694);
      }

      CollisionRule(String arg2_m6274d3b353e368ab, int arg3_m6274d3b353e368ab) {
         this.name = arg2_m6274d3b353e368ab;
         this.id = arg3_m6274d3b353e368ab;
      }

      public Component getDisplayName() {
         return Component.translatable("team.collision." + this.name);
      }
   }

   public enum Visibility {
      ALWAYS("always", 0),
      NEVER("never", 1),
      HIDE_FOR_OTHER_TEAMS("hideForOtherTeams", 2),
      HIDE_FOR_OWN_TEAM("hideForOwnTeam", 3);

      private static final Map<String, Team.Visibility> BY_NAME = Arrays.stream(values())
         .collect(Collectors.toMap(arg0_m88bb37a267e2e023 -> arg0_m88bb37a267e2e023.name, arg0_mcca99937baaf7233 -> (Team.Visibility)arg0_mcca99937baaf7233));
      public final String name;
      public final int id;

      public static String[] getAllNames() {
         return BY_NAME.keySet().toArray(new String[0]);
      }

      @Nullable
      public static Team.Visibility byName(String arg0_mec6d6c22f7b64f6f) {
         return BY_NAME.get(arg0_mec6d6c22f7b64f6f);
      }

      Visibility(String arg2_m1a794ffa24ce42b3, int arg3_m1a794ffa24ce42b3) {
         this.name = arg2_m1a794ffa24ce42b3;
         this.id = arg3_m1a794ffa24ce42b3;
      }

      public Component getDisplayName() {
         return Component.translatable("team.visibility." + this.name);
      }
   }
}
