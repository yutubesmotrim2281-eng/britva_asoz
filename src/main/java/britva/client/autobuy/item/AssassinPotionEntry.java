package britva.client.autobuy.item;

import britva.client.autobuy.AutoBuyItem;
import net.minecraft.world.item.Items;

public class AssassinPotionEntry extends AutoBuyItem {
   private static final String DISPLAY_NAME = "Зелье Ассасина";

   public AssassinPotionEntry() {
      super(Items.SPLASH_POTION, DISPLAY_NAME, null, false, false);
      this.setPotionColor(51, 51, 51);
   }
}
