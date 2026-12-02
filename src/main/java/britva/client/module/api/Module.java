package britva.client.module.api;

import britva.client.BritvaClient;
import britva.client.api.MinecraftAccess;
import britva.client.bot.BotSession;
import britva.client.bot.BotSessionManager;
import britva.client.chat.ClientChat;
import britva.client.event.EventBus;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import lombok.Generated;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import sg.ClientTraceLog;
import sg.DisabledTelegramSender;

public abstract class Module implements MinecraftAccess {
   private final String name;
   private final Category category;
   private final List<Setting<?>> settings = new CopyOnWriteArrayList<>();
   private final List<String> searchAliases = new CopyOnWriteArrayList<>();
   private volatile boolean enabled;
   private boolean betaOnly;
   private boolean sessionScoped;
   private boolean globalEventListener;
   private int keybind;
   private String description;
   private boolean holdKeybind;
   public static boolean suppressSettingChangeHandlers;
   private static final int NO_KEYBIND = -1;
   private static volatile int lastConsumableUseTick = -1;
   private static final String ENABLE_HOOK_LABEL = "onEnabled";
   private static final String DISABLE_HOOK_LABEL = "onDisabled";
   private static final double INTERACTION_RANGE = 4.5;
   private static final String MODULE_LOG_CATEGORY = "module";
   private static final String OWNER_REVOKE_LOG_CATEGORY = "module";
   private static final String BETA_REQUIRED_MESSAGE = "У вас нету бета подписки, купить можно на сайте\n\nЕсли вы с Украины или Беларуси - через Telegram или дс тикеты бритвы";

   public final boolean matchesSearch(String query) {
      if (query != null && !query.isEmpty()) {
         String normalizedQuery = query.toLowerCase();
         if (this.name.toLowerCase().contains(normalizedQuery)) {
            return true;
         } else {
            return this.description != null && this.description.toLowerCase().contains(normalizedQuery)
               ? true
               : this.searchAliases.stream().anyMatch(alias -> alias.contains(normalizedQuery));
         }
      } else {
         return true;
      }
   }

   @Generated
   public String getDescription() {
      return this.description;
   }

   @Generated
   public void setBetaOnly(boolean betaOnly) {
      this.betaOnly = betaOnly;
   }

   @Generated
   public boolean isBetaOnly() {
      return this.betaOnly;
   }

   @Generated
   public boolean isGlobalEventListener() {
      return this.globalEventListener;
   }

   public static boolean wasConsumableUsedRecently() {
      int lastUseTick = lastConsumableUseTick;
      if (lastUseTick < 0) {
         return false;
      }

      int currentTick = BotSessionManager.getTickCount();
      return currentTick >= lastUseTick && currentTick - lastUseTick <= 1;
   }

   @Generated
   public void setDescription(String description) {
      this.description = description;
   }

   @Generated
   public void setKeybind(int keybind) {
      this.keybind = keybind;
   }

   @Generated
   public Category getCategory() {
      return this.category;
   }

   protected HitResult pickTarget(double range) {
      return mc.player.pick(range, 1.0F, false);
   }

   public final boolean isActiveForPrimarySession() {
      if (!this.enabled) {
         return false;
      }

      try {
         return BotSessionManager.getInstance().isModuleActiveForControlledSession(this);
      } catch (Throwable sessionCheckFailure) {
         return true;
      }
   }

   @Generated
   public void setSessionScoped(boolean sessionScoped) {
      this.sessionScoped = sessionScoped;
   }

   protected Module(String name, Category category, int keybind, String description) {
      this.name = name;
      this.category = category;
      this.keybind = keybind;
      this.description = description;
   }

   protected void onEnabled() {
      if (this.isBetaOnly() && !BritvaClient.betaAccess) {
         this.setEnabled(false);
         ClientChat.send(BETA_REQUIRED_MESSAGE);
      } else {
         EventBus.getInstance().register(this);
      }
   }

   @Generated
   public boolean isHoldKeybind() {
      return this.holdKeybind;
   }

   @Generated
   public String getName() {
      return this.name;
   }

   protected Module(String name, Category category, int keybind, boolean betaOnly) {
      this(name, category, keybind, "");
      this.setEnabled(betaOnly);
   }

   protected void onDisabled() {
      if (!this.isBetaOnly() || BritvaClient.betaAccess) {
         EventBus.getInstance().unregister(this);
      }
   }

   public void onOwnerGranted() {
   }

   public final void toggle() {
      this.setEnabled(!this.enabled);
   }

   protected static <T extends Module> T getModule(Class<T> moduleClass) {
      return Modules.getInstance().get(moduleClass);
   }

   public final void setEnabled(boolean enabled) {
      if (this.enabled != enabled) {
         this.enabled = enabled;

         try {
            if (this.enabled) {
               this.onEnabled();
            } else {
               this.onDisabled();
            }
         } catch (Exception lifecycleFailure) {
            System.err
               .println(
                  "Error v klac klac module "
                     + this.name
                     + " ("
                     + this.getClass().getName()
                     + "#"
                     + (enabled ? ENABLE_HOOK_LABEL : DISABLE_HOOK_LABEL)
                     + "): "
                     + lifecycleFailure
               );
            lifecycleFailure.printStackTrace();
         }

         BotSessionManager.getInstance().recordManualModuleToggle(this, enabled);
      }
   }

   public final void addSettings(Setting<?>... settings) {
      this.settings.addAll(List.of(settings));

      for (Setting<?> setting : settings) {
         setting.setOwner(this);
      }
   }

   private boolean isEquippableItemInHand(InteractionHand hand) {
      return mc.player == null ? false : mc.player.getItemInHand(hand).has(DataComponents.EQUIPPABLE);
   }

   protected final void releaseInteractionKeys() {
      if (!BotSessionManager.getInstance().isContextSwapped()) {
         if (mc.options != null) {
            mc.options.keyUse.setDown(false);
            mc.options.keyAttack.setDown(false);
         }
      }
   }

   protected final void setUsingItem(boolean usingItem, InteractionHand hand) {
      if (usingItem && this.isEquippableItemInHand(hand)) {
         this.setUsingItem(false, hand);
      } else {
         boolean usingConsumable = usingItem
            && mc.player != null
            && mc.player.getItemInHand(hand).has(DataComponents.CONSUMABLE);
         if (usingConsumable && !BotSessionManager.getInstance().isContextSwapped()) {
            lastConsumableUseTick = BotSessionManager.getTickCount();
         }

         if (BotSessionManager.getInstance().isContextSwapped()) {
            if (mc.gameMode != null && mc.player != null) {
               if (!usingItem) {
                  if (mc.player.isUsingItem()) {
                     mc.gameMode.releaseUsingItem(mc.player);
                  }
               } else if (!mc.player.isUsingItem() && !mc.player.isHandsBusy()) {
                  if (!usingConsumable) {
                     HitResult hitResult = this.pickTarget(INTERACTION_RANGE);
                     if (hitResult instanceof BlockHitResult blockHit
                        && hitResult.getType() == HitResult.Type.BLOCK) {
                        InteractionResult interactionResult = mc.gameMode.useItemOn(mc.player, hand, blockHit);
                        if (interactionResult.consumesAction()) {
                           return;
                        }
                     }
                  }

                  mc.gameMode.useItem(mc.player, hand);
               }
            }
         } else if (mc.options != null) {
            if (mc.options.keyUse.isDown() != usingItem) {
               mc.options.keyUse.setDown(usingItem);
            }
         }
      }
   }

   public String getSessionStatus(Object sessionKey) {
      return null;
   }

   public void migrateSessionState(Object previousSessionKey, Object newSessionKey) {
   }

   @Generated
   public int getKeybind() {
      return this.keybind;
   }

   @Generated
   public boolean isSessionScoped() {
      return this.sessionScoped;
   }

   protected final void setUsingMainHandItem(boolean usingItem) {
      this.setUsingItem(usingItem, InteractionHand.MAIN_HAND);
   }

   @Generated
   public void setHoldKeybind(boolean holdKeybind) {
      this.holdKeybind = holdKeybind;
   }

   protected Module(String name, Category category, int keybind) {
      this(name, category, keybind, "");
   }

   @Generated
   public List<String> getSearchAliases() {
      return this.searchAliases;
   }

   void onSettingChanged(Setting<?> setting) {
      if (!suppressSettingChangeHandlers && this.sessionScoped && this.enabled && !setting.isAllowChangeWhileEnabled()) {
         ClientChat.send("§e[" + this.name + "] ты поменял «" + setting.getName() + "» — выключаюсь, включи меня заново");
         this.revokeCurrentOwner();
         if (BotSessionManager.getInstance().countModuleOwners(this.name) == 0) {
            this.setEnabled(false);
         }
      }
   }

   public final boolean isActiveForCurrentSession() {
      if (!this.enabled) {
         return false;
      }

      try {
         return BotSessionManager.getInstance().isModuleActiveForCurrentSession(this);
      } catch (Throwable sessionCheckFailure) {
         return true;
      }
   }

   @Generated
   public List<Setting<?>> getSettings() {
      return this.settings;
   }

   public void onConfigLoaded() {
   }

   @Generated
   public void setGlobalEventListener(boolean globalEventListener) {
      this.globalEventListener = globalEventListener;
   }

   public void onOwnerRevoked() {
   }

   public final Module addSearchAliases(String... aliases) {
      if (aliases != null) {
         List.of(aliases).forEach(alias -> {
            if (alias != null && !alias.isBlank()) {
               this.searchAliases.add(alias.toLowerCase());
            }
         });
      }

      return this;
   }

   protected final void sendNotification(String telegramMessage, String chatMessage) {
      String notificationCredential = sg.DisabledTelegramSender.botToken;
      String notificationDestination = sg.DisabledTelegramSender.clientId;
      if (notificationCredential != null
         && !notificationCredential.isEmpty()
         && notificationDestination != null
         && !notificationDestination.isEmpty()) {
         sg.DisabledTelegramSender.onProfileNotification(telegramMessage, BotSessionManager.getInstance().getCurrentAccountName());
      } else {
         ClientChat.send(chatMessage);
      }
   }

   @Generated
   public boolean isEnabled() {
      return this.enabled;
   }

   protected void revokeCurrentOwner() {
      if (BotSessionManager.getInstance().getCurrentOwnerKey() instanceof BotSession session) {
         if (!session.releaseModule(this.getName())) {
            return;
         }

         sg.ClientTraceLog.log(MODULE_LOG_CATEGORY, this.getName() + " снят с " + session.getNickname() + " (самим модулем)");

         try {
            this.onOwnerRevoked();
         } catch (Throwable ownerRevocationFailure) {
            sg.ClientTraceLog.log(OWNER_REVOKE_LOG_CATEGORY, this.getName() + ": onOwnerRevoked упал: " + ownerRevocationFailure);
         }
      }
   }
}
