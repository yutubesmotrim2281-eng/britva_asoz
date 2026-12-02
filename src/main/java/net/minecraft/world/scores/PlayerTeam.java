package net.minecraft.world.scores;

import com.google.common.collect.Sets;
import java.util.Collection;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;

public class PlayerTeam extends Team {
   private static final int BIT_FRIENDLY_FIRE = 0;
   private static final int BIT_SEE_INVISIBLES = 1;
   private final Scoreboard scoreboard;
   private final String name;
   private final Set<String> players = Sets.newHashSet();
   private Component displayName;
   private Component playerPrefix = CommonComponents.EMPTY;
   private Component playerSuffix = CommonComponents.EMPTY;
   private boolean allowFriendlyFire = true;
   private boolean seeFriendlyInvisibles = true;
   private Team.Visibility nameTagVisibility = Team.Visibility.ALWAYS;
   private Team.Visibility deathMessageVisibility = Team.Visibility.ALWAYS;
   private ChatFormatting color = ChatFormatting.RESET;
   private Team.CollisionRule collisionRule = Team.CollisionRule.ALWAYS;
   private final Style displayNameStyle;

   @Override
   public Team.Visibility getNameTagVisibility() {
      return this.nameTagVisibility;
   }

   public Component getPlayerSuffix() {
      return this.playerSuffix;
   }

   @Override
   public String getName() {
      return this.name;
   }

   public void setColor(ChatFormatting arg0_mc5cd3a7c7a81e8e0) {
      this.color = arg0_mc5cd3a7c7a81e8e0;
      this.scoreboard.onTeamChanged(this);
   }

   public Component getPlayerPrefix() {
      return this.playerPrefix;
   }

   public void setDisplayName(Component arg0_m90cef73aa307c576) {
      if (arg0_m90cef73aa307c576 == null) {
         throw new IllegalArgumentException("Name cannot be null");
      }

      this.displayName = arg0_m90cef73aa307c576;
      this.scoreboard.onTeamChanged(this);
   }

   @Override
   public Team.CollisionRule getCollisionRule() {
      return this.collisionRule;
   }

   public void setAllowFriendlyFire(boolean arg0_m4eac9b19a91972de) {
      this.allowFriendlyFire = arg0_m4eac9b19a91972de;
      this.scoreboard.onTeamChanged(this);
   }

   public MutableComponent getFormattedDisplayName() {
      MutableComponent local1_1_m8f21dd49e902cda4 = ComponentUtils.wrapInSquareBrackets(this.displayName.copy().withStyle(this.displayNameStyle));
      ChatFormatting local2_2_m8f21dd49e902cda4 = this.getColor();
      if (local2_2_m8f21dd49e902cda4 != ChatFormatting.RESET) {
         local1_1_m8f21dd49e902cda4.withStyle(local2_2_m8f21dd49e902cda4);
      }

      return local1_1_m8f21dd49e902cda4;
   }

   @Override
   public Collection<String> getPlayers() {
      return this.players;
   }

   public PlayerTeam(Scoreboard arg0_m85d6964fc44ce10c, String arg1_m85d6964fc44ce10c) {
      this.scoreboard = arg0_m85d6964fc44ce10c;
      this.name = arg1_m85d6964fc44ce10c;
      this.displayName = Component.literal(arg1_m85d6964fc44ce10c);
      this.displayNameStyle = Style.EMPTY
         .withInsertion(arg1_m85d6964fc44ce10c)
         .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal(arg1_m85d6964fc44ce10c)));
   }

   @Override
   public boolean canSeeFriendlyInvisibles() {
      return this.seeFriendlyInvisibles;
   }

   public void setPlayerPrefix(@Nullable Component arg0_me76aac465d7602d6) {
      this.playerPrefix = arg0_me76aac465d7602d6 == null ? CommonComponents.EMPTY : arg0_me76aac465d7602d6;
      this.scoreboard.onTeamChanged(this);
   }

   @Override
   public ChatFormatting getColor() {
      return this.color;
   }

   public void unpackOptions(int arg0_ma5b44769ec27769f) {
      this.setAllowFriendlyFire((arg0_ma5b44769ec27769f & 1) > 0);
      this.setSeeFriendlyInvisibles((arg0_ma5b44769ec27769f & 2) > 0);
   }

   public void setCollisionRule(Team.CollisionRule arg0_meb554800a5cb56e4) {
      this.collisionRule = arg0_meb554800a5cb56e4;
      this.scoreboard.onTeamChanged(this);
   }

   @Override
   public MutableComponent getFormattedName(Component arg0_m75917d5270b1eb39) {
      MutableComponent local2_1_m75917d5270b1eb39 = Component.empty().append(this.playerPrefix).append(arg0_m75917d5270b1eb39).append(this.playerSuffix);
      ChatFormatting local3_2_m75917d5270b1eb39 = this.getColor();
      if (local3_2_m75917d5270b1eb39 != ChatFormatting.RESET) {
         local2_1_m75917d5270b1eb39.withStyle(local3_2_m75917d5270b1eb39);
      }

      return local2_1_m75917d5270b1eb39;
   }

   public void setSeeFriendlyInvisibles(boolean arg0_macd9af9b6ef18a38) {
      this.seeFriendlyInvisibles = arg0_macd9af9b6ef18a38;
      this.scoreboard.onTeamChanged(this);
   }

   public int packOptions() {
      int local1_1_m8b75820120d159c9 = 0;
      if (this.isAllowFriendlyFire()) {
         local1_1_m8b75820120d159c9 |= 1;
      }

      if (this.canSeeFriendlyInvisibles()) {
         local1_1_m8b75820120d159c9 |= 2;
      }

      return local1_1_m8b75820120d159c9;
   }

   public void setPlayerSuffix(@Nullable Component arg0_m3b0f0cb19e3a5fb2) {
      this.playerSuffix = arg0_m3b0f0cb19e3a5fb2 == null ? CommonComponents.EMPTY : arg0_m3b0f0cb19e3a5fb2;
      this.scoreboard.onTeamChanged(this);
   }

   @Override
   public Team.Visibility getDeathMessageVisibility() {
      return this.deathMessageVisibility;
   }

   public Scoreboard getScoreboard() {
      return this.scoreboard;
   }

   public Component getDisplayName() {
      return this.displayName;
   }

   @Override
   public boolean isAllowFriendlyFire() {
      return this.allowFriendlyFire;
   }

   public static MutableComponent formatNameForTeam(@Nullable Team arg0_maf0904aab7424790, Component arg1_maf0904aab7424790) {
      return arg0_maf0904aab7424790 == null ? arg1_maf0904aab7424790.copy() : arg0_maf0904aab7424790.getFormattedName(arg1_maf0904aab7424790);
   }

   public void setDeathMessageVisibility(Team.Visibility arg0_m762454baf29a46d7) {
      this.deathMessageVisibility = arg0_m762454baf29a46d7;
      this.scoreboard.onTeamChanged(this);
   }

   public void setNameTagVisibility(Team.Visibility arg0_mf5b21f46f9b1caf1) {
      this.nameTagVisibility = arg0_mf5b21f46f9b1caf1;
      this.scoreboard.onTeamChanged(this);
   }
}
