package britva.client.autobuy.item;

import britva.client.autobuy.AutoBuyItem;
import net.minecraft.world.item.Items;

public class EmeraldOreEntry extends AutoBuyItem {
   private static final String DISPLAY_NAME = "Изумрудная руда";

   public EmeraldOreEntry() {
      super(Items.EMERALD_ORE, DISPLAY_NAME, null, true, false);
   }
}
