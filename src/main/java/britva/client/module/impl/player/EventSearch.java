package britva.client.module.impl.player;

import britva.client.chat.ClientChat;
import britva.client.event.Subscribe;
import britva.client.event.impl.EventPacket;
import britva.client.event.impl.PlayerUpdateEvent;
import britva.client.module.api.Category;
import britva.client.module.api.Module;
import britva.client.setting.ModeSetting;
import britva.client.setting.SliderSetting;
import britva.client.util.time.Stopwatch;
import java.util.HashMap;
import java.util.Map;
import java.util.Queue;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.regex.Pattern;
import net.minecraft.client.gui.components.BossHealthOverlay;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import sg.AuctionPurchaseRules;

public class EventSearch extends Module {
   ModeSetting eventType;
   SliderSetting serverDelayMillis;
   private int nextServerIndex;
   private int currentServerIndex;
   private int retryCount;
   private boolean waitingForServerDelay;
   private long serverCommandSentAtMillis;
   private long eventQuerySentAtMillis;
   private volatile long lastChatReceivedAtMillis;
   private volatile boolean chatBatchPending;
   Stopwatch hubTimer;
   private final Map<String, String> eventPatterns;
   private final Queue<String> chatQueue;
   private static final String MODULE_NAME = "EventSearch";
   private static final String DESCRIPTION = "Автоматически находит ивент";
   private static final String EVENT_TYPE_LABEL = "Ивент";
   private static final String DEFAULT_EVENT_TYPE = "Маяк";
   private static final String BEACON_OPTION = "Маяк";
   private static final String METEORITE_OPTION = "Метеорит";
   private static final String VOLCANO_OPTION = "Вулкан";
   private static final String DEATH_CHEST_OPTION = "Сундук смерти";
   private static final String MASSACRE_OPTION = "Резня";
   private static final String GEYSER_OPTION = "Гейзер";
   private static final String AIRDROP_OPTION = "Аирдроп";
   private static final String UNDEAD_ALTAR_OPTION = "Алтарь нежити";
   private static final String SERVER_DELAY_LABEL = "Скорость в мс";
   private static final float DEFAULT_SERVER_DELAY = 1500.0F;
   private static final float MIN_SERVER_DELAY = 500.0F;
   private static final float MAX_SERVER_DELAY = 2000.0F;
   private static final double HUB_ADVANCE_DELAY_MILLIS = 1050.0;
   private static final long CHAT_BATCH_DELAY_MILLIS = 200L;
   private static final String EVENT_QUERY_COMMAND = "event delay";
   private static final long MIN_QUERY_TIMEOUT_MILLIS = 7000L;
   private static final float QUERY_TIMEOUT_DELAY_MULTIPLIER = 4.0F;
   private static final String NEXT_EVENT_MARKER = "До следующего ивента:";
   private static final String ALREADY_CONNECTED_MARKER = "Вы уже подключены к этому серверу";
   private static final String WAIT_MARKER = "Подождите";
   private static final String DELAY_MARKER = "задержк";
   private static final String FAILED_MARKER = "не удалось";
   private static final String KEYBIND_REQUIRED_MESSAGE = "[EventSearch] Поставьте бинд";

   @Subscribe
   public void onPacket(EventPacket event) {
      if (mc.player != null && mc.level != null) {
         if (event.isReceive()) {
            if (event.getPacket() instanceof ClientboundSystemChatPacket chatPacket) {
               String message = chatPacket.content().getString();
               this.chatQueue.add(message);
               this.lastChatReceivedAtMillis = System.currentTimeMillis();
               this.chatBatchPending = true;
            }
         }
      }
   }

   private void processEventResponse(String response) {
      String selectedType = this.eventType.getValue();
      String selectedPattern = this.eventPatterns.get(selectedType);
      if (selectedPattern != null && Pattern.compile(".*" + selectedPattern + ".*", 32).matcher(response).matches()) {
         this.setEnabled(false);
      } else {
         boolean otherEventFound = false;

         for (Entry<String, String> eventPattern : this.eventPatterns.entrySet()) {
            if (Pattern.compile(".*" + eventPattern.getValue() + ".*", 32).matcher(response).matches()) {
               otherEventFound = true;
               break;
            }
         }

         if (otherEventFound) {
            this.advanceServer();
         } else if (response.contains(NEXT_EVENT_MARKER)) {
            this.advanceServer();
         } else if (response.contains(ALREADY_CONNECTED_MARKER)) {
            this.advanceServer();
         } else {
            if (response.contains(WAIT_MARKER) || response.contains(DELAY_MARKER) || response.contains(FAILED_MARKER)) {
               this.retryOrAdvance();
            }
         }
      }
   }

   private void connectServer(int serverIndex) {
      if (mc.player != null && serverIndex >= 0 && serverIndex < sg.AuctionPurchaseRules.ANARCHY_NUMBERS.size()) {
         this.currentServerIndex = serverIndex;
         int serverNumber = sg.AuctionPurchaseRules.ANARCHY_NUMBERS.get(serverIndex);
         mc.player.connection.sendCommand("an" + serverNumber);
         this.waitingForServerDelay = true;
         this.serverCommandSentAtMillis = System.currentTimeMillis();
         this.eventQuerySentAtMillis = 0L;
      }
   }

   private void retryOrAdvance() {
      if (this.currentServerIndex >= 0) {
         int maxRetries = 2;
         if (this.retryCount < maxRetries) {
            this.retryCount++;
            this.connectServer(this.currentServerIndex);
         } else {
            this.nextServerIndex = this.currentServerIndex + 1;
            this.advanceServer();
         }
      }
   }

   @Override
   public void onEnabled() {
      super.onEnabled();
      this.nextServerIndex = 0;
      this.currentServerIndex = -1;
      this.retryCount = 0;
      this.waitingForServerDelay = false;
      this.serverCommandSentAtMillis = 0L;
      this.eventQuerySentAtMillis = 0L;
      if (this.getKeybind() != 0 && this.getKeybind() != -1) {
         this.advanceServer();
      } else {
         ClientChat.send(KEYBIND_REQUIRED_MESSAGE);
         this.setEnabled(false);
      }
   }

   private void advanceServer() {
      if (this.nextServerIndex >= sg.AuctionPurchaseRules.ANARCHY_NUMBERS.size()) {
         this.setEnabled(false);
      } else {
         this.retryCount = 0;
         this.connectServer(this.nextServerIndex++);
      }
   }

   @Subscribe
   public void onPlayerUpdate(PlayerUpdateEvent event) {
      if (mc.player != null && mc.level != null) {
         if (BossHealthOverlay.isHub && this.hubTimer.hasElapsed(HUB_ADVANCE_DELAY_MILLIS, true)) {
            this.advanceServer();
         }

         long nowMillis = System.currentTimeMillis();
         if (this.chatBatchPending && nowMillis - this.lastChatReceivedAtMillis >= CHAT_BATCH_DELAY_MILLIS) {
            this.chatBatchPending = false;
            StringBuilder responseBuilder = new StringBuilder();

            String message;
            while ((message = this.chatQueue.poll()) != null) {
               if (responseBuilder.length() > 0) {
                  responseBuilder.append('\n');
               }

               responseBuilder.append(message);
            }

            this.processEventResponse(responseBuilder.toString());
         } else if (!this.chatBatchPending) {
            if (this.waitingForServerDelay && (float)(nowMillis - this.serverCommandSentAtMillis) >= this.serverDelayMillis.getValue()) {
               mc.player.connection.sendCommand(EVENT_QUERY_COMMAND);
               this.waitingForServerDelay = false;
               this.eventQuerySentAtMillis = nowMillis;
            } else if (this.currentServerIndex >= 0 && !this.waitingForServerDelay && this.eventQuerySentAtMillis > 0L) {
               long queryTimeoutMillis = Math.max(MIN_QUERY_TIMEOUT_MILLIS, (long)(this.serverDelayMillis.getValue() * QUERY_TIMEOUT_DELAY_MULTIPLIER));
               if (nowMillis - this.eventQuerySentAtMillis >= queryTimeoutMillis) {
                  this.retryOrAdvance();
               }
            }
         }
      }
   }

   public EventSearch() {
      super(MODULE_NAME, Category.Player, -1, DESCRIPTION);
      this.eventType = new ModeSetting(EVENT_TYPE_LABEL, DEFAULT_EVENT_TYPE, BEACON_OPTION, METEORITE_OPTION, VOLCANO_OPTION, DEATH_CHEST_OPTION, MASSACRE_OPTION, GEYSER_OPTION, AIRDROP_OPTION, UNDEAD_ALTAR_OPTION);
      this.serverDelayMillis = new SliderSetting(SERVER_DELAY_LABEL, DEFAULT_SERVER_DELAY, MIN_SERVER_DELAY, MAX_SERVER_DELAY, 1.0F);
      this.nextServerIndex = 0;
      this.currentServerIndex = -1;
      this.retryCount = 0;
      this.waitingForServerDelay = false;
      this.serverCommandSentAtMillis = 0L;
      this.eventQuerySentAtMillis = 0L;
      this.lastChatReceivedAtMillis = 0L;
      this.chatBatchPending = false;
      this.hubTimer = new Stopwatch();
      this.eventPatterns = new HashMap<String, String>() {
         private static final String VOLCANO_NAME = "Вулкан";
         private static final String VOLCANO_PATTERN = "\\[\\d+\\] Вулкан:";
         private static final String DEATH_CHEST_NAME = "Сундук смерти";
         private static final String DEATH_CHEST_PATTERN = "\\[\\d+\\] Сундук смерти:";
         private static final String VOTING_NAME = "Голосование";
         private static final String VOTING_PATTERN = "\\[\\d+\\] Голосование:";
         private static final String BEACON_NAME = "Маяк";
         private static final String BEACON_PATTERN = "\\[\\d+\\] Маяк убийца:";
         private static final String MASSACRE_NAME = "Резня";
         private static final String MASSACRE_PATTERN = "\\[\\d+\\] Адская резня";
         private static final String METEORITE_NAME = "Метеорит";
         private static final String METEORITE_PATTERN = "\\[\\d+\\] Метеоритный дождь:";
         private static final String GEYSER_NAME = "Гейзер";
         private static final String GEYSER_PATTERN = "\\[\\d+\\] Гейзер:";
         private static final String AIRDROP_NAME = "Аирдроп";
         private static final String AIRDROP_PATTERN = "\\[\\d+\\] Аир-дроп:";
         private static final String UNDEAD_ALTAR_NAME = "Алтарь нежити";
         private static final String UNDEAD_ALTAR_PATTERN = "\\[\\d+\\] Алтарь нежити:";
         private static final String SANTA_NAME = "Дедмороз";
         private static final String SANTA_PATTERN = "\\[\\d+\\] Дед мороз:";
         private static final String SKULL_NAME = "Череп";
         private static final String SKULL_PATTERN = "\\[\\d+\\] Горящий череп:";

         {
            this.put(VOLCANO_NAME, VOLCANO_PATTERN);
            this.put(DEATH_CHEST_NAME, DEATH_CHEST_PATTERN);
            this.put(VOTING_NAME, VOTING_PATTERN);
            this.put(BEACON_NAME, BEACON_PATTERN);
            this.put(MASSACRE_NAME, MASSACRE_PATTERN);
            this.put(METEORITE_NAME, METEORITE_PATTERN);
            this.put(GEYSER_NAME, GEYSER_PATTERN);
            this.put(AIRDROP_NAME, AIRDROP_PATTERN);
            this.put(UNDEAD_ALTAR_NAME, UNDEAD_ALTAR_PATTERN);
            this.put(SANTA_NAME, SANTA_PATTERN);
            this.put(SKULL_NAME, SKULL_PATTERN);
         }
      };
      this.chatQueue = new ConcurrentLinkedQueue<>();
      this.addSettings(this.eventType, this.serverDelayMillis);
   }
}
