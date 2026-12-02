package britva.client.autobuy;

import britva.client.render.ColorUtils;
import com.mojang.authlib.properties.Property;
import com.mojang.authlib.properties.PropertyMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import lombok.Generated;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.item.enchantment.Enchantment;
import sg.AutoBuyConfig;
import britva.client.autobuy.AutoBuyItemRegistry;
import sg.ItemStackInspector;

public abstract class AutoBuyItem {
   private final Item item;
   private String name;
   private final boolean unitPriced;
   private final boolean forceDisplayGlint;
   @Nullable
   private final String textureValue;
   private boolean enabled = true;
   private int price;
   private Integer potionColor = null;
   private final List<Predicate<ItemStack>> checks = new ArrayList<>();
   private final List<AutoBuyItem.NamedCheck> namedChecks = new ArrayList<>();
   private static final String EMPTY_ITEM_MESSAGE = "предмет пустой или ваще нулл нах";
   private static final String TEXTURE_PROPERTY_KEY = "textures";
   private static final String TEXTURE_PROPERTY_NAME = "textures";
   private static final String DISPLAY_PROFILE_NAME = "britva";

   protected AutoBuyItem(
      Item item,
      String name,
      @Nullable String textureValue,
      boolean unitPriced,
      boolean forceDisplayGlint
   ) {
      this.item = item;
      this.name = name;
      this.textureValue = textureValue;
      this.unitPriced = unitPriced;
      this.forceDisplayGlint = forceDisplayGlint;
      this.price = 0;
      AutoBuyItemRegistry.register(this);
   }

   protected void requireLoreContains(String loreFragment) {
      this.checks.add(stack -> sg.ItemStackInspector.loreContainsIgnoreCase(stack, loreFragment));
   }

   protected void requireMinimumEnchantmentLevel(ResourceKey<Enchantment> enchantmentKey, int minimumLevel) {
      this.checks
         .add(
            stack -> {
               Registry<Enchantment> enchantmentRegistry = null;
               if (Minecraft.getInstance().level != null) {
                  enchantmentRegistry = Minecraft.getInstance().level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
               }

               Holder<Enchantment> enchantment = null;
               if (enchantmentRegistry != null) {
                  enchantment = enchantmentRegistry.getOrThrow(enchantmentKey);
               }

               return enchantment != null
                  ? stack.getEnchantments().getLevel(enchantment) >= minimumLevel
                  : false;
            }
         );
   }

   @Generated
   public String getName() {
      return this.name;
   }

   protected <T> void requireComponentValue(DataComponentType<T> componentType, T value) {
      this.checks.add(stack -> value.equals(stack.get(componentType)));
   }

   @Generated
   public boolean isEnabled() {
      return this.enabled;
   }

   @Generated
   public Integer getPotionColor() {
      return this.potionColor;
   }

   public void setEnabledWithoutSaving(boolean enabled) {
      this.enabled = enabled;
   }

   protected AutoBuyItem(Item item, String name, @Nullable String textureValue, boolean unitPriced) {
      this.item = item;
      this.name = name;
      this.textureValue = textureValue;
      this.unitPriced = unitPriced;
      this.forceDisplayGlint = false;
      this.price = 0;
      AutoBuyItemRegistry.register(this);
   }

   protected void requireExactCustomName(String customName) {
      this.checks.add(stack -> {
         Component stackCustomName = stack.getCustomName();
         return stackCustomName != null && stackCustomName.getString().equals(customName);
      });
   }

   public List<String> getFailedChecks(ItemStack stack) {
      List<String> failedChecks = new ArrayList<>();
      if (stack != null && !stack.isEmpty()) {
         if (!stack.is(this.item)) {
            failedChecks.add("не корект тип предмета (тип: " + this.item + ", получил: " + stack.getItem() + ")");
            return failedChecks;
         }

         for (int checkIndex = 0; checkIndex < this.checks.size(); checkIndex++) {
            Predicate<ItemStack> predicate = this.checks.get(checkIndex);
            if (!predicate.test(stack)) {
               String checkName = this.namedChecks
                  .stream()
                  .filter(check -> check.predicate() == predicate)
                  .map(AutoBuyItem.NamedCheck::name)
                  .findFirst()
                  .orElse("без назв чек #" + checkIndex);
               failedChecks.add("Чек [" + checkName + "] Ни папал");
            }
         }

         return failedChecks;
      } else {
         failedChecks.add(EMPTY_ITEM_MESSAGE);
         return failedChecks;
      }
   }

   protected AutoBuyItem requireTexture() {
      if (this.textureValue != null && !this.textureValue.isEmpty()) {
         this.checks.add(stack -> sg.ItemStackInspector.matchesTextureProfile(stack, this.textureValue));
         return this;
      } else {
         return this;
      }
   }

   protected void requireMatchingLore(String loreFragment) {
      this.checks.add(stack -> sg.ItemStackInspector.loreContainsIgnoreCase(stack, loreFragment));
   }

   @Generated
   public boolean isForceDisplayGlint() {
      return this.forceDisplayGlint;
   }

   protected AutoBuyItem addNamedCheck(String name, Predicate<ItemStack> predicate) {
      this.checks.add(predicate);
      this.namedChecks.add(new AutoBuyItem.NamedCheck(name, predicate));
      return this;
   }

   protected void requireMissingComponent(DataComponentType<?> componentType) {
      this.checks.add(stack -> !stack.has(componentType));
   }

   protected void requireEnchantmentLevelRange(ResourceKey<Enchantment> enchantmentKey, int minimumLevel, int maximumLevel) {
      this.checks.add(stack -> {
         Registry<Enchantment> enchantmentRegistry = null;
         if (Minecraft.getInstance().level != null) {
            enchantmentRegistry = Minecraft.getInstance().level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
         }

         Holder<Enchantment> enchantment = null;
         if (enchantmentRegistry != null) {
            enchantment = enchantmentRegistry.getOrThrow(enchantmentKey);
         }

         int enchantmentLevel = 0;
         if (enchantment != null) {
            enchantmentLevel = stack.getEnchantments().getLevel(enchantment);
         }

         return enchantmentLevel >= minimumLevel && enchantmentLevel <= maximumLevel;
      });
   }

   public ItemStack createDisplayStack() {
      ItemStack displayStack = this.createBaseDisplayStack();
      if (this.hasPotionColor() && displayStack.has(DataComponents.POTION_CONTENTS)) {
         PotionContents potionContents = displayStack.get(DataComponents.POTION_CONTENTS);
         if (potionContents != null) {
            displayStack.set(
               DataComponents.POTION_CONTENTS,
               new PotionContents(
                  potionContents.potion(), Optional.of(this.potionColor), potionContents.customEffects(), potionContents.customName()
               )
            );
         }
      }

      return displayStack;
   }

   public void setPrice(int price) {
      this.price = price;
      sg.AutoBuyConfig.getInstance().updatePrice(this, false);
   }

   protected void setPotionColor(int red, int green, int blue) {
      this.potionColor = ColorUtils.rgb(red, green, blue);
   }

   protected void requireComponent(DataComponentType<?> componentType) {
      this.checks.add(stack -> stack.has(componentType));
   }

   protected void requireSeller(String seller) {
      this.checks.add(stack -> seller.equals(sg.ItemStackInspector.sellerName(stack)));
   }

   protected AutoBuyItem addCheck(Predicate<ItemStack> predicate) {
      this.checks.add(predicate);
      return this;
   }

   protected void requireCustomNameContains(String customNameFragment) {
      this.checks.add(stack -> {
         Component customName = stack.getCustomName();
         return customName != null && customName.getString().toLowerCase().contains(customNameFragment.toLowerCase());
      });
   }

   @Generated
   public int getPrice() {
      return this.price;
   }

   public void toggleEnabled() {
      this.enabled = !this.enabled;
      sg.AutoBuyConfig.getInstance().updateEnabled(this, false);
   }

   protected void requireExpirySecondsRange(int minimumSeconds, int maximumSeconds) {
      this.checks.add(stack -> {
         int expirySeconds = sg.ItemStackInspector.expirationSeconds(stack);
         return expirySeconds >= minimumSeconds && expirySeconds <= maximumSeconds;
      });
   }

   protected void requireSellerContains(String sellerFragment) {
      this.checks.add(stack -> {
         String seller = sg.ItemStackInspector.sellerName(stack);
         return seller != null && seller.toLowerCase().contains(sellerFragment.toLowerCase());
      });
   }

   protected void requirePositivePriceAtMost(int maximumPrice) {
      this.checks.add(stack -> {
         int auctionPrice = sg.ItemStackInspector.auctionPrice(stack);
         return auctionPrice > 0 && auctionPrice <= maximumPrice;
      });
   }

   protected void requireExactPrice(int price) {
      this.checks.add(stack -> sg.ItemStackInspector.auctionPrice(stack) == price);
   }

   @Generated
   public Item getItem() {
      return this.item;
   }

   protected void requirePotionEffect(Holder<MobEffect> effect) {
      this.checks.add(stack -> {
         PotionContents potionContents = stack.get(DataComponents.POTION_CONTENTS);
         if (potionContents == null) {
            return false;
         }

         for (MobEffectInstance effectInstance : potionContents.getAllEffects()) {
            if (effectInstance.getEffect().is(effect)) {
               return true;
            }
         }

         return false;
      });
   }

   protected void requirePositiveExpirySecondsAtMost(int maximumSeconds) {
      this.checks.add(stack -> {
         int expirySeconds = sg.ItemStackInspector.expirationSeconds(stack);
         return expirySeconds > 0 && expirySeconds <= maximumSeconds;
      });
   }

   public AutoBuyItem setEnabled(boolean enabled) {
      this.enabled = enabled;
      sg.AutoBuyConfig.getInstance().updateEnabled(this, false);
      return this;
   }

   @Generated
   public boolean isUnitPriced() {
      return this.unitPriced;
   }

   public boolean matches(ItemStack stack) {
      if (stack != null && !stack.isEmpty()) {
         if (!stack.is(this.item)) {
            return false;
         }

         for (Predicate<ItemStack> check : this.checks) {
            if (!check.test(stack)) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   public boolean hasTexture() {
      return this.textureValue != null && !this.textureValue.isEmpty();
   }

   public void setPriceWithoutSaving(int price) {
      this.price = price;
   }

   protected AutoBuyItem(
      Item item,
      String name,
      @Nullable String textureValue,
      boolean unitPriced,
      boolean forceDisplayGlint,
      int price
   ) {
      this.item = item;
      this.name = name;
      this.textureValue = textureValue;
      this.unitPriced = unitPriced;
      this.forceDisplayGlint = forceDisplayGlint;
      this.price = price;
      AutoBuyItemRegistry.register(this);
   }

   public boolean hasPotionColor() {
      return this.potionColor != null;
   }

   protected void requirePriceRange(int minimumPrice, int maximumPrice) {
      this.checks.add(stack -> {
         int auctionPrice = sg.ItemStackInspector.auctionPrice(stack);
         return auctionPrice >= minimumPrice && auctionPrice <= maximumPrice;
      });
   }

   protected void requireUndamaged() {
      this.checks.add(stack -> stack.getDamageValue() == 0);
   }

   private ItemStack createBaseDisplayStack() {
      ItemStack displayStack;
      if (this.hasTexture() && this.item == Items.PLAYER_HEAD) {
         PropertyMap profileProperties = new PropertyMap();
         profileProperties.put(TEXTURE_PROPERTY_KEY, new Property(TEXTURE_PROPERTY_NAME, this.textureValue));
         displayStack = new ItemStack(Items.PLAYER_HEAD);
         if (this.textureValue != null) {
            displayStack.set(
               DataComponents.PROFILE,
               new ResolvableProfile(Optional.of(DISPLAY_PROFILE_NAME), Optional.of(UUID.nameUUIDFromBytes(this.textureValue.getBytes())), profileProperties)
            );
         }
      } else {
         displayStack = this.item.getDefaultInstance();
      }

      if (this.forceDisplayGlint) {
         displayStack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
      }

      return displayStack;
   }

   @Generated
   public void setName(String name) {
      this.name = name;
   }

   protected void requireMinimumExpirySeconds(int minimumSeconds) {
      this.checks.add(stack -> sg.ItemStackInspector.expirationSeconds(stack) >= minimumSeconds);
   }

   @Nullable
   @Generated
   public String getTextureValue() {
      return this.textureValue;
   }

   public record NamedCheck(String name, Predicate<ItemStack> predicate) {
   }
}
