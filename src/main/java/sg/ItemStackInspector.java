package sg;

import com.mojang.authlib.properties.Property;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.annotation.Nullable;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.component.ResolvableProfile;

public final class ItemStackInspector {
   private static final String TEXTURE_PROPERTY = "textures";
   private static final String PRICE_LORE_TOKEN = "Цен";
   private static final String PRICE_SEPARATOR = ":";
   private static final long DECIMAL_RADIX = 10L;
   private static final long MAX_PRICE = 2147483647L;
   private static final String SELLER_LORE_TOKEN = "Продавец";
   private static final String SELLER_SEPARATOR = ":";
   private static final String EXPIRED_LORE_TOKEN = "Истек";
   private static final String EXPIRATION_MIXED_ALPHABET_TOKEN = "Истeкaeт";
   private static final String EXPIRATION_LORE_TOKEN = "Истекает";
   private static final String EXPIRATION_SEPARATOR = ":";
   private static final String HOURS_PATTERN = "(\\d+)\\s*ч";
   private static final String MINUTES_PATTERN = "(\\d+)\\s*мин";
   private static final String SECONDS_PATTERN = "(\\d+)\\s*сек";
   private static final String PATH_SEPARATOR_PATTERN = "\\.";

   @Nullable
   public static String textureProfileValue(ItemStack stack) {
      if (stack != null && !stack.isEmpty()) {
         ResolvableProfile profile = stack.get(DataComponents.PROFILE);
         return profile == null
            ? null
            : profile.properties().get(TEXTURE_PROPERTY).stream().findFirst().map(Property::value).orElse(null);
      } else {
         return null;
      }
   }

   @Nullable
   private static CompoundTag parentCompound(@Nullable CompoundTag tag, String path) {
      if (tag != null && path != null && !path.isEmpty()) {
         String[] segments = path.split(PATH_SEPARATOR_PATTERN);
         CompoundTag parent = tag;

         for (int segmentIndex = 0; segmentIndex < segments.length - 1; segmentIndex++) {
            Optional<CompoundTag> compound = Optional.of(
               parent.getCompound(segments[segmentIndex])
            );
            if (compound.isEmpty()) {
               return null;
            }

            parent = compound.get();
         }

         return parent;
      } else {
         return null;
      }
   }

   private static String finalPathSegment(String path) {
      int lastDot = path.lastIndexOf(46);
      return lastDot < 0 ? path : path.substring(lastDot + 1);
   }

   public static boolean hasCustomDataPath(ItemStack stack, String path) {
      return hasCompoundPath(customData(stack), path);
   }

   public static sg.ItemStackInspector.AttributeHelper attributes(ItemStack stack, EquipmentSlot slot) {
      return new sg.ItemStackInspector.AttributeHelper(stack, slot);
   }

   public static int auctionPrice(ItemStack stack) {
      for (String loreLine : loreLines(stack)) {
         if (loreLine.contains(PRICE_LORE_TOKEN) && loreLine.contains(PRICE_SEPARATOR)) {
            long price = 0L;
            boolean foundDigit = false;

            for (int characterIndex = loreLine.indexOf(58) + 1;
               characterIndex < loreLine.length();
               characterIndex++
            ) {
               char character = loreLine.charAt(characterIndex);
               if (character >= '0' && character <= '9') {
                  foundDigit = true;
                  price = price * DECIMAL_RADIX + (character - '0');
                  if (price > MAX_PRICE) {
                     return -1;
                  }
               }
            }

            if (foundDigit) {
               return (int)price;
            }
         }
      }

      return -1;
   }

   public static List<String> loreLines(ItemStack stack) {
      if (stack != null && !stack.isEmpty()) {
         ItemLore lore = stack.get(DataComponents.LORE);
         if (lore != null && !lore.lines().isEmpty()) {
            List<Component> components = lore.lines();
            List<String> lines = new ArrayList<>(components.size());

            for (Component component : components) {
               lines.add(component.getString());
            }

            return lines;
         } else {
            return Collections.emptyList();
         }
      } else {
         return Collections.emptyList();
      }
   }

   @Nullable
   public static String expirationText(ItemStack stack) {
      for (String loreLine : loreLines(stack)) {
         if ((loreLine.contains(EXPIRED_LORE_TOKEN) || loreLine.contains(EXPIRATION_MIXED_ALPHABET_TOKEN) || loreLine.contains(EXPIRATION_LORE_TOKEN))
            && loreLine.contains(EXPIRATION_SEPARATOR)) {
            String expiration = loreLine.substring(loreLine.indexOf(58) + 1).trim();
            return expiration.isEmpty() ? null : expiration;
         }
      }

      return null;
   }

   public static boolean matchesTextureProfile(ItemStack stack, @Nullable String expectedTexture) {
      return expectedTexture != null && expectedTexture.equals(textureProfileValue(stack));
   }

   public static boolean containsLoreText(ItemStack stack, String text) {
      return loreContainsIgnoreCase(stack, text);
   }

   @Nullable
   public static CompoundTag customData(ItemStack stack) {
      if (stack != null && !stack.isEmpty()) {
         CustomData data = stack.get(DataComponents.CUSTOM_DATA);
         return data == null ? null : data.copyTag();
      } else {
         return null;
      }
   }

   public static boolean hasCompoundPath(@Nullable CompoundTag tag, String path) {
      CompoundTag parent = parentCompound(tag, path);
      return parent != null && parent.contains(finalPathSegment(path));
   }

   public static boolean customNameContains(ItemStack stack, String text) {
      Component customName = stack.getCustomName();
      return customName != null && customName.getString().contains(text);
   }

   @Nullable
   public static String sellerName(ItemStack stack) {
      for (String loreLine : loreLines(stack)) {
         if (loreLine.contains(SELLER_LORE_TOKEN) && loreLine.contains(SELLER_SEPARATOR)) {
            String seller = loreLine.substring(loreLine.indexOf(58) + 1).trim();
            return seller.isEmpty() ? null : seller;
         }
      }

      return null;
   }

   public static int expirationSeconds(ItemStack stack) {
      String expiration = expirationText(stack);
      if (expiration == null) {
         return -1;
      }

      int seconds = 0;
      Matcher hoursMatcher = Pattern.compile(HOURS_PATTERN).matcher(expiration);
      Matcher minutesMatcher = Pattern.compile(MINUTES_PATTERN).matcher(expiration);
      Matcher secondsMatcher = Pattern.compile(SECONDS_PATTERN).matcher(expiration);
      if (hoursMatcher.find()) {
         seconds += Integer.parseInt(hoursMatcher.group(1)) * 3600;
      }

      if (minutesMatcher.find()) {
         seconds += Integer.parseInt(minutesMatcher.group(1)) * 60;
      }

      if (secondsMatcher.find()) {
         seconds += Integer.parseInt(secondsMatcher.group(1));
      }

      return seconds;
   }

   @Nullable
   public static String texturePathTail(ItemStack stack) {
      String textureValue = textureProfileValue(stack);
      if (textureValue == null) {
         return null;
      }

      try {
         String decodedProfile = new String(Base64.getDecoder().decode(textureValue));
         int lastSlash = decodedProfile.lastIndexOf(47);
         if (lastSlash >= 0 && lastSlash < decodedProfile.length() - 1) {
            String tail = decodedProfile.substring(lastSlash + 1);
            int quoteIndex = tail.indexOf(34);
            return quoteIndex > 0 ? tail.substring(0, quoteIndex) : tail;
         } else {
            return null;
         }
      } catch (Exception decodingFailure) {
         return null;
      }
   }

   public static boolean loreContainsIgnoreCase(ItemStack stack, String text) {
      return loreLines(stack)
         .stream()
         .anyMatch(loreLine -> loreLine.toLowerCase().contains(text.toLowerCase()));
   }

   public static final class AttributeHelper {
      private final ItemStack stack;
      private final EquipmentSlot slot;
      private final List<sg.ItemStackInspector.AttributeHelper.AttributeEntry> expectedAttributes = new ArrayList<>();

      public boolean matchesAll() {
         Map<sg.ItemStackInspector.AttributeHelper.AttributeEntry, Boolean> matches = new HashMap<>();

         for (sg.ItemStackInspector.AttributeHelper.AttributeEntry expected : this.expectedAttributes) {
            matches.put(expected, false);
         }

         this.stack
            .forEachModifier(
               this.slot,
               (attributeHolder, modifier) -> {
                  Attribute attribute = attributeHolder.value();

                  for (sg.ItemStackInspector.AttributeHelper.AttributeEntry expected : this.expectedAttributes) {
                     if (expected.attribute == attribute
                        && modifier.amount() == expected.amount
                        && modifier.operation() == expected.operation) {
                        matches.put(expected, true);
                     }
                  }
               }
            );
         return matches.values().stream().allMatch(matched -> matched);
      }

      public sg.ItemStackInspector.AttributeHelper require(
         Holder<Attribute> attribute, double amount, AttributeModifier.Operation operation
      ) {
         this.expectedAttributes.add(new sg.ItemStackInspector.AttributeHelper.AttributeEntry(attribute.value(), amount, operation));
         return this;
      }

      private AttributeHelper(ItemStack stack, EquipmentSlot slot) {
         this.stack = stack;
         this.slot = slot;
      }

      private record AttributeEntry(Attribute attribute, double amount, AttributeModifier.Operation operation) {
      }
   }
}
