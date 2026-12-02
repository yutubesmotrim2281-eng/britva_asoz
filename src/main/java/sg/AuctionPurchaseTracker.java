package sg;

import britva.client.autobuy.AutoBuyItemRegistry;

import britva.client.BritvaClient;
import britva.client.api.MinecraftAccess;
import britva.client.bot.BotSession;
import britva.client.bot.BotSessionManager;
import britva.client.event.EventBus;
import britva.client.event.Subscribe;
import britva.client.event.impl.EventPacket;
import britva.client.module.impl.player.AutoBuy;
import britva.client.module.impl.player.AutoSell;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.network.protocol.game.ServerboundContainerClickPacket;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class AuctionPurchaseTracker implements sg.SessionBoundListener {
   private static final Map<Object, sg.AuctionPurchaseTracker> trackersBySession = new IdentityHashMap<>();
   private final Object sessionKey;
   private final List<sg.AutoBuyHistoryEntry> history = new ArrayList<>();
   private final List<sg.AuctionPurchaseTracker.BuyTry> pendingPurchases = new ArrayList<>();
   private final List<sg.AuctionPurchaseTracker.Lot> cachedLots = new ArrayList<>();
   private final List<sg.AuctionPurchaseTracker.QueuedChat> queuedChats = new ArrayList<>();
   private final List<ItemStack> inventorySnapshot = new ArrayList<>();
   private long inventorySnapshotAt;
   private int lastAutomatedClickSlot;
   private long lastAutomatedClickAt;
   private final ItemStack[] lastAutomatedStacksBySlot;
   private ItemStack[] menuStackReferences;
   private static final int NO_AUTOMATED_SLOT = Integer.MIN_VALUE;
   private static final String PURCHASE_SUCCESS_PATTERN = "Вы\\s+успешно\\s+купили\\s+(.+?)\\s+за\\s*\\$([0-9][0-9\\s,.]*)!?(?:\\s|$)";
   private static final String PURCHASE_SUCCESS_PREFIX = "вы успешно купили";
   private static final String SCALED_AMOUNT_PATTERN = "([0-9]+(?:[,.][0-9]+)?)\\s*(кк|kk|м|m|к|k|тыс(?:яч)?|тысяч|тысячи|миллион(?:ов|а)?|млн)";
   private static final String NON_DIGITS_PATTERN = "[^0-9]";
   private static final long THOUSAND_MULTIPLIER = 1000L;
   private static final long MILLION_MULTIPLIER = 1000000L;
   private static final long MAX_SCALED_PRICE = 2147483647L;
   private static final String CYRILLIC_THOUSAND_SUFFIX = "к";
   private static final String LATIN_THOUSAND_SUFFIX = "k";
   private static final String RUSSIAN_THOUSAND_PREFIX = "тыс";
   private static final String PLACEHOLDER_PRICE_MARKER = "$ Цена:";
   private static final long MISSING_PRICE = -1L;
   private static final long INVALID_COMPONENT_PRICE = Long.MAX_VALUE;
   private static final long MAX_COMPONENT_PRICE = 2147483647L;
   private static final String LORE_PRICE_FRAGMENT = "Цен";
   private static final String LORE_PRICE_SEPARATOR = ":";
   private static final String NAME_OPEN_BRACKET = "[";
   private static final String NAME_CLOSE_BRACKET = "]";
   private static final String RESOLVED_NAME_COUNT_PATTERN = "\\s*x\\d+$";
   private static final float PRICE_EPSILON = 0.02F;
   private static final String WHITESPACE_PATTERN = "\\s+";
   private static final String NORMALIZED_SPACE = " ";
   private static final String MATCH_NAME_COUNT_PATTERN = "\\s*x\\d+$";

   private boolean isRecentAutomatedClick(ServerboundContainerClickPacket packet) {
      int duplicateWindowMillis = 800;
      if (this.lastAutomatedClickSlot != packet.getSlotNum()) {
         return false;
      } else {
         return System.currentTimeMillis() - this.lastAutomatedClickAt > duplicateWindowMillis
            ? false
            : packet.getClickType() == ClickType.QUICK_MOVE || packet.getClickType() == ClickType.PICKUP;
      }
   }

   private void recordPurchase(sg.AuctionPurchaseTracker.Lot lot, String name, int price, int priorInventoryCount) {
      long now = System.currentTimeMillis();
      String resolvedName = this.resolveName(name, lot.stack());
      if (!this.isDuplicatePurchase(lot, resolvedName, price, now)) {
         ItemStack stack = lot.stack().copy();
         sg.AutoBuyHistoryEntry entry = this.createHistoryEntry(
            stack, resolvedName, lot.count(), price, now
         );
         this.history.addFirst(entry);
         this.pendingPurchases
            .addFirst(
               new sg.AuctionPurchaseTracker.BuyTry(
                  entry,
                  stack,
                  lot.slot(),
                  priorInventoryCount,
                  lot.count(),
                  now,
                  this.normalizeName(name),
                  price,
                  this.resolveUnitPrice(resolvedName, stack, price)
               )
            );
         this.trimToCapacity(this.history, 220);
         this.trimToCapacity(this.pendingPurchases, 220);
      }
   }

   private int parseScaledAmount(Matcher matcher) {
      try {
         double amount = Double.parseDouble(matcher.group(1).replace(',', '.'));
         long multiplier = this.isThousandsSuffix(matcher.group(2)) ? THOUSAND_MULTIPLIER : MILLION_MULTIPLIER;
         long result = Math.round(amount * multiplier);
         return (int)Math.min(result, MAX_SCALED_PRICE);
      } catch (Throwable ignoredAmountError) {
         return -1;
      }
   }

   private String resolveName(String name, ItemStack stack) {
      String resolvedName = name == null ? "" : name.trim();
      if (resolvedName.startsWith(NAME_OPEN_BRACKET) && resolvedName.endsWith(NAME_CLOSE_BRACKET) && resolvedName.length() > 2) {
         resolvedName = resolvedName.substring(1, resolvedName.length() - 1).trim();
      }

      resolvedName = resolvedName.replaceAll(RESOLVED_NAME_COUNT_PATTERN, "").trim();
      return !resolvedName.isEmpty()
         ? resolvedName
         : stack.getItem().getName(stack).getString().trim();
   }

   private boolean isAutoSellRunning() {
      if (!AutoSell.instance.get().isActiveForCurrentSession()) {
         return false;
      }

      AutoSell.switchSessionState();
      return AutoSell.currentStage == AutoSell.Stage.FIND_ITEM ? false : AutoSell.currentStage != AutoSell.Stage.DONE;
   }

   private int inventoryCount(ItemStack stack) {
      return MinecraftAccess.mc.player == null
         ? 0
         : this.countMatchingInventory(MinecraftAccess.mc.player.getInventory().items, stack)
            + this.countMatchingInventory(MinecraftAccess.mc.player.getInventory().armor, stack)
            + this.countMatchingInventory(MinecraftAccess.mc.player.getInventory().offhand, stack);
   }

   private void appendStackCopies(List<ItemStack> destination, List<ItemStack> source) {
      source.forEach(stack -> {
         if (stack != null && !stack.isEmpty()) {
            destination.add(stack.copy());
         }
      });
   }

   private int readLorePrice(ItemStack stack) {
      for (String line : sg.ItemStackInspector.loreLines(stack)) {
         if (line.contains(LORE_PRICE_FRAGMENT) && line.contains(LORE_PRICE_SEPARATOR)) {
            int price = this.parseAmount(line.substring(line.indexOf(58) + 1));
            if (price > 0) {
               return price;
            }
         }
      }

      return -1;
   }

   private boolean isPurchaseConfirmation(String message) {
      return message != null && !message.isEmpty() ? this.normalizeName(message).contains(PURCHASE_SUCCESS_PREFIX) : false;
   }

   private int resolveUnitPrice(String name, ItemStack stack, int totalPrice) {
      if (totalPrice <= 0) {
         return totalPrice;
      } else {
         return !this.isPricedPerItem(name, stack)
            ? totalPrice
            : totalPrice / Math.max(1, stack.getCount());
      }
   }

   private sg.AuctionPurchaseTracker.ChatBuy parsePurchaseChat(String message) {
      if (!this.isPurchaseConfirmation(message)) {
         return null;
      }

      Pattern pattern = Pattern.compile(PURCHASE_SUCCESS_PATTERN, 66);
      Matcher matcher = pattern.matcher(message);
      return !matcher.find()
         ? null
         : new sg.AuctionPurchaseTracker.ChatBuy(matcher.group(1).trim(), this.parseAmount(matcher.group(2)));
   }

   private boolean priceMatches(int price, sg.AuctionPurchaseTracker.BuyTry purchase) {
      if (price <= 0) {
         return false;
      } else if (price != purchase.totalPrice && price != purchase.unitPrice) {
         int tolerance = Math.max(2, Math.round(purchase.totalPrice * PRICE_EPSILON));
         return Math.abs(price - purchase.totalPrice) <= tolerance;
      } else {
         return true;
      }
   }

   private <T> void trimToCapacity(List<T> entries, int capacity) {
      while (entries.size() > capacity) {
         entries.removeLast();
      }
   }

   private AuctionPurchaseTracker(Object sessionKey) {
      this.lastAutomatedClickSlot = NO_AUTOMATED_SLOT;
      this.lastAutomatedStacksBySlot = new ItemStack[64];
      this.sessionKey = sessionKey;
   }

   public void onAutomatedStack(int slot, ItemStack stack) {
      if (slot >= 0 && slot < this.lastAutomatedStacksBySlot.length) {
         if (this.lastAutomatedStacksBySlot[slot] == stack) {
            return;
         }

         this.lastAutomatedStacksBySlot[slot] = stack;
      }

      sg.AuctionPurchaseTracker.Lot lot = this.createLot(slot, stack);
      if (lot != null) {
         this.cacheLot(lot);
      }
   }

   private int priorInventoryCount(int currentCount, ItemStack stack) {
      int snapshotWindowMillis = 2500;
      return !this.inventorySnapshot.isEmpty() && System.currentTimeMillis() - this.inventorySnapshotAt <= snapshotWindowMillis
         ? Math.min(currentCount, this.countMatchingInventory(this.inventorySnapshot, stack))
         : currentCount;
   }

   private void expirePurchase(int index, sg.AuctionPurchaseTracker.BuyTry purchase, long now) {
      if (!purchase.chatConfirmed) {
         int unconfirmedTimeoutMillis = 2000;
         if (now - purchase.createdAt >= unconfirmedTimeoutMillis) {
            this.rejectPurchase(index, purchase);
         }
      } else {
         int confirmationDelayMillis = 400;
         if (now - purchase.chatConfirmedAt >= confirmationDelayMillis) {
            int currentCount = this.inventoryCount(purchase.stack);
            int receivedCount = currentCount - purchase.previousInventoryCount;
            if (receivedCount > purchase.observedCount) {
               purchase.observedCount = receivedCount;
            }

            if (this.hasReceivedCount(purchase, currentCount)) {
               this.confirmPurchase(purchase);
            } else {
               int receiveTimeoutMillis = 2200;
               if (now - purchase.chatConfirmedAt >= receiveTimeoutMillis) {
                  this.rejectPurchase(index, purchase);
               }
            }
         }
      }
   }

   public static sg.AuctionPurchaseTracker currentTracker() {
      Object sessionKey = BotSessionManager.getInstance().getCurrentOwnerKey();
      synchronized (trackersBySession) {
         evictClosedSessions();
         sg.AuctionPurchaseTracker existing = trackersBySession.get(sessionKey);
         if (existing != null) {
            return existing;
         }

         sg.AuctionPurchaseTracker tracker = new sg.AuctionPurchaseTracker(sessionKey);
         trackersBySession.put(sessionKey, tracker);
         if (BritvaClient.betaAccess) {
            EventBus.getInstance().register(tracker);
         }

         return tracker;
      }
   }

   private void confirmFromChat(String message) {
      sg.AuctionPurchaseTracker.ChatBuy chat = this.parsePurchaseChat(message);
      if (chat != null) {
         sg.AuctionPurchaseTracker.BuyTry purchase = this.matchPendingPurchase(chat);
         if (purchase != null) {
            this.confirmPurchase(purchase);
         }
      }
   }

   private boolean hasTextureProfile(ItemStack stack) {
      return sg.ItemStackInspector.textureProfileValue(stack) != null;
   }

   private void recordPurchase(sg.AuctionPurchaseTracker.Lot lot, String name, int price) {
      this.recordPurchase(
         lot, name, price, this.priorInventoryCount(this.inventoryCount(lot.stack()), lot.stack())
      );
   }

   public void clearPendingPurchases() {
      this.pendingPurchases.clear();
      this.queuedChats.clear();
   }

   private boolean inventoryChanged() {
      Inventory inventory = MinecraftAccess.mc.player.getInventory();
      int size = inventory.getContainerSize();
      if (this.inventorySnapshot.size() != size) {
         return true;
      }

      for (int slot = 0; slot < size; slot++) {
         ItemStack current = inventory.getItem(slot);
         ItemStack previous = this.inventorySnapshot.get(slot);
         if (current.getItem() != previous.getItem()
            || current.getCount() != previous.getCount()) {
            return true;
         }
      }

      return false;
   }

   private ChestMenu auctionMenu() {
      if (MinecraftAccess.mc.player == null || MinecraftAccess.mc.screen == null) {
         return null;
      } else if (!sg.AuctionScreenTitles.isAuctionTitle(MinecraftAccess.mc.screen.getTitle().getString())) {
         return null;
      } else {
         return MinecraftAccess.mc.player.containerMenu instanceof ChestMenu menu ? menu : null;
      }
   }

   private int countMatchingInventory(List<ItemStack> inventory, ItemStack stack) {
      int[] count = new int[]{0};
      inventory.forEach(candidate -> {
         if (this.matchesInventoryStack(stack, candidate)) {
            count[0] += candidate.getCount();
         }
      });
      return count[0];
   }

   private String normalizeMatchName(String name) {
      return this.normalizeName(name).replaceAll(MATCH_NAME_COUNT_PATTERN, "").trim();
   }

   private void onClickPacket(ServerboundContainerClickPacket packet) {
      if (this.isPurchaseClick(packet) && !this.isAutoSellRunning()) {
         if (!this.isRecentAutomatedClick(packet)) {
            ChestMenu menu = this.auctionMenu();
            if (menu != null) {
               if (packet.getContainerId() == menu.containerId) {
                  if (this.allowsPickupPage(packet)) {
                     List<sg.AuctionPurchaseTracker.Lot> visibleLots = new ArrayList<>(this.cachedLots);
                     this.refreshLots(menu);
                     sg.AuctionPurchaseTracker.Lot lot = this.resolveClickedLot(packet, menu, visibleLots);
                     if (lot != null) {
                        long price = System.currentTimeMillis();
                        if (!this.isDuplicatePurchase(
                           lot, lot.name(), lot.price(), price
                        )) {
                           this.recordPurchase(lot, lot.name(), lot.price());
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private boolean isPlaceholderStack(ItemStack stack) {
      if (stack != null && !stack.isEmpty()) {
         return stack.getItem() == Items.GRAY_DYE ? true : stack.getDisplayName().getString().contains(PLACEHOLDER_PRICE_MARKER);
      } else {
         return true;
      }
   }

   private int parseAmount(String text) {
      if (text != null && !text.isEmpty()) {
         String normalized = text.toLowerCase().replace(' ', ' ').trim();
         Matcher matcher = Pattern.compile(SCALED_AMOUNT_PATTERN).matcher(normalized);
         if (matcher.find()) {
            return this.parseScaledAmount(matcher);
         }

         String digits = normalized.replaceAll(NON_DIGITS_PATTERN, "");
         if (digits.isEmpty()) {
            return -1;
         }

         try {
            return Integer.parseInt(digits);
         } catch (Throwable ignoredAmountError) {
            return -1;
         }
      } else {
         return -1;
      }
   }

   private void confirmPurchase(sg.AuctionPurchaseTracker.BuyTry purchase) {
      purchase.chatConfirmed = true;
      purchase.chatConfirmedAt = System.currentTimeMillis();
      purchase.entry.markSuccess();
      this.pendingPurchases.remove(purchase);
   }

   private sg.AuctionPurchaseTracker.BuyTry matchPendingPurchase(sg.AuctionPurchaseTracker.ChatBuy chat) {
      long now = System.currentTimeMillis();
      int matchWindowMillis = 4000;
      int bestScore = -1;
      sg.AuctionPurchaseTracker.BuyTry bestMatch = null;
      String normalizedName = this.normalizeName(chat.name());

      for (sg.AuctionPurchaseTracker.BuyTry purchase : this.pendingPurchases) {
         if (!purchase.chatConfirmed && now - purchase.createdAt <= matchWindowMillis) {
            int score = this.purchaseMatchScore(
               chat, purchase, normalizedName, now, matchWindowMillis
            );
            if (score > bestScore) {
               bestScore = score;
               bestMatch = purchase;
            }
         }
      }

      return bestScore < 1 ? null : bestMatch;
   }

   private void queuePurchaseConfirmation(String message) {
      if (this.isPurchaseConfirmation(message)) {
         sg.AuctionPurchaseRules.confirmLatestPurchaseMessage();
         int delayMillis = 120;
         int capacity = 40;
         this.queuedChats.add(new sg.AuctionPurchaseTracker.QueuedChat(message, System.currentTimeMillis() + delayMillis));

         while (this.queuedChats.size() > capacity) {
            this.queuedChats.removeFirst();
         }
      }
   }

   private boolean allowsPickupPage(ServerboundContainerClickPacket packet) {
      if (packet.getClickType() != ClickType.PICKUP) {
         return true;
      } else {
         return MinecraftAccess.mc.screen == null ? false : sg.AuctionScreenTitles.getCurrentPage(MinecraftAccess.mc.screen.getTitle().getString()) > 0;
      }
   }

   private sg.AuctionPurchaseTracker.Lot createLot(int slot, ItemStack stack) {
      if (this.isPlaceholderStack(stack)) {
         return null;
      }

      int price = this.readComponentPrice(stack);
      return price <= 0
         ? null
         : new sg.AuctionPurchaseTracker.Lot(
            slot,
            stack.copy(),
            stack.getItem(),
            this.stackName(stack),
            Math.max(1, stack.getCount()),
            price
         );
   }

   public boolean recordAutomatedPurchase(int slot, ItemStack stack, String name, int price) {
      if (stack == null || stack.isEmpty()) {
         return false;
      }

      if (price <= 0) {
         return false;
      }

      sg.AuctionPurchaseTracker.Lot lot = new sg.AuctionPurchaseTracker.Lot(
         slot,
         stack.copy(),
         stack.getItem(),
         this.resolveName(name, stack),
         Math.max(1, stack.getCount()),
         price
      );
      long now = System.currentTimeMillis();
      if (this.isDuplicatePurchase(lot, lot.name(), lot.price(), now)) {
         return false;
      }

      this.cacheLot(lot);
      this.recordPurchase(lot, lot.name(), lot.price(), this.inventoryCount(lot.stack()));
      this.lastAutomatedClickSlot = slot;
      this.lastAutomatedClickAt = now;
      return true;
   }

   private void processQueuedChats() {
      if (!this.queuedChats.isEmpty()) {
         long now = System.currentTimeMillis();

         for (int index = this.queuedChats.size() - 1; index >= 0; index--) {
            sg.AuctionPurchaseTracker.QueuedChat chat = this.queuedChats.get(index);
            if (now >= chat.runAt()) {
               this.confirmFromChat(chat.text());
               this.queuedChats.remove(index);
            }
         }
      }
   }

   private sg.AuctionPurchaseTracker.Lot readNonPlaceholderLot(int slot, ChestMenu menu) {
      if (slot >= 0 && slot < menu.slots.size()) {
         ItemStack stack = menu.slots.get(slot).getItem();
         if (stack.isEmpty()) {
            return null;
         } else {
            return stack.getItem() == Items.GRAY_DYE
               ? null
               : this.createLot(slot, stack);
         }
      } else {
         return null;
      }
   }

   private boolean isPricedPerItem(String name, ItemStack stack) {
      return sg.AuctionItemNames.isUnitPriced(name)
         ? true
         : AutoBuyItemRegistry.getEnabledItems().stream().anyMatch(item -> item.matches(stack) && item.isUnitPriced());
   }

   private boolean isPurchaseClick(ServerboundContainerClickPacket packet) {
      return packet.getClickType() == ClickType.QUICK_MOVE
         ? true
         : packet.getClickType() == ClickType.PICKUP && packet.getButtonNum() == 0;
   }

   private void cacheLot(sg.AuctionPurchaseTracker.Lot lot) {
      for (int index = this.cachedLots.size() - 1; index >= 0; index--) {
         if (this.cachedLots.get(index).slot() == lot.slot()) {
            this.cachedLots.set(index, lot);
            return;
         }
      }

      this.cachedLots.add(lot);
   }

   @Override
   public Object getSessionKey() {
      return this.sessionKey;
   }

   private boolean hasReceivedCount(sg.AuctionPurchaseTracker.BuyTry purchase, int currentCount) {
      return purchase.observedCount >= purchase.count ? true : purchase.chatConfirmed && currentCount >= purchase.count;
   }

   public List<sg.AutoBuyHistoryEntry> history() {
      return this.history;
   }

   private String stackName(ItemStack stack) {
      String classifiedName = this.classifiedStackName(stack);
      if (!classifiedName.isEmpty()) {
         return classifiedName;
      }

      String displayName = stack.getDisplayName().getString();
      return !displayName.trim().isEmpty()
         ? this.resolveName(displayName, stack)
         : this.resolveName(stack.getItem().toString(), stack);
   }

   private String normalizeName(String name) {
      return name != null && !name.isEmpty() ? name.toLowerCase().trim().replaceAll(WHITESPACE_PATTERN, NORMALIZED_SPACE) : "";
   }

   private static void evictClosedSessions() {
      List<BotSession> sessions = BotSessionManager.getInstance().getSessions();
      Iterator<Entry<Object, sg.AuctionPurchaseTracker>> entries = trackersBySession.entrySet().iterator();

      while (entries.hasNext()) {
         Entry<Object, sg.AuctionPurchaseTracker> entry = entries.next();
         if (entry.getKey() instanceof BotSession session
            && !sessions.contains(session)) {
            EventBus.getInstance().unregister(entry.getValue());
            entries.remove();
         }
      }
   }

   private boolean matchesInventoryStack(ItemStack expected, ItemStack candidate) {
      if (candidate != null && !candidate.isEmpty()) {
         if (candidate.getItem() != expected.getItem()) {
            return false;
         } else if (!this.sameDamage(expected, candidate)) {
            return false;
         } else {
            return !this.hasTextureProfile(expected) && !this.hasTextureProfile(candidate)
               ? true
               : this.sameTextureProfile(expected, candidate);
         }
      } else {
         return false;
      }
   }

   private int readComponentPrice(ItemStack stack) {
      String componentsText = BritvaClient.getStackComponentsText(stack);
      long price = componentsText == null ? MISSING_PRICE : BritvaClient.parseAuctionPrice(componentsText);
      return price > 0L && price != INVALID_COMPONENT_PRICE && price < MAX_COMPONENT_PRICE
         ? (int)price
         : this.readLorePrice(stack);
   }

   @Subscribe
   public void onPacket(EventPacket event) {
      if (AutoBuy.isHistoryEnabled() && AutoBuy.INSTANCE.get().isActiveForCurrentSession()) {
         if (event.isSend() && event.getPacket() instanceof ServerboundContainerClickPacket clickPacket) {
            this.onClickPacket(clickPacket);
         }

         if (event.isReceive() && event.getPacket() instanceof ClientboundSystemChatPacket chatPacket) {
            MinecraftAccess.mc.execute(() -> this.queuePurchaseConfirmation(chatPacket.content().getString()));
         }
      }
   }

   private int purchaseMatchScore(
      sg.AuctionPurchaseTracker.ChatBuy chat,
      sg.AuctionPurchaseTracker.BuyTry purchase,
      String normalizedName,
      long now,
      int matchWindowMillis
   ) {
      boolean nameMatch = this.namesMatch(normalizedName, purchase.normalizedName);
      boolean priceMatch = this.priceMatches(chat.price(), purchase);
      if (!nameMatch && !priceMatch) {
         return -1;
      }

      int score = nameMatch ? 8 : 0;
      if (priceMatch) {
         score += 4;
      }

      return score + Math.max(0, matchWindowMillis - (int)(now - purchase.createdAt)) / 1000;
   }

   private void refreshLots(ChestMenu menu) {
      int lastSlot = Math.min(44, menu.slots.size() - 1);
      boolean changed = this.menuStackReferences == null || this.menuStackReferences.length != lastSlot + 1;
      if (!changed) {
         for (int compareSlot = 0; compareSlot <= lastSlot; compareSlot++) {
            if (this.menuStackReferences[compareSlot] != menu.slots.get(compareSlot).getItem()) {
               changed = true;
               break;
            }
         }
      }

      if (changed) {
         this.menuStackReferences = new ItemStack[lastSlot + 1];

         for (int snapshotSlot = 0; snapshotSlot <= lastSlot; snapshotSlot++) {
            this.menuStackReferences[snapshotSlot] = menu.slots.get(snapshotSlot).getItem();
         }

         this.cachedLots.clear();

         for (int readSlot = 0; readSlot <= lastSlot; readSlot++) {
            sg.AuctionPurchaseTracker.Lot lot = this.readLot(readSlot, menu);
            if (lot != null) {
               this.cacheLot(lot);
            }
         }
      }
   }

   private boolean sameDamage(ItemStack first, ItemStack second) {
      boolean firstDamageable = first.isDamageableItem();
      boolean secondDamageable = second.isDamageableItem();
      if (!firstDamageable && !secondDamageable) {
         return true;
      } else {
         return firstDamageable != secondDamageable
            ? false
            : first.getDamageValue() == second.getDamageValue();
      }
   }

   private sg.AuctionPurchaseTracker.Lot findLot(int slot, List<sg.AuctionPurchaseTracker.Lot> lots) {
      for (sg.AuctionPurchaseTracker.Lot lot : lots) {
         if (lot.slot() == slot) {
            return lot;
         }
      }

      return null;
   }

   private boolean isThousandsSuffix(String suffix) {
      String normalizedSuffix = this.normalizeName(suffix);
      return normalizedSuffix.equals(CYRILLIC_THOUSAND_SUFFIX) || normalizedSuffix.equals(LATIN_THOUSAND_SUFFIX) || normalizedSuffix.startsWith(RUSSIAN_THOUSAND_PREFIX);
   }

   private sg.AuctionPurchaseTracker.Lot readLot(int slot, ChestMenu menu) {
      return slot >= 0 && slot < menu.slots.size()
         ? this.createLot(slot, menu.slots.get(slot).getItem())
         : null;
   }

   public void update() {
      ChestMenu menu = this.auctionMenu();
      if (menu != null) {
         this.refreshLots(menu);
      } else {
         this.cachedLots.clear();
      }

      this.refreshInventorySnapshot();
      this.processQueuedChats();
      this.updatePendingPurchases();
   }

   private sg.AuctionPurchaseTracker.Lot findCachedLot(int slot, ChestMenu menu) {
      for (sg.AuctionPurchaseTracker.Lot lot : this.cachedLots) {
         if (lot.slot() == slot) {
            return lot;
         }
      }

      return this.readLot(slot, menu);
   }

   private void updatePendingPurchases() {
      if (MinecraftAccess.mc.player != null && !this.pendingPurchases.isEmpty()) {
         long now = System.currentTimeMillis();

         for (int index = this.pendingPurchases.size() - 1; index >= 0; index--) {
            this.expirePurchase(index, this.pendingPurchases.get(index), now);
         }
      }
   }

   private sg.AuctionPurchaseTracker.Lot resolveClickedLot(
      ServerboundContainerClickPacket packet, ChestMenu menu, List<sg.AuctionPurchaseTracker.Lot> lots
   ) {
      sg.AuctionPurchaseTracker.Lot lot = this.findCachedLot(packet.getSlotNum(), menu);
      if (lot != null) {
         return lot;
      } else {
         lot = this.findLot(packet.getSlotNum(), lots);
         if (lot != null) {
            return lot;
         } else {
            return packet.getClickType() == ClickType.QUICK_MOVE ? this.readNonPlaceholderLot(packet.getSlotNum(), menu) : null;
         }
      }
   }

   private String classifiedStackName(ItemStack stack) {
      try {
         AutoSell.TargetResult result = sg.AutoSellItemClassifier.classify(stack);
         return result != null && result.itemKey != null ? result.itemKey.trim() : "";
      } catch (Throwable ignoredClassifierError) {
         return "";
      }
   }

   private void rejectPurchase(int index, sg.AuctionPurchaseTracker.BuyTry purchase) {
      purchase.entry.markError();
      this.pendingPurchases.remove(index);
   }

   private sg.AutoBuyHistoryEntry createHistoryEntry(
      ItemStack stack, String name, int count, int price, long now
   ) {
      ItemStack copiedStack = stack.copy();
      copiedStack.setCount(Math.min(copiedStack.getMaxStackSize(), count));
      return new sg.AutoBuyHistoryEntry(
         copiedStack,
         stack.getItem(),
         name,
         count,
         price,
         now,
         sg.PurchaseStatus.Wait
      );
   }

   private boolean namesMatch(String first, String second) {
      String normalizedFirst = this.normalizeMatchName(first);
      String normalizedSecond = this.normalizeMatchName(second);
      if (normalizedFirst.isEmpty() || normalizedSecond.isEmpty()) {
         return false;
      } else {
         return normalizedFirst.equals(normalizedSecond)
            ? true
            : normalizedFirst.contains(normalizedSecond) || normalizedSecond.contains(normalizedFirst);
      }
   }

   private boolean sameTextureProfile(ItemStack first, ItemStack second) {
      String firstTexture = sg.ItemStackInspector.textureProfileValue(first);
      String secondTexture = sg.ItemStackInspector.textureProfileValue(second);
      return firstTexture != null && secondTexture != null ? firstTexture.equals(secondTexture) : false;
   }

   private boolean isDuplicatePurchase(sg.AuctionPurchaseTracker.Lot lot, String name, int price, long now) {
      int duplicateWindowMillis = 2500;
      String normalizedName = this.normalizeName(name);

      for (sg.AuctionPurchaseTracker.BuyTry purchase : this.pendingPurchases) {
         if (now - purchase.createdAt <= duplicateWindowMillis
            && purchase.slot == lot.slot()
            && this.matchesInventoryStack(purchase.stack, lot.stack())
            && (price <= 0 || purchase.totalPrice <= 0 || price == purchase.totalPrice)
            && this.namesMatch(normalizedName, purchase.normalizedName)) {
            return true;
         }
      }

      return false;
   }

   private void refreshInventorySnapshot() {
      if (MinecraftAccess.mc.player == null) {
         this.inventorySnapshot.clear();
         this.menuStackReferences = null;
      } else if (!this.inventorySnapshot.isEmpty() && !this.inventoryChanged()) {
         this.inventorySnapshotAt = System.currentTimeMillis();
      } else {
         this.inventorySnapshot.clear();
         this.appendStackCopies(this.inventorySnapshot, MinecraftAccess.mc.player.getInventory().items);
         this.appendStackCopies(this.inventorySnapshot, MinecraftAccess.mc.player.getInventory().armor);
         this.appendStackCopies(this.inventorySnapshot, MinecraftAccess.mc.player.getInventory().offhand);
         this.inventorySnapshotAt = System.currentTimeMillis();
      }
   }

   private static final class BuyTry {
      private final sg.AutoBuyHistoryEntry entry;
      private final ItemStack stack;
      private final int slot;
      private final int previousInventoryCount;
      private final int count;
      private final long createdAt;
      private final String normalizedName;
      private final int totalPrice;
      private final int unitPrice;
      private int observedCount;
      private boolean chatConfirmed;
      private long chatConfirmedAt;

      private BuyTry(
         sg.AutoBuyHistoryEntry entry,
         ItemStack stack,
         int slot,
         int previousInventoryCount,
         int count,
         long createdAt,
         String normalizedName,
         int totalPrice,
         int unitPrice
      ) {
         this.entry = entry;
         this.stack = stack;
         this.slot = slot;
         this.previousInventoryCount = previousInventoryCount;
         this.count = count;
         this.createdAt = createdAt;
         this.normalizedName = normalizedName;
         this.totalPrice = totalPrice;
         this.unitPrice = unitPrice;
      }
   }

   private record ChatBuy(String name, int price) {
   }

   private record Lot(int slot, ItemStack stack, Item item, String name, int count, int price) {
   }

   private record QueuedChat(String text, long runAt) {
   }
}
