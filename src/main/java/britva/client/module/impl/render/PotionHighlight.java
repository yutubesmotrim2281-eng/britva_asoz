package britva.client.module.impl.render;

import britva.client.module.api.Category;
import britva.client.module.api.Module;
import britva.client.render.ColorUtils;
import britva.client.setting.BooleanSetting;
import britva.client.setting.SliderSetting;
import java.awt.Color;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.ItemStack;
import sg.LazyValue;

public class PotionHighlight extends Module {
   public static sg.LazyValue<PotionHighlight> INSTANCE = sg.LazyValue.of(() -> Module.getModule(PotionHighlight.class));
   public final BooleanSetting hotbar;
   public final SliderSetting opacity;
   private static final String MODULE_NAME = "PotionHighlight";
   private static final String DESCRIPTION = "Подсветка зелий по эффектам";
   private static final String HOTBAR_LABEL = "В хотбаре";
   private static final String OPACITY_LABEL = "Прозрачность";
   private static final float DEFAULT_OPACITY = 0.45F;
   private static final float MIN_OPACITY = 0.05F;
   private static final float OPACITY_STEP = 0.05F;
   private static final String OPACITY_DESCRIPTION = "Цвета";
   private static final String ALIAS_POTIONS_RUSSIAN = "зелья";
   private static final String ALIAS_BUFFS = "бафы";
   private static final String ALIAS_HIGHLIGHT = "подсветка";
   private static final String ALIAS_POTION = "potion";
   private static final float ALPHA_NORMALIZATION = 255.0F;
   private static final int RGB_MASK = 16777215;
   private static final float HUE_DEGREES_DIVISOR = 360.0F;
   private static final float COLOR_SATURATION = 0.85F;

   public PotionHighlight() {
      super(MODULE_NAME, Category.Render, -1, DESCRIPTION);
      this.hotbar = new BooleanSetting(HOTBAR_LABEL, true);
      this.opacity = new SliderSetting(OPACITY_LABEL, DEFAULT_OPACITY, MIN_OPACITY, 1.0F, OPACITY_STEP).withDescription(OPACITY_DESCRIPTION);
      this.addSettings(this.hotbar, this.opacity);
      this.addSearchAliases(ALIAS_POTIONS_RUSSIAN, ALIAS_BUFFS, ALIAS_HIGHLIGHT, ALIAS_POTION);
   }

   private static PotionHighlight.Rating ratePotion(ItemStack stack) {
      if (!stack.isEmpty() && !(stack.getItem() instanceof ArrowItem)) {
         if (!stack.has(DataComponents.POTION_CONTENTS)) {
            return PotionHighlight.Rating.NONE;
         }

         boolean hasBeneficial = false;
         boolean hasHarmful = false;

         for (MobEffectInstance effect : stack.get(DataComponents.POTION_CONTENTS).getAllEffects()) {
            MobEffectCategory category = effect.getEffect().value().getCategory();
            if (category == MobEffectCategory.BENEFICIAL) {
               hasBeneficial = true;
            } else if (category == MobEffectCategory.HARMFUL) {
               hasHarmful = true;
            }
         }

         return hasBeneficial
            ? PotionHighlight.Rating.GOOD
            : (hasHarmful ? PotionHighlight.Rating.BAD : PotionHighlight.Rating.NONE);
      } else {
         return PotionHighlight.Rating.NONE;
      }
   }

   private int ratingColor(PotionHighlight.Rating rating) {
      boolean useThemeColor = rating == PotionHighlight.Rating.GOOD ? false : false;
      if (useThemeColor) {
         return ColorUtils.getThemeColor();
      }

      float hue = (rating == PotionHighlight.Rating.GOOD ? 130 : 10) / HUE_DEGREES_DIVISOR;
      return Color.HSBtoRGB(hue, COLOR_SATURATION, 1.0F);
   }

   public static void renderHighlight(
      GuiGraphics graphics,
      int x,
      int y,
      ItemStack stack,
      boolean inHotbar
   ) {
      PotionHighlight module = INSTANCE.get();
      if (module != null && module.isActiveForPrimarySession()) {
         if (!inHotbar || module.hotbar.getValue()) {
            PotionHighlight.Rating rating = ratePotion(stack);
            if (rating != PotionHighlight.Rating.NONE) {
               int alphaBits = (int)(Mth.clamp(module.opacity.getValue(), 0.0F, 1.0F) * ALPHA_NORMALIZATION) << 24;
               graphics.fill(
                  x - 1,
                  y - 1,
                  x + 17,
                  y + 17,
                  alphaBits | module.ratingColor(rating) & RGB_MASK
               );
            }
         }
      }
   }

   private enum Rating {
      GOOD,
      BAD,
      NONE;
   }
}
