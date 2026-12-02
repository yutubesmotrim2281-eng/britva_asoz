package britva.client.autobuy.item;

import britva.client.autobuy.AutoBuyItem;
import net.minecraft.world.item.Items;

public class BlackTntEntry extends AutoBuyItem {
   private static final String DISPLAY_NAME = "Таер блэк";

   public BlackTntEntry() {
      super(Items.TNT, DISPLAY_NAME, null, true, false);
   }
}
