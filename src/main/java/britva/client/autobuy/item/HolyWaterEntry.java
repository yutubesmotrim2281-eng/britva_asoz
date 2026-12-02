package britva.client.autobuy.item;

import britva.client.autobuy.AutoBuyItem;
import net.minecraft.world.item.Items;

public class HolyWaterEntry extends AutoBuyItem {
   private static final String DISPLAY_NAME = "Святая вода";

   public HolyWaterEntry() {
      super(Items.SPLASH_POTION, DISPLAY_NAME, null, false, false);
      this.setPotionColor(255, 255, 255);
   }
}
