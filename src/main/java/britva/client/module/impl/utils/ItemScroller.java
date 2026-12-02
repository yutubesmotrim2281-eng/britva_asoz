package britva.client.module.impl.utils;

import britva.client.module.api.Category;
import britva.client.module.api.Module;
import britva.client.setting.ModeSetting;
import britva.client.setting.SliderSetting;
import sg.LazyValue;

public class ItemScroller extends Module {
   public static sg.LazyValue<ItemScroller> INSTANCE = sg.LazyValue.of(() -> Module.getModule(ItemScroller.class));
   public static SliderSetting delayMillis = new SliderSetting(ItemScroller.DELAY_LABEL, ItemScroller.DEFAULT_DELAY_MILLIS, ItemScroller.MIN_DELAY_MILLIS, ItemScroller.MAX_DELAY_MILLIS, ItemScroller.DELAY_STEP_MILLIS, true);
   public static ModeSetting mouseButton = new ModeSetting(ItemScroller.BUTTON_LABEL, ItemScroller.DEFAULT_BUTTON, ItemScroller.PRIMARY_BUTTON_OPTION, ItemScroller.SECONDARY_BUTTON_OPTION);
   private static final String MODULE_NAME = "ItemScroller";
   private static final String DESCRIPTION = "Удобный способ перемещения предметов";
   private static final String DELAY_LABEL = "Скорость в мс";
   private static final float DEFAULT_DELAY_MILLIS = 10.0F;
   private static final float MIN_DELAY_MILLIS = 10.0F;
   private static final float MAX_DELAY_MILLIS = 300.0F;
   private static final float DELAY_STEP_MILLIS = 10.0F;
   private static final String BUTTON_LABEL = "Режим";
   private static final String DEFAULT_BUTTON = "ЛКМ";
   private static final String PRIMARY_BUTTON_OPTION = "ЛКМ";
   private static final String SECONDARY_BUTTON_OPTION = "ПКМ";

   public ItemScroller() {
      super(MODULE_NAME, Category.Utils, -1, DESCRIPTION);
      this.addSettings(mouseButton, delayMillis);
   }
}
