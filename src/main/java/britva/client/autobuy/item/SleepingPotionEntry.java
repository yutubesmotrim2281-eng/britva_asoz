package britva.client.autobuy.item;

import britva.client.autobuy.AutoBuyItem;
import net.minecraft.world.item.Items;

public class SleepingPotionEntry extends AutoBuyItem {
   private static final String DISPLAY_NAME = "Снотворное";

   public SleepingPotionEntry() {
      super(Items.SPLASH_POTION, DISPLAY_NAME, null, false, false);
      this.setPotionColor(0, 0, 255);
   }
}
