package britva.client.autobuy.item;

import britva.client.autobuy.AutoBuyItem;
import net.minecraft.world.item.Items;

public class MendingBookEntry extends AutoBuyItem {
   private static final String DISPLAY_NAME = "Книга починка";

   public MendingBookEntry() {
      super(Items.ENCHANTED_BOOK, DISPLAY_NAME, null, false, true);
   }
}
