package britva.client.module.impl.player;

import britva.client.BritvaClient;
import britva.client.bot.BotSessionManager;
import britva.client.chat.ClientChat;
import britva.client.event.Subscribe;
import britva.client.event.impl.EventPacket;
import britva.client.event.impl.KeyboardBindEvent;
import britva.client.event.impl.MouseBindEvent;
import britva.client.event.impl.PlayerUpdateEvent;
import britva.client.module.api.Category;
import britva.client.module.api.Module;
import britva.client.setting.BooleanSetting;
import britva.client.setting.KeybindSetting;
import com.mojang.blaze3d.platform.InputConstants;
import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import lombok.Generated;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.network.protocol.game.ServerboundChatCommandPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import org.lwjgl.glfw.GLFW;
import sg.LazyValue;
import sg.SessionResourcePackState;

public class AucHelper extends Module {
   public static sg.LazyValue<AucHelper> INSTANCE = sg.LazyValue.of(() -> Module.getModule(AucHelper.class));
   KeybindSetting searchItemBind;
   BooleanSetting chatCalculator;
   public BooleanSetting storageLotPrices;
   private static final String 西У = " Цена за шт:";
   private static final NumberFormat PRICE_FORMAT = NumberFormat.getInstance(Locale.US);
   private long lastPriceRefreshAt;
   private static final long ну = 200L;
   private ItemStack[] cachedStacks;
   private long[] cachedPrices;
   private final ThreadLocal<Boolean> commandRewriteInProgress;
   private float cheapestLotX;
   private float cheapestLotY;
   private float cheapestUnitX;
   private float cheapestUnitY;
   private String pendingFallbackItemId;
   private long searchSentAt;
   private Object searchSession;
   private static final long нП = 2000L;
   private boolean searchBindDown;
   private static final String MODULE_NAME = "AucHelper";
   private static final String MODULE_DESCRIPTION = "Помощь по аукциону";
   private static final String SEARCH_BIND_LABEL = "Поиск предмета";
   private static final String CALCULATOR_LABEL = "Калькулятор в чате";
   private static final String STORAGE_LOT_PRICES_LABEL = "Стоимость лотов в хранилище";
   private static final float INITIAL_CHEAPEST_LOT_X = 5000.0F;
   private static final float INITIAL_CHEAPEST_LOT_Y = 5000.0F;
   private static final float INITIAL_CHEAPEST_UNIT_X = 5000.0F;
   private static final float INITIAL_CHEAPEST_UNIT_Y = 5000.0F;
   private static final String AUCTION_SEARCH_ALIAS = "аукцион";
   private static final String HELPER_SEARCH_ALIAS = "хелпер";
   private static final String ASSISTANT_SEARCH_ALIAS = "помощник";
   private static final String ENGLISH_HELPER_SEARCH_ALIAS = "auctionhelper";
   private static final String ENGLISH_AUCTION_SEARCH_ALIAS = "auction";
   private static final String SELL_GUI_COMMAND_PREFIX = "ah sellgui ";
   private static final String SELL_COMMAND_PREFIX = "ah sell ";
   private static final String EXPRESSION_WHITESPACE_REGEX = "\\s+";
   private static final String MULTIPLICATION_REGEX = "\\*";
   private static final String MILLION_CYRILLIC_SUFFIX = "млн";
   private static final long MILLION_CYRILLIC_MULTIPLIER = 1000000L;
   private static final String DOUBLE_K_SUFFIX = "кк";
   private static final long DOUBLE_K_MULTIPLIER = 1000000L;
   private static final String THOUSAND_CYRILLIC_SUFFIX = "к";
   private static final long THOUSAND_CYRILLIC_MULTIPLIER = 1000L;
   private static final long LATIN_K_MULTIPLIER = 1000L;
   private static final long LATIN_M_MULTIPLIER = 1000000L;
   private static final String EMPTY_HAND_MESSAGE = "У вас нету предмета в руке";
   private static final String MENDING_SEARCH_TEXT = "книга починка";
   private static final String UNENCHANTED_BOOK_MESSAGE = "Книга без зачарований";
   private static final String SILK_TOUCH_SEARCH_TEXT = "книга шелковое касание";
   private static final String BOOK_SEARCH_TEXT = "книга";
   private static final long FALLBACK_RESPONSE_MILLIS = 2000L;
   private static final String MISSING_ITEM_MARKER = "такого предмета";
   private static final String EXISTS_RESPONSE_MARKER = "существует";
   private static final String HAS_CUSTOM_ENCHANTMENTS_KEY = "minecraft:custom-enchantments";
   private static final String READ_CUSTOM_ENCHANTMENTS_KEY = "minecraft:custom-enchantments";
   private static final String CUSTOM_ENCHANTMENT_TYPE_KEY = "minecraft:type";
   private static final String HAS_FUNTIME_ID_KEY = "minecraft:ftid";
   private static final String READ_FUNTIME_ID_KEY = "minecraft:ftid";
   private static final String HAS_BUKKIT_VALUES_KEY = "PublicBukkitValues";
   private static final String READ_BUKKIT_VALUES_KEY = "PublicBukkitValues";
   private static final String SEARCH_NAME_FILTER_REGEX = "[^a-zA-Zа-яА-ЯёЁ0-9 ]";
   private static final String SEARCH_NAME_WHITESPACE_REGEX = "\\s+";
   private static final String SEARCH_NAME_SPACE = " ";
   private static final String RUSSIAN_NAME_FILTER_REGEX = "[^а-яА-ЯёЁ ]";
   private static final String RUSSIAN_NAME_WHITESPACE_REGEX = "\\s+";
   private static final String RUSSIAN_NAME_SPACE = " ";
   private static final String ITEM_ID_SEPARATOR = "_";
   private static final String PACK_STORAGE_TITLE = "Хранилище";
   private static final String PACK_AUCTION_TITLE = "Аукцион";
   private static final String PACK_SEARCH_TITLE = "Поиск:";
   private static final String PACK_ENCODED_TITLE = "0A";
   private static final String PLAIN_AUCTION_TITLE = "Аукцион";
   private static final String PLAIN_SEARCH_TITLE = "Поиск:";
   private static final String PLAIN_TITLE_PREFIX = "☃";
   private static final String PLAIN_PRICE_TITLE_MARKER = "П:";
   private static final String SHULKER_TITLE_MARKER = "шалкер";
   private static final long INITIAL_PRICE_SENTINEL = Long.MIN_VALUE;
   private static final long PRICE_REFRESH_MILLIS = 200L;
   private static final double INITIAL_LOWEST_LOT_PRICE = Double.MAX_VALUE;
   private static final double INITIAL_LOWEST_UNIT_PRICE = Double.MAX_VALUE;
   private static final long EMPTY_SLOT_PRICE_SENTINEL = Long.MIN_VALUE;
   private static final long CACHE_MISS_PRICE_SENTINEL = Long.MIN_VALUE;
   private static final long LORE_INVALID_PRICE_SENTINEL = Long.MAX_VALUE;
   private static final String HAS_UNIT_PRICE_LABEL = " Цена за шт:";
   private static final String CURRENCY_GLYPH = "⛀";
   private static final String UNIT_PRICE_LABEL = " Цена за шт:";
   private static final String PRICE_CURRENCY_MARKER = "$";
   private static final String PRICE_LABEL_CYRILLIC_A = "ена:";
   private static final String PRICE_LABEL_LATIN_A = "енa:";
   private static final long LOWEST_INVALID_PRICE_SENTINEL = Long.MAX_VALUE;
   private static final float MISSING_CHEAPEST_LOT_X = 5000.0F;
   private static final float MISSING_CHEAPEST_LOT_Y = 5000.0F;
   private static final float MISSING_CHEAPEST_UNIT_X = 5000.0F;
   private static final float MISSING_CHEAPEST_UNIT_Y = 5000.0F;
   private static final float RESET_CHEAPEST_LOT_X = 5000.0F;
   private static final float RESET_CHEAPEST_LOT_Y = 5000.0F;
   private static final float RESET_CHEAPEST_UNIT_X = 5000.0F;
   private static final float RESET_CHEAPEST_UNIT_Y = 5000.0F;
   private static final int UNIT_VALUE_COLOR = 65280;
   private static final int UNIT_LABEL_COLOR = 16777190;
   private static final int UNIT_GLYPH_COLOR = 65280;

   private static boolean hasEnchantment(ItemEnchantments enchantments, ResourceKey<Enchantment> enchantment) {
      for (Entry<Holder<Enchantment>> entry : enchantments.entrySet()) {
         if (entry.getKey().is(enchantment)) {
            return true;
         }
      }

      return false;
   }

   @Generated
   public float getCheapestUnitY() {
      return this.cheapestUnitY;
   }

   public AucHelper() {
      super(MODULE_NAME, Category.Player, -1, MODULE_DESCRIPTION);
      this.searchItemBind = new KeybindSetting(SEARCH_BIND_LABEL, "", -1);
      this.chatCalculator = new BooleanSetting(CALCULATOR_LABEL, true);
      this.storageLotPrices = new BooleanSetting(STORAGE_LOT_PRICES_LABEL, true);
      this.lastPriceRefreshAt = 0L;
      this.cachedStacks = new ItemStack[0];
      this.cachedPrices = new long[0];
      this.commandRewriteInProgress = ThreadLocal.withInitial(() -> false);
      this.cheapestLotX = INITIAL_CHEAPEST_LOT_X;
      this.cheapestLotY = INITIAL_CHEAPEST_LOT_Y;
      this.cheapestUnitX = INITIAL_CHEAPEST_UNIT_X;
      this.cheapestUnitY = INITIAL_CHEAPEST_UNIT_Y;
      this.addSearchAliases(AUCTION_SEARCH_ALIAS, HELPER_SEARCH_ALIAS, ASSISTANT_SEARCH_ALIAS, ENGLISH_HELPER_SEARCH_ALIAS, ENGLISH_AUCTION_SEARCH_ALIAS);
      this.addSettings(this.searchItemBind, this.chatCalculator, this.storageLotPrices);
   }

   @Generated
   public void setCheapestLotY(float y) {
      this.cheapestLotY = y;
   }

   private static String sanitizeSearchName(String name) {
      return name.replaceAll(SEARCH_NAME_FILTER_REGEX, "").replaceAll(SEARCH_NAME_WHITESPACE_REGEX, SEARCH_NAME_SPACE).trim();
   }

   private void searchEnchantedBook(ItemStack stack) {
      ItemEnchantments enchantments = stack.get(DataComponents.STORED_ENCHANTMENTS);
      if (enchantments != null && hasEnchantment(enchantments, Enchantments.MENDING)) {
         this.sendAuctionSearch(MENDING_SEARCH_TEXT);
         this.pendingFallbackItemId = null;
      } else {
         String customAlias = getCustomEnchantmentAlias(stack);
         if (customAlias != null) {
            this.sendAuctionSearch("книга " + customAlias);
            this.pendingFallbackItemId = null;
         } else if (enchantments == null || enchantments.isEmpty()) {
            ClientChat.send(UNENCHANTED_BOOK_MESSAGE);
            this.pendingFallbackItemId = null;
         } else if (hasEnchantment(enchantments, Enchantments.SILK_TOUCH)) {
            this.sendAuctionSearch(SILK_TOUCH_SEARCH_TEXT);
            this.pendingFallbackItemId = null;
         } else {
            Entry<Holder<Enchantment>> firstEnchantment = enchantments.entrySet().iterator().next();
            String enchantmentName = sanitizeRussianName(firstEnchantment.getKey().value().description().getString()).toLowerCase();
            this.sendAuctionSearch(enchantmentName.isEmpty() ? BOOK_SEARCH_TEXT : "книга " + enchantmentName);
            this.pendingFallbackItemId = null;
         }
      }
   }

   @Override
   protected void onEnabled() {
      super.onEnabled();
      this.commandRewriteInProgress.remove();
      this.searchSession = null;
      this.pendingFallbackItemId = null;
      this.searchBindDown = isBindDown(this.searchItemBind);
      this.resetPriceHighlights();
   }

   private static String getCustomEnchantmentAlias(ItemStack stack) {
      CompoundTag bukkitValues = getBukkitValues(stack);
      if (bukkitValues != null && bukkitValues.contains(HAS_CUSTOM_ENCHANTMENTS_KEY, 9)) {
         ListTag customEnchantments = bukkitValues.getList(READ_CUSTOM_ENCHANTMENTS_KEY, 10);
         if (customEnchantments.isEmpty()) {
            return null;
         }

         String type = customEnchantments.getCompound(0).getString(CUSTOM_ENCHANTMENT_TYPE_KEY);
         return type.isEmpty() ? null : AuctionItemAliasRegistry.CUSTOM_ENCHANTMENT_NAMES.getOrDefault(type, type);
      } else {
         return null;
      }
   }

   @Generated
   public void setCheapestUnitY(float y) {
      this.cheapestUnitY = y;
   }

   @Generated
   public void setCheapestUnitX(float x) {
      this.cheapestUnitX = x;
   }

   public static boolean isBindDown(KeybindSetting bind) {
      int key = bind.getKey();
      long window = Minecraft.getInstance().getWindow().getWindow();
      if (key >= 0) {
         return InputConstants.isKeyDown(window, key);
      }

      return switch (key) {
         case -100 -> GLFW.glfwGetMouseButton(window, 0) == 1;
         case -99 -> GLFW.glfwGetMouseButton(window, 1) == 1;
         case -98 -> GLFW.glfwGetMouseButton(window, 2) == 1;
         case -97 -> GLFW.glfwGetMouseButton(window, 3) == 1;
         case -96 -> GLFW.glfwGetMouseButton(window, 4) == 1;
         case -95 -> GLFW.glfwGetMouseButton(window, 5) == 1;
         case -94 -> GLFW.glfwGetMouseButton(window, 6) == 1;
         case -93 -> GLFW.glfwGetMouseButton(window, 7) == 1;
         default -> false;
      };
   }

   private void resetPriceHighlights() {
      this.setCheapestLotX(RESET_CHEAPEST_LOT_X);
      this.setCheapestLotY(RESET_CHEAPEST_LOT_Y);
      this.setCheapestUnitX(RESET_CHEAPEST_UNIT_X);
      this.setCheapestUnitY(RESET_CHEAPEST_UNIT_Y);
      if (this.cachedStacks.length != 0) {
         this.cachedStacks = new ItemStack[0];
         this.cachedPrices = new long[0];
      }

      this.lastPriceRefreshAt = 0L;
   }

   @Generated
   public float getCheapestLotY() {
      return this.cheapestLotY;
   }

   @Generated
   public float getCheapestUnitX() {
      return this.cheapestUnitX;
   }

   private void sendAuctionSearch(String query) {
      if (mc.player != null && mc.player.connection != null) {
         mc.player.connection.sendCommand("ah search " + query);
      }
   }

   @Subscribe
   public void onMouseBind(MouseBindEvent event) {
      if (mc.screen == null) {
         this.updateSearchBind();
      }
   }

   private static String humanizeItemId(String itemId) {
      if (itemId != null && !itemId.isEmpty()) {
         StringBuilder result = new StringBuilder();

         for (String word : itemId.split(ITEM_ID_SEPARATOR)) {
            if (!word.isEmpty()) {
               if (result.length() > 0) {
                  result.append(' ');
               }

               result.append(Character.toUpperCase(word.charAt(0)));
               if (word.length() > 1) {
                  result.append(word.substring(1).toLowerCase());
               }
            }
         }

         return result.toString();
      } else {
         return itemId;
      }
   }

   @Generated
   public void setCheapestLotX(float x) {
      this.cheapestLotX = x;
   }

   private Long parsePriceFactor(String factorText) {
      if (factorText == null) {
         return null;
      }

      String normalizedText = factorText.trim().toLowerCase().replace(',', '.');
      if (normalizedText.isEmpty()) {
         return null;
      }

      long multiplier = 1L;
      int numericEnd = normalizedText.length();
      if (normalizedText.endsWith(MILLION_CYRILLIC_SUFFIX)) {
         multiplier = MILLION_CYRILLIC_MULTIPLIER;
         numericEnd -= 3;
      } else if (normalizedText.endsWith(DOUBLE_K_SUFFIX)) {
         multiplier = DOUBLE_K_MULTIPLIER;
         numericEnd -= 2;
      } else if (normalizedText.endsWith(THOUSAND_CYRILLIC_SUFFIX)) {
         multiplier = THOUSAND_CYRILLIC_MULTIPLIER;
         numericEnd--;
      } else {
         while (numericEnd > 0) {
            char suffixChar = normalizedText.charAt(numericEnd - 1);
            if (suffixChar == 'k') {
               multiplier *= LATIN_K_MULTIPLIER;
               numericEnd--;
            } else {
               if (suffixChar != 'm') {
                  break;
               }

               multiplier *= LATIN_M_MULTIPLIER;
               numericEnd--;
            }
         }
      }

      String numericText = normalizedText.substring(0, numericEnd);
      if (numericText.isEmpty()) {
         return null;
      }

      try {
         if (numericText.indexOf(46) >= 0) {
            double decimalValue = Double.parseDouble(numericText);
            return decimalValue < 0.0 ? null : Math.round(decimalValue * multiplier);
         } else {
            long integerValue = Long.parseLong(numericText);
            return integerValue < 0L ? null : Math.multiplyExact(integerValue, multiplier);
         }
      } catch (NumberFormatException | ArithmeticException invalidFactor) {
         return null;
      }
   }

   private Long evaluatePriceProduct(String expression) {
      String normalizedExpression = expression.replaceAll(EXPRESSION_WHITESPACE_REGEX, "");
      if (normalizedExpression.isEmpty()) {
         return null;
      }

      String[] factors = normalizedExpression.split(MULTIPLICATION_REGEX);
      if (factors.length < 2) {
         return null;
      }

      long product = 1L;

      for (String factorText : factors) {
         Long factor = this.parsePriceFactor(factorText);
         if (factor == null) {
            return null;
         }

         try {
            product = Math.multiplyExact(product, factor);
         } catch (ArithmeticException overflow) {
            return null;
         }
      }

      return product;
   }

   private static CompoundTag getBukkitValues(ItemStack stack) {
      CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
      if (customData == null) {
         return null;
      }

      CompoundTag tag = customData.copyTag();
      return !tag.contains(HAS_BUKKIT_VALUES_KEY, 10) ? null : tag.getCompound(READ_BUKKIT_VALUES_KEY);
   }

   private static String getFunTimeItemId(ItemStack stack) {
      CompoundTag bukkitValues = getBukkitValues(stack);
      if (bukkitValues != null && bukkitValues.contains(HAS_FUNTIME_ID_KEY, 8)) {
         String itemId = bukkitValues.getString(READ_FUNTIME_ID_KEY);
         return itemId.isEmpty() ? null : itemId;
      } else {
         return null;
      }
   }

   private static String sanitizeRussianName(String name) {
      return name.replaceAll(RUSSIAN_NAME_FILTER_REGEX, "").replaceAll(RUSSIAN_NAME_WHITESPACE_REGEX, RUSSIAN_NAME_SPACE).trim();
   }

   @Subscribe
   public void onPlayerUpdate(PlayerUpdateEvent event) {
      if (mc.screen == null) {
         this.updateSearchBind();
      }

      if (!(mc.screen instanceof ContainerScreen containerScreen)) {
         this.resetPriceHighlights();
      } else {
         String screenTitle = containerScreen.getTitle().getString();
         boolean resourcePackAccepted = sg.SessionResourcePackState.isAccepted();
         if (resourcePackAccepted) {
            if (screenTitle.contains(PACK_STORAGE_TITLE)) {
               this.resetPriceHighlights();
               return;
            }

            if (!screenTitle.contains(PACK_AUCTION_TITLE) && !screenTitle.contains(PACK_SEARCH_TITLE) && !screenTitle.contains(PACK_ENCODED_TITLE)) {
               this.resetPriceHighlights();
               return;
            }
         } else if (!screenTitle.contains(PLAIN_AUCTION_TITLE) && !screenTitle.contains(PLAIN_SEARCH_TITLE) && (!screenTitle.startsWith(PLAIN_TITLE_PREFIX) || !screenTitle.contains(PLAIN_PRICE_TITLE_MARKER))) {
            this.resetPriceHighlights();
            return;
         }

         if (!(mc.player.containerMenu instanceof ChestMenu chestMenu)) {
            this.resetPriceHighlights();
         } else {
            boolean shulkerSearch = screenTitle.toLowerCase().contains(SHULKER_TITLE_MARKER);
            List<Slot> slots = chestMenu.slots;
            int slotCount = slots.size();
            if (this.cachedStacks.length != slotCount) {
               this.cachedStacks = new ItemStack[slotCount];
               this.cachedPrices = new long[slotCount];
               Arrays.fill(this.cachedPrices, INITIAL_PRICE_SENTINEL);
            }

            long nowMillis = System.currentTimeMillis();
            boolean refreshPrices = nowMillis - this.lastPriceRefreshAt >= PRICE_REFRESH_MILLIS;
            if (refreshPrices) {
               this.lastPriceRefreshAt = nowMillis;
            }

            Slot cheapestLot = null;
            Slot cheapestUnit = null;
            double lowestLotPrice = INITIAL_LOWEST_LOT_PRICE;
            double lowestUnitPrice = INITIAL_LOWEST_UNIT_PRICE;

            for (int slotIndex = 0; slotIndex < slotCount; slotIndex++) {
               Slot slot = slots.get(slotIndex);
               if (slot.index <= 44) {
                  ItemStack stack = slot.getItem();
                  if (stack.isEmpty()) {
                     this.cachedStacks[slotIndex] = null;
                     this.cachedPrices[slotIndex] = EMPTY_SLOT_PRICE_SENTINEL;
                  } else {
                     Item item = stack.getItem();
                     if (item != Items.GRAY_DYE
                        && (
                           !(!shulkerSearch && item instanceof BlockItem blockItem)
                              || !(blockItem.getBlock() instanceof ShulkerBoxBlock)
                        )) {
                        int count = stack.getCount();
                        long lotPrice;
                        if (!refreshPrices
                           && this.cachedStacks[slotIndex] == stack
                           && this.cachedPrices[slotIndex] != CACHE_MISS_PRICE_SENTINEL) {
                           lotPrice = this.cachedPrices[slotIndex];
                        } else {
                           String componentsText = BritvaClient.getStackComponentsText(stack);
                           if (componentsText == null) {
                              this.cachedStacks[slotIndex] = stack;
                              this.cachedPrices[slotIndex] = 0L;
                              continue;
                           }

                           lotPrice = BritvaClient.parseAuctionPrice(componentsText);
                           this.cachedStacks[slotIndex] = stack;
                           this.cachedPrices[slotIndex] = lotPrice;
                           if (lotPrice > 0L && lotPrice != LORE_INVALID_PRICE_SENTINEL && count > 1) {
                              long unitPrice = lotPrice / count;
                              ItemLore lore = stack.get(DataComponents.LORE);
                              boolean hasUnitPrice = false;
                              if (lore != null) {
                                 for (Component loreLine : lore.lines()) {
                                    if (loreLine.getString().contains(HAS_UNIT_PRICE_LABEL.trim())) {
                                       hasUnitPrice = true;
                                       break;
                                    }
                                 }
                              }

                              if (!hasUnitPrice) {
                                 List<Component> updatedLore = new ArrayList<>();
                                 if (lore != null) {
                                    updatedLore.addAll(lore.lines());
                                 }

                                 String formattedUnitPrice = PRICE_FORMAT.format(unitPrice);
                                 Component unitPriceLine = Component.literal(CURRENCY_GLYPH)
                                    .withStyle(style -> style.withColor(UNIT_GLYPH_COLOR).withItalic(false))
                                    .append(Component.literal(UNIT_PRICE_LABEL).withStyle(style -> style.withColor(UNIT_LABEL_COLOR).withItalic(false)))
                                    .append(
                                       Component.literal(" " + formattedUnitPrice)
                                          .withStyle(style -> style.withColor(UNIT_VALUE_COLOR).withItalic(false))
                                    );
                                 int insertAt = -1;

                                 for (int loreIndex = 0;
                                    loreIndex < updatedLore.size();
                                    loreIndex++
                                 ) {
                                    String loreText = updatedLore.get(loreIndex).getString();
                                    if (loreText.contains(PRICE_CURRENCY_MARKER)
                                       && (loreText.contains(PRICE_LABEL_CYRILLIC_A) || loreText.contains(PRICE_LABEL_LATIN_A))) {
                                       insertAt = loreIndex + 1;
                                       break;
                                    }
                                 }

                                 if (insertAt >= 0 && insertAt <= updatedLore.size()) {
                                    updatedLore.add(insertAt, unitPriceLine);
                                 } else {
                                    updatedLore.add(unitPriceLine);
                                 }

                                 stack.set(DataComponents.LORE, new ItemLore(updatedLore));
                              }
                           }
                        }

                        if (lotPrice > 0L && lotPrice != LOWEST_INVALID_PRICE_SENTINEL) {
                           if (lotPrice < lowestLotPrice) {
                              lowestLotPrice = lotPrice;
                              cheapestLot = slot;
                           }

                           double unitPriceValue = (double)lotPrice / count;
                           if (unitPriceValue < lowestUnitPrice) {
                              lowestUnitPrice = unitPriceValue;
                              cheapestUnit = slot;
                           }
                        }
                     }
                  }
               }
            }

            if (cheapestLot != null) {
               this.setCheapestLotX(cheapestLot.x);
               this.setCheapestLotY(cheapestLot.y);
            } else {
               this.setCheapestLotX(MISSING_CHEAPEST_LOT_X);
               this.setCheapestLotY(MISSING_CHEAPEST_LOT_Y);
            }

            if (cheapestUnit != null) {
               this.setCheapestUnitX(cheapestUnit.x);
               this.setCheapestUnitY(cheapestUnit.y);
            } else {
               this.setCheapestUnitX(MISSING_CHEAPEST_UNIT_X);
               this.setCheapestUnitY(MISSING_CHEAPEST_UNIT_Y);
            }
         }
      }
   }

   private void updateSearchBind() {
      boolean bindDown = isBindDown(this.searchItemBind);
      if (bindDown && !this.searchBindDown) {
         this.searchHeldItem();
      }

      this.searchBindDown = bindDown;
   }

   private static String getFirstPotionEffectName(ItemStack stack) {
      PotionContents potionContents = stack.get(DataComponents.POTION_CONTENTS);
      if (potionContents == null) {
         return null;
      }

      Iterator<MobEffectInstance> effects = potionContents.getAllEffects().iterator();
      if (!effects.hasNext()) {
         return null;
      }

      String effectName = sanitizeRussianName(effects.next().getEffect().value().getDisplayName().getString());
      return effectName.isEmpty() ? null : effectName;
   }

   @Generated
   public float getCheapestLotX() {
      return this.cheapestLotX;
   }

   public void searchHeldItem() {
      if (mc.player != null && mc.player.connection != null) {
         ItemStack heldStack = mc.player.getMainHandItem();
         if (!heldStack.isEmpty() && heldStack.getItem() != Items.AIR) {
            this.searchSentAt = System.currentTimeMillis();
            this.pendingFallbackItemId = BuiltInRegistries.ITEM.getKey(heldStack.getItem()).getPath();
            this.searchSession = BotSessionManager.getInstance().getCurrentOwnerKey();
            if (heldStack.getItem() == Items.ENCHANTED_BOOK) {
               this.searchEnchantedBook(heldStack);
            } else {
               String funTimeId = getFunTimeItemId(heldStack);
               if (funTimeId != null) {
                  String funTimeAlias = AuctionItemAliasRegistry.CUSTOM_ITEM_NAMES.get(funTimeId);
                  if (funTimeAlias != null) {
                     this.sendAuctionSearch(funTimeAlias);
                     return;
                  }
               }

               String displayName = sanitizeSearchName(heldStack.getHoverName().getString());
               String displayAlias = AuctionItemAliasRegistry.DISPLAY_NAME_ALIASES.get(displayName.toLowerCase());
               if (displayAlias != null) {
                  this.sendAuctionSearch(displayAlias);
               } else {
                  String potionEffectName = getFirstPotionEffectName(heldStack);
                  if (potionEffectName != null) {
                     this.sendAuctionSearch(potionEffectName);
                  } else {
                     String itemAlias = AuctionItemAliasRegistry.VANILLA_ITEM_NAMES.get(this.pendingFallbackItemId);
                     if (itemAlias != null) {
                        this.sendAuctionSearch(itemAlias);
                     } else {
                        this.sendAuctionSearch(displayName.isEmpty() ? humanizeItemId(this.pendingFallbackItemId) : displayName);
                     }
                  }
               }
            }
         } else {
            ClientChat.send(EMPTY_HAND_MESSAGE);
         }
      }
   }

   @Subscribe
   public void onSearchResponse(EventPacket event) {
      if (event.isReceive() && this.pendingFallbackItemId != null) {
         if (event.getPacket() instanceof ClientboundSystemChatPacket chatPacket) {
            if (System.currentTimeMillis() - this.searchSentAt <= FALLBACK_RESPONSE_MILLIS) {
               if (BotSessionManager.getInstance().getCurrentOwnerKey() == this.searchSession) {
                  String response = chatPacket.content().getString().toLowerCase();
                  if (response.contains(MISSING_ITEM_MARKER) && response.contains(EXISTS_RESPONSE_MARKER)) {
                     String fallbackQuery = humanizeItemId(this.pendingFallbackItemId);
                     this.pendingFallbackItemId = null;
                     if (mc.player != null && mc.player.connection != null) {
                        mc.player.connection.sendCommand("ah search " + fallbackQuery);
                        ClientChat.send("Не нашлось по имени, ищу по id: " + fallbackQuery);
                     }
                  }
               }
            }
         }
      }
   }

   @Subscribe
   public void onKeyboardBind(KeyboardBindEvent event) {
      if (mc.screen == null) {
         this.updateSearchBind();
      }
   }

   @Subscribe
   public void onCalculatorPacket(EventPacket event) {
      if (this.chatCalculator.getValue() && event.isSend()) {
         if (!this.commandRewriteInProgress.get()) {
            if (event.getPacket() instanceof ServerboundChatCommandPacket commandPacket) {
               String command = commandPacket.command();
               if (command != null) {
                  String matchedPrefix = null;

                  for (String prefix : new String[]{SELL_GUI_COMMAND_PREFIX, SELL_COMMAND_PREFIX}) {
                     if (command.regionMatches(true, 0, prefix, 0, prefix.length())) {
                        matchedPrefix = prefix;
                        break;
                     }
                  }

                  if (matchedPrefix != null) {
                     String expression = command.substring(matchedPrefix.length()).trim();
                     if (expression.indexOf(42) >= 0) {
                        Long result = this.evaluatePriceProduct(expression);
                        if (result != null) {
                           event.setCancelled(true);
                           String rewrittenCommand = matchedPrefix + result;
                           this.commandRewriteInProgress.set(true);

                           try {
                              if (mc.player != null && mc.player.connection != null) {
                                 mc.player.connection.sendCommand(rewrittenCommand);
                              }
                           } finally {
                              this.commandRewriteInProgress.remove();
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }
}
