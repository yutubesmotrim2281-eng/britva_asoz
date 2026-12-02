package britva.client.autobuy.item;

import britva.client.autobuy.AutoBuyItem;
import net.minecraft.world.item.Items;

public class PaladinPotionEntry extends AutoBuyItem {
   private static final String DISPLAY_NAME = "Зелье Палладина";

   public PaladinPotionEntry() {
      super(Items.SPLASH_POTION, DISPLAY_NAME, null, false, false);
      this.setPotionColor(0, 255, 255);
   }
}
