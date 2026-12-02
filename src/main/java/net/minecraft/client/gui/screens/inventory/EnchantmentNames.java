package net.minecraft.client.gui.screens.inventory;

import net.minecraft.Util;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class EnchantmentNames {
   private static final ResourceLocation ALT_FONT = ResourceLocation.withDefaultNamespace("alt");
   private static final Style ROOT_STYLE = Style.EMPTY.withFont(ALT_FONT);
   private static final EnchantmentNames INSTANCE = new EnchantmentNames();
   private final RandomSource random = RandomSource.create();
   private final String[] words = new String[]{
      "the",
      "elder",
      "scrolls",
      "klaatu",
      "berata",
      "niktu",
      "xyzzy",
      "bless",
      "curse",
      "light",
      "darkness",
      "fire",
      "air",
      "earth",
      "water",
      "hot",
      "dry",
      "cold",
      "wet",
      "ignite",
      "snuff",
      "embiggen",
      "twist",
      "shorten",
      "stretch",
      "fiddle",
      "destroy",
      "imbue",
      "galvanize",
      "enchant",
      "free",
      "limited",
      "range",
      "of",
      "towards",
      "inside",
      "sphere",
      "cube",
      "self",
      "other",
      "ball",
      "mental",
      "physical",
      "grow",
      "shrink",
      "demon",
      "elemental",
      "spirit",
      "animal",
      "creature",
      "beast",
      "humanoid",
      "undead",
      "fresh",
      "stale",
      "phnglui",
      "mglwnafh",
      "cthulhu",
      "rlyeh",
      "wgahnagl",
      "fhtagn",
      "baguette"
   };

   public void initSeed(long arg0_mcca92539b2d482f2) {
      this.random.setSeed(arg0_mcca92539b2d482f2);
   }

   public FormattedText getRandomName(Font arg0_m52ce9afa94aed3eb, int arg1_m52ce9afa94aed3eb) {
      StringBuilder local3_1_m52ce9afa94aed3eb = new StringBuilder();
      int local4_2_m52ce9afa94aed3eb = this.random.nextInt(2) + 3;

      for (int local5_3_m52ce9afa94aed3eb = 0; local5_3_m52ce9afa94aed3eb < local4_2_m52ce9afa94aed3eb; local5_3_m52ce9afa94aed3eb++) {
         if (local5_3_m52ce9afa94aed3eb != 0) {
            local3_1_m52ce9afa94aed3eb.append(" ");
         }

         local3_1_m52ce9afa94aed3eb.append(Util.getRandom(this.words, this.random));
      }

      return arg0_m52ce9afa94aed3eb.getSplitter()
         .headByWidth(Component.literal(local3_1_m52ce9afa94aed3eb.toString()).withStyle(ROOT_STYLE), arg1_m52ce9afa94aed3eb, Style.EMPTY);
   }

   public static EnchantmentNames getInstance() {
      return INSTANCE;
   }

   private EnchantmentNames() {
   }
}
