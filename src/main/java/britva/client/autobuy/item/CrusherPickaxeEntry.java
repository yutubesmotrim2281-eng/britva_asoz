package britva.client.autobuy.item;

import britva.client.autobuy.AutoBuyItem;
import net.minecraft.world.item.Items;

public class CrusherPickaxeEntry extends AutoBuyItem {
   private static final String DISPLAY_NAME = "Кирка Крушителя";

   public CrusherPickaxeEntry() {
      super(Items.NETHERITE_PICKAXE, DISPLAY_NAME, null, false, true);
   }
}
