package britva.client.autobuy.item;

import britva.client.autobuy.AutoBuyItem;
import net.minecraft.world.item.Items;

public class WrathPotionEntry extends AutoBuyItem {
   private static final String DISPLAY_NAME = "Зелье гнева";

   public WrathPotionEntry() {
      super(Items.SPLASH_POTION, DISPLAY_NAME, null, false, false);
      this.setPotionColor(153, 51, 51);
   }
}
