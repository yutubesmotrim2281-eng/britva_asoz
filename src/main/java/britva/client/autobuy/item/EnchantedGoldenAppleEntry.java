package britva.client.autobuy.item;

import britva.client.autobuy.AutoBuyItem;
import net.minecraft.world.item.Items;

public class EnchantedGoldenAppleEntry extends AutoBuyItem {
   private static final String DISPLAY_NAME = "Зачарованное золотое яб";

   public EnchantedGoldenAppleEntry() {
      super(Items.ENCHANTED_GOLDEN_APPLE, DISPLAY_NAME, null, true, false);
   }
}
