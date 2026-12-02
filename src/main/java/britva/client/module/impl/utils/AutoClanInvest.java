package britva.client.module.impl.utils;

import britva.client.chat.ClientChat;
import britva.client.event.Subscribe;
import britva.client.event.impl.EventPacket;
import britva.client.event.impl.PlayerUpdateEvent;
import britva.client.module.api.Category;
import britva.client.module.api.Module;
import britva.client.setting.TextSetting;
import britva.client.util.time.Stopwatch;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerScoreEntry;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;

public class AutoClanInvest extends Module {
   TextSetting balanceThreshold;
   TextSetting investmentAmount;
   private final Stopwatch stopwatch;
   public static int balance = 0;
   private static final String MODULE_NAME = "AutoClanInvest";
   private static final String DESCRIPTION = "Автоматически переводит деньги в клан, если баланс превышает заданную сумму";
   private static final String BALANCE_LABEL = "Баланс";
   private static final String DEFAULT_BALANCE = "1000000";
   private static final String INVESTMENT_LABEL = "Сколько отправлять";
   private static final String DEFAULT_INVESTMENT = "500000";
   private static final String TICK_SCOREBOARD_MARKER = "Анархия-";
   private static final String ENABLE_SCOREBOARD_MESSAGE = "Включи ScoreBoard";
   private static final String SCOREBOARD_COMMAND = "/sbtoggle";
   private static final double INVESTMENT_INTERVAL_MILLIS = 1000.0;
   private static final String FORMAT_PATTERN = "§.";
   private static final String COINS_MARKER = "Монет: ";
   private static final String COINS_PATTERN = "Монет:\\s*([\\d, ]+)";
   private static final String BALANCE_NON_DIGIT_PATTERN = "\\D+";
   private static final String THRESHOLD_NON_DIGIT_PATTERN = "\\D+";
   private static final String AMOUNT_NON_DIGIT_PATTERN = "\\D+";
   private static final String CLAN_HELP_MARKER = "[⚔] Помощь по Кланам:";
   private static final String CREATE_CLAN_MESSAGE = "Создай клан";
   private static final String CLAN_BALANCE_LIMIT_MARKER = "Максимальный баланс клана";
   private static final String UPGRADE_CLAN_MESSAGE = "Прокачай клан";
   private static final String ENABLE_SCOREBOARD_MARKER = "Анархия-";
   private static final String MISSING_SCOREBOARD_MESSAGE = "Включи ScoreBoard";
   private static final String MISSING_SCOREBOARD_COMMAND = "/sbtoggle";
   private static final String HIDDEN_SCORE_OWNER_PREFIX = "#";

   @Override
   public void onEnabled() {
      super.onEnabled();
      balance = 0;
      if (mc.level != null && mc.player != null) {
         boolean scoreboardPresent = false;

         for (Objective objective : mc.level.getScoreboard().getObjectives()) {
            String title = objective.getDisplayName().getString();
            if (title.contains(ENABLE_SCOREBOARD_MARKER)) {
               scoreboardPresent = true;
               break;
            }
         }

         if (!scoreboardPresent) {
            ClientChat.send(MISSING_SCOREBOARD_MESSAGE);
            ClientChat.send(MISSING_SCOREBOARD_COMMAND);
            this.setEnabled(false);
         }
      }
   }

   @Subscribe
   public void onPacket(EventPacket event) {
      if (event.isReceive() && event.getPacket() instanceof ClientboundSystemChatPacket packet) {
         String message = packet.content().getString();
         if (message.contains(CLAN_HELP_MARKER)) {
            this.setEnabled(false);
            ClientChat.send(CREATE_CLAN_MESSAGE);
         }

         if (message.contains(CLAN_BALANCE_LIMIT_MARKER)) {
            this.setEnabled(false);
            ClientChat.send(UPGRADE_CLAN_MESSAGE);
         }
      }
   }

   public AutoClanInvest() {
      super(MODULE_NAME, Category.Utils, -1, DESCRIPTION);
      this.balanceThreshold = new TextSetting(BALANCE_LABEL, DEFAULT_BALANCE).numbersOnly(true);
      this.investmentAmount = new TextSetting(INVESTMENT_LABEL, DEFAULT_INVESTMENT).numbersOnly(true);
      this.stopwatch = new Stopwatch();
      this.addSettings(this.balanceThreshold, this.investmentAmount);
   }

   @Subscribe
   public void onPlayerUpdate(PlayerUpdateEvent event) {
      if (mc.player != null) {
         for (Objective objective : mc.level.getScoreboard().getObjectives()) {
            String title = objective.getDisplayName().getString();
            if (title.contains(TICK_SCOREBOARD_MARKER)) {
               break;
            }

            ClientChat.send(ENABLE_SCOREBOARD_MESSAGE);
            ClientChat.send(SCOREBOARD_COMMAND);
            this.setEnabled(false);
         }

         Scoreboard scoreboard = Minecraft.getInstance().level.getScoreboard();
         if (this.stopwatch.hasElapsed(INVESTMENT_INTERVAL_MILLIS, true)) {
            Objective sidebar = scoreboard.getDisplayObjective(DisplaySlot.SIDEBAR);
            if (sidebar != null) {
               Collection<PlayerScoreEntry> scores = scoreboard.listPlayerScores(sidebar);
               List<PlayerScoreEntry> visibleScores = new ArrayList<>(scores);
               visibleScores.removeIf(
                  score -> score.owner() == null || score.owner().startsWith(HIDDEN_SCORE_OWNER_PREFIX)
               );
               visibleScores.sort(
                  (first, second) -> Integer.compare(second.value(), first.value())
               );

               for (PlayerScoreEntry score : visibleScores) {
                  String owner = score.owner();
                  PlayerTeam team = scoreboard.getPlayersTeam(owner);
                  Component name = Component.literal(owner);
                  String formattedName = PlayerTeam.formatNameForTeam(team, name).getString();
                  String plainName = formattedName.replaceAll(FORMAT_PATTERN, "");
                  if (formattedName.contains(COINS_MARKER)) {
                     Matcher matcher = Pattern.compile(COINS_PATTERN).matcher(plainName);
                     if (matcher.find()) {
                        try {
                           String balanceDigits = matcher.group().replaceAll(BALANCE_NON_DIGIT_PATTERN, "");
                           int parsedBalance = Integer.parseInt(balanceDigits);
                           if (balance != parsedBalance) {
                              balance = parsedBalance;
                           }

                           String thresholdText = this.balanceThreshold.getValue();
                           int threshold = Integer.parseInt(thresholdText.replaceAll(THRESHOLD_NON_DIGIT_PATTERN, ""));
                           if (balance >= threshold) {
                              String amountText = this.investmentAmount.getValue();
                              int amount = Integer.parseInt(amountText.replaceAll(AMOUNT_NON_DIGIT_PATTERN, ""));
                              mc.player.connection.sendCommand("clan invest " + amount);
                           }
                        } catch (NumberFormatException invalidAmount) {
                        }
                     }
                  }
               }
            }
         }
      }
   }
}
