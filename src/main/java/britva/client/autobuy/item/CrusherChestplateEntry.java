package britva.client.autobuy.item;

import britva.client.autobuy.AutoBuyItem;
import net.minecraft.world.item.Items;

public class CrusherChestplateEntry extends AutoBuyItem {
   private static final String DISPLAY_NAME = "Нагрудник Крушителя";

   public CrusherChestplateEntry() {
      super(Items.NETHERITE_CHESTPLATE, DISPLAY_NAME, null, false, true);
   }
}
