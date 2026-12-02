package britva.client.autobuy.item;

import britva.client.autobuy.AutoBuyItem;
import net.minecraft.world.item.Items;

public class PowerfulStrikeEntry extends AutoBuyItem {
   private static final String DISPLAY_NAME = "Мощный удар";

   public PowerfulStrikeEntry() {
      super(Items.GOLDEN_PICKAXE, DISPLAY_NAME, null, false, true);
   }
}
