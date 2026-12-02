package net.minecraft.client;

import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class KeyMapping implements Comparable<KeyMapping> {
   private static final Map<String, KeyMapping> ALL = Maps.newHashMap();
   private static final Map<InputConstants.Key, KeyMapping> MAP = Maps.newHashMap();
   private static final Set<String> CATEGORIES = Sets.newHashSet();
   public static final String CATEGORY_MOVEMENT = "key.categories.movement";
   public static final String CATEGORY_MISC = "key.categories.misc";
   public static final String CATEGORY_MULTIPLAYER = "key.categories.multiplayer";
   public static final String CATEGORY_GAMEPLAY = "key.categories.gameplay";
   public static final String CATEGORY_INVENTORY = "key.categories.inventory";
   public static final String CATEGORY_INTERFACE = "key.categories.ui";
   public static final String CATEGORY_CREATIVE = "key.categories.creative";
   private static final Map<String, Integer> CATEGORY_SORT_ORDER = Util.make(Maps.newHashMap(), arg0_m1d71ec2593835759 -> {
      arg0_m1d71ec2593835759.put("key.categories.movement", 1);
      arg0_m1d71ec2593835759.put("key.categories.gameplay", 2);
      arg0_m1d71ec2593835759.put("key.categories.inventory", 3);
      arg0_m1d71ec2593835759.put("key.categories.creative", 4);
      arg0_m1d71ec2593835759.put("key.categories.multiplayer", 5);
      arg0_m1d71ec2593835759.put("key.categories.ui", 6);
      arg0_m1d71ec2593835759.put("key.categories.misc", 7);
   });
   private final String name;
   private final InputConstants.Key defaultKey;
   private final String category;
   public InputConstants.Key key;
   private boolean isDown;
   private int clickCount;

   public void setDown(boolean arg0_mbaaffc5bfc880fa4) {
      this.isDown = arg0_mbaaffc5bfc880fa4;
   }

   public Component getTranslatedKeyMessage() {
      return this.key.getDisplayName();
   }

   public int compareTo(KeyMapping arg0_m7ba162a67facbaac) {
      return this.category.equals(arg0_m7ba162a67facbaac.category)
         ? I18n.get(this.name).compareTo(I18n.get(arg0_m7ba162a67facbaac.name))
         : CATEGORY_SORT_ORDER.get(this.category).compareTo(CATEGORY_SORT_ORDER.get(arg0_m7ba162a67facbaac.category));
   }

   public boolean isUnbound() {
      return this.key.equals(InputConstants.UNKNOWN);
   }

   public KeyMapping(String arg0_m246f4551bf6f5d0c, InputConstants.Type arg1_m246f4551bf6f5d0c, int arg2_m246f4551bf6f5d0c, String arg3_m246f4551bf6f5d0c) {
      this.name = arg0_m246f4551bf6f5d0c;
      this.key = arg1_m246f4551bf6f5d0c.getOrCreate(arg2_m246f4551bf6f5d0c);
      this.defaultKey = this.key;
      this.category = arg3_m246f4551bf6f5d0c;
      ALL.put(arg0_m246f4551bf6f5d0c, this);
      MAP.put(this.key, this);
      CATEGORIES.add(arg3_m246f4551bf6f5d0c);
   }

   public static void click(InputConstants.Key arg0_mbf22f91282e9f2da) {
      KeyMapping local1_1_mbf22f91282e9f2da = MAP.get(arg0_mbf22f91282e9f2da);
      if (local1_1_mbf22f91282e9f2da != null) {
         local1_1_mbf22f91282e9f2da.clickCount++;
      }
   }

   public static Supplier<Component> createNameSupplier(String arg0_mfa992eeeedc6001a) {
      KeyMapping local1_1_mfa992eeeedc6001a = ALL.get(arg0_mfa992eeeedc6001a);
      return local1_1_mfa992eeeedc6001a == null ? () -> Component.translatable(arg0_mfa992eeeedc6001a) : local1_1_mfa992eeeedc6001a::getTranslatedKeyMessage;
   }

   public static void setAll() {
      for (KeyMapping local1_1_mfd1aff59ffb80ad2 : ALL.values()) {
         if (local1_1_mfd1aff59ffb80ad2.key.getType() == InputConstants.Type.KEYSYM
            && local1_1_mfd1aff59ffb80ad2.key.getValue() != InputConstants.UNKNOWN.getValue()) {
            local1_1_mfd1aff59ffb80ad2.setDown(
               InputConstants.isKeyDown(Minecraft.getInstance().getWindow().getWindow(), local1_1_mfd1aff59ffb80ad2.key.getValue())
            );
         }
      }
   }

   public boolean isDown() {
      return this.isDown;
   }

   public boolean matchesMouse(int arg0_m3aa031a854615e1a) {
      return this.key.getType() == InputConstants.Type.MOUSE && this.key.getValue() == arg0_m3aa031a854615e1a;
   }

   public static void resetMapping() {
      MAP.clear();

      for (KeyMapping local1_1_mc0f249aecc408550 : ALL.values()) {
         MAP.put(local1_1_mc0f249aecc408550.key, local1_1_mc0f249aecc408550);
      }
   }

   private void release() {
      this.clickCount = 0;
      this.setDown(false);
   }

   public boolean isDefault() {
      return this.key.equals(this.defaultKey);
   }

   public void setKey(InputConstants.Key arg0_meb6e86642cb3cc2a) {
      this.key = arg0_meb6e86642cb3cc2a;
   }

   public static void releaseAll() {
      for (KeyMapping local1_1_m29751e67b716f25e : ALL.values()) {
         local1_1_m29751e67b716f25e.release();
      }
   }

   public String saveString() {
      return this.key.getName();
   }

   public InputConstants.Key getDefaultKey() {
      return this.defaultKey;
   }

   public static void resetToggleKeys() {
      for (KeyMapping local1_1_m72f3d0ffc6ad72a7 : ALL.values()) {
         if (local1_1_m72f3d0ffc6ad72a7 instanceof ToggleKeyMapping local2_2_m72f3d0ffc6ad72a7) {
            local2_2_m72f3d0ffc6ad72a7.reset();
         }
      }
   }

   public KeyMapping(String arg0_m96888beb50545f46, int arg1_m96888beb50545f46, String arg2_m96888beb50545f46) {
      this(arg0_m96888beb50545f46, InputConstants.Type.KEYSYM, arg1_m96888beb50545f46, arg2_m96888beb50545f46);
   }

   public static void set(InputConstants.Key arg0_m36c1cbb6d6d3a990, boolean arg1_m36c1cbb6d6d3a990) {
      KeyMapping local2_1_m36c1cbb6d6d3a990 = MAP.get(arg0_m36c1cbb6d6d3a990);
      if (local2_1_m36c1cbb6d6d3a990 != null) {
         local2_1_m36c1cbb6d6d3a990.setDown(arg1_m36c1cbb6d6d3a990);
      }
   }

   public String getCategory() {
      return this.category;
   }

   @Nullable
   public static KeyMapping get(String arg0_m4421c15d909d433d) {
      return ALL.get(arg0_m4421c15d909d433d);
   }

   public boolean same(KeyMapping arg0_m33ef7afdbca2774a) {
      return this.key.equals(arg0_m33ef7afdbca2774a.key);
   }

   public boolean matches(int arg0_m043fcb38c4a649cd, int arg1_m043fcb38c4a649cd) {
      return arg0_m043fcb38c4a649cd == InputConstants.UNKNOWN.getValue()
         ? this.key.getType() == InputConstants.Type.SCANCODE && this.key.getValue() == arg1_m043fcb38c4a649cd
         : this.key.getType() == InputConstants.Type.KEYSYM && this.key.getValue() == arg0_m043fcb38c4a649cd;
   }

   public boolean consumeClick() {
      if (this.clickCount == 0) {
         return false;
      }

      this.clickCount--;
      return true;
   }

   public String getName() {
      return this.name;
   }
}
